package com.teamabnormals.boatload.integration.vanillabackport;

import com.blackgear.vanillabackport.common.registries.blocks.ModBlocks;
import com.blackgear.vanillabackport.common.registries.items.ModItems;
import com.teamabnormals.boatload.common.item.FurnaceBoatItem;
import com.teamabnormals.boatload.common.item.LargeBoatItem;
import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.other.util.BoatloadUtil;
import com.teamabnormals.boatload.core.registry.BoatloadItems;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import java.util.function.Supplier;

import static net.minecraft.world.item.CreativeModeTabs.TOOLS_AND_UTILITIES;

public class VBBoatTypes {
	public static final BoatloadBoatType PALE_OAK = BoatloadBoatType.register(BoatloadBoatType.create(Boatload.location("pale_oak"), () -> ModBlocks.PALE_OAK_PLANKS.get().asItem(), () -> ModItems.PALE_OAK_BOAT.get(), () -> ModItems.PALE_OAK_CHEST_BOAT.get(), () -> BoatloadItems.PALE_OAK_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_PALE_OAK_BOAT.get()));
	public static final BoatloadBoatType POPLAR = BoatloadBoatType.register(BoatloadBoatType.create(Boatload.location("poplar"), () -> ModBlocks.POPLAR_PLANKS.get().asItem(), () -> ModItems.POPLAR_BOAT.get(), () -> ModItems.POPLAR_CHEST_BOAT.get(), () -> BoatloadItems.POPLAR_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_POPLAR_BOAT.get()));

	public static final Supplier<Item> PALE_OAK_FURNACE_BOAT = () -> new FurnaceBoatItem(PALE_OAK);
	public static final Supplier<Item> LARGE_PALE_OAK_BOAT = () -> new LargeBoatItem(PALE_OAK);

	public static final Supplier<Item> POPLAR_FURNACE_BOAT = () -> new FurnaceBoatItem(POPLAR);
	public static final Supplier<Item> LARGE_POPLAR_BOAT = () -> new LargeBoatItem(POPLAR);

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (BoatloadUtil.hasVanillaBackport() && event.getTabKey() == TOOLS_AND_UTILITIES) {
			BoatloadItems.addItemsAfter(event, ModItems.POPLAR_CHEST_BOAT.get(), BoatloadItems.POPLAR_FURNACE_BOAT, BoatloadItems.LARGE_POPLAR_BOAT);
			BoatloadItems.addItemsAfter(event, ModItems.PALE_OAK_CHEST_BOAT.get(), BoatloadItems.PALE_OAK_FURNACE_BOAT, BoatloadItems.LARGE_PALE_OAK_BOAT);
		}
	}
}