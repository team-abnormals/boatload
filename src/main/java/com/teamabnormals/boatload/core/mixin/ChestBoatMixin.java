package com.teamabnormals.boatload.core.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.teamabnormals.boatload.core.other.util.BoatloadChestUtil;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.OptionalInt;

@Mixin(ChestBoat.class)
public abstract class ChestBoatMixin implements HasCustomInventoryScreen, ContainerEntity {

	@WrapOperation(method = "openCustomInventoryScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;openMenu(Lnet/minecraft/world/MenuProvider;)Ljava/util/OptionalInt;"))
	private OptionalInt createMenu(Player player, MenuProvider menu, Operation<OptionalInt> original) {
		if (BoatloadChestUtil.hasEnderChest((Entity) (Object) this)) {
			return BoatloadChestUtil.openEnderChest(player);
		}
		return original.call(player, menu);
	}
}