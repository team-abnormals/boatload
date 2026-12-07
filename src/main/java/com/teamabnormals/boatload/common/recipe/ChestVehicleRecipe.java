package com.teamabnormals.boatload.common.recipe;

import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.api.ItemStackWrapper;
import com.teamabnormals.boatload.core.other.BoatloadItemTags;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import com.teamabnormals.boatload.core.registry.BoatloadRecipeSerializers;
import net.minecraft.core.HolderLookup;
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
		if (input.ingredientCount() != 2 || input.size() < 2 || !BoatloadConfig.COMMON.additionalChestVehicles.get())
			return false;

		int chestSlot = getChestSlot(input);
		if (chestSlot == -1)
			return false;

		ItemStack vehicle = input.getItem(1 - chestSlot);
		return BoatloadBoatType.getTypeFromBoatItem(vehicle.getItem()) != null || vehicle.is(Items.MINECART);
	}

	@Override
	public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
		int chestSlot = getChestSlot(input);
		if (chestSlot == -1)
			return ItemStack.EMPTY;

		ItemStack vehicle = input.getItem(1 - chestSlot);
		ItemStack result = new ItemStack(vehicle.is(Items.MINECART) ? Items.CHEST_MINECART : BoatloadBoatType.getTypeFromBoatItem(vehicle.getItem()).chestBoat().get());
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