package com.teamabnormals.boatload.client.model;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.teamabnormals.boatload.core.Boatload;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class BoatCushionLayer extends RenderLayer<Boat, BoatModel> {
	public static final ResourceLocation OVERLAY_TEXTURE = Boatload.location("textures/entity/boat/cushion.png");

	private final ModelPart bottomPlane;

	public BoatCushionLayer(RenderLayerParent<Boat, BoatModel> parent) {
		super(parent);

		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		root.addOrReplaceChild("cushion", CubeListBuilder.create().texOffs(0, 0).addBox(-14.0F, -9.0F, 0.0F, 28.0F, 16.0F, 0.0F), PartPose.offsetAndRotation(0.0F, 0.0F, 1.0F, (float) (Math.PI / 2), 0.0F, 0.0F));
		this.bottomPlane = LayerDefinition.create(mesh, 128, 64).bakeRoot().getChild("cushion");
	}

	@Override
	public void render(PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, Boat boat, float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw, float headPitch) {
		VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityCutoutNoCull(OVERLAY_TEXTURE));
		BoatModel model = this.getParentModel();
		model.setupAnim(boat, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);
		model.renderToBuffer(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
		this.bottomPlane.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
	}
}