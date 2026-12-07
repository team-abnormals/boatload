package com.teamabnormals.boatload.integration.jei;

import com.teamabnormals.blueprint.core.other.tags.BlueprintItemTags;
import com.teamabnormals.boatload.common.recipe.ChestVehicleRecipe;
import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.api.ItemStackWrapper;
import com.teamabnormals.boatload.core.other.BoatloadItemTags;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.List;

public class ChestVehicleRecipeMaker {

	public static List<RecipeHolder<CraftingRecipe>> createRecipes() {
		List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();
		if (BoatloadConfig.COMMON.variantChestVehicles.get()) {
			addRecipes(recipes, Ingredient.of(BlueprintItemTags.CHESTS_ALLOWED_IN_VEHICLES), false);
		}
		if (BoatloadConfig.COMMON.additionalChestVehicles.get()) {
			addRecipes(recipes, Ingredient.of(BoatloadItemTags.ADDITIONAL_CHESTS_ALLOWED_IN_VEHICLES), true);
		}
		return recipes;
	}

	private static void addRecipes(List<RecipeHolder<CraftingRecipe>> recipes, Ingredient chest, boolean individual) {
		if (individual) {
			for (ItemStack item : chest.getItems()) {
				String itemId = BuiltInRegistries.ITEM.getKey(item.getItem()).toString().replace(':', '/');
				addRecipes(recipes, Ingredient.of(item), itemId);
			}
		} else {
			addRecipes(recipes, chest, null);
		}
	}

	private static void addRecipes(List<RecipeHolder<CraftingRecipe>> recipes, Ingredient chest, String suffix) {
		for (BoatloadBoatType type : BoatloadBoatType.values()) {
			addRecipe(recipes, type.registryName().getPath(), chest, type.boat().get(), type.chestBoat().get(), suffix);
		}

		addRecipe(recipes, "minecart", chest, Items.MINECART, Items.CHEST_MINECART, suffix);
	}

	private static void addRecipe(List<RecipeHolder<CraftingRecipe>> recipes, String name, Ingredient chest, ItemLike vehicle, ItemLike output, String suffix) {
		ItemStack result = new ItemStack(output);

		ItemStack[] items = chest.getItems();
		if (items.length == 1) {
			result.set(BoatloadDataComponents.CHEST, new ItemStackWrapper(items[0].copy()));
		}

		recipes.add(new RecipeHolder<>(Boatload.location("chest_vehicle/" + name + (suffix == null ? "" : "/" + suffix)), new JEIChestVehicleRecipe(CraftingBookCategory.MISC, chest, new ItemStack(vehicle), result)));
	}

	public static class ChestVehicleCategoryExtension implements ICraftingCategoryExtension<JEIChestVehicleRecipe> {

		@Override
		public void setRecipe(RecipeHolder<JEIChestVehicleRecipe> recipeHolder, IRecipeLayoutBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {
			JEIChestVehicleRecipe recipe = recipeHolder.value();
			craftingGridHelper.createAndSetIngredients(builder, List.of(recipe.getChest(), Ingredient.of(recipe.getVehicle())), 0, 0);
			craftingGridHelper.createAndSetOutputs(builder, List.of(recipe.getOutput()));
		}

		@Override
		public void onDisplayedIngredientsUpdate(RecipeHolder<JEIChestVehicleRecipe> recipeHolder, List<IRecipeSlotDrawable> recipeSlots, IFocusGroup focuses) {
			if (recipeSlots.size() < 2) return;

			recipeSlots.get(0).getDisplayedIngredient().map(ingredient -> ingredient.getCastIngredient(VanillaTypes.ITEM_STACK)).ifPresent(chest -> {
				ItemStack output = recipeHolder.value().getOutput().copy();
				output.set(BoatloadDataComponents.CHEST, new ItemStackWrapper(chest.copy()));
				recipeSlots.stream().filter(slot -> slot.getRole() == RecipeIngredientRole.OUTPUT).findFirst().ifPresent(slot -> slot.createDisplayOverrides().addItemStack(output));
			});
		}
	}

	public static class JEIChestVehicleRecipe extends ChestVehicleRecipe {
		private final Ingredient chest;
		private final ItemStack vehicle;
		private final ItemStack output;

		public JEIChestVehicleRecipe(CraftingBookCategory category, Ingredient chest, ItemStack vehicle, ItemStack output) {
			super(category);
			this.chest = chest;
			this.vehicle = vehicle;
			this.output = output;
		}

		public Ingredient getChest() {
			return chest;
		}

		public ItemStack getVehicle() {
			return vehicle;
		}

		public ItemStack getOutput() {
			return output;
		}
	}
}