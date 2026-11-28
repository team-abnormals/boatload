package com.teamabnormals.boatload.common;

import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.other.BoatloadItemTags;
import com.teamabnormals.boatload.core.other.ItemStackWrapper;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import com.teamabnormals.boatload.core.registry.BoatloadRecipeSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChestVehicleRecipe extends CustomRecipe {
	private final Map<Item, ItemStack> cachedResults = new HashMap<>();

	public ChestVehicleRecipe(CraftingBookCategory category) {
		super(category);
	}

	@Override
	public boolean matches(CraftingInput input, Level level) {
		if (input.ingredientCount() != 2 || input.size() < 2 || !BoatloadConfig.COMMON.additionalVariantChestVehicles.get())
			return false;

		int chestSlot = getChestSlot(input);
		if (chestSlot == -1)
			return false;

		List<ItemStack> items = new ArrayList<>(input.items());
		items.set(chestSlot, new ItemStack(Items.CHEST));

		CraftingInput modifiedInput = CraftingInput.of(input.width(), input.height(), items);
		return level.getRecipeManager().getRecipes().stream()
				.map(RecipeHolder::value)
				.filter(recipe -> recipe instanceof CraftingRecipe craftingRecipe && !recipe.isSpecial() && craftingRecipe.matches(modifiedInput, level))
				.map(recipe -> ((CraftingRecipe) recipe).assemble(modifiedInput, level.registryAccess()))
				.filter(result -> result.is(BoatloadItemTags.VEHICLES_WITH_CHESTS))
				.findFirst()
				.map(result -> {
					cachedResults.put(input.getItem(1 - chestSlot).getItem(), result.copy());
					return true;
				})
				.orElse(false);
	}

	@Override
	public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
		int chestSlot = getChestSlot(input);
		if (chestSlot == -1)
			return ItemStack.EMPTY;

		ItemStack result = cachedResults.get(input.getItem(1 - chestSlot).getItem());
		if (result == null)
			return ItemStack.EMPTY;

		result = result.copy();
		result.set(BoatloadDataComponents.CHEST, new ItemStackWrapper(input.getItem(chestSlot).copy()));
		return result;
	}

	private static int getChestSlot(CraftingInput input) {
		int slot = -1;
		for (int i = 0; i < input.size(); i++) {
			if (input.getItem(i).is(BoatloadItemTags.ADDITIONAL_CHESTS_ALLOWED_IN_VEHICLES)) {
				if (slot != -1)
					return -1;
				slot = i;
			}
		}

		return slot;
	}

	@Override
	public boolean canCraftInDimensions(int width, int height) {
		return width * height >= 2;
	}

	@Override
	public RecipeSerializer<?> getSerializer() {
		return BoatloadRecipeSerializers.CHEST_VEHICLE.get();
	}
}