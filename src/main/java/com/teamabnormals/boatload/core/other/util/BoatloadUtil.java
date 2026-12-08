package com.teamabnormals.boatload.core.other.util;

import com.google.common.collect.Lists;
import com.teamabnormals.blueprint.client.renderer.HasBlueprintBoatType;
import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.boatload.common.entity.vehicle.LargeBoat;
import com.teamabnormals.boatload.common.item.FurnaceBoatItem;
import com.teamabnormals.boatload.common.item.LargeBoatItem;
import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.BoatloadConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.HitResult;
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

	public static void playPlaceSound(Level level, HitResult result, Boat boat) {
		if (BoatloadConfig.COMMON.boatSounds.get()) {
			Boat.Type type = boat.getVariant();
			Block planks = type.getPlanks();
			boolean large = boat instanceof LargeBoat;
			level.playSound(null, boat.getX(), boat.getY(), boat.getZ(), planks.defaultBlockState().getSoundType(level, boat.blockPosition(), boat).getPlaceSound(), SoundSource.BLOCKS, 0.75F, large ? 0.3F : 0.6F);
			if (level.getFluidState(BlockPos.containing(result.getLocation())).is(Fluids.WATER)) {
				level.playSound(null, boat.getX(), boat.getY(), boat.getZ(), SoundEvents.GENERIC_SPLASH, SoundSource.BLOCKS, 0.1F, large ? 0.75F : 1.0F);
			}
		}
	}

	public static void playHitSound(Level level, Boat boat, boolean hitSound) {
		if (BoatloadConfig.COMMON.boatSounds.get()) {
			Boat.Type type = boat.getVariant();
			Block planks = type.getPlanks();
			boolean large = boat instanceof LargeBoat;
			SoundType soundType = planks.defaultBlockState().getSoundType(level, boat.blockPosition(), boat);
			level.playSound(null, boat.getX(), boat.getY(), boat.getZ(), hitSound ? soundType.getHitSound() : soundType.getBreakSound(), SoundSource.BLOCKS, hitSound ? 0.75F : 1.0F, large ? 0.3F : 0.6F);
		}
	}

	@SuppressWarnings("removal")
	public static void convertBoat(VehicleEntity from, VehicleEntity to) {
		Level level = from.level();
		IDataManager data = (IDataManager) from;

		if (from instanceof Boat fromBoat && to instanceof Boat toBoat) {
			toBoat.setVariant(fromBoat.getVariant());
		}
		if (from instanceof HasBlueprintBoatType fromBoat && to instanceof HasBlueprintBoatType toBoat) {
			toBoat.setBoatType(fromBoat.getBoatType());
		}

		to.moveTo(from.getX(), from.getY(), from.getZ(), from.getYRot(), from.getXRot());
		to.setYBodyRot(from.getYRot());
		to.setYHeadRot(from.getYRot());

		if (from.hasCustomName()) {
			to.setCustomName(from.getCustomName());
			to.setCustomNameVisible(from.isCustomNameVisible());
		}

		((IDataManager) to).setDataMap(data.getDataMap());
		from.discard();
		if (!level.isClientSide()) {
			level.addFreshEntity(to);
		}
	}

	public static ItemStack consumeAndCopy(ItemStack stack, Player player) {
		ItemStack copy = stack.copy();
		copy.setCount(1);
		stack.consume(1, player);
		return copy;
	}

	public static SoundType getSoundType(ItemStack stack, Level level, Entity entity) {
		if (stack.getItem() instanceof BlockItem blockItem) {
			return blockItem.getBlock().defaultBlockState().getSoundType(level, entity.blockPosition(), entity);
		}
		return null;
	}
}
