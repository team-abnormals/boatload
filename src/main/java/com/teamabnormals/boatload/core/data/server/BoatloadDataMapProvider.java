package com.teamabnormals.boatload.core.data.server;

import com.teamabnormals.boatload.core.other.BoatloadDataMaps;
import com.teamabnormals.boatload.core.other.BoatloadDataMaps.VehicleCushion;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.conditions.ModLoadedCondition;
import net.neoforged.neoforge.common.conditions.NotCondition;
import net.neoforged.neoforge.common.data.DataMapProvider;

import java.util.Arrays;
import java.util.concurrent.CompletableFuture;

public class BoatloadDataMapProvider extends DataMapProvider {
	public static final ModLoadedCondition VANILLA_BACKPORT_LOADED = new ModLoadedCondition("vanillabackport");
	public static final NotCondition VANILLA_BACKPORT_NOT_LOADED = new NotCondition(VANILLA_BACKPORT_LOADED);

	public BoatloadDataMapProvider(PackOutput output, CompletableFuture<Provider> provider) {
		super(output, provider);
	}

	@Override
	protected void gather(Provider provider) {
		Builder<VehicleCushion, Item> builder = this.builder(BoatloadDataMaps.VEHICLE_CUSHIONS);
		Arrays.stream(DyeColor.values()).map(DyeColor::getName).forEach(color -> {
			builder.add(ResourceLocation.parse(color + "_carpet"), new VehicleCushion(color), false, VANILLA_BACKPORT_NOT_LOADED);
			builder.add(ResourceLocation.parse(color + "_cushion"), new VehicleCushion(color), false, VANILLA_BACKPORT_LOADED);
		});
	}
}