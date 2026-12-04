package com.teamabnormals.boatload.integration.vanillabackport;

import com.blackgear.vanillabackport.common.registries.blocks.ModBlocks;
import com.blackgear.vanillabackport.common.registries.items.ModItems;
import com.blackgear.vanillabackport.core.VanillaBackport;
import com.teamabnormals.boatload.common.item.FurnaceBoatItem;
import com.teamabnormals.boatload.common.item.LargeBoatItem;
import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.other.BoatloadItemTags;
import com.teamabnormals.boatload.core.registry.BoatloadItems;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import java.util.function.Supplier;

import static net.minecraft.world.item.CreativeModeTabs.TOOLS_AND_UTILITIES;

public class VBBoatTypes {
	public static final BoatloadBoatType PALE_OAK = BoatloadBoatType.register(BoatloadBoatType.create(Boatload.location("pale_oak"), () -> ModBlocks.PALE_OAK_PLANKS.get().asItem(), ModItems.PALE_OAK_BOAT, ModItems.PALE_OAK_CHEST_BOAT, BoatloadItems.PALE_OAK_FURNACE_BOAT, BoatloadItems.LARGE_PALE_OAK_BOAT));
	public static final BoatloadBoatType POPLAR = BoatloadBoatType.register(BoatloadBoatType.create(Boatload.location("poplar"), () -> ModBlocks.POPLAR_PLANKS.get().asItem(), ModItems.POPLAR_BOAT, ModItems.POPLAR_CHEST_BOAT, BoatloadItems.POPLAR_FURNACE_BOAT, BoatloadItems.LARGE_POPLAR_BOAT));

	public static final Supplier<Item> PALE_OAK_FURNACE_BOAT = () -> new FurnaceBoatItem(PALE_OAK);
	public static final Supplier<Item> LARGE_PALE_OAK_BOAT = () -> new LargeBoatItem(PALE_OAK);

	public static final Supplier<Item> POPLAR_FURNACE_BOAT = () -> new FurnaceBoatItem(POPLAR);
	public static final Supplier<Item> LARGE_POPLAR_BOAT = () -> new LargeBoatItem(POPLAR);

	@SubscribeEvent(priority = EventPriority.LOW)
	public static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (event.getTabKey() == TOOLS_AND_UTILITIES) {
			addItemsAfter(event, ModItems.POPLAR_CHEST_BOAT.get(), BoatloadItems.POPLAR_FURNACE_BOAT, BoatloadItems.LARGE_POPLAR_BOAT);
			addItemsAfter(event, ModItems.PALE_OAK_CHEST_BOAT.get(), BoatloadItems.PALE_OAK_FURNACE_BOAT, BoatloadItems.LARGE_PALE_OAK_BOAT);
		}
	}

	private static void addItemsAfter(BuildCreativeModeTabContentsEvent event, ItemLike after, ItemLike... items) {
		ItemStack currentAfter = new ItemStack(after);
		for (ItemLike item : items) {
			ItemStack itemStack = new ItemStack(item);
			event.insertAfter(currentAfter, itemStack, TabVisibility.PARENT_AND_SEARCH_TABS);
			currentAfter = itemStack;
		}
	}
}