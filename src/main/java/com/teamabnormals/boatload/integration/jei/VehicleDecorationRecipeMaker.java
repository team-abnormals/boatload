package com.teamabnormals.boatload.integration.jei;

import com.teamabnormals.blueprint.core.other.tags.BlueprintItemTags;
import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.ItemStackWrapper;
import com.teamabnormals.boatload.core.other.util.BoatloadCushionUtil;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.gui.ingredient.IRecipeSlotDrawable;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;

import java.util.ArrayList;
import java.util.List;

public class VehicleDecorationRecipeMaker {

	public static List<RecipeHolder<CraftingRecipe>> createRecipes() {
		Ingredient cushions = getAllCushions();
		Ingredient boats = Ingredient.of(ItemTags.BOATS);

		List<RecipeHolder<CraftingRecipe>> recipes = new ArrayList<>();
		if (BoatloadConfig.COMMON.vehicleCushions.get() && BoatloadConfig.COMMON.vehicleCushionCraftingRecipe.get()) {
			recipes.add(createRecipe("minecart_cushion", Ingredient.of(BlueprintItemTags.MINECARTS), cushions));
			recipes.add(createRecipe("boat_cushion", boats, cushions));
		}

		if (BoatloadConfig.COMMON.bannerBoats.get() && BoatloadConfig.COMMON.bannerBoatCraftingRecipe.get()) {
			recipes.add(createRecipe("boat_banner", boats, Ingredient.of(ItemTags.BANNERS)));
		}

		return recipes;
	}

	private static Ingredient getAllCushions() {
		Item[] cushions = BuiltInRegistries.ITEM.stream().filter(item -> BoatloadCushionUtil.getVehicleCushion(new ItemStack(item)).isPresent()).toArray(Item[]::new);
		return Ingredient.of(cushions);
	}

	private static RecipeHolder<CraftingRecipe> createRecipe(String name, Ingredient vehicle, Ingredient decoration) {
		JEIVehicleDecorationRecipe recipe = new JEIVehicleDecorationRecipe(CraftingBookCategory.MISC, vehicle, decoration);
		return new RecipeHolder<>(Boatload.location("vehicle_decoration/" + name), recipe);
	}

	public static class VehicleDecorationCategoryExtension implements ICraftingCategoryExtension<JEIVehicleDecorationRecipe> {

		@Override
		public void setRecipe(RecipeHolder<JEIVehicleDecorationRecipe> recipeHolder, IRecipeLayoutBuilder builder, ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {
			JEIVehicleDecorationRecipe recipe = recipeHolder.value();
			craftingGridHelper.createAndSetIngredients(builder, List.of(recipe.getVehicle(), recipe.getDecoration()), 0, 0);
			craftingGridHelper.createAndSetOutputs(builder, List.of(recipe.getResultItem(Minecraft.getInstance().level.registryAccess())));
		}

		@Override
		public void onDisplayedIngredientsUpdate(RecipeHolder<JEIVehicleDecorationRecipe> recipeHolder, List<IRecipeSlotDrawable> recipeSlots, IFocusGroup focuses) {
			List<ItemStack> inputs = recipeSlots.stream()
					.filter(slot -> slot.getRole() == RecipeIngredientRole.INPUT)
					.map(slot -> slot.getDisplayedItemStack().orElse(ItemStack.EMPTY))
					.filter(stack -> !stack.isEmpty()).toList();

			if (inputs.size() != 2) return;

			ItemStack vehicle = inputs.get(0);
			ItemStack decoration = inputs.get(1);
			ItemStack output = vehicle.copyWithCount(1);

			boolean bannerRecipe = decoration.is(ItemTags.BANNERS);
			boolean cushionRecipe = BoatloadCushionUtil.getVehicleCushion(decoration).isPresent();
			boolean validVehicle = vehicle.is(ItemTags.BOATS) || vehicle.is(BlueprintItemTags.MINECARTS);

			if (!validVehicle || (!bannerRecipe && !cushionRecipe)) {
				return;
			}

			if (bannerRecipe) {
				output.set(BoatloadDataComponents.BANNER, new ItemStackWrapper(decoration));
			} else {
				output.set(BoatloadDataComponents.CUSHION, new ItemStackWrapper(decoration));
			}

			recipeSlots.stream().filter(slot -> slot.getRole() == RecipeIngredientRole.OUTPUT).findFirst().ifPresent(slot -> slot.createDisplayOverrides().addItemStack(output));
		}
	}

	public static class JEIVehicleDecorationRecipe extends ShapelessRecipe {
		private final Ingredient vehicle;
		private final Ingredient decoration;

		public JEIVehicleDecorationRecipe(CraftingBookCategory category, Ingredient vehicle, Ingredient decoration) {
			super("", category, vehicle.getItems()[0].copyWithCount(1), NonNullList.of(Ingredient.EMPTY, vehicle, decoration));
			this.vehicle = vehicle;
			this.decoration = decoration;
		}

		public Ingredient getVehicle() {
			return vehicle;
		}

		public Ingredient getDecoration() {
			return decoration;
		}
	}
}
