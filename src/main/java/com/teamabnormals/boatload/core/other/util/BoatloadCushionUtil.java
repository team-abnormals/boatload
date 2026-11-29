package com.teamabnormals.boatload.core.other.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.VehicleCushionModel;
import com.teamabnormals.boatload.core.other.BoatloadDataMaps;
import com.teamabnormals.boatload.core.other.BoatloadDataMaps.VehicleCushion;
import com.teamabnormals.boatload.core.other.BoatloadMaterials;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.Material;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

public class BoatloadCushionUtil {

	public static boolean shouldPreventPassengerFromRiding(Entity vehicle, Entity passenger) {
		return !(passenger instanceof Player) && !((IDataManager) vehicle).getValue(BoatloadTrackedData.CUSHION).isEmpty() && BoatloadConfig.COMMON.vehicleCushionsPreventRiders.get();
	}

	public static void attemptDropCushion(Entity entity) {
		ItemStack cushion = ((IDataManager) entity).getValue(BoatloadTrackedData.CUSHION);
		if (cushion != null && !cushion.isEmpty()) {
			entity.spawnAtLocation(cushion);
		}
	}

	public static void renderCushion(VehicleEntity vehicle, PoseStack poseStack, MultiBufferSource buffer, int packedLight, EntityModel<?> boatModel) {
		if (boatModel instanceof VehicleCushionModel vehicleCushionModel) {
			getVehicleCushion(vehicle).ifPresent(cushion -> {
				Material material = BoatloadMaterials.getCushionMaterial(vehicleCushionModel.boatload$getMaterialName(), cushion.name());
				VertexConsumer consumer = material.buffer(buffer, RenderType::entityCutout);
				if (vehicleCushionModel.boatload$shouldRenderAsOverlay()) {
					boatModel.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
				}

				vehicleCushionModel.boatload$setVisible(true);
				vehicleCushionModel.boatload$cushion().render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
				vehicleCushionModel.boatload$setVisible(false);
			});
		}
	}

	public static Optional<VehicleCushion> getVehicleCushion(Entity vehicle) {
		if (vehicle instanceof IDataManager data) {
			ItemStack stack = data.getValue(BoatloadTrackedData.CUSHION);
			if (stack != null && !stack.isEmpty()) {
				return getVehicleCushion(stack);
			}
		}
		return Optional.empty();
	}

	public static Optional<VehicleCushion> getVehicleCushion(ItemStack stack) {
		return Optional.ofNullable(stack.getItemHolder().getData(BoatloadDataMaps.VEHICLE_CUSHIONS));
	}
}
