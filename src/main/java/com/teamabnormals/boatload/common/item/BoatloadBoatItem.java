package com.teamabnormals.boatload.common.item;

import com.teamabnormals.boatload.common.dispenser.BoatloadBoatDispenseItemBehavior;
import com.teamabnormals.boatload.common.entity.vehicle.BoatloadBoat;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.HitResult;

public class BoatloadBoatItem extends BoatItem {

	public BoatloadBoatItem(BoatloadBoatType type) {
		this(type, new Item.Properties().stacksTo(1));
	}

	public BoatloadBoatItem(BoatloadBoatType type, Item.Properties properties) {
		super(false, type.baseType(), properties);
		DispenserBlock.registerBehavior(this, new BoatloadBoatDispenseItemBehavior(type.baseType(), this instanceof LargeBoatItem));
	}

	@Override
	public Boat getBoat(Level level, HitResult hitResult, ItemStack stack, Player player) {
		BoatloadBoat boat = this.getBoatEntity(level, hitResult.getLocation().x, hitResult.getLocation().y, hitResult.getLocation().z, stack);
		if (level instanceof ServerLevel serverlevel) {
			EntityType.<Boat>createDefaultStackConfig(serverlevel, stack, player).accept(boat);
		}
		return boat;
	}

	protected BoatloadBoat getBoatEntity(Level level, double x, double y, double z, ItemStack stack) {
		return null;
	}
}