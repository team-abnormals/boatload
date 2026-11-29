package com.teamabnormals.boatload.core.other;

import com.teamabnormals.boatload.core.Boatload;
import net.minecraft.client.resources.model.Material;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;

import java.util.HashMap;
import java.util.Map;

public class BoatloadMaterials {
	public static final ResourceLocation VEHICLE_CUSHION_ATLAS = Boatload.location("vehicle_cushion");
	public static final ResourceLocation VEHICLE_CUSHION_SHEET = Boatload.location("textures/atlas/vehicle_cushion.png");

	public static Map<ResourceLocation, Material> VEHICLE_CUSHION_MATERIALS = new HashMap<>();

	public static Material getBoatCushionMaterial(DyeColor color) {
		ResourceLocation location = Boatload.location("boat_" + color.getName());
		return VEHICLE_CUSHION_MATERIALS.computeIfAbsent(location, key -> createBoatCushionMaterial(location));
	}

	public static Material getChestBoatCushionMaterial(DyeColor color) {
		ResourceLocation location = Boatload.location("chest_boat_" + color.getName());
		return VEHICLE_CUSHION_MATERIALS.computeIfAbsent(location, key -> createBoatCushionMaterial(location));
	}

	public static Material getLargeBoatCushionMaterial(DyeColor color) {
		ResourceLocation location = Boatload.location("large_boat_" + color.getName());
		return VEHICLE_CUSHION_MATERIALS.computeIfAbsent(location, key -> createBoatCushionMaterial(location));
	}

	private static Material createBoatCushionMaterial(ResourceLocation assetId) {
		return new Material(VEHICLE_CUSHION_SHEET, assetId.withPrefix("entity/vehicle_cushion/"));
	}
}