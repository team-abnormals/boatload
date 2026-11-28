package com.teamabnormals.boatload.core.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import com.teamabnormals.boatload.core.other.BoatloadUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.HasCustomInventoryScreen;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import java.util.OptionalInt;

@Mixin(ChestBoat.class)
public abstract class ChestBoatMixin extends Boat implements HasCustomInventoryScreen, ContainerEntity {

	public ChestBoatMixin(EntityType<? extends Boat> entityType, Level level) {
		super(entityType, level);
	}

	@WrapOperation(method = "openCustomInventoryScreen", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;openMenu(Lnet/minecraft/world/MenuProvider;)Ljava/util/OptionalInt;"))
	private OptionalInt createMenu(Player player, MenuProvider menu, Operation<OptionalInt> original) {
		ItemStack stack = ((IDataManager) this).getValue(BoatloadTrackedData.CHEST);
		if (stack.is(Items.ENDER_CHEST)) {
			return player.openMenu(new SimpleMenuProvider((i, inventory, p) -> ChestMenu.threeRows(i, inventory, player.getEnderChestInventory()), BoatloadUtil.ENDER_CHEST_TITLE));
		}
		return original.call(player, menu);
	}
}