package com.teamabnormals.boatload.core.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.teamabnormals.boatload.core.other.util.BoatloadChestUtil;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.OptionalInt;

@Mixin(ChestBoat.class)
public abstract class ChestBoatMixin extends VehicleEntity implements HasCustomInventoryScreen, ContainerEntity {

	public ChestBoatMixin(EntityType<?> entityType, Level level) {
		super(entityType, level);
	}

	@WrapOperation(method = "openCustomInventoryScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;openMenu(Lnet/minecraft/world/MenuProvider;)Ljava/util/OptionalInt;"))
	private OptionalInt createMenu(Player player, MenuProvider menu, Operation<OptionalInt> original) {
		if (BoatloadChestUtil.hasEnderChest(this)) {
			return BoatloadChestUtil.openEnderChest(player, this);
		}
		return original.call(player, menu);
	}
}