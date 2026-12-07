package com.teamabnormals.boatload.core.registry;

import com.teamabnormals.boatload.common.recipe.ChestVehicleRecipe;
import com.teamabnormals.boatload.common.recipe.VehicleDecorationRecipe;
import com.teamabnormals.boatload.core.Boatload;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class BoatloadRecipeSerializers {
	public static final DeferredRegister<RecipeSerializer<?>> RECIPE_SERIALIZERS = DeferredRegister.create(BuiltInRegistries.RECIPE_SERIALIZER, Boatload.MOD_ID);

	public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<ChestVehicleRecipe>> CHEST_VEHICLE = RECIPE_SERIALIZERS.register("crafting_special_chestvehicle", () -> new SimpleCraftingRecipeSerializer<>(ChestVehicleRecipe::new));
	public static final DeferredHolder<RecipeSerializer<?>, SimpleCraftingRecipeSerializer<VehicleDecorationRecipe>> VEHICLE_DECORATION = RECIPE_SERIALIZERS.register("crafting_special_vehicledecoration", () -> new SimpleCraftingRecipeSerializer<>(VehicleDecorationRecipe::new));
}