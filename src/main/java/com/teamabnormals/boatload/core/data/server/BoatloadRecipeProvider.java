package com.teamabnormals.boatload.core.data.server;

import com.google.common.collect.Maps;
import com.teamabnormals.blueprint.core.api.conditions.BlueprintAndCondition;
import com.teamabnormals.blueprint.core.api.conditions.ConfigValueCondition;
import com.teamabnormals.blueprint.core.data.server.BlueprintRecipeProvider;
import com.teamabnormals.blueprint.core.util.CompatUtil;
import com.teamabnormals.boatload.common.recipe.BannerBoatRecipe;
import com.teamabnormals.boatload.common.recipe.ChestVehicleRecipe;
import com.teamabnormals.boatload.common.recipe.VehicleCushionRecipe;
import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.other.util.BoatloadUtil;
import com.teamabnormals.boatload.core.registry.BoatloadConditionSerializers;
import com.teamabnormals.boatload.core.registry.BoatloadItems;
import com.teamabnormals.boatload.integration.farmersdelight.FDRecipeProvider;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.*;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;

import java.util.concurrent.CompletableFuture;

import static com.teamabnormals.boatload.core.BoatloadConfig.COMMON;

public class BoatloadRecipeProvider extends BlueprintRecipeProvider {
	public static final ModLoadedCondition BOATLOADED = new ModLoadedCondition(Boatload.MOD_ID);
	public static final ModLoadedCondition VANILLA_BACKPORT_LOADED = new ModLoadedCondition("vanillabackport");

	public static final ConfigValueCondition FURNACE_BOATS_ENABLED = config(COMMON.furnaceBoats, "furnace_boats");
	public static final ConfigValueCondition LARGE_BOATS_ENABLED = config(COMMON.largeBoats, "large_boats");

	public BoatloadRecipeProvider(PackOutput output, CompletableFuture<Provider> provider) {
		super(Boatload.MOD_ID, output, provider);
	}

	@Override
	public void buildRecipes(RecipeOutput output) {
		woodenBoat(output, BoatloadItems.CRIMSON_BOAT.get(), Blocks.CRIMSON_PLANKS);
		woodenBoat(output, BoatloadItems.WARPED_BOAT.get(), Blocks.WARPED_PLANKS);
		chestBoat(output, BoatloadItems.CRIMSON_CHEST_BOAT.get(), BoatloadItems.CRIMSON_BOAT.get());
		chestBoat(output, BoatloadItems.WARPED_CHEST_BOAT.get(), BoatloadItems.WARPED_BOAT.get());

		SpecialRecipeBuilder.special(ChestVehicleRecipe::new).save(output, Boatload.MOD_ID + ":chest_vehicle");
		SpecialRecipeBuilder.special(BannerBoatRecipe::new).save(output, Boatload.MOD_ID + ":banner_boat");
		SpecialRecipeBuilder.special(VehicleCushionRecipe::new).save(output, Boatload.MOD_ID + ":vehicle_cushion");

		BoatloadUtil.getFurnaceBoats().forEach(boat -> furnaceBoat(output, boat, BoatloadBoatType.getBaseBoat(boat)));
		BoatloadUtil.getLargeBoats().forEach(boat -> largeBoat(output, boat, BoatloadBoatType.getBaseBoat(boat), BoatloadBoatType.getTypeFromAnyItem(boat).planks().get()));

		if (CompatUtil.farmersDelight()) FDRecipeProvider.addRecipes(output);
	}

	public static void boatRecipes(RecipeOutput consumer, BoatloadBoatType boatType) {
		boatRecipes(consumer, boatType.boat().get(), boatType.chestBoat().get(), boatType.furnaceBoat().get(), boatType.largeBoat().get(), boatType.planks().get());
	}

	public static void boatRecipes(RecipeOutput consumer, ItemLike boat, ItemLike chestBoat, ItemLike furnaceBoat, ItemLike largeBoat, ItemLike planks) {
		woodenBoat(consumer, boat, planks);
		chestBoat(consumer, chestBoat, boat);
		furnaceBoatBuilder(furnaceBoat, boat).save(consumer.withConditions(new BlueprintAndCondition(BOATLOADED, FURNACE_BOATS_ENABLED)));
		largeBoatBuilder(largeBoat, boat, planks).save(consumer.withConditions(new BlueprintAndCondition(BOATLOADED, LARGE_BOATS_ENABLED)));
	}

	public static void furnaceBoat(RecipeOutput consumer, ItemLike furnaceBoat, ItemLike boat) {
		furnaceBoatBuilder(furnaceBoat, boat).save(consumer.withConditions(isBackportedBoat(furnaceBoat) ? new BlueprintAndCondition(VANILLA_BACKPORT_LOADED, FURNACE_BOATS_ENABLED) : FURNACE_BOATS_ENABLED));
	}

	public static ShapelessRecipeBuilder furnaceBoatBuilder(ItemLike furnaceBoat, ItemLike boat) {
		return ShapelessRecipeBuilder.shapeless(RecipeCategory.TRANSPORTATION, furnaceBoat).requires(Blocks.FURNACE).requires(boat).group("furnace_boat").unlockedBy("has_boat", has(ItemTags.BOATS));
	}

	public static void largeBoat(RecipeOutput consumer, ItemLike largeBoat, ItemLike boat, ItemLike planks) {
		largeBoatBuilder(largeBoat, boat, planks).save(consumer.withConditions(isBackportedBoat(largeBoat) ? new BlueprintAndCondition(VANILLA_BACKPORT_LOADED, LARGE_BOATS_ENABLED) : LARGE_BOATS_ENABLED));
	}

	public static ShapedRecipeBuilder largeBoatBuilder(ItemLike largeBoat, ItemLike boat, ItemLike planks) {
		return ShapedRecipeBuilder.shaped(RecipeCategory.TRANSPORTATION, largeBoat).define('#', planks).define('B', boat).pattern("#B#").pattern("###").group("large_boat").unlockedBy("has_boat", has(ItemTags.BOATS));
	}

	public static ConfigValueCondition config(ModConfigSpec.ConfigValue<?> value, String key) {
		return new ConfigValueCondition(BoatloadConditionSerializers.CONFIG.get(), value, key, Maps.newHashMap(), false);
	}

	public static boolean isBackportedBoat(ItemLike boat) {
		return boat == BoatloadItems.POPLAR_FURNACE_BOAT.get() || boat == BoatloadItems.LARGE_POPLAR_BOAT.get() || boat == BoatloadItems.PALE_OAK_FURNACE_BOAT.get() || boat == BoatloadItems.LARGE_PALE_OAK_BOAT.get();
	}
}