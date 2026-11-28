package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Boat.class)
public abstract class BoatMixin extends Entity {

	public BoatMixin(EntityType<?> entityTypeIn, Level worldIn) {
		super(entityTypeIn, worldIn);
	}

	public ItemStack getBanner() {
		return ((IDataManager) this).getValue(BoatloadTrackedData.BANNER);
	}

	public void setBanner(ItemStack itemStack) {
		((IDataManager) this).setValue(BoatloadTrackedData.BANNER, itemStack);
	}

	@Inject(method = "interact", at = @At("HEAD"), cancellable = true)
	private void addBannerInteraction(Player player, InteractionHand hand, CallbackInfoReturnable<InteractionResult> info) {
		ItemStack itemstack = player.getItemInHand(hand);

		if (this.getBanner().isEmpty() && itemstack.getItem() instanceof BannerItem && BoatloadConfig.COMMON.bannerBoats.get()) {
			ItemStack itemstack1 = itemstack.copy();
			itemstack1.setCount(1);
			if (!player.getAbilities().instabuild) {
				player.getItemInHand(hand).shrink(1);
			}

			this.setBanner(itemstack1);
			info.setReturnValue(InteractionResult.sidedSuccess(this.level().isClientSide()));
		}
	}
}