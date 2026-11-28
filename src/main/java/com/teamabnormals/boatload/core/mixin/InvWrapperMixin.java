package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import net.minecraft.world.Container;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(InvWrapper.class)
public class InvWrapperMixin {
	@Shadow
	@Final
	private Container inv;

	@Inject(method = "insertItem", at = @At("HEAD"), cancellable = true)
	private void insertItem(int slot, ItemStack stack, boolean simulate, CallbackInfoReturnable<ItemStack> cir) {
		if (this.inv instanceof ContainerEntity entity && entity instanceof IDataManager data && data.getValue(BoatloadTrackedData.CHEST).is(Items.ENDER_CHEST)) {
			cir.setReturnValue(stack);
			cir.cancel();
		}
	}

	@Inject(method = "extractItem", at = @At("HEAD"), cancellable = true)
	private void extractItem(int slot, int amount, boolean simulate, CallbackInfoReturnable<ItemStack> cir) {
		if (this.inv instanceof ContainerEntity entity && entity instanceof IDataManager data && data.getValue(BoatloadTrackedData.CHEST).is(Items.ENDER_CHEST)) {
			cir.setReturnValue(ItemStack.EMPTY);
			cir.cancel();
		}
	}
}
