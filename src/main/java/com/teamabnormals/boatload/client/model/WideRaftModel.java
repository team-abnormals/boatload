package com.teamabnormals.boatload.client.model;

import com.teamabnormals.boatload.core.api.VehicleCushionModel;
import net.minecraft.client.model.RaftModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

public class WideRaftModel extends RaftModel {

	public WideRaftModel(ModelPart root) {
		super(root);
	}

	public static void createChildren(PartDefinition root) {
		root.addOrReplaceChild("bottom", CubeListBuilder.create().texOffs(0, 0).addBox(-20.0F, -21.0F, -4.0F, 40.0F, 40.0F, 4.0F).texOffs(0, 0).addBox(-20.0F, -19.0F, -8.0F, 40.0F, 36.0F, 4.0F), PartPose.offsetAndRotation(0.0F, -2.0F, 1.0F, 1.5708F, 0.0F, 0.0F));
		root.addOrReplaceChild("left_paddle", CubeListBuilder.create().texOffs(0, 44).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 2.0F, 18.0F).addBox(-1.001F, -3.0F, 8.0F, 1.0F, 6.0F, 7.0F), PartPose.offsetAndRotation(3.0F, -4.0F, 19.0F, 0.0F, 0.0F, 0.19634955F));
		root.addOrReplaceChild("right_paddle", CubeListBuilder.create().texOffs(40, 44).addBox(-1.0F, 0.0F, -5.0F, 2.0F, 2.0F, 18.0F).addBox(0.001F, -3.0F, 8.0F, 1.0F, 6.0F, 7.0F), PartPose.offsetAndRotation(3.0F, -4.0F, -19.0F, 0.0F, (float) Math.PI, 0.19634955F));
		root.addOrReplaceChild("cushion", CubeListBuilder.create().texOffs(0, 0).addBox(-20.0F, -21.0F, -4.0F, 40.0F, 40.0F, 4.0F, VehicleCushionModel.SMALL_INFLATE), PartPose.offsetAndRotation(0.0F, -3.0F, 1.0F, 1.5708F, 0.0F, 0.0F));
	}

	public static LayerDefinition createBodyModel() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		createChildren(root);
		return LayerDefinition.create(mesh, 128, 128);
	}
}