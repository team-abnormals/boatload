package com.teamabnormals.boatload.client.model;

import com.teamabnormals.boatload.core.BoatloadConfig;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class LargeBoatModel extends BoatModel {

	public LargeBoatModel(ModelPart root) {
		super(root);
	}

	public static void createChildren(PartDefinition root) {
		root.addOrReplaceChild("bottom", CubeListBuilder.create().texOffs(0, 0).addBox(-27.0F, -11.5F, -3.0F, 54.0F, 21.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 3.0F, 1.0F, ((float) Math.PI / 2F), 0.0F, 0.0F));
		root.addOrReplaceChild("back", CubeListBuilder.create().texOffs(0, 24).addBox(-15.5F, -7.0F, -1.0F, 23.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(-28.0F, 4.0F, 4.0F, 0.0F, ((float) Math.PI * 1.5F), 0.0F));
		root.addOrReplaceChild("front", CubeListBuilder.create().texOffs(0, 32).addBox(-9.5F, -7.0F, -1.0F, 21.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(28.0F, 4.0F, 1.0F, 0.0F, ((float) Math.PI / 2F), 0.0F));
		if (!BoatloadConfig.CLIENT.boatModelCorners.get()) {
			root.addOrReplaceChild("right", CubeListBuilder.create().texOffs(0, 40).addBox(-27.0F, -7.0F, -1.0F, 54.0F, 6.0F, 2.0F), PartPose.offsetAndRotation(0.0F, 4.0F, -11.5F, 0.0F, (float) Math.PI, 0.0F));
			root.addOrReplaceChild("left", CubeListBuilder.create().texOffs(0, 48).addBox(-27.0F, -7.0F, -1.0F, 54.0F, 6.0F, 2.0F), PartPose.offset(0.0F, 4.0F, 11.5F));
		} else {
			root.addOrReplaceChild("left", CubeListBuilder.create().texOffs(0, 48).addBox(-27.0F, -7.0F, -1.0F, 54.0F, 6.0F, 2.0F).texOffs(53, 41).mirror().addBox(-29.0F, -7.0F, 0.0F, 2.0F, 6.0F, 1.0F).mirror(false).texOffs(52, 48).addBox(27.0F, -7.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offset(0.0F, 4.0F, 11.5F));
			root.addOrReplaceChild("right", CubeListBuilder.create().texOffs(0, 40).addBox(-27.0F, -7.0F, -1.0F, 54.0F, 6.0F, 2.0F).texOffs(53, 41).addBox(27.0F, -7.0F, 0.0F, 2.0F, 6.0F, 1.0F).texOffs(52, 48).mirror().addBox(-29.0F, -7.0F, -1.0F, 2.0F, 6.0F, 2.0F).mirror(false), PartPose.offsetAndRotation(0.0F, 4.0F, -11.5F, 0.0F, (float) Math.PI, 0.0F));
		}
		root.addOrReplaceChild("left_paddle", CubeListBuilder.create().texOffs(0, 56).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 2.0F, 18.0F).addBox(-1.001F, -3.0F, 8.0F, 1.0F, 6.0F, 7.0F), PartPose.offsetAndRotation(3.0F, -5.0F, 11.5F, 0.0F, 0.0F, 0.19634955F));
		root.addOrReplaceChild("right_paddle", CubeListBuilder.create().texOffs(0, 76).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 2.0F, 18.0F).addBox(0.001F, -3.0F, 8.0F, 1.0F, 6.0F, 7.0F), PartPose.offsetAndRotation(3.0F, -5.0F, -11.5F, 0.0F, (float) Math.PI, 0.19634955F));
		root.addOrReplaceChild("water_patch", CubeListBuilder.create().texOffs(0, 0).addBox(-27.0F, -11.5F, -3.0F, 54.0F, 21.0F, 3.0F), PartPose.offsetAndRotation(0.0F, -3.0F, 1.0F, ((float) Math.PI / 2F), 0.0F, 0.0F));
		root.addOrReplaceChild("cushion", CubeListBuilder.create().texOffs(0, 0).addBox(-27.0F, -11.5F, -3.0F, 54.0F, 21.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 1.0F, ((float) Math.PI / 2F), 0.0F, 0.0F));
	}

	public static LayerDefinition createBodyModel() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		createChildren(root);
		return LayerDefinition.create(mesh, 128, 128);
	}
}