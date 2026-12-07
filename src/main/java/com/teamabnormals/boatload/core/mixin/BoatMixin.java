package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.api.ItemStackWrapper;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import com.teamabnormals.boatload.core.other.util.BoatloadChestUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadCushionUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadTextUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Boat.class)
public abstract class BoatMixin {

	@Shadow
	public abstract Item getDropItem();

	@Inject(method = "canAddPassenger", at = @At(value = "RETURN"), cancellable = true)
	private void canAddPassenger(Entity passenger, CallbackInfoReturnable<Boolean> cir) {
		if (BoatloadCushionUtil.shouldPreventPassengerFromRiding((Entity) (Object) this, passenger)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "isPushable", at = @At(value = "RETURN"), cancellable = true)
	private void isPushable(CallbackInfoReturnable<Boolean> cir) {
		if (BoatloadTextUtil.isOarless((Boat) (Object) this)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "getTypeName", at = @At(value = "RETURN"), cancellable = true)
	private void getTypeName(CallbackInfoReturnable<Component> cir) {
		if ((Object) this instanceof IDataManager data) {
			BoatloadBoatType type = BoatloadBoatType.getTypeFromAnyItem(this.getDropItem());
			if (type != null && data.getValue(BoatloadTrackedData.CHEST) != null && BoatloadConfig.CLIENT.dynamicChestVehicleItemName.get()) {
				ItemStack chest = data.getValue(BoatloadTrackedData.CHEST);
				cir.setReturnValue(BoatloadChestUtil.getDynamicChestBoatName(type.boat().get(), new ItemStackWrapper(chest.isEmpty() ? new ItemStack(Items.CHEST) : chest)));
			}
		}
	}
}
