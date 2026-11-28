package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.boatload.core.other.ItemStackWrapper;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.NonNullList;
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
		if (cir.getReturnValue() || input.ingredientCount() != 2 || input.size() != 2)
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
		if (result.is(ItemTags.CHEST_BOATS) || result.getItem() == Items.CHEST_MINECART) { // TODO: Item Tag (vehicles_with_chests)
			for (int i = 0; i < input.size(); i++) {
				ItemStack inputStack = input.getItem(i);
				if (inputStack.is(Tags.Items.CHESTS)) { // TODO: Item Tag (vehicle_chests)
					result.set(BoatloadDataComponents.CHEST, new ItemStackWrapper(inputStack.copy()));
					cir.setReturnValue(result);
					break;
				}
			}
		}
	}
}