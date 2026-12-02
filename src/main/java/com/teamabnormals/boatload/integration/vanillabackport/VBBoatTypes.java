package com.teamabnormals.boatload.integration.vanillabackport;

import com.blackgear.vanillabackport.common.registries.blocks.ModBlocks;
import com.blackgear.vanillabackport.common.registries.items.ModItems;
import com.teamabnormals.blueprint.core.util.item.CreativeModeTabContentsPopulator;
import com.teamabnormals.boatload.common.item.FurnaceBoatItem;
import com.teamabnormals.boatload.common.item.LargeBoatItem;
import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.registry.BoatloadItems;
import net.minecraft.world.item.Item;

import java.util.function.Supplier;

import static net.minecraft.world.item.CreativeModeTabs.TOOLS_AND_UTILITIES;
import static net.minecraft.world.item.crafting.Ingredient.of;

public class VBBoatTypes {
	public static final BoatloadBoatType PALE_OAK = BoatloadBoatType.register(BoatloadBoatType.create(Boatload.location("pale_oak"), () -> ModBlocks.PALE_OAK_PLANKS.get().asItem(), ModItems.PALE_OAK_BOAT, ModItems.PALE_OAK_CHEST_BOAT, BoatloadItems.PALE_OAK_FURNACE_BOAT, BoatloadItems.LARGE_PALE_OAK_BOAT));
	public static final BoatloadBoatType POPLAR = BoatloadBoatType.register(BoatloadBoatType.create(Boatload.location("poplar"), () -> ModBlocks.POPLAR_PLANKS.get().asItem(), ModItems.POPLAR_BOAT, ModItems.POPLAR_CHEST_BOAT, BoatloadItems.POPLAR_FURNACE_BOAT, BoatloadItems.LARGE_POPLAR_BOAT));

	public static final Supplier<Item> PALE_OAK_FURNACE_BOAT = () -> new FurnaceBoatItem(PALE_OAK);
	public static final Supplier<Item> LARGE_PALE_OAK_BOAT = () -> new LargeBoatItem(PALE_OAK);

	public static final Supplier<Item> POPLAR_FURNACE_BOAT = () -> new FurnaceBoatItem(POPLAR);
	public static final Supplier<Item> LARGE_POPLAR_BOAT = () -> new LargeBoatItem(POPLAR);

	public static void setupTabEditors() {
		CreativeModeTabContentsPopulator.mod(Boatload.MOD_ID)
				.tab(TOOLS_AND_UTILITIES)
				.addItemsAfter(of(ModItems.PALE_OAK_CHEST_BOAT.get()), PALE_OAK_FURNACE_BOAT, LARGE_PALE_OAK_BOAT)
				.addItemsAfter(of(ModItems.POPLAR_CHEST_BOAT.get()), POPLAR_FURNACE_BOAT, LARGE_POPLAR_BOAT);
	}
}