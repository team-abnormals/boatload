package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import com.teamabnormals.boatload.core.other.BoatloadUtil;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({
		MinecartChest.class,
		ChestBoat.class
})
public abstract class ContainerEntityMixin implements ContainerEntity {
	@Override
	public @NotNull InteractionResult interactWithContainerVehicle(Player player) {
		ItemStack stack = ((IDataManager) this).getValue(BoatloadTrackedData.CHEST);
		if (stack.is(Items.ENDER_CHEST)) {
			player.openMenu(new SimpleMenuProvider((i, inventory, p) -> ChestMenu.threeRows(i, inventory, player.getEnderChestInventory()), BoatloadUtil.ENDER_CHEST_TITLE));
		} else {
			player.openMenu(this);
		}
		return InteractionResult.sidedSuccess(player.level().isClientSide());
	}
}