package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.other.util.BoatloadBannerUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadCushionUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadTextUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.GameRules;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

	@Inject(method = "causeFallDamage", at = @At(value = "HEAD"))
	private void causeFallDamage(float distance, float damageMultiplier, DamageSource source, CallbackInfoReturnable<Boolean> info) {
		if ((Object) this instanceof Boat boat && !boat.level().isClientSide() && !boat.isRemoved() && boat.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
			BoatloadBannerUtil.attemptDropBanner(boat);
			BoatloadCushionUtil.attemptDropCushion(boat);
		}
	}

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
