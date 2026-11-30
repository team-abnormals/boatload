package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.boatload.core.other.util.BoatloadCushionUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadTextUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Boat.class)
public abstract class BoatMixin {

	@Inject(method = "canAddPassenger", at = @At(value = "RETURN"), cancellable = true)
	private void canAddPassenger(Entity passenger, CallbackInfoReturnable<Boolean> cir) {
		if (BoatloadCushionUtil.shouldPreventPassengerFromRiding((Entity) (Object) this, passenger)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "isPushable", at = @At(value = "RETURN"), cancellable = true)
	private void isPushable(CallbackInfoReturnable<Boolean> cir) {
		if (BoatloadTextUtil.isOarless((Boat) (Object) this)) {
			cir.setReturnValue(false);
		}
	}
}
