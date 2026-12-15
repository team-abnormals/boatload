package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.boatload.core.other.util.BoatloadChestUtil;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ShapelessRecipe.class, ShapedRecipe.class})
public class BoatRecipeMixin {

	@Inject(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"))
	private void assemble(CraftingInput input, Provider registries, CallbackInfoReturnable<ItemStack> cir) {
		ItemStack result = cir.getReturnValue();
		for (int i = 0; i < input.size(); i++) {
			ItemStack inputStack = input.getItem(i);
			BoatloadChestUtil.applyVehicleComponents(result, inputStack);
			BoatloadChestUtil.applyChestComponent(result, inputStack);
		}
	}
}