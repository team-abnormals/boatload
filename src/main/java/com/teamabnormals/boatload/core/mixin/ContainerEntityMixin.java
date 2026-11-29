package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.boatload.core.other.util.BoatloadChestUtil;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.vehicle.MinecartChest;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({MinecartChest.class, ChestBoat.class})
public abstract class ContainerEntityMixin implements ContainerEntity {

	@Override
	public @NotNull InteractionResult interactWithContainerVehicle(Player player) {
		if (BoatloadChestUtil.hasEnderChest((Entity) (Object) this)) {
			BoatloadChestUtil.openEnderChest(player);
		} else {
			player.openMenu(this);
		}
		return InteractionResult.sidedSuccess(player.level().isClientSide());
	}
}