package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.ItemStackWrapper;
import com.teamabnormals.boatload.core.other.BoatloadItemTags;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MinecartItem;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({
		ShapelessRecipe.class,
		ShapedRecipe.class,
})
public class BoatRecipeMixin {

	@Inject(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"), cancellable = true)
	private void assemble(CraftingInput input, Provider registries, CallbackInfoReturnable<ItemStack> cir) {
		ItemStack result = cir.getReturnValue();
		if (result.is(ItemTags.BOATS) || result.getItem() instanceof MinecartItem) {
			for (int i = 0; i < input.size(); i++) {
				ItemStack inputStack = input.getItem(i);
				if (inputStack.is(ItemTags.BOATS) || inputStack.getItem() instanceof MinecartItem) {
					result.applyComponents(inputStack.getComponents());
					cir.setReturnValue(result);
					break;
				}
			}
		}

		if (result.is(BoatloadItemTags.VEHICLES_WITH_CHESTS) && BoatloadConfig.COMMON.variantChestVehicles.get()) {
			for (int i = 0; i < input.size(); i++) {
				ItemStack inputStack = input.getItem(i);
				if (inputStack.is(BoatloadItemTags.ALL_CHESTS_ALLOWED_IN_VEHICLES)) {
					result.set(BoatloadDataComponents.CHEST, new ItemStackWrapper(inputStack.copy()));
					cir.setReturnValue(result);
					return;
				}
			}
		}
	}
}