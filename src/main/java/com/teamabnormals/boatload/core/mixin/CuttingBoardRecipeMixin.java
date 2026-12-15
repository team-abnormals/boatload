package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.boatload.core.other.util.BoatloadChestUtil;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.wrapper.RecipeWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipe;
import vectorwing.farmersdelight.common.crafting.CuttingBoardRecipeInput;

import java.util.List;

@Pseudo
@Mixin(CuttingBoardRecipe.class)
public class CuttingBoardRecipeMixin {

	@Inject(method = "assemble(Lvectorwing/farmersdelight/common/crafting/CuttingBoardRecipeInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"), cancellable = true)
	private void assemble(CuttingBoardRecipeInput input, Provider registries, CallbackInfoReturnable<ItemStack> cir) {
		ItemStack result = cir.getReturnValue();
		BoatloadChestUtil.applyVehicleComponents(result, input.item());
		ItemStack modifiedResult = BoatloadChestUtil.replaceChestResult(result, input.item());
		if (modifiedResult != cir.getReturnValue()) {
			cir.setReturnValue(modifiedResult);
		}
	}

	@Inject(method = "rollResults(Lnet/minecraft/util/RandomSource;ILnet/neoforged/neoforge/items/wrapper/RecipeWrapper;)Ljava/util/List;", at = @At("RETURN"))
	private void rollResults(RandomSource random, int fortuneLevel, RecipeWrapper wrapper, CallbackInfoReturnable<List<ItemStack>> cir) {
		if (!wrapper.isEmpty()) {
			List<ItemStack> results = cir.getReturnValue();
			ItemStack inputStack = wrapper.getItem(0);
			for (int i = 0; i < results.size(); i++) {
				ItemStack result = results.get(i);
				BoatloadChestUtil.applyVehicleComponents(result, inputStack);
				ItemStack modifiedResult = BoatloadChestUtil.replaceChestResult(result, inputStack);
				if (modifiedResult != result) {
					results.set(i, modifiedResult);
				}
			}
		}
	}
}
