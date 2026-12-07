package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.other.util.BoatloadTextUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

	@Inject(method = "fireImmune", at = @At(value = "RETURN"), cancellable = true)
	private void fireImmune(CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof Boat boat) {
			BoatloadBoatType type = BoatloadBoatType.getTypeFromBoat(boat);
			if (type != null && type.fireproof()) {
				cir.setReturnValue(true);
			}
		}
	}

	@Inject(method = "isVehicle", at = @At(value = "HEAD"), cancellable = true)
	private void isVehicle(CallbackInfoReturnable<Boolean> cir) {
		if (((Object) this) instanceof Boat boat && BoatloadTextUtil.isOarless(boat)) {
			cir.setReturnValue(false);
		}
	}
}
