package com.teamabnormals.boatload.core.api;

import com.google.common.collect.ImmutableList;
import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.registry.BoatloadItems;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import javax.annotation.Nullable;
import java.util.Set;
import java.util.function.Supplier;

public record BoatloadBoatType(ResourceLocation registryName, Supplier<Item> planks, Supplier<Item> boat, Supplier<Item> chestBoat, Supplier<Item> furnaceBoat, Supplier<Item> largeBoat, boolean fireproof, boolean raft) {
	private static final Set<BoatloadBoatType> BOAT_TYPES = new ObjectArraySet<>();

	public static final BoatloadBoatType OAK = register(create(Boatload.location("oak"), () -> Items.OAK_PLANKS, () -> Items.OAK_BOAT, () -> Items.OAK_CHEST_BOAT, () -> BoatloadItems.OAK_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_OAK_BOAT.get()));
	public static final BoatloadBoatType BIRCH = register(create(Boatload.location("birch"), () -> Items.BIRCH_PLANKS, () -> Items.BIRCH_BOAT, () -> Items.BIRCH_CHEST_BOAT, () -> BoatloadItems.BIRCH_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_BIRCH_BOAT.get()));
	public static final BoatloadBoatType SPRUCE = register(create(Boatload.location("spruce"), () -> Items.SPRUCE_PLANKS, () -> Items.SPRUCE_BOAT, () -> Items.SPRUCE_CHEST_BOAT, () -> BoatloadItems.SPRUCE_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_SPRUCE_BOAT.get()));
	public static final BoatloadBoatType JUNGLE = register(create(Boatload.location("jungle"), () -> Items.JUNGLE_PLANKS, () -> Items.JUNGLE_BOAT, () -> Items.JUNGLE_CHEST_BOAT, () -> BoatloadItems.JUNGLE_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_JUNGLE_BOAT.get()));
	public static final BoatloadBoatType ACACIA = register(create(Boatload.location("acacia"), () -> Items.ACACIA_PLANKS, () -> Items.ACACIA_BOAT, () -> Items.ACACIA_CHEST_BOAT, () -> BoatloadItems.ACACIA_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_ACACIA_BOAT.get()));
	public static final BoatloadBoatType DARK_OAK = register(create(Boatload.location("dark_oak"), () -> Items.DARK_OAK_PLANKS, () -> Items.DARK_OAK_BOAT, () -> Items.DARK_OAK_CHEST_BOAT, () -> BoatloadItems.DARK_OAK_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_DARK_OAK_BOAT.get()));
	public static final BoatloadBoatType MANGROVE = register(create(Boatload.location("mangrove"), () -> Items.MANGROVE_PLANKS, () -> Items.MANGROVE_BOAT, () -> Items.MANGROVE_CHEST_BOAT, () -> BoatloadItems.MANGROVE_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_MANGROVE_BOAT.get()));
	public static final BoatloadBoatType CHERRY = register(create(Boatload.location("cherry"), () -> Items.CHERRY_PLANKS, () -> Items.CHERRY_BOAT, () -> Items.CHERRY_CHEST_BOAT, () -> BoatloadItems.CHERRY_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_CHERRY_BOAT.get()));
	public static final BoatloadBoatType BAMBOO = register(create(Boatload.location("bamboo"), () -> Items.BAMBOO_PLANKS, () -> Items.BAMBOO_RAFT, () -> Items.BAMBOO_CHEST_RAFT, () -> BoatloadItems.BAMBOO_FURNACE_RAFT.get(), () -> BoatloadItems.WIDE_BAMBOO_RAFT.get(), false, true));
	public static final BoatloadBoatType CRIMSON = register(create(Boatload.location("crimson"), () -> Items.CRIMSON_PLANKS, () -> BoatloadItems.CRIMSON_BOAT.get(), () -> BoatloadItems.CRIMSON_CHEST_BOAT.get(), () -> BoatloadItems.CRIMSON_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_CRIMSON_BOAT.get(), true, false));
	public static final BoatloadBoatType WARPED = register(create(Boatload.location("warped"), () -> Items.WARPED_PLANKS, () -> BoatloadItems.WARPED_BOAT.get(), () -> BoatloadItems.WARPED_CHEST_BOAT.get(), () -> BoatloadItems.WARPED_FURNACE_BOAT.get(), () -> BoatloadItems.LARGE_WARPED_BOAT.get(), true, false));

	public static BoatloadBoatType create(ResourceLocation registryName, Supplier<Item> planks, Supplier<Item> boat, Supplier<Item> chestBoat, Supplier<Item> furnaceBoat, Supplier<Item> largeBoat, boolean fireproof, boolean raft) {
		return new BoatloadBoatType(registryName, planks, boat, chestBoat, furnaceBoat, largeBoat, fireproof, raft);
	}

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
	public static BoatloadBoatType getTypeFromBoat(Item boat) {
		for (BoatloadBoatType type : values()) {
			if (boat == type.boat().get() || boat == type.chestBoat().get() || boat == type.furnaceBoat().get() || boat == type.largeBoat().get()) {
				return type;
			}
		}
		return null;
	}

}