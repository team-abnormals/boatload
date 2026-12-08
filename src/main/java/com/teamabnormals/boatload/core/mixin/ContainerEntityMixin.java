package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.boatload.core.other.util.BoatloadChestUtil;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({MinecartChest.class, ChestBoat.class})
public abstract class ContainerEntityMixin extends VehicleEntity implements ContainerEntity {

	public ContainerEntityMixin(EntityType<?> entityType, Level level) {
		super(entityType, level);
	}

	@Override
	public @NotNull InteractionResult interactWithContainerVehicle(Player player) {
		if (BoatloadChestUtil.hasEnderChest(this)) {
			BoatloadChestUtil.openEnderChest(player, this);
		} else {
			player.openMenu(this);
		}
		return InteractionResult.sidedSuccess(player.level().isClientSide());
	}
}