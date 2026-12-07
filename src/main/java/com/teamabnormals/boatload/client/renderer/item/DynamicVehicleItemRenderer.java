package com.teamabnormals.boatload.client.renderer.item;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import com.teamabnormals.blueprint.client.model.DynamicItemModel;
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
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.QuadTransformers;
import net.neoforged.neoforge.client.model.SimpleModelState;
import net.neoforged.neoforge.client.model.geometry.UnbakedGeometryHelper;

import java.util.*;

@EventBusSubscriber(modid = Boatload.MOD_ID, value = Dist.CLIENT)
public class DynamicVehicleItemRenderer extends BlockEntityWithoutLevelRenderer implements IClientItemExtensions {
	private static final Map<ResourceLocation, List<BakedQuad>> OVERLAY_CACHE = new HashMap<>();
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

	private void renderOverlay(ItemRenderer itemRenderer, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay, ItemStack stack, TextureAtlasSprite sprite, BakedModel original) {
		renderOverlay(itemRenderer, poseStack, buffer, packedLight, packedOverlay, stack, sprite, original, -1);
	}

	private void renderOverlay(ItemRenderer itemRenderer, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay, ItemStack stack, TextureAtlasSprite sprite, BakedModel original, int tintColor) {
		if (!isMissingSprite(sprite)) {
			itemRenderer.render(stack, ItemDisplayContext.FIXED, true, poseStack, buffer, packedLight, packedOverlay, createOverlayModel(sprite, original, tintColor));
		}
	}

	private TextureAtlasSprite getChestSprite(ModelManager manager, String folder, ItemStack chest) {
		ResourceLocation location = chest.getItemHolder().getKey().location().withPrefix("item/" + folder);
		TextureAtlasSprite sprite = getSprite(manager, location);

		if (isMissingSprite(sprite)) {
			sprite = getSprite(manager, location.withPath(location.getPath().replace("trapped_", "").replace("waxed_", "")));
		}

		if (isMissingSprite(sprite)) {
			sprite = getSprite(manager, Boatload.location(location.getPath()));
		}

		return sprite;
	}

	private TextureAtlasSprite getSprite(ModelManager manager, ResourceLocation location) {
		return manager.getAtlas(TextureAtlas.LOCATION_BLOCKS).getSprite(location);
	}

	public static boolean isMissingSprite(TextureAtlasSprite sprite) {
		return sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation());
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

	public static String getItemPath(ItemStack stack) {
		return stack.getItemHolder().unwrapKey().map(key -> key.location().getPath().toString()).orElse("");
	}

	@SubscribeEvent
	public static void registerAdditional(ModelEvent.RegisterAdditional event) {
		for (String name : List.of("chest_minecart", "chest_boat", "chest_raft")) {
			DynamicItemModel.register(event, name);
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
		OVERLAY_CACHE.clear();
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

	private static BakedModel createOverlayModel(TextureAtlasSprite sprite, BakedModel original, int tintColor) {
		List<BakedQuad> quads = OVERLAY_CACHE.computeIfAbsent(sprite.contents().name(), location -> {
			List<BlockElement> elements = UnbakedGeometryHelper.createUnbakedItemElements(1, sprite);
			return List.copyOf(UnbakedGeometryHelper.bakeElements(elements, material -> sprite, new SimpleModelState(Transformation.identity())));
		});

		if (tintColor != -1) {
			quads = QuadTransformers.applyingColor(tintColor).process(quads);
		}

		Map<Direction, List<BakedQuad>> culledFaces = new EnumMap<>(Direction.class);
		for (Direction direction : Direction.values()) {
			culledFaces.put(direction, List.of());
		}
		return new SimpleBakedModel(quads, culledFaces, false, false, false, sprite, original.getTransforms(), ItemOverrides.EMPTY);
	}

	private static void wrapModel(ModelEvent.ModifyBakingResult event, Item item) {
		ModelResourceLocation id = ModelResourceLocation.inventory(item.builtInRegistryHolder().key().location());
		BakedModel original = event.getModels().get(id);
		if (original != null) {
			event.getModels().put(id, new WrappedGeneratedItemModel(original));
		}
	}

	@Override
	public BlockEntityWithoutLevelRenderer getCustomRenderer() {
		return INSTANCE;
	}

	public static class WrappedGeneratedItemModel extends BakedModelWrapper<BakedModel> {
		public WrappedGeneratedItemModel(BakedModel original) {
			super(original);
		}

		public BakedModel getOriginal() {
			return this.originalModel;
		}

		@Override
		public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean leftHand) {
			this.originalModel.applyTransform(context, poseStack, leftHand);
			return this;
		}

		@Override
		public boolean isCustomRenderer() {
			return true;
		}
	}
}