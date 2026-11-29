package com.teamabnormals.boatload.core.data.client;

import com.mojang.datafixers.util.Either;
import com.teamabnormals.blueprint.client.renderer.texture.atlas.BlueprintPalettedPermutations;
import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.other.BoatloadMaterials;
import net.minecraft.client.renderer.texture.atlas.sources.DirectoryLister;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.SpriteSourceProvider;

import java.util.HashMap;
import java.util.List;
import java.util.concurrent.CompletableFuture;

public final class BoatloadSpriteSourceProvider extends SpriteSourceProvider {

	public BoatloadSpriteSourceProvider(PackOutput output, CompletableFuture<Provider> provider, ExistingFileHelper helper) {
		super(output, provider, Boatload.MOD_ID, helper);
	}

	public static final ResourceLocation COLOR_PALETTE_KEY = ResourceLocation.parse("entity/cushion/white_cushion");

	@Override
	protected void gather() {
		this.atlas(BoatloadMaterials.VEHICLE_CUSHION_ATLAS).addSource(boatCushionPermutations("entity/vehicle_cushion"));
		this.atlas(SpriteSourceProvider.BLOCKS_ATLAS).addSource(boatCushionPermutations("item/vehicle_cushion"));
	}

	public static BlueprintPalettedPermutations boatCushionPermutations(String dir) {
		return new BlueprintPalettedPermutations(Either.left(List.of(new DirectoryLister(dir, dir + "/"))), COLOR_PALETTE_KEY, getColorPermutations());
	}

	private static HashMap<String, ResourceLocation> getColorPermutations() {
		HashMap<String, ResourceLocation> permutations = new HashMap<>();
		for (DyeColor key : DyeColor.values()) {
			String name = key.getName();
			permutations.put(name, ResourceLocation.parse("entity/cushion/" + name + "_cushion"));
		}
		return permutations;
	}
}