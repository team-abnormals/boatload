package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.api.ItemStackWrapper;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import com.teamabnormals.boatload.core.other.util.BoatloadChestUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadCushionUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadTextUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Boat.class)
public abstract class BoatMixin extends VehicleEntity {

	@Shadow
	public abstract Item getDropItem();

	@Shadow
	protected double lastYd;

	public BoatMixin(EntityType<?> entityType, Level level) {
		super(entityType, level);
	}

	@Inject(method = "checkFallDamage", at = @At(value = "HEAD"))
	private void checkFallDamage(double y, boolean onGround, BlockState state, BlockPos pos, CallbackInfo ci) {
		if (!BoatloadConfig.COMMON.boatFallDamage.get()) {
			this.lastYd = this.getDeltaMovement().y;
			if (!this.isPassenger()) {
				if (onGround) {
					this.resetFallDistance();
				} else if (!this.level().getFluidState(this.blockPosition().below()).is(FluidTags.WATER) && y < 0.0) {
					this.fallDistance -= (float) y;
				}
			}
		}
	}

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
