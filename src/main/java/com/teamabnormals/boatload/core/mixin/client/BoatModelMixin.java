package com.teamabnormals.boatload.core.mixin.client;

import com.teamabnormals.boatload.client.model.LargeBoatModel;
import com.teamabnormals.boatload.core.api.VehicleCushionModel;
import net.minecraft.client.model.BoatModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BoatModel.class)
public abstract class BoatModelMixin implements VehicleCushionModel {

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
		root.addOrReplaceChild("cushion", CubeListBuilder.create().texOffs(0, 0).addBox(-14.0F, -9.0F, -3.0F, 28.0F, 16.0F, 3.0F), PartPose.offsetAndRotation(0.0F, 2.0F, 1.0F, (float) (Math.PI / 2), 0.0F, 0.0F));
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
		return (Object) this instanceof LargeBoatModel ? "large_boat" : ((Object) this).getClass() != BoatModel.class ? "chest_boat" : "boat";
	}
}