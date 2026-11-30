package com.teamabnormals.boatload.core.mixin.client;

import com.teamabnormals.boatload.client.model.LargeBoatModel;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.VehicleCushionModel;
import net.minecraft.client.model.BoatModel;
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

@Mixin(BoatModel.class)
public abstract class BoatModelMixin implements VehicleCushionModel {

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
		if (BoatloadConfig.CLIENT.boatModelCorners.get()) {
			root.addOrReplaceChild("left", CubeListBuilder.create().texOffs(0, 43).addBox(-14.0F, -7.0F, -1.0F, 28.0F, 6.0F, 2.0F).texOffs(27, 36).mirror().addBox(-16.0F, -7.0F, 0.0F, 2.0F, 6.0F, 1.0F).mirror(false).texOffs(26, 43).addBox(14.0F, -7.0F, -1.0F, 2.0F, 6.0F, 2.0F), PartPose.offset(0.0F, 4.0F, 9.0F));
			root.addOrReplaceChild("right", CubeListBuilder.create().texOffs(0, 35).addBox(-14.0F, -7.0F, -1.0F, 28.0F, 6.0F, 2.0F).texOffs(27, 36).addBox(14.0F, -7.0F, 0.0F, 2.0F, 6.0F, 1.0F).texOffs(26, 43).mirror().addBox(-16.0F, -7.0F, -1.0F, 2.0F, 6.0F, 2.0F).mirror(false), PartPose.offsetAndRotation(0.0F, 4.0F, -9.0F, 0.0F, (float) Math.PI, 0.0F));
		}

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
	public void boatload$setPaddleVisibility(boolean visible) {
		this.leftPaddle.visible = visible;
		this.rightPaddle.visible = visible;
	}

	@Override
	public String boatload$getMaterialName() {
		return (Object) this instanceof LargeBoatModel ? "large_boat" : ((Object) this).getClass() != BoatModel.class ? "chest_boat" : "boat";
	}
}