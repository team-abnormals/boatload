package com.teamabnormals.boatload.core.other.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.blueprint.core.other.tags.BlueprintItemTags;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.api.ItemStackWrapper;
import com.teamabnormals.boatload.core.other.BoatloadItemTags;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;

import java.util.OptionalInt;

public class BoatloadChestUtil {
	public static final Component ENDER_CHEST_BOAT_TITLE = Component.translatable("container.boatload.ender_chest_boat");
	public static final Component ENDER_CHEST_MINECART_TITLE = Component.translatable("container.boatload.ender_chest_minecart");
	public static final String WITH_KEY = "tooltip.boatload.with";

	public static boolean hasEnderChest(Entity vehicle) {
		ItemStack stack = ((IDataManager) vehicle).getValue(BoatloadTrackedData.CHEST);
		return stack.is(Items.ENDER_CHEST) && BoatloadConfig.COMMON.additionalChestVehicles.get();
	}

	public static OptionalInt openEnderChest(Player player, VehicleEntity vehicle) {
		Component name = vehicle instanceof Minecart ? ENDER_CHEST_MINECART_TITLE : ENDER_CHEST_BOAT_TITLE;
		if (BoatloadConfig.CLIENT.dynamicChestVehicleItemName.get()) {
			ItemLike item = null;
			if (vehicle instanceof AbstractMinecart) {
				item = Items.MINECART;
			} else if (vehicle instanceof Boat boat) {
				item = BoatloadBoatType.getTypeFromBoat(boat).boat().get();
			}

			if (item != null) {
				name = getDynamicChestBoatName(item, ItemStackWrapper.of(Items.ENDER_CHEST));
			}
		}

		return player.openMenu(new SimpleMenuProvider((i, inventory, p) -> ChestMenu.threeRows(i, inventory, p.getEnderChestInventory()), name));
	}

	public static Component getDynamicChestBoatName(ItemLike item, ItemStackWrapper chest) {
		return Component.translatable(WITH_KEY, new ItemStack(item).getHoverName(), chest.getItem().getHoverName());
	}

	public static boolean shouldShowOriginalChest() {
		return !BoatloadConfig.COMMON.variantChestVehicles.get() && !BoatloadConfig.COMMON.additionalChestVehicles.get();
	}

	public static void renderChest(Boat boat, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		if (shouldShowOriginalChest())
			return;

		ItemStack stack = ((IDataManager) boat).getValue(BoatloadTrackedData.CHEST);
		if (stack.is(BlueprintItemTags.CHESTS_ALLOWED_IN_VEHICLES) && !BoatloadConfig.COMMON.variantChestVehicles.get())
			stack = new ItemStack(Items.CHEST);

		if (stack.is(BoatloadItemTags.ADDITIONAL_CHESTS_ALLOWED_IN_VEHICLES) && !BoatloadConfig.COMMON.additionalChestVehicles.get())
			stack = new ItemStack(Items.CHEST);

		if (stack.isEmpty()) {
			stack = new ItemStack(Items.CHEST);
		}

		if (stack.getItem() instanceof BlockItem block) {
			BlockState state = block.getBlock().defaultBlockState();
			if (state.getRenderShape() == RenderShape.INVISIBLE)
				return;

			boolean barrel = block.getBlock() instanceof BarrelBlock;
			boolean raft = boat.getVariant().isRaft();
			float scale = 12.0F / (barrel ? 16.0F : 14.0F);

			if (barrel) {
				state = state.setValue(BarrelBlock.FACING, Direction.UP);
			}

			poseStack.pushPose();
			poseStack.scale(scale, scale, scale);
			poseStack.translate(0.5D, (raft ? 2.45D : -3.5D) / 16.0F, 1.0D + scale * 0.1D - 0.00238D);

			if (barrel) {
				poseStack.translate(0.0D, raft? 0.021874D : -0.03125D, 0.09405D);
			}

			poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
			Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
			poseStack.popPose();
		}
	}
}
