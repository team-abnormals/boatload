package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Boat.class)
public abstract class BoatMixin {

	@Inject(method = "canAddPassenger", at = @At(value = "RETURN"), cancellable = true)
	private void canAddPassenger(Entity passenger, CallbackInfoReturnable<Boolean> cir) {
		if (!((IDataManager) this).getValue(BoatloadTrackedData.CUSHION).isEmpty() && !(passenger instanceof Player)) {
			cir.setReturnValue(false);
		}
	}
}
