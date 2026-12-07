package com.teamabnormals.boatload.core.other;

import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.registry.BoatloadItems;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

import java.util.function.Supplier;

public class BoatloadEnums {
	public static final EnumProxy<Boat.Type> CRIMSON_BOAT_TYPE = new EnumProxy<>(Boat.Type.class,
			(Supplier<Block>) () -> Blocks.CRIMSON_PLANKS,
			Boatload.MOD_ID + ":crimson",
			(Supplier<Item>) () -> BoatloadItems.CRIMSON_BOAT.get(),
			(Supplier<Item>) () -> BoatloadItems.CRIMSON_CHEST_BOAT.get(),
			(Supplier<Item>) () -> Items.STICK, false);

	public static final EnumProxy<Boat.Type> WARPED_BOAT_TYPE = new EnumProxy<>(Boat.Type.class,
			(Supplier<Block>) () -> Blocks.WARPED_PLANKS,
			Boatload.MOD_ID + ":warped",
			(Supplier<Item>) () -> BoatloadItems.WARPED_BOAT.get(),
			(Supplier<Item>) () -> BoatloadItems.WARPED_CHEST_BOAT.get(),
			(Supplier<Item>) () -> Items.STICK, false);
}
