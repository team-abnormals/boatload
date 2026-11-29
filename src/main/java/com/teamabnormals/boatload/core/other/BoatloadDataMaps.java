package com.teamabnormals.boatload.core.other;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.teamabnormals.boatload.core.Boatload;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

@EventBusSubscriber(modid = Boatload.MOD_ID)
public class BoatloadDataMaps {
	public static final DataMapType<Item, VehicleCushion> VEHICLE_CUSHIONS = DataMapType.builder(Boatload.location("vehicle_cushions"), Registries.ITEM, VehicleCushion.CODEC).synced(VehicleCushion.CODEC, false).build();

	@SubscribeEvent
	public static void registerDataMaps(RegisterDataMapTypesEvent event) {
		event.register(VEHICLE_CUSHIONS);
	}

	public record VehicleCushion(String name) {
		public static final Codec<VehicleCushion> CODEC = RecordCodecBuilder.create(in -> in.group(
				Codec.STRING.fieldOf("name").forGetter(VehicleCushion::name)
		).apply(in, VehicleCushion::new));
	}
}
