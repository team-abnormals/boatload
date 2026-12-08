package com.teamabnormals.boatload.core.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.teamabnormals.boatload.core.other.util.BoatloadUtil;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BoatItem.class)
public abstract class BoatItemMixin {

	@WrapOperation(method = "use", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
	private boolean playSound(Level level, Entity entity, Operation<Boolean> original, Level pLevel, Player player, InteractionHand hand) {
		if (entity instanceof Boat boat) {
			BoatloadUtil.playPlaceSound(level, BoatItem.getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY), boat);
		}

		return original.call(level, entity);
	}
}
