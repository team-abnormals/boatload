package com.teamabnormals.boatload.core.data.server;

import com.teamabnormals.blueprint.core.other.tags.BlueprintItemTags;
import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.other.BoatloadItemTags;
import com.teamabnormals.boatload.core.other.util.BoatloadUtil;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

import static com.teamabnormals.boatload.core.registry.BoatloadItems.*;

public class BoatloadItemTagsProvider extends ItemTagsProvider {

	public BoatloadItemTagsProvider(PackOutput output, CompletableFuture<Provider> lookupProvider, CompletableFuture<TagLookup<Block>> tagLookup, ExistingFileHelper fileHelper) {
		super(output, lookupProvider, tagLookup, Boatload.MOD_ID, fileHelper);
	}

	@Override
	protected void addTags(HolderLookup.Provider provider) {
		this.tag(ItemTags.NON_FLAMMABLE_WOOD).addTag(BlueprintItemTags.FURNACE_BOATS).add(CRIMSON_BOAT.get(), CRIMSON_CHEST_BOAT.get(), CRIMSON_FURNACE_BOAT.get(), LARGE_CRIMSON_BOAT.get(), WARPED_BOAT.get(), WARPED_CHEST_BOAT.get(), WARPED_FURNACE_BOAT.get(), LARGE_WARPED_BOAT.get());
		this.tag(ItemTags.BOATS).add(CRIMSON_BOAT.get(), WARPED_BOAT.get()).addTag(BlueprintItemTags.FURNACE_BOATS).addTag(BlueprintItemTags.LARGE_BOATS);
		this.tag(ItemTags.CHEST_BOATS).add(CRIMSON_CHEST_BOAT.get(), WARPED_CHEST_BOAT.get());

		this.tag(BoatloadItemTags.COPPER_CHESTS);
		this.tag(BoatloadItemTags.BASE_CHESTS_ALLOWED_IN_VEHICLES).addTag(Tags.Items.CHESTS_WOODEN).remove(Tags.Items.CHESTS_TRAPPED).addTag(BoatloadItemTags.COPPER_CHESTS);
		this.tag(BoatloadItemTags.ADDITIONAL_CHESTS_ALLOWED_IN_VEHICLES).add(Items.ENDER_CHEST);
		this.tag(BoatloadItemTags.CHESTS_ALLOWED_IN_VEHICLES).addTag(BoatloadItemTags.BASE_CHESTS_ALLOWED_IN_VEHICLES).addTag(BoatloadItemTags.ADDITIONAL_CHESTS_ALLOWED_IN_VEHICLES);
		this.tag(BoatloadItemTags.VEHICLES_WITH_CHESTS).addTag(ItemTags.CHEST_BOATS).add(Items.CHEST_MINECART);

		BoatloadUtil.getFurnaceBoats().forEach(boat -> this.tag(BlueprintItemTags.FURNACE_BOATS).add(boat));
		BoatloadUtil.getLargeBoats().forEach(boat -> this.tag(BlueprintItemTags.LARGE_BOATS).add(boat));
	}
}