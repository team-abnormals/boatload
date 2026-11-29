package com.teamabnormals.boatload.core.data.server;

import com.teamabnormals.boatload.core.other.BoatloadDataMaps;
import com.teamabnormals.boatload.core.other.BoatloadDataMaps.VehicleCushion;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.WoolCarpetBlock;
import net.neoforged.neoforge.common.data.DataMapProvider;

import java.util.concurrent.CompletableFuture;

public class BoatloadDataMapProvider extends DataMapProvider {

	public BoatloadDataMapProvider(PackOutput output, CompletableFuture<Provider> provider) {
		super(output, provider);
	}

	@Override
	protected void gather(Provider provider) {
		Builder<VehicleCushion, Item> builder = this.builder(BoatloadDataMaps.VEHICLE_CUSHIONS);
		BuiltInRegistries.BLOCK.stream().filter(block -> block instanceof WoolCarpetBlock).forEach(block -> {
			builder.add(block.asItem().builtInRegistryHolder(), new VehicleCushion(((WoolCarpetBlock) block).getColor().getName()), false);
		});
	}
}