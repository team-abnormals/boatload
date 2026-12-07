package com.teamabnormals.boatload.core.registry.helper;

import com.teamabnormals.blueprint.core.util.registry.ItemSubRegistryHelper;
import com.teamabnormals.blueprint.core.util.registry.RegistryHelper;
import com.teamabnormals.boatload.common.item.FurnaceBoatItem;
import com.teamabnormals.boatload.common.item.LargeBoatItem;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

public class BoatloadItemSubRegistryHelper extends ItemSubRegistryHelper {

	public BoatloadItemSubRegistryHelper(RegistryHelper parent) {
		super(parent);
	}

	public DeferredItem<Item> createFurnaceBoat(String name, BoatloadBoatType type) {
		return this.deferredRegister.register(name, () -> new FurnaceBoatItem(type));
	}

	public DeferredItem<Item> createFurnaceBoat(BoatloadBoatType type) {
		return this.createFurnaceBoat(type.registryName().getPath() + "_furnace_boat", type);
	}

	public DeferredItem<Item> createLargeBoat(String name, BoatloadBoatType type) {
		return this.deferredRegister.register(name, () -> new LargeBoatItem(type));
	}

	public DeferredItem<Item> createLargeBoat(BoatloadBoatType type) {
		return this.createLargeBoat("large_" + type.registryName().getPath() + "_boat", type);
	}
}