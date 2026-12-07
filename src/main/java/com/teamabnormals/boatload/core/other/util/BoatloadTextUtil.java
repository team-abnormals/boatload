package com.teamabnormals.boatload.core.other.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.boatload.common.entity.vehicle.LargeBoat;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FastColor;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.DyeColor;

public class BoatloadTextUtil {

	public static boolean isOarless(VehicleEntity vehicle) {
		if (vehicle instanceof Boat boat && boat.hasCustomName()) {
			String s = ChatFormatting.stripFormatting(boat.getName().getString());
			return "nor".equals(s) || "noar".equals(s);
		}
		return false;
	}

	public static void renderMinecartText(AbstractMinecart minecart, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		renderText(minecart, poseStack, buffer, packedLight, 0.015F, 0.05D, 0.501D, 38.0F, true);
	}

	public static void renderBoatText(Boat boat, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		boolean raft = boat.getVariant().isRaft();
		if (boat instanceof LargeBoat) {
			if (!raft) {
				renderText(boat, poseStack, buffer, packedLight, 0.013F, 0.085D, 0.782D, 126.0F, false);
			} else {
				renderText(boat, poseStack, buffer, packedLight, 0.013F, 0.055D, 1.251D, 91.0F, false);
			}
		} else {
			renderText(boat, poseStack, buffer, packedLight, 0.013F, raft ? 0.055D : 0.085D, 0.626D, 63.0F, false);
		}
	}

	public static void renderText(VehicleEntity vehicle, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float scale, double heightOffset, double sideOffset, float textStart, boolean centered) {
		if (vehicle.hasCustomName() && !isOarless(vehicle) && vehicle instanceof IDataManager data && BoatloadConfig.COMMON.vehicleNaming.get()) {
			Font font = Minecraft.getInstance().font;

			int color = data.getValue(BoatloadTrackedData.TEXT_COLOR).getTextColor();
			boolean glowing = data.getValue(BoatloadTrackedData.HAS_GLOWING_TEXT);
			MutableComponent name = vehicle.getCustomName().copy();
			if (!centered) {
				name = name.withStyle(ChatFormatting.ITALIC);
			}

			renderText(name, color, glowing, font, poseStack, buffer, packedLight, scale, heightOffset, sideOffset, textStart, true, centered);
			renderText(name, color, glowing, font, poseStack, buffer, packedLight, scale, heightOffset, sideOffset, textStart, false, centered);
		}
	}

	public static void renderText(Component name, int textColor, boolean glowing, Font font, PoseStack poseStack, MultiBufferSource buffer, int packedLight, float scale, double heightOffset, double sideOffset, float textStart, boolean left, boolean centered) {
		FormattedCharSequence line = font.split(name, (int) textStart * 2).getFirst();

		poseStack.pushPose();
		poseStack.translate(0.0D, -heightOffset, (left ? -1.0D : 1.0D) * sideOffset);
		poseStack.mulPose(Axis.YP.rotationDegrees(left ? 0.0F : 180.0F));

		poseStack.scale(scale, scale, scale);

		float x = centered ? (-font.width(line) / 2.0F) : left ? -textStart : textStart - font.width(line);
		float y = -4.0F;

		int color = FastColor.ARGB32.color(FastColor.as8BitChannel(0.75F), textColor);
		if (glowing) {
			int outlineColor = getDarkColor(textColor, true);
			font.drawInBatch8xOutline(line, x, y, color, outlineColor, poseStack.last().pose(), buffer, 15728880);
		} else {
			font.drawInBatch(line, x, y, color, false, poseStack.last().pose(), buffer, Font.DisplayMode.NORMAL, 0, packedLight);
		}

		poseStack.popPose();
	}

	private static int getDarkColor(int color, boolean glowing) {
		if (glowing && color == DyeColor.BLACK.getTextColor()) {
			return -988212;
		}

		return FastColor.ARGB32.color(0, (int) (FastColor.ARGB32.red(color) * 0.4D), (int) (FastColor.ARGB32.green(color) * 0.4D), (int) (FastColor.ARGB32.blue(color) * 0.4D));
	}
}
