package com.teamabnormals.boatload.core.other.util;

import com.google.common.collect.Lists;
import com.teamabnormals.blueprint.client.renderer.HasBlueprintBoatType;
import com.teamabnormals.boatload.common.entity.vehicle.BoatloadBoat;
import com.teamabnormals.boatload.common.item.FurnaceBoatItem;
import com.teamabnormals.boatload.common.item.LargeBoatItem;
import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.neoforged.fml.ModList;

import java.util.List;
import java.util.stream.Collectors;

public class BoatloadUtil {

	public static List<Item> getItems() {
		List<Item> items = Lists.newArrayList();
		Boatload.REGISTRY_HELPER.getItemSubHelper().getDeferredRegister().getEntries().forEach(registryObject -> items.add(registryObject.get()));
		return items;
	}

	public static List<FurnaceBoatItem> getFurnaceBoats() {
		return (List<FurnaceBoatItem>) (List<?>) getItems().stream().filter(item -> item instanceof FurnaceBoatItem).collect(Collectors.toList());
	}

	public static List<LargeBoatItem> getLargeBoats() {
		return (List<LargeBoatItem>) (List<?>) getItems().stream().filter(item -> item instanceof LargeBoatItem).collect(Collectors.toList());
	}

	public static boolean isNetherBoat(Entity entity) {
		if (entity instanceof BoatloadBoat boat) {
			return boat.getBoatloadBoatType().fireproof();
		} else if (entity instanceof HasBlueprintBoatType boat) {
			return BoatloadBoatType.getType(boat.getBoatType().getName()).fireproof();
		}
		return false;
	}

	public static boolean isRaft(Entity entity) {
		if (entity instanceof BoatloadBoat boat) {
			return boat.getBoatloadBoatType().raft();
		} else if (entity instanceof HasBlueprintBoatType boat) {
			return boat.getBoatType().isRaft();
		} else if (entity instanceof Boat boat) {
			return boat.getVariant().isRaft();
		}
		return false;
	}

	public static boolean hasVanillaBackport() {
		return ModList.get().isLoaded("vanillabackport");
	}

	public static ResourceLocation getBoatLocation(Boat.Type type) {
		ResourceLocation loc = ResourceLocation.parse(type.getName());
		if (loc.getNamespace().equals("minecraft")) {
			return Boatload.location(type.getName());
		} else {
			return loc;
		}
	}
}
