package com.teamabnormals.boatload.core.mixin.client;

import com.teamabnormals.boatload.client.model.WideRaftModel;
import com.teamabnormals.boatload.core.api.VehicleCushionModel;
import net.minecraft.client.model.RaftModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RaftModel.class)
public abstract class RaftModelMixin implements VehicleCushionModel {

	@Shadow
	@Final
	private ModelPart leftPaddle;
	@Shadow
	@Final
	private ModelPart rightPaddle;
	@Unique
	private ModelPart boatload$cushion;

	@Inject(method = "<init>", at = @At("TAIL"))
	private void init(ModelPart root, CallbackInfo ci) {
		if (root.hasChild("cushion")) {
			this.boatload$cushion = root.getChild("cushion");
			this.boatload$cushion.visible = false;
		}
	}

	@Inject(method = "createChildren", at = @At("TAIL"))
	private static void createChildren(PartDefinition root, CallbackInfo ci) {
		root.addOrReplaceChild("cushion", CubeListBuilder.create().texOffs(0, 0).addBox(-14.0F, -11.0F, -4.0F, 28.0F, 20.0F, 4.0F, SMALL_INFLATE), PartPose.offsetAndRotation(0.0F, -3.1F, 1.0F, 1.5708F, 0.0F, 0.0F));
	}

	@Override
	public ModelPart boatload$cushion() {
		return this.boatload$cushion;
	}

	@Override
	public void boatload$setVisible(boolean visible) {
		this.boatload$cushion.visible = visible;
	}

	@Override
	public void boatload$setPaddleVisibility(boolean visible) {
		this.leftPaddle.visible = visible;
		this.rightPaddle.visible = visible;
	}

	@Override
	public boolean boatload$shouldRenderAsOverlay() {
		return false;
	}

	@Override
	public String boatload$getMaterialName() {
		return (Object) this instanceof WideRaftModel ? "wide_raft" : ((Object) this).getClass() != RaftModel.class ? "chest_raft" : "raft";
	}
}