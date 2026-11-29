package com.teamabnormals.boatload.client.renderer.entity;

import com.google.common.collect.ImmutableMap;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.datafixers.util.Pair;
import com.mojang.math.Axis;
import com.teamabnormals.boatload.client.model.FurnaceBoatModel;
import com.teamabnormals.boatload.client.model.FurnaceRaftModel;
import com.teamabnormals.boatload.common.entity.vehicle.FurnaceBoat;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.other.BoatloadModelLayers;
import com.teamabnormals.boatload.core.other.BoatloadUtil;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.WaterPatchModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.Boat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.joml.Quaternionf;

import java.util.Map;

@OnlyIn(Dist.CLIENT)
public class FurnaceBoatRenderer extends EntityRenderer<FurnaceBoat> {
	private final Map<BoatloadBoatType, Pair<ResourceLocation, ListModel<Boat>>> boatResources;

	public FurnaceBoatRenderer(EntityRendererProvider.Context context) {
		super(context);
		this.shadowRadius = 0.8F;
		this.boatResources = BoatloadBoatType.values().stream().collect(ImmutableMap.toImmutableMap((type) -> type, (boatType) -> Pair.of(ResourceLocation.fromNamespaceAndPath(boatType.registryName().getNamespace(), "textures/entity/furnace_boat/" + boatType.registryName().getPath()), this.getFurnaceBoatModel(context, boatType))));
	}

	private ListModel<Boat> getFurnaceBoatModel(EntityRendererProvider.Context context, BoatloadBoatType boatType) {
		ModelPart model = context.bakeLayer(BoatloadModelLayers.createFurnaceBoatModelName(boatType));
		if (boatType.raft()) {
			return new FurnaceRaftModel(model);
		} else {
			return new FurnaceBoatModel(model);
		}
	}

	@Override
	public void render(FurnaceBoat boat, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		poseStack.pushPose();
		poseStack.translate(0.0D, 0.375D, 0.0D);
		poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entityYaw));
		float f = (float) boat.getHurtTime() - partialTicks;
		float f1 = boat.getDamage() - partialTicks;
		if (f1 < 0.0F) {
			f1 = 0.0F;
		}

		if (f > 0.0F) {
			poseStack.mulPose(Axis.XP.rotationDegrees(Mth.sin(f) * f * f1 / 10.0F * (float) boat.getHurtDir()));
		}

		float f2 = boat.getBubbleAngle(partialTicks);
		if (!Mth.equal(f2, 0.0F)) {
			poseStack.mulPose((new Quaternionf()).setAngleAxis(boat.getBubbleAngle(partialTicks) * ((float) Math.PI / 180F), 1.0F, 0.0F, 1.0F));
		}

		Pair<ResourceLocation, ListModel<Boat>> pair = getModelWithLocation(boat);
		ResourceLocation boatLocation = this.getTextureLocation(boat);
		ListModel<Boat> boatModel = pair.getSecond();
		poseStack.scale(-1.0F, -1.0F, 1.0F);
		poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
		boatModel.setupAnim(boat, partialTicks, 0.0F, -0.1F, 0.0F, 0.0F);
		VertexConsumer ivertexbuilder = buffer.getBuffer(boatModel.renderType(boatLocation));
		boatModel.renderToBuffer(poseStack, ivertexbuilder, packedLight, OverlayTexture.NO_OVERLAY);
		BoatloadUtil.renderCushion(boat, entityYaw, partialTicks, poseStack, buffer, packedLight, boatModel);
		if (!boat.isUnderWater()) {
			VertexConsumer vertexconsumer1 = buffer.getBuffer(RenderType.waterMask());
			if (boatModel instanceof WaterPatchModel waterpatchmodel) {
				waterpatchmodel.waterPatch().render(poseStack, vertexconsumer1, packedLight, OverlayTexture.NO_OVERLAY);
			}
		}

		BoatloadUtil.renderBoatText(boat, poseStack, buffer, packedLight);
		poseStack.popPose();
		super.render(boat, entityYaw, partialTicks, poseStack, buffer, packedLight);
	}

	@Override
	public ResourceLocation getTextureLocation(FurnaceBoat boat) {
		String name = this.getModelWithLocation(boat).getFirst().toString();
		if (boat.getBurnTime() > 0)
			name += "_on";
		return ResourceLocation.parse(name + ".png");
	}

	public Pair<ResourceLocation, ListModel<Boat>> getModelWithLocation(FurnaceBoat boat) {
		return this.boatResources.get(boat.getBoatloadBoatType());
	}
}
