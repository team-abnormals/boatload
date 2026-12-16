package com.teamabnormals.boatload.client.renderer.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.teamabnormals.blueprint.core.other.tags.BlueprintItemTags;
import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.ItemStackWrapper;
import com.teamabnormals.boatload.core.other.BoatloadDataMaps.VehicleCushion;
import com.teamabnormals.boatload.core.other.BoatloadItemTags;
import com.teamabnormals.boatload.core.other.util.BoatloadCushionUtil;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import com.teamabnormals.boatload.core.registry.BoatloadItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static com.teamabnormals.blueprint.client.model.DynamicItemModel.*;

@EventBusSubscriber(modid = Boatload.MOD_ID, value = Dist.CLIENT)
public class DynamicVehicleItemRenderer extends BlockEntityWithoutLevelRenderer implements IClientItemExtensions {
	public static final DynamicVehicleItemRenderer INSTANCE = new DynamicVehicleItemRenderer();

	public DynamicVehicleItemRenderer() {
		super(null, null);
	}

	@Override
	public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
		poseStack.pushPose();
		poseStack.translate(0.5F, 0.5F, 0.5F);
		poseStack.scale(-1.0F, 1.0F, -1.0F);

		ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
		ModelManager modelManager = itemRenderer.getItemModelShaper().getModelManager();

		ResourceLocation vehicleLocation = stack.getItemHolder().getKey().location();
		WrappedGeneratedItemModel model = (WrappedGeneratedItemModel) modelManager.getModel(ModelResourceLocation.inventory(vehicleLocation));
		itemRenderer.render(stack, ItemDisplayContext.FIXED, true, poseStack, buffer, packedLight, packedOverlay, model.getOriginal());

		if (stack.is(BoatloadItemTags.VEHICLES_WITH_CHESTS)) {
			ItemStackWrapper chest = stack.get(BoatloadDataComponents.CHEST);
			if (chest != null && !chest.getItem().isEmpty() && BoatloadConfig.CLIENT.displayChestVariantOverlay.get()) {
				TextureAtlasSprite sprite = getChestSprite(modelManager, getFolderForItem(stack), chest.getItem());
				renderOverlay(itemRenderer, poseStack, buffer, packedLight, packedOverlay, stack, sprite, model.getOriginal());
			}
		}

		if (isRaftWithCushionOverlay(stack) || (!stack.is(BoatloadItemTags.VEHICLES_WITH_CHESTS) && !stack.is(BlueprintItemTags.FURNACE_BOATS) && !getItemPath(stack).contains("_minecart"))) {
			ItemStackWrapper cushion = stack.get(BoatloadDataComponents.CUSHION);
			if (cushion != null && !cushion.getItem().isEmpty() && BoatloadConfig.CLIENT.displayCushionOverlay.get()) {
				Optional<TextureAtlasSprite> sprite = BoatloadCushionUtil.getVehicleCushion(cushion.getItem()).map(c -> getCushionSprite(modelManager, stack, c));
				sprite.ifPresent(value -> renderOverlay(itemRenderer, poseStack, buffer, packedLight, packedOverlay, stack, value, model.getOriginal()));
			}
		}

		ItemStackWrapper banner = stack.get(BoatloadDataComponents.BANNER);
		if (banner != null && !banner.getItem().isEmpty() && BoatloadConfig.CLIENT.displayBannerOverlay.get()) {
			ResourceLocation location = Boatload.location("item/boat_banner/" + getPrefixForOverlay(stack, false));
			TextureAtlasSprite sprite = getSprite(modelManager, location);
			TextureAtlasSprite overlaySprite = getSprite(modelManager, location.withSuffix("_overlay"));
			BannerItem bannerItem = (BannerItem) banner.getItem().getItem();
			renderOverlay(itemRenderer, poseStack, buffer, packedLight, packedOverlay, stack, sprite, model.getOriginal(), bannerItem.getColor().getTextureDiffuseColor());
			renderOverlay(itemRenderer, poseStack, buffer, packedLight, packedOverlay, stack, overlaySprite, model.getOriginal());
		}

		poseStack.popPose();
	}

	private TextureAtlasSprite getChestSprite(ModelManager manager, String folder, ItemStack chest) {
		ResourceLocation location = chest.getItemHolder().getKey().location().withPrefix("item/" + folder);
		String trimmedPath = location.getPath().replace("trapped_", "").replace("waxed_", "");

		TextureAtlasSprite sprite = getSprite(manager, location);
		if (!isMissingSprite(sprite)) return sprite;

		sprite = getSprite(manager, location.withPath(trimmedPath));
		if (!isMissingSprite(sprite)) return sprite;

		sprite = getSprite(manager, Boatload.location(location.getPath()));
		if (!isMissingSprite(sprite)) return sprite;

		return getSprite(manager, Boatload.location(trimmedPath));
	}

	private static String getFolderForItem(ItemStack stack) {
		String name = getItemPath(stack);
		if (name.contains("minecart")) return "chest_minecart/";
		if (name.contains("_raft")) return "chest_raft/";
		return "chest_boat/";
	}

	private static String getPrefixForOverlay(ItemStack stack, boolean cushion) {
		boolean minecart = stack.is(Items.MINECART);
		boolean large = stack.is(BlueprintItemTags.LARGE_BOATS);
		boolean cushionRaft = cushion && isRaftWithCushionOverlay(stack);
		String type = cushionRaft ? "chest_raft" : minecart ? "minecart" : large ? "large_boat" : "boat";
		if (getItemPath(stack).contains("_raft")) {
			type = type.replace("boat", "raft").replace("large", "wide");
		}
		return type;
	}

	private TextureAtlasSprite getCushionSprite(ModelManager manager, ItemStack stack, VehicleCushion cushion) {
		ResourceLocation location = Boatload.location("item/vehicle_cushion/" + getPrefixForOverlay(stack, true) + "_" + cushion.name());
		return getSprite(manager, location);
	}

	public static boolean isRaftWithCushionOverlay(ItemStack stack) {
		return stack.is(Items.BAMBOO_CHEST_RAFT) || stack.is(BoatloadItems.BAMBOO_FURNACE_RAFT);
	}

	@SubscribeEvent
	public static void registerAdditional(ModelEvent.RegisterAdditional event) {
		for (String name : List.of("chest_minecart", "chest_boat", "chest_raft")) {
			register(event, name);
		}
	}

	@SubscribeEvent
	public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
		for (Item item : collectVehicles()) {
			event.registerItem(INSTANCE, item);
		}
	}

	@SubscribeEvent
	public static void onModelBake(ModelEvent.ModifyBakingResult event) {
		for (Item item : collectVehicles()) {
			wrapModel(event, item);
		}
	}

	private static List<Item> collectVehicles() {
		if (!BoatloadConfig.CLIENT.displayChestVariantOverlay.get() && !BoatloadConfig.CLIENT.displayCushionOverlay.get() && !BoatloadConfig.CLIENT.displayBannerOverlay.get()) {
			return Collections.emptyList();
		}

		return BuiltInRegistries.ITEM.stream().filter(item -> {
			String path = BuiltInRegistries.ITEM.getKey(item).getPath();
			return path.contains("_boat") || path.contains("_raft") || path.contains("minecart");
		}).toList();
	}

	@Override
	public BlockEntityWithoutLevelRenderer getCustomRenderer() {
		return INSTANCE;
	}
}