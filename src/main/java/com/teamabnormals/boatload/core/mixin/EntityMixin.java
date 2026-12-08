package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.api.ItemStackWrapper;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import com.teamabnormals.boatload.core.other.util.BoatloadChestUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadTextUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

	@Inject(method = "fireImmune", at = @At(value = "RETURN"), cancellable = true)
	private void fireImmune(CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof Boat boat) {
			BoatloadBoatType type = BoatloadBoatType.getTypeFromBoat(boat);
			if (type != null && type.fireproof()) {
				cir.setReturnValue(true);
			}
		}
	}

	@Inject(method = "isVehicle", at = @At(value = "HEAD"), cancellable = true)
	private void isVehicle(CallbackInfoReturnable<Boolean> cir) {
		if (((Object) this) instanceof Boat boat && BoatloadTextUtil.isOarless(boat)) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "getTypeName", at = @At(value = "RETURN"), cancellable = true)
	private void getTypeName(CallbackInfoReturnable<Component> cir) {
		if ((Object) this instanceof IDataManager data && (Object) this instanceof MinecartChest) {
			if (data.getValue(BoatloadTrackedData.CHEST) != null && BoatloadConfig.CLIENT.dynamicChestVehicleItemName.get()) {
				ItemStack chest = data.getValue(BoatloadTrackedData.CHEST);
				cir.setReturnValue(BoatloadChestUtil.getDynamicChestBoatName(Items.MINECART, new ItemStackWrapper(chest.isEmpty() ? new ItemStack(Items.CHEST) : chest)));
			}
		}
	}
}
