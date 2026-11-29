package com.teamabnormals.boatload.client.model;

import com.google.common.collect.ImmutableList.Builder;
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
public class FurnaceBoatModel extends BoatModel {

	public FurnaceBoatModel(ModelPart modelPart) {
		super(modelPart);
	}

	@Override
	protected Builder<ModelPart> createPartsBuilder(ModelPart root) {
		Builder<ModelPart> builder = super.createPartsBuilder(root);
		builder.add(root.getChild("furnace"));
		return builder;
	}

	public static LayerDefinition createBodyModel() {
		MeshDefinition meshdefinition = new MeshDefinition();
		PartDefinition root = meshdefinition.getRoot();
		BoatModel.createChildren(root);
		root.addOrReplaceChild("furnace", CubeListBuilder.create().texOffs(0, 59).addBox(0.0F, 0.0F, 0.0F, 12.0F, 12.0F, 12.0F), PartPose.offsetAndRotation(-2.0F, -9.0F, -6.0F, 0.0F, (-(float) Math.PI / 2F), 0.0F));
		return LayerDefinition.create(meshdefinition, 128, 128);
	}
}