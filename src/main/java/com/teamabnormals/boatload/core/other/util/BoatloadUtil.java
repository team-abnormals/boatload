package com.teamabnormals.boatload.core.other.util;

import com.google.common.collect.Lists;
import com.teamabnormals.blueprint.client.renderer.HasBlueprintBoatType;
import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.boatload.common.entity.vehicle.BoatloadBoat;
import com.teamabnormals.boatload.common.item.FurnaceBoatItem;
import com.teamabnormals.boatload.common.item.LargeBoatItem;
import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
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

	@SuppressWarnings("removal")
	public static void convertBoat(Boat oldBoat, Boat newBoat) {
		Level level = oldBoat.level();
		IDataManager data = (IDataManager) oldBoat;

		newBoat.setVariant(oldBoat.getVariant());
		if (oldBoat instanceof HasBlueprintBoatType oldBPBoat && newBoat instanceof HasBlueprintBoatType newBPBoat) {
			newBPBoat.setBoatType(oldBPBoat.getBoatType());
		}

		if (newBoat instanceof BoatloadBoat newBLBoat) {
			BoatloadBoatType boatloadBoatType;
			if (oldBoat instanceof BoatloadBoat oldBLBoat) {
				boatloadBoatType = oldBLBoat.getBoatloadBoatType();
			} else {
				boatloadBoatType = BoatloadBoatType.getTypeFromBaseType(oldBoat.getVariant());
			}

			if (boatloadBoatType == null) {
				boatloadBoatType = BoatloadBoatType.getTypeFromItem(oldBoat.getDropItem());
			}

			if (boatloadBoatType != null) {
				newBLBoat.setBoatloadBoatType(boatloadBoatType);
			}
		}

		newBoat.moveTo(oldBoat.getX(), oldBoat.getY(), oldBoat.getZ(), oldBoat.getYRot(), oldBoat.getXRot());
		newBoat.setYBodyRot(oldBoat.getYRot());
		newBoat.setYHeadRot(oldBoat.getYRot());

		if (oldBoat.hasCustomName()) {
			newBoat.setCustomName(oldBoat.getCustomName());
			newBoat.setCustomNameVisible(oldBoat.isCustomNameVisible());
		}

		((IDataManager) newBoat).setDataMap(data.getDataMap());
		oldBoat.discard();
		if (!level.isClientSide()) {
			level.addFreshEntity(newBoat);
		}
	}
}
