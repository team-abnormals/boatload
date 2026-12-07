package com.teamabnormals.boatload.client.renderer.entity;

import com.google.common.collect.ImmutableMap;
import com.mojang.datafixers.util.Pair;
import com.teamabnormals.boatload.client.model.FurnaceBoatModel;
import com.teamabnormals.boatload.client.model.FurnaceRaftModel;
import com.teamabnormals.boatload.client.model.LargeBoatModel;
import com.teamabnormals.boatload.client.model.WideRaftModel;
import com.teamabnormals.boatload.common.entity.vehicle.BoatloadBoat;
import com.teamabnormals.boatload.common.entity.vehicle.FurnaceBoat;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.other.BoatloadModelLayers;
import com.teamabnormals.boatload.core.other.util.BoatloadUtil;
import net.minecraft.client.model.ListModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.Boat.Type;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

import java.util.Arrays;
import java.util.Map;

@OnlyIn(Dist.CLIENT)
public class BoatloadBoatRenderer extends BoatRenderer {
	private final Map<Boat.Type, Pair<ResourceLocation, ListModel<Boat>>> boatResources;
	private final Map<Boat.Type, Pair<ResourceLocation, ListModel<Boat>>> furnaceBoatOnResources;

	public BoatloadBoatRenderer(EntityRendererProvider.Context context, boolean furnaceBoat) {
		super(context, false);
		this.boatResources = Arrays.stream(Boat.Type.values()).collect(ImmutableMap.toImmutableMap(type -> type, type -> Pair.of(getTextureLocation(type, furnaceBoat, false), this.createBoatModel(context, type, furnaceBoat))));
		this.furnaceBoatOnResources = Arrays.stream(Boat.Type.values()).collect(ImmutableMap.toImmutableMap(type -> type, type -> Pair.of(getTextureLocation(type, furnaceBoat, true), this.createBoatModel(context, type, furnaceBoat))));
	}

	private ListModel<Boat> createBoatModel(EntityRendererProvider.Context context, Boat.Type boatType, boolean furnaceBoat) {
		ModelPart model = context.bakeLayer(furnaceBoat ? BoatloadModelLayers.createFurnaceBoatModelName(boatType) : BoatloadModelLayers.createLargeBoatModelName(boatType));
		if (boatType.isRaft()) {
			return furnaceBoat ? new FurnaceRaftModel(model) : new WideRaftModel(model);
		} else {
			return furnaceBoat ? new FurnaceBoatModel(model) : new LargeBoatModel(model);
		}
	}

	private static ResourceLocation getTextureLocation(Boat.Type type, boolean furnaceBoat, boolean on) {
		return BoatloadUtil.getBoatLocation(type).withPrefix("textures/entity/" + (furnaceBoat ? "furnace_boat/" : "large_boat/")).withSuffix(furnaceBoat && on ? "_on.png" : ".png");
	}

	@Override
	public Pair<ResourceLocation, ListModel<Boat>> getModelWithLocation(Boat boat) {
		if (boat instanceof FurnaceBoat furnaceBoat && furnaceBoat.getBurnTime() > 0) {
			return this.furnaceBoatOnResources.get(furnaceBoat.getVariant());
		}
		return this.boatResources.get(boat.getVariant());
	}
}
