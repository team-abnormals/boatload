package com.teamabnormals.boatload.core.mixin.client;

import com.google.common.collect.ImmutableList.Builder;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.teamabnormals.boatload.core.other.util.BoatloadChestUtil;
import net.minecraft.client.model.ChestBoatModel;
import net.minecraft.client.model.ChestRaftModel;
import net.minecraft.client.model.geom.ModelPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = {ChestBoatModel.class, ChestRaftModel.class})
public abstract class ChestBoatModelMixin {

	@WrapOperation(method = "createPartsBuilder", at = @At(value = "INVOKE", target = "Lcom/google/common/collect/ImmutableList$Builder;add(Ljava/lang/Object;)Lcom/google/common/collect/ImmutableList$Builder;"))
	private Builder<ModelPart> skipChestParts(Builder<ModelPart> builder, Object part, Operation<Builder<ModelPart>> original) {
		if (BoatloadChestUtil.shouldShowOriginalChest()) {
			return original.call(builder, part);
		} else {
			return null;
		}
	}
}
