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
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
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
		boolean isChestVehicle = stack.is(BoatloadItemTags.VEHICLES_WITH_CHESTS) && BoatloadConfig.CLIENT.displayChestVariantOverlay.get();

		ItemStackWrapper cushion = stack.get(BoatloadDataComponents.CUSHION);
		if (!isChestVehicle && cushion != null && !cushion.getItem().isEmpty() && BoatloadConfig.CLIENT.displayCushionOverlay.get()) {
			Optional<TextureAtlasSprite> sprite = BoatloadCushionUtil.getVehicleCushion(cushion.getItem()).map(c -> getCushionSprite(modelManager, stack, c));
			sprite.ifPresent(value -> renderOverlay(itemRenderer, poseStack, buffer, packedLight, packedOverlay, stack, value, model.getOriginal()));
		}

		ItemStackWrapper banner = stack.get(BoatloadDataComponents.BANNER);
		if (banner != null && !banner.getItem().isEmpty() && BoatloadConfig.CLIENT.displayCushionOverlay.get()) {
			ResourceLocation location = Boatload.location("item/boat_banner/" + getPrefixForOverlay(stack));
			TextureAtlasSprite sprite = getSprite(modelManager, location);
			TextureAtlasSprite overlaySprite = getSprite(modelManager, location.withSuffix("_overlay"));
			renderOverlay(itemRenderer, poseStack, buffer, packedLight, packedOverlay, stack, sprite, model.getOriginal());
			renderOverlay(itemRenderer, poseStack, buffer, packedLight, packedOverlay, stack, overlaySprite, model.getOriginal());
		}

		if (isChestVehicle) {
			ItemStackWrapper chest = stack.get(BoatloadDataComponents.CHEST);
			ItemStack chestStack = chest == null || chest.getItem().isEmpty() ? new ItemStack(Items.CHEST) : chest.getItem();
			TextureAtlasSprite sprite = getChestSprite(modelManager, getFolderForItem(stack), chestStack);
			renderOverlay(itemRenderer, poseStack, buffer, packedLight, packedOverlay, stack, sprite, model.getOriginal());
		}

		if (stack.is(BlueprintItemTags.FURNACE_BOATS)) {
			TextureAtlasSprite sprite = getChestSprite(modelManager, getFolderForItem(stack), new ItemStack(Items.FURNACE));
			renderOverlay(itemRenderer, poseStack, buffer, packedLight, packedOverlay, stack, sprite, model.getOriginal());
		}

		poseStack.popPose();
	}

	private void renderOverlay(ItemRenderer itemRenderer, PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay, ItemStack stack, TextureAtlasSprite sprite, BakedModel original) {
		if (sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
			return;
		}
		BakedModel overlayModel = createOverlayModel(sprite, original);
		itemRenderer.render(stack, ItemDisplayContext.FIXED, true, poseStack, buffer, packedLight, packedOverlay, overlayModel);
	}

	private TextureAtlasSprite getSprite(ModelManager manager, ResourceLocation location) {
		return manager.getAtlas(TextureAtlas.LOCATION_BLOCKS).getSprite(location);
	}

	private TextureAtlasSprite getChestSprite(ModelManager manager, String folder, ItemStack chest) {
		ResourceLocation location = chest.getItemHolder().getKey().location().withPrefix("item/" + folder);
		TextureAtlasSprite sprite = getSprite(manager, location);

		if (sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
			location = location.withPath(location.getPath().replace("trapped_", "").replace("waxed_", ""));
			sprite = getSprite(manager, location);
		}

		if (sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
			location = Boatload.location(location.getPath());
			sprite = getSprite(manager, location);
		}

		if (sprite.contents().name().equals(MissingTextureAtlasSprite.getLocation())) {
			location = Boatload.location("item/" + folder + "chest");
			sprite = getSprite(manager, location);
		}

		return sprite;
	}

	private static String getFolderForItem(ItemStack stack) {
		String name = getItemPath(stack);
		if (name.contains("minecart")) return "chest_minecart/";
		if (name.contains("_raft")) return "chest_raft/";
		return "chest_boat/";
	}

	private static String getPrefixForOverlay(ItemStack stack) {
		boolean minecart = stack.is(Items.MINECART);
		boolean large = stack.is(BlueprintItemTags.LARGE_BOATS);
		String type = minecart ? "minecart" : large ? "large_boat" : "boat";
		if (getItemPath(stack).contains("_raft")) {
			type = type.replace("boat", "raft").replace("large", "wide");
		}
		return type;
	}

	private TextureAtlasSprite getCushionSprite(ModelManager manager, ItemStack stack, VehicleCushion cushion) {
		ResourceLocation location = Boatload.location("item/vehicle_cushion/" + getPrefixForOverlay(stack) + "_" + cushion.name());
		return getSprite(manager, location);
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
		if (!BoatloadConfig.CLIENT.displayChestVariantOverlay.get() && !BoatloadConfig.CLIENT.displayCushionOverlay.get()) {
			return Collections.emptyList();
		}

		return BuiltInRegistries.ITEM.stream().filter(item -> {
			String path = BuiltInRegistries.ITEM.getKey(item).getPath();
			return path.contains("_boat") || path.contains("_raft") || path.contains("minecart");
		}).toList();
	}

	private static List<BakedQuad> bakeGeneratedOverlay(TextureAtlasSprite sprite) {
		List<BlockElement> elements = UnbakedGeometryHelper.createUnbakedItemElements(1, sprite);
		return List.copyOf(UnbakedGeometryHelper.bakeElements(elements, material -> sprite, new SimpleModelState(Transformation.identity())));
	}

	private static BakedModel createOverlayModel(TextureAtlasSprite sprite, BakedModel original) {
		List<BakedQuad> quads = OVERLAY_CACHE.computeIfAbsent(sprite.contents().name(), location -> bakeGeneratedOverlay(sprite));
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