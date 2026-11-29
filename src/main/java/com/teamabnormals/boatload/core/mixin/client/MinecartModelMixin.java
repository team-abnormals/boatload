package com.teamabnormals.boatload.core.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.teamabnormals.boatload.core.api.VehicleCushionModel;
import net.minecraft.client.model.MinecartModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MinecartModel.class)
public abstract class MinecartModelMixin implements VehicleCushionModel {

	@Unique
	private ModelPart boatload$cushion;

	@Inject(method = "<init>", at = @At("TAIL"))
	private void init(ModelPart root, CallbackInfo ci) {
		if (root.hasChild("cushion")) {
			this.boatload$cushion = root.getChild("cushion");
			this.boatload$cushion.visible = false;
		}
	}

	@Inject(method = "createBodyLayer", at = @At("TAIL"))
	private static void createBodyLayer(CallbackInfoReturnable<LayerDefinition> cir, @Local PartDefinition root) {
		root.addOrReplaceChild("cushion", CubeListBuilder.create().texOffs(10, 14).addBox(-8.0F, -6.0F, -1.0F, 16.0F, 12.0F, 0.0F), PartPose.offsetAndRotation(0.0F, 1.0F, 0.0F, (float) (Math.PI / 2), 0.0F, 0.0F));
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
	public String boatload$getMaterialName() {
		return "minecart";
	}
}