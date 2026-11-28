package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.other.BoatloadItemTags;
import com.teamabnormals.boatload.core.other.ItemStackWrapper;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.Tags;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@Mixin(ShapelessRecipe.class)
public class ShapelessRecipeMixin {

	@Inject(method = "matches(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/world/level/Level;)Z", at = @At("RETURN"), cancellable = true)
	private void matchChestBoat(CraftingInput input, Level level, CallbackInfoReturnable<Boolean> cir) {
		if (cir.getReturnValue() || input.ingredientCount() != 2 || input.size() != 2
				|| !BoatloadConfig.COMMON.variantChestVehicles.get()
				|| !BoatloadConfig.COMMON.dynamicVariantChestVehicleRecipe.get())
			return;

		int chestSlot = -1;
		boolean hasVehicle = false;

		for (int i = 0; i < input.size(); i++) {
			ItemStack stack = input.getItem(i);

			if (stack.is(ItemTags.BOATS) || stack.is(Items.MINECART)) {
				hasVehicle = true;
			} else if (stack.is(Tags.Items.CHESTS)) {
				if (stack.is(Items.CHEST))
					return;

				chestSlot = i;
			}
		}

		if (!hasVehicle || chestSlot == -1)
			return;

		List<ItemStack> items = new ArrayList<>(input.items());
		items.set(chestSlot, new ItemStack(Items.CHEST));

		CraftingInput modifiedInput = CraftingInput.of(input.width(), input.height(), items);
		cir.setReturnValue(((ShapelessRecipe) (Object) this).matches(modifiedInput, level));
	}

	@Inject(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;", at = @At("RETURN"), cancellable = true)
	private void assemble(CraftingInput input, Provider registries, CallbackInfoReturnable<ItemStack> cir) {
		ItemStack result = cir.getReturnValue();
		if (result.is(BoatloadItemTags.VEHICLES_WITH_CHESTS) && BoatloadConfig.COMMON.variantChestVehicles.get()) {
			for (int i = 0; i < input.size(); i++) {
				ItemStack inputStack = input.getItem(i);
				if (inputStack.is(BoatloadItemTags.ALLOWED_IN_CHEST_VEHICLES)) {
					result.set(BoatloadDataComponents.CHEST, new ItemStackWrapper(inputStack.copy()));
					cir.setReturnValue(result);
					return;
				}
			}
		}
	}
}