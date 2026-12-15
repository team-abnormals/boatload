package com.teamabnormals.boatload.integration.farmersdelight;

import com.teamabnormals.blueprint.core.api.conditions.BlueprintAndCondition;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.data.server.BoatloadRecipeProvider;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.state.properties.WoodType;
import vectorwing.farmersdelight.common.registry.ModItems;
import vectorwing.farmersdelight.data.builder.CuttingBoardRecipeBuilder;
import vectorwing.farmersdelight.data.recipe.CuttingRecipes;

import java.util.List;
import java.util.concurrent.CompletableFuture;

public abstract class FDRecipeProvider extends BoatloadRecipeProvider {

	public FDRecipeProvider(PackOutput output, CompletableFuture<Provider> registries) {
		super(output, registries);
	}

	public static void addRecipes(RecipeOutput output) {
		salvageFurnaceFromVehicle(output, BoatloadBoatType.OAK);
		salvageFurnaceFromVehicle(output, BoatloadBoatType.BIRCH);
		salvageFurnaceFromVehicle(output, BoatloadBoatType.SPRUCE);
		salvageFurnaceFromVehicle(output, BoatloadBoatType.JUNGLE);
		salvageFurnaceFromVehicle(output, BoatloadBoatType.ACACIA);
		salvageFurnaceFromVehicle(output, BoatloadBoatType.DARK_OAK);
		salvageFurnaceFromVehicle(output, BoatloadBoatType.MANGROVE);
		salvageFurnaceFromVehicle(output, BoatloadBoatType.CHERRY);
		salvageFurnaceFromVehicle(output, BoatloadBoatType.BAMBOO);
		salvageFurnaceFromVehicle(output, BoatloadBoatType.CRIMSON);
		salvageFurnaceFromVehicle(output, BoatloadBoatType.WARPED);
	}

	public static void salvageFurnaceFromVehicle(RecipeOutput output, BoatloadBoatType boatType) {
		CuttingBoardRecipeBuilder.cuttingRecipe(Ingredient.of(boatType.furnaceBoat().get()), CuttingRecipes.HOES, boatType.boat().get()).addResult(Items.FURNACE).salvaging().save(output.withConditions(new BlueprintAndCondition(FARMERS_DELIGHT_LOADED, FURNACE_BOATS_ENABLED)));
	}
}
