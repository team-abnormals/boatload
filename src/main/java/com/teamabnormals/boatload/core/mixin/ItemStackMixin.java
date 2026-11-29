package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.other.BoatloadItemTags;
import com.teamabnormals.boatload.core.other.ItemStackWrapper;
import com.teamabnormals.boatload.core.other.util.BoatloadChestUtil;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public class ItemStackMixin {

	@Inject(method = "getName", at = @At("RETURN"), cancellable = true)
	private void getName(ItemStack stack, CallbackInfoReturnable<Component> cir) {
		if (stack.is(BoatloadItemTags.VEHICLES_WITH_CHESTS) && BoatloadConfig.CLIENT.dynamicChestVehicleItemName.get()) {
			ItemStackWrapper chest = stack.get(BoatloadDataComponents.CHEST);
			if (chest != null) {
				if (stack.is(Items.CHEST_MINECART)) {
					cir.setReturnValue(BoatloadChestUtil.getDynamicChestBoatName(Items.MINECART, chest));
				} else {
					for (BoatloadBoatType type : BoatloadBoatType.values()) {
						if ((Object) this == type.chestBoat().get()) {
							cir.setReturnValue(BoatloadChestUtil.getDynamicChestBoatName(type.boat().get(), chest));
							return;
						}
					}
				}
			}
		}
	}
}
