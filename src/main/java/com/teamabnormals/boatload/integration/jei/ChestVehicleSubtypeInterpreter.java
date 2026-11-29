package com.teamabnormals.boatload.integration.jei;

import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.other.BoatloadItemTags;
import com.teamabnormals.boatload.core.other.ItemStackWrapper;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class ChestVehicleSubtypeInterpreter implements ISubtypeInterpreter<ItemStack> {
	public static final ChestVehicleSubtypeInterpreter INSTANCE = new ChestVehicleSubtypeInterpreter();

	private ChestVehicleSubtypeInterpreter() {

	}

	@Override
	public @Nullable Object getSubtypeData(ItemStack stack, UidContext context) {
		if (!BoatloadConfig.COMMON.additionalChestVehicles.get())
			return null;

		ItemStackWrapper wrapper = stack.get(BoatloadDataComponents.CHEST);
		if (wrapper != null) {
			ItemStack chest = wrapper.getItem();
			if (chest.is(BoatloadItemTags.ADDITIONAL_CHESTS_ALLOWED_IN_VEHICLES)) {
				return chest.getItemHolder().getKey().location().toString();
			}
		}
		return null;
	}

	@Override
	public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
		if (!BoatloadConfig.COMMON.additionalChestVehicles.get())
			return "";

		if (stack.has(BoatloadDataComponents.CHEST)) {
			ItemStack chest = stack.get(BoatloadDataComponents.CHEST).getItem();
			if (chest.is(BoatloadItemTags.ADDITIONAL_CHESTS_ALLOWED_IN_VEHICLES)) {
				return chest.getItemHolder().getKey().location().toString();
			}
		}
		return "";
	}
}