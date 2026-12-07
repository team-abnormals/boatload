package com.teamabnormals.boatload.core.registry;

import com.teamabnormals.blueprint.core.util.item.CreativeModeTabContentsPopulator;
import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.api.ItemStackWrapper;
import com.teamabnormals.boatload.core.other.BoatloadEnums;
import com.teamabnormals.boatload.core.other.util.BoatloadUtil;
import com.teamabnormals.boatload.core.registry.helper.BoatloadItemSubRegistryHelper;
import com.teamabnormals.boatload.integration.vanillabackport.VBBoatTypes;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.Arrays;

import static net.minecraft.world.item.CreativeModeTabs.TOOLS_AND_UTILITIES;
import static net.minecraft.world.item.crafting.Ingredient.of;

@EventBusSubscriber(modid = Boatload.MOD_ID)
public class BoatloadItems {
	public static final BoatloadItemSubRegistryHelper ITEMS = Boatload.REGISTRY_HELPER.getItemSubHelper();

	public static final DeferredItem<Item> OAK_FURNACE_BOAT = ITEMS.createFurnaceBoat(BoatloadBoatType.OAK);
	public static final DeferredItem<Item> LARGE_OAK_BOAT = ITEMS.createLargeBoat(BoatloadBoatType.OAK);

	public static final DeferredItem<Item> SPRUCE_FURNACE_BOAT = ITEMS.createFurnaceBoat(BoatloadBoatType.SPRUCE);
	public static final DeferredItem<Item> LARGE_SPRUCE_BOAT = ITEMS.createLargeBoat(BoatloadBoatType.SPRUCE);

	public static final DeferredItem<Item> BIRCH_FURNACE_BOAT = ITEMS.createFurnaceBoat(BoatloadBoatType.BIRCH);
	public static final DeferredItem<Item> LARGE_BIRCH_BOAT = ITEMS.createLargeBoat(BoatloadBoatType.BIRCH);

	public static final DeferredItem<Item> JUNGLE_FURNACE_BOAT = ITEMS.createFurnaceBoat(BoatloadBoatType.JUNGLE);
	public static final DeferredItem<Item> LARGE_JUNGLE_BOAT = ITEMS.createLargeBoat(BoatloadBoatType.JUNGLE);

	public static final DeferredItem<Item> ACACIA_FURNACE_BOAT = ITEMS.createFurnaceBoat(BoatloadBoatType.ACACIA);
	public static final DeferredItem<Item> LARGE_ACACIA_BOAT = ITEMS.createLargeBoat(BoatloadBoatType.ACACIA);

	public static final DeferredItem<Item> DARK_OAK_FURNACE_BOAT = ITEMS.createFurnaceBoat(BoatloadBoatType.DARK_OAK);
	public static final DeferredItem<Item> LARGE_DARK_OAK_BOAT = ITEMS.createLargeBoat(BoatloadBoatType.DARK_OAK);

	public static final DeferredItem<Item> MANGROVE_FURNACE_BOAT = ITEMS.createFurnaceBoat(BoatloadBoatType.MANGROVE);
	public static final DeferredItem<Item> LARGE_MANGROVE_BOAT = ITEMS.createLargeBoat(BoatloadBoatType.MANGROVE);

	public static final DeferredItem<Item> CHERRY_FURNACE_BOAT = ITEMS.createFurnaceBoat(BoatloadBoatType.CHERRY);
	public static final DeferredItem<Item> LARGE_CHERRY_BOAT = ITEMS.createLargeBoat(BoatloadBoatType.CHERRY);

	public static final DeferredItem<Item> BAMBOO_FURNACE_RAFT = ITEMS.createFurnaceBoat("bamboo_furnace_raft", BoatloadBoatType.BAMBOO);
	public static final DeferredItem<Item> WIDE_BAMBOO_RAFT = ITEMS.createLargeBoat("wide_bamboo_raft", BoatloadBoatType.BAMBOO);

	public static final DeferredItem<Item> CRIMSON_BOAT = ITEMS.createItem("crimson_boat", () -> new BoatItem(false, BoatloadEnums.CRIMSON_BOAT_TYPE.getValue(), new Item.Properties().stacksTo(1)));
	public static final DeferredItem<Item> CRIMSON_CHEST_BOAT = ITEMS.createItem("crimson_chest_boat", () -> new BoatItem(true, BoatloadEnums.CRIMSON_BOAT_TYPE.getValue(), new Item.Properties().stacksTo(1)));
	public static final DeferredItem<Item> CRIMSON_FURNACE_BOAT = ITEMS.createFurnaceBoat(BoatloadBoatType.CRIMSON);
	public static final DeferredItem<Item> LARGE_CRIMSON_BOAT = ITEMS.createLargeBoat(BoatloadBoatType.CRIMSON);

	public static final DeferredItem<Item> WARPED_BOAT = ITEMS.createItem("warped_boat", () -> new BoatItem(false, BoatloadEnums.WARPED_BOAT_TYPE.getValue(), new Item.Properties().stacksTo(1)));
	public static final DeferredItem<Item> WARPED_CHEST_BOAT = ITEMS.createItem("warped_chest_boat", () -> new BoatItem(true, BoatloadEnums.WARPED_BOAT_TYPE.getValue(), new Item.Properties().stacksTo(1)));
	public static final DeferredItem<Item> WARPED_FURNACE_BOAT = ITEMS.createFurnaceBoat(BoatloadBoatType.WARPED);
	public static final DeferredItem<Item> LARGE_WARPED_BOAT = ITEMS.createLargeBoat(BoatloadBoatType.WARPED);

	public static final DeferredItem<Item> PALE_OAK_FURNACE_BOAT = ITEMS.createItem("pale_oak_furnace_boat", BoatloadUtil.hasVanillaBackport() ? VBBoatTypes.PALE_OAK_FURNACE_BOAT : () -> new Item(new Item.Properties()));
	public static final DeferredItem<Item> LARGE_PALE_OAK_BOAT = ITEMS.createItem("large_pale_oak_boat", BoatloadUtil.hasVanillaBackport() ? VBBoatTypes.LARGE_PALE_OAK_BOAT : () -> new Item(new Item.Properties()));

	public static final DeferredItem<Item> POPLAR_FURNACE_BOAT = ITEMS.createItem("poplar_furnace_boat", BoatloadUtil.hasVanillaBackport() ? VBBoatTypes.POPLAR_FURNACE_BOAT : () -> new Item(new Item.Properties()));
	public static final DeferredItem<Item> LARGE_POPLAR_BOAT = ITEMS.createItem("large_poplar_boat", BoatloadUtil.hasVanillaBackport() ? VBBoatTypes.LARGE_POPLAR_BOAT : () -> new Item(new Item.Properties()));

	public static void setupTabEditors() {
		CreativeModeTabContentsPopulator.mod(Boatload.MOD_ID)
				.tab(TOOLS_AND_UTILITIES)
				.addItemsAfter(of(Items.OAK_CHEST_BOAT), OAK_FURNACE_BOAT, LARGE_OAK_BOAT)
				.addItemsAfter(of(Items.SPRUCE_CHEST_BOAT), SPRUCE_FURNACE_BOAT, LARGE_SPRUCE_BOAT)
				.addItemsAfter(of(Items.BIRCH_CHEST_BOAT), BIRCH_FURNACE_BOAT, LARGE_BIRCH_BOAT)
				.addItemsAfter(of(Items.JUNGLE_CHEST_BOAT), JUNGLE_FURNACE_BOAT, LARGE_JUNGLE_BOAT)
				.addItemsAfter(of(Items.ACACIA_CHEST_BOAT), ACACIA_FURNACE_BOAT, LARGE_ACACIA_BOAT)
				.addItemsAfter(of(Items.DARK_OAK_CHEST_BOAT), DARK_OAK_FURNACE_BOAT, LARGE_DARK_OAK_BOAT)
				.addItemsAfter(of(Items.MANGROVE_CHEST_BOAT), MANGROVE_FURNACE_BOAT, LARGE_MANGROVE_BOAT)
				.addItemsAfter(of(Items.CHERRY_CHEST_BOAT), CHERRY_FURNACE_BOAT, LARGE_CHERRY_BOAT)
				.addItemsAfter(of(Items.BAMBOO_CHEST_RAFT),
						BAMBOO_FURNACE_RAFT, WIDE_BAMBOO_RAFT,
						CRIMSON_BOAT, CRIMSON_CHEST_BOAT, CRIMSON_FURNACE_BOAT, LARGE_CRIMSON_BOAT,
						WARPED_BOAT, WARPED_CHEST_BOAT, WARPED_FURNACE_BOAT, LARGE_WARPED_BOAT);
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
		if (!BoatloadConfig.COMMON.furnaceBoats.get()) {
			removeItems(event, BoatloadBoatType.values().stream().map(type -> type.furnaceBoat().get()).toArray(Item[]::new));
		}

		if (!BoatloadConfig.COMMON.largeBoats.get()) {
			removeItems(event, BoatloadBoatType.values().stream().map(type -> type.largeBoat().get()).toArray(Item[]::new));
		}

		if (event.getTabKey() == TOOLS_AND_UTILITIES && BoatloadConfig.COMMON.additionalChestVehicles.get() && BoatloadConfig.COMMON.additionalChestVehiclesInCreative.get()) {
			ItemStack chestMinecart = new ItemStack(Items.CHEST_MINECART);
			ItemStack enderChestMinecart = chestMinecart.copy();
			enderChestMinecart.set(BoatloadDataComponents.CHEST, ItemStackWrapper.of(Items.ENDER_CHEST));
			tryInsertAfter(event, chestMinecart, enderChestMinecart, TabVisibility.PARENT_AND_SEARCH_TABS);

			for (BoatloadBoatType type : BoatloadBoatType.values()) {
				ItemStack chestBoat = new ItemStack(type.chestBoat().get());
				ItemStack enderChestBoat = chestBoat.copy();
				enderChestBoat.set(BoatloadDataComponents.CHEST, ItemStackWrapper.of(Items.ENDER_CHEST));
				tryInsertAfter(event, chestBoat, enderChestBoat, TabVisibility.PARENT_AND_SEARCH_TABS);
			}
		}
	}

	private static void removeItems(BuildCreativeModeTabContentsEvent event, ItemLike... items) {
		Arrays.stream(items).forEach(item -> event.remove(new ItemStack(item), TabVisibility.PARENT_AND_SEARCH_TABS));
	}

	public static void tryInsertAfter(BuildCreativeModeTabContentsEvent event, ItemStack existingEntry, ItemStack newEntry, TabVisibility visibility) {
		if (visibility == TabVisibility.PARENT_TAB_ONLY || visibility == TabVisibility.PARENT_AND_SEARCH_TABS) {
			if (!event.getParentEntries().contains(existingEntry) || event.getParentEntries().contains(newEntry)) {
				return;
			}
		}

		if (visibility == TabVisibility.SEARCH_TAB_ONLY || visibility == TabVisibility.PARENT_AND_SEARCH_TABS) {
			if (!event.getSearchEntries().contains(existingEntry) || event.getSearchEntries().contains(newEntry)) {
				return;
			}
		}

		event.insertAfter(existingEntry, newEntry, visibility);
	}

	public static void addItemsAfter(BuildCreativeModeTabContentsEvent event, ItemLike after, ItemLike... items) {
		ItemStack currentAfter = new ItemStack(after);
		for (ItemLike item : items) {
			ItemStack itemStack = new ItemStack(item);
			tryInsertAfter(event, currentAfter, itemStack, TabVisibility.PARENT_AND_SEARCH_TABS);
			currentAfter = itemStack;
		}
	}
}