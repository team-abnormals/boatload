package com.teamabnormals.boatload.common;

import com.teamabnormals.blueprint.core.other.tags.BlueprintItemTags;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.api.ItemStackWrapper;
import com.teamabnormals.boatload.core.other.BoatloadItemTags;
import com.teamabnormals.boatload.core.other.util.BoatloadCushionUtil;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import com.teamabnormals.boatload.core.registry.BoatloadRecipeSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;

public class ChestVehicleRecipe extends CustomRecipe {

	public ChestVehicleRecipe(CraftingBookCategory category) {
		super(category);
	}

	@Override
	public boolean matches(CraftingInput input, Level level) {
		return getRecipeItems(input) != null;
	}

	@Override
	public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
		RecipeItems items = getRecipeItems(input);
		if (items == null) return ItemStack.EMPTY;

		ItemStack result = items.vehicle().copyWithCount(1);
		if (!items.chest().isEmpty() || items.furnace()) {
			BoatloadBoatType type = BoatloadBoatType.getTypeFromAnyItem(items.vehicle().getItem());
			boolean minecart = items.vehicle().getItem() == Items.MINECART;
			if (!minecart && type == null) return ItemStack.EMPTY;
			Item output = !items.chest().isEmpty() ? minecart ? Items.CHEST_MINECART : type.chestBoat().get() : minecart ? Items.FURNACE_MINECART : type.furnaceBoat().get();
			result = new ItemStack(output);
			result.applyComponents(items.vehicle().getComponents());
		}

		if (!items.chest().isEmpty()) {
			result.set(BoatloadDataComponents.CHEST, new ItemStackWrapper(items.chest().copyWithCount(1)));
		}
		if (!items.banner().isEmpty()) {
			result.set(BoatloadDataComponents.BANNER, new ItemStackWrapper(items.banner().copyWithCount(1)));
		}
		if (!items.cushion().isEmpty()) {
			result.set(BoatloadDataComponents.CUSHION, new ItemStackWrapper(items.cushion().copyWithCount(1)));
		}

		return result;
	}

	private static RecipeItems getRecipeItems(CraftingInput input) {
		if (input.ingredientCount() < 2 || input.ingredientCount() > 4) return null;

		ItemStack vehicle = ItemStack.EMPTY;
		ItemStack chest = ItemStack.EMPTY;
		ItemStack banner = ItemStack.EMPTY;
		ItemStack cushion = ItemStack.EMPTY;

		boolean furnace = false;
		for (int i = 0; i < input.size(); i++) {
			ItemStack stack = input.getItem(i);
			if (stack.isEmpty()) continue;

			if (isVehicle(stack)) {
				if (!vehicle.isEmpty()) return null;
				vehicle = stack;
				continue;
			}

			if (isChest(stack)) {
				if (!chest.isEmpty() || furnace) return null;
				chest = stack;
			} else if (isFurnace(stack)) {
				if (furnace || !chest.isEmpty()) return null;
				furnace = true;
			} else if (isBanner(stack)) {
				if (!banner.isEmpty()) return null;
				banner = stack;
			} else if (isCushion(stack)) {
				if (!cushion.isEmpty()) return null;
				cushion = stack;
			} else {
				return null;
			}
		}

		if (vehicle.isEmpty() || chest.isEmpty() && !furnace && banner.isEmpty() && cushion.isEmpty() || (!chest.isEmpty() || furnace) && !canAddChestOrFurnace(vehicle) || !isCompatibleVehicle(vehicle, banner, cushion)) {
			return null;
		}

		return new RecipeItems(vehicle, chest, banner, cushion, furnace);
	}

	private static boolean isChest(ItemStack stack) {
		return (BoatloadConfig.COMMON.variantChestVehicles.get() && stack.is(BlueprintItemTags.CHESTS_ALLOWED_IN_VEHICLES)) || (BoatloadConfig.COMMON.additionalChestVehicles.get() && stack.is(BoatloadItemTags.ADDITIONAL_CHESTS_ALLOWED_IN_VEHICLES));
	}

	private static boolean isFurnace(ItemStack stack) {
		return BoatloadConfig.COMMON.furnaceBoats.get() && stack.is(Items.FURNACE);
	}

	private static boolean isBanner(ItemStack stack) {
		return BoatloadConfig.COMMON.bannerBoats.get() && stack.getItem() instanceof BannerItem;
	}

	private static boolean isCushion(ItemStack stack) {
		return BoatloadConfig.COMMON.vehicleCushions.get() && BoatloadCushionUtil.getVehicleCushion(stack).isPresent();
	}

	private static boolean isVehicle(ItemStack stack) {
		return stack.is(Items.MINECART) || BoatloadBoatType.getTypeFromAnyItem(stack.getItem()) != null;
	}

	private static boolean canAddChestOrFurnace(ItemStack vehicle) {
		return vehicle.is(Items.MINECART) || BoatloadBoatType.values().stream().anyMatch(type -> type.boat().get() == vehicle.getItem());
	}

	private static boolean isCompatibleVehicle(ItemStack vehicle, ItemStack banner, ItemStack cushion) {
		if (!banner.isEmpty() && (vehicle.is(Items.MINECART) || vehicle.has(BoatloadDataComponents.BANNER))) return false;
		return cushion.isEmpty() || !vehicle.has(BoatloadDataComponents.CUSHION);
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return width * height >= 2;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return BoatloadRecipeSerializers.CHEST_VEHICLE.get();
	}

	private record RecipeItems(ItemStack vehicle, ItemStack chest, ItemStack banner, ItemStack cushion, boolean furnace) {
	}
}