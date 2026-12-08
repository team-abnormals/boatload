package com.teamabnormals.boatload.core.other.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.boatload.common.entity.vehicle.LargeBoat;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BannerBlock;
import net.minecraft.world.level.block.entity.BannerBlockEntity;
import net.neoforged.neoforge.common.Tags;
import org.joml.Quaternionf;

public class BoatloadBannerUtil {

	public static void renderBanner(Boat boat, float entityYaw, float partialTick, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		poseStack.pushPose();
		poseStack.translate(0.0D, 0.375D, 0.0D);
		poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
		float f = (float) boat.getHurtTime() - partialTick;
		float f1 = boat.getDamage() - partialTick;
		if (f1 < 0.0F) {
			f1 = 0.0F;
		}

		if (f > 0.0F) {
			poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(f) * f * f1 / 10.0F * (float) boat.getHurtDir()));
		}

		float f2 = boat.getBubbleAngle(partialTick);
		if (!Mth.equal(f2, 0.0F)) {
			poseStack.mulPose((new Quaternionf()).setAngleAxis(boat.getBubbleAngle(partialTick) * ((float) Math.PI / 180F), 1.0F, 0.0F, 1.0F));
		}

		ItemStack banner = ((IDataManager) boat).getValue(BoatloadTrackedData.BANNER);
		if (banner != null && !banner.isEmpty() && banner.getItem() instanceof BannerItem) {
			Level level = boat.getCommandSenderWorld();
			int i;
			if (level != null) {
				i = LevelRenderer.getLightColor(level, boat.blockPosition());
			} else {
				i = 15728880;
			}

			boolean raft = boat.getVariant().isRaft();
			float f3 = boat instanceof LargeBoat ? (raft ? 27.0F : 36.0F) : (raft ? 21.0F : 23.0F);
			poseStack.pushPose();
			poseStack.translate(0.5D, (raft ? 2.0F : 3.0F) / 16.0F, f3 / 16.0F);
			poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));

			BannerBlockEntity blockEntity = new BannerBlockEntity(BlockPos.ZERO, BannerBlock.byItem(banner.getItem()).defaultBlockState());
			blockEntity.setLevel(level);
			blockEntity.fromItem(banner, blockEntity.getBaseColor());
			BlockEntityRenderDispatcher dispatcher = Minecraft.getInstance().getBlockEntityRenderDispatcher();
			BlockEntityRenderer<BannerBlockEntity> renderer = dispatcher.getRenderer(blockEntity);
			if (renderer != null) {
				renderer.render(blockEntity, partialTick, poseStack, buffer, i, OverlayTexture.NO_OVERLAY);
			}

			poseStack.popPose();
		}
		poseStack.popPose();
	}

	public static boolean addBannerToBoat(VehicleEntity vehicle, ItemStack stack, Level level, Player player, InteractionHand hand) {
		IDataManager data = (IDataManager) vehicle;
		ItemStack banner = data.getValue(BoatloadTrackedData.BANNER);
		if (stack.getItem() instanceof BannerItem && banner.isEmpty()) {
			level.playSound(null, vehicle, SoundEvents.WOOD_PLACE, SoundSource.PLAYERS, 1.0F, 0.8F);
			data.setValue(BoatloadTrackedData.BANNER, BoatloadUtil.consumeAndCopy(stack, player));
			return true;
		}

		if (stack.is(Tags.Items.TOOLS_SHEAR) && !banner.isEmpty()) {
			level.playSound(null, vehicle, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 1.0F);
			vehicle.spawnAtLocation(banner, vehicle.getBbHeight());
			stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
			data.setValue(BoatloadTrackedData.BANNER, ItemStack.EMPTY);
			return true;
		}

		return false;
	}
}
