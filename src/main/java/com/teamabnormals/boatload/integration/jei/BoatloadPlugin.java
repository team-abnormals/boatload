package com.teamabnormals.boatload.integration.jei;

import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.other.BoatloadItemTags;
import com.teamabnormals.boatload.integration.jei.ChestVehicleRecipeMaker.ChestVehicleCategoryExtension;
import com.teamabnormals.boatload.integration.jei.ChestVehicleRecipeMaker.JEIChestVehicleRecipe;
import com.teamabnormals.boatload.integration.jei.VehicleDecorationRecipeMaker.JEIVehicleDecorationRecipe;
import com.teamabnormals.boatload.integration.jei.VehicleDecorationRecipeMaker.VehicleDecorationCategoryExtension;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.ShapelessRecipe;

import java.util.List;

@JeiPlugin
public class BoatloadPlugin implements IModPlugin {

	@Override
	public ResourceLocation getPluginUid() {
		return Boatload.location(Boatload.MOD_ID);
	}

	@Override
	public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
		registration.getCraftingCategory().addExtension(JEIChestVehicleRecipe.class, new ChestVehicleCategoryExtension());
		registration.getCraftingCategory().addExtension(JEIVehicleDecorationRecipe.class, new VehicleDecorationCategoryExtension());
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		registration.addRecipes(RecipeTypes.CRAFTING, ChestVehicleRecipeMaker.createRecipes());
		registration.addRecipes(RecipeTypes.CRAFTING, VehicleDecorationRecipeMaker.createRecipes());
	}

	@Override
	public void registerItemSubtypes(ISubtypeRegistration registration) {
		BoatloadBoatType.values().forEach(type -> {
			registration.registerSubtypeInterpreter(type.chestBoat().get(), ChestVehicleSubtypeInterpreter.INSTANCE);
		});
	}

	@Override
	public void onRuntimeAvailable(IJeiRuntime runtime) {
		if (BoatloadConfig.COMMON.variantChestVehicles.get()) {
			RecipeManager recipeManager = Minecraft.getInstance().getConnection().getRecipeManager();
			List<RecipeHolder<CraftingRecipe>> recipes = recipeManager.getRecipes().stream()
					.filter(holder -> holder.value() instanceof ShapelessRecipe)
					.filter(holder -> holder.value().getResultItem(Minecraft.getInstance().level.registryAccess())
							.is(BoatloadItemTags.VEHICLES_WITH_CHESTS))
					.map(holder -> (RecipeHolder<CraftingRecipe>) holder)
					.toList();

			runtime.getRecipeManager().hideRecipes(RecipeTypes.CRAFTING, recipes);
		}
	}
}