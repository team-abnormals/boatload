package com.teamabnormals.boatload.core.api;

import com.google.common.collect.ImmutableList;
import com.teamabnormals.boatload.common.entity.vehicle.BoatloadBoat;
import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.other.BoatloadEnums;
import com.teamabnormals.boatload.core.registry.BoatloadItems;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.Boat.Type;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;
import java.util.Set;
import java.util.function.Supplier;

public record BoatloadBoatType(ResourceLocation registryName, Boat.Type baseType, Supplier<Item> planks, Supplier<Item> boat, Supplier<Item> chestBoat, Supplier<Item> furnaceBoat, Supplier<Item> largeBoat, boolean fireproof, boolean raft) {

	public BoatloadBoatType(ResourceLocation registryName, Supplier<Item> planks, Supplier<Item> boat, Supplier<Item> chestBoat, Supplier<Item> furnaceBoat, Supplier<Item> largeBoat, boolean fireproof, boolean raft) {
		this(registryName, null, planks, boat, chestBoat, furnaceBoat, largeBoat, fireproof, raft);
	}

	private static final Set<BoatloadBoatType> BOAT_TYPES = new ObjectArraySet<>();

	public static final BoatloadBoatType OAK = register(create(Boatload.location("oak"), Type.OAK, () -> Items.OAK_BOAT, () -> Items.OAK_CHEST_BOAT, () -> BoatloadItems.OAK_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_OAK_BOAT.get()));
	public static final BoatloadBoatType BIRCH = register(create(Boatload.location("birch"), Type.BIRCH, () -> Items.BIRCH_BOAT, () -> Items.BIRCH_CHEST_BOAT, () -> BoatloadItems.BIRCH_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_BIRCH_BOAT.get()));
	public static final BoatloadBoatType SPRUCE = register(create(Boatload.location("spruce"), Type.SPRUCE, () -> Items.SPRUCE_BOAT, () -> Items.SPRUCE_CHEST_BOAT, () -> BoatloadItems.SPRUCE_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_SPRUCE_BOAT.get()));
	public static final BoatloadBoatType JUNGLE = register(create(Boatload.location("jungle"), Type.JUNGLE, () -> Items.JUNGLE_BOAT, () -> Items.JUNGLE_CHEST_BOAT, () -> BoatloadItems.JUNGLE_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_JUNGLE_BOAT.get()));
	public static final BoatloadBoatType ACACIA = register(create(Boatload.location("acacia"), Type.ACACIA, () -> Items.ACACIA_BOAT, () -> Items.ACACIA_CHEST_BOAT, () -> BoatloadItems.ACACIA_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_ACACIA_BOAT.get()));
	public static final BoatloadBoatType DARK_OAK = register(create(Boatload.location("dark_oak"), Type.DARK_OAK, () -> Items.DARK_OAK_BOAT, () -> Items.DARK_OAK_CHEST_BOAT, () -> BoatloadItems.DARK_OAK_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_DARK_OAK_BOAT.get()));
	public static final BoatloadBoatType MANGROVE = register(create(Boatload.location("mangrove"), Type.MANGROVE, () -> Items.MANGROVE_BOAT, () -> Items.MANGROVE_CHEST_BOAT, () -> BoatloadItems.MANGROVE_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_MANGROVE_BOAT.get()));
	public static final BoatloadBoatType CHERRY = register(create(Boatload.location("cherry"), Type.CHERRY, () -> Items.CHERRY_BOAT, () -> Items.CHERRY_CHEST_BOAT, () -> BoatloadItems.CHERRY_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_CHERRY_BOAT.get()));
	public static final BoatloadBoatType BAMBOO = register(create(Boatload.location("bamboo"), Type.BAMBOO, () -> Items.BAMBOO_RAFT, () -> Items.BAMBOO_CHEST_RAFT, () -> BoatloadItems.BAMBOO_FURNACE_RAFT.get(), () -> BoatloadItems.WIDE_BAMBOO_RAFT.get()));
	public static final BoatloadBoatType CRIMSON = register(create(Boatload.location("crimson"), BoatloadEnums.CRIMSON_BOAT_TYPE.getValue(), () -> BoatloadItems.CRIMSON_BOAT.get(), () -> BoatloadItems.CRIMSON_CHEST_BOAT.get(), () -> BoatloadItems.CRIMSON_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_CRIMSON_BOAT.get(), true));
	public static final BoatloadBoatType WARPED = register(create(Boatload.location("warped"), BoatloadEnums.WARPED_BOAT_TYPE.getValue(), () -> BoatloadItems.WARPED_BOAT.get(), () -> BoatloadItems.WARPED_CHEST_BOAT.get(), () -> BoatloadItems.WARPED_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_WARPED_BOAT.get(), true));

	public static BoatloadBoatType create(ResourceLocation registryName, Boat.Type baseType, Supplier<Item> boat, Supplier<Item> chestBoat, Supplier<Item> furnaceBoat, Supplier<Item> largeBoat) {
		return create(registryName, baseType, boat, chestBoat, furnaceBoat, largeBoat, false);
	}

	public static BoatloadBoatType create(ResourceLocation registryName, Boat.Type baseType, Supplier<Item> boat, Supplier<Item> chestBoat, Supplier<Item> furnaceBoat, Supplier<Item> largeBoat, boolean fireproof) {
		return new BoatloadBoatType(registryName, baseType, () -> Item.byBlock(baseType.getPlanks()), boat, chestBoat, furnaceBoat, largeBoat, fireproof, baseType.isRaft());
	}

	@Deprecated(forRemoval = true) // Use the version that provides a Boat.Type
	public static BoatloadBoatType create(ResourceLocation registryName, Supplier<Item> planks, Supplier<Item> boat, Supplier<Item> chestBoat, Supplier<Item> furnaceBoat, Supplier<Item> largeBoat, boolean fireproof, boolean raft) {
		return new BoatloadBoatType(registryName, planks, boat, chestBoat, furnaceBoat, largeBoat, fireproof, raft);
	}

	@Deprecated(forRemoval = true) // Use the version that provides a Boat.Type
	public static BoatloadBoatType create(ResourceLocation registryName, Supplier<Item> planks, Supplier<Item> boat, Supplier<Item> chestBoat, Supplier<Item> furnaceBoat, Supplier<Item> largeBoat) {
		return create(registryName, planks, boat, chestBoat, furnaceBoat, largeBoat, false, false);
	}

	public static synchronized BoatloadBoatType register(BoatloadBoatType type) {
		BOAT_TYPES.add(type);
		return type;
	}

	public static ImmutableList<BoatloadBoatType> values() {
		return ImmutableList.copyOf(BOAT_TYPES);
	}

	public static BoatloadBoatType getType(ResourceLocation name) {
		for (BoatloadBoatType type : values()) {
			if (type.registryName().equals(name)) return type;
		}
		return OAK;
	}

	@Nullable
	public static BoatloadBoatType getTypeFromBoat(Boat boatEntity) {
		return getTypeFromAnyItem(boatEntity.getDropItem());
	}

	@Nullable
	public static BoatloadBoatType getTypeFromAnyItem(Item boat) {
		for (BoatloadBoatType type : values()) {
			if (boat == type.boat().get() || boat == type.chestBoat().get() || boat == type.furnaceBoat().get() || boat == type.largeBoat().get()) {
				return type;
			}
		}
		return null;
	}

	@Nullable
	public static BoatloadBoatType getTypeFromBoatItem(Item boat) {
		for (BoatloadBoatType type : values()) {
			if (boat == type.boat().get()) {
				return type;
			}
		}
		return null;
	}

	@Nullable
	public static BoatloadBoatType getTypeFromBaseType(Boat.Type vanillaType) {
		for (BoatloadBoatType type : values()) {
			if (vanillaType == type.baseType()) {
				return type;
			}
		}
		return null;
	}

	@Nullable
	public static Item getBaseBoat(Item boat) {
		BoatloadBoatType type = getTypeFromAnyItem(boat);
		if (type == null) {
			return type.boat().get();
		}
		return null;
	}
}