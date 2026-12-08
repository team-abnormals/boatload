
package com.teamabnormals.boatload.common.recipe;

import com.teamabnormals.blueprint.core.other.tags.BlueprintItemTags;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.ItemStackWrapper;
import com.teamabnormals.boatload.core.other.util.BoatloadCushionUtil;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import com.teamabnormals.boatload.core.registry.BoatloadRecipeSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

public class VehicleCushionRecipe extends CustomRecipe {
	private static final Ingredient BOAT_INGREDIENT = Ingredient.of(ItemTags.BOATS);
	private static final Ingredient MINECART_INGREDIENT = Ingredient.of(BlueprintItemTags.MINECARTS);

	public VehicleCushionRecipe(CraftingBookCategory category) {
		super(category);
	}

	@Override
	public boolean matches(CraftingInput input, Level level) {
		if (!BoatloadConfig.COMMON.vehicleCushions.get() || !BoatloadConfig.COMMON.vehicleCushionCraftingRecipe.get())
			return false;

		ItemStack vehicle = ItemStack.EMPTY;
		boolean hasCushion = false;

		for (int i = 0; i < input.size(); i++) {
			ItemStack stack = input.getItem(i);
			if (stack.isEmpty()) continue;

			if (BOAT_INGREDIENT.test(stack) || MINECART_INGREDIENT.test(stack)) {
				if (!vehicle.isEmpty()) return false;
				vehicle = stack;
			} else if (isCushion(stack)) {
				if (hasCushion) return false;
				hasCushion = true;
			} else {
				return false;
			}
		}

		return !vehicle.isEmpty() && hasCushion && !vehicle.has(BoatloadDataComponents.CUSHION);
	}

	@Override
	public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
		ItemStack result = ItemStack.EMPTY;

		for (int i = 0; i < input.size(); i++) {
			ItemStack stack = input.getItem(i);
			if (BOAT_INGREDIENT.test(stack) || MINECART_INGREDIENT.test(stack)) {
				result = stack.copyWithCount(1);
				break;
			}
		}

		if (result.isEmpty()) return result;

		for (int i = 0; i < input.size(); i++) {
			ItemStack stack = input.getItem(i);
			if (isCushion(stack)) {
				result.set(BoatloadDataComponents.CUSHION, new ItemStackWrapper(stack.copyWithCount(1)));
				break;
			}
		}

		return result;
	}

	private static boolean isCushion(ItemStack stack) {
		return BoatloadCushionUtil.getVehicleCushion(stack).isPresent();
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return width * height >= 2;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return BoatloadRecipeSerializers.VEHICLE_CUSHION.get();
	}
}
