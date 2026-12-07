package com.teamabnormals.boatload.core.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.ItemStackWrapper;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(VehicleEntity.class)
public abstract class VehicleEntityMixin extends Entity {

	@Shadow
	abstract boolean shouldSourceDestroy(DamageSource source);

	@Shadow
	public abstract float getDamage();

	public VehicleEntityMixin(EntityType<?> entityTypeIn, Level worldIn) {
		super(entityTypeIn, worldIn);
	}

	@Inject(method = "hurt", at = @At("RETURN"))
	private void hurtDiscard(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof Boat boat && cir.getReturnValue() && this.level() instanceof ServerLevel level) {
			Boat.Type type = boat.getVariant();
			Block planks = type.getPlanks();
			SoundType soundType = planks.defaultBlockState().getSoundType(level, boat.blockPosition(), boat);
			boolean isCreativePlayer = source.getEntity() instanceof Player player && player.getAbilities().instabuild;
			boolean hitSound = !isCreativePlayer && this.getDamage() <= 40.0F && !this.shouldSourceDestroy(source);
			level.playSound(null, boat.getX(), boat.getY(), boat.getZ(), hitSound ? soundType.getHitSound() : soundType.getBreakSound(), SoundSource.BLOCKS, hitSound ? 0.25F : 0.5F, 0.8F);
		}
	}

	@Inject(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/vehicle/VehicleEntity;destroy(Lnet/minecraft/world/damagesource/DamageSource;)V"))
	private void hurtDestroy(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
		if ((Object) this instanceof Boat boat) {
			Boat.Type type = boat.getVariant();
			Block planks = type.getPlanks();

			this.level().playSound(null, boat.getX(), boat.getY(), boat.getZ(), planks.defaultBlockState().getSoundType(this.level(), boat.blockPosition(), boat).getBreakSound(), SoundSource.BLOCKS, 0.5F, 0.8F);
		}
	}


	@Inject(method = "destroy(Lnet/minecraft/world/item/Item;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;set(Lnet/minecraft/core/component/DataComponentType;Ljava/lang/Object;)Ljava/lang/Object;", shift = At.Shift.AFTER))
	private void addExtraComponents(Item dropItem, CallbackInfo ci, @Local ItemStack stack) {
		IDataManager data = (IDataManager) this;

		if (this.hasCustomName() && BoatloadConfig.COMMON.vehicleNaming.get()) {
			stack.set(BoatloadDataComponents.TEXT_COLOR, data.getValue(BoatloadTrackedData.TEXT_COLOR));
			stack.set(BoatloadDataComponents.HAS_GLOWING_TEXT, data.getValue(BoatloadTrackedData.HAS_GLOWING_TEXT));
		}

		if (BoatloadConfig.COMMON.variantChestVehicles.get()) {
			ItemStack chest = data.getValue(BoatloadTrackedData.CHEST);
			if (!chest.isEmpty()) {
				stack.set(BoatloadDataComponents.CHEST.get(), new ItemStackWrapper(chest));
			}
		}

		ItemStack banner = data.getValue(BoatloadTrackedData.BANNER);
		if (!banner.isEmpty()) {
			if (BoatloadConfig.COMMON.bannerDropsWhenBroken.get()) {
				this.spawnAtLocation(banner.copy());
			} else {
				stack.set(BoatloadDataComponents.BANNER.get(), new ItemStackWrapper(banner));
			}
		}

		ItemStack cushion = data.getValue(BoatloadTrackedData.CUSHION);
		if (!cushion.isEmpty()) {
			if (BoatloadConfig.COMMON.vehicleCushionsDropWhenBroken.get()) {
				this.spawnAtLocation(cushion.copy());
			} else {
				stack.set(BoatloadDataComponents.CUSHION.get(), new ItemStackWrapper(cushion));
			}
		}
	}
}