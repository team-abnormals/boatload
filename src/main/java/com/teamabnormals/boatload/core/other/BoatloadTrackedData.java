package com.teamabnormals.boatload.core.other;

import com.mojang.serialization.Codec;
import com.teamabnormals.blueprint.common.world.storage.tracking.TrackedData;
import com.teamabnormals.blueprint.common.world.storage.tracking.TrackedDataManager;
import com.teamabnormals.boatload.core.Boatload;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class BoatloadTrackedData {
	public static final TrackedData<ItemStack> CHEST = TrackedData.Builder.create(ItemStack.OPTIONAL_STREAM_CODEC, () -> new ItemStack(Items.CHEST)).enableSaving(ItemStack.OPTIONAL_CODEC.fieldOf("id").fieldOf("count").fieldOf("components")).build();
	public static final TrackedData<ItemStack> BANNER = TrackedData.Builder.create(ItemStack.OPTIONAL_STREAM_CODEC, () -> ItemStack.EMPTY).enableSaving(ItemStack.OPTIONAL_CODEC.fieldOf("id").fieldOf("count").fieldOf("components")).build();
	public static final TrackedData<ItemStack> CUSHION = TrackedData.Builder.create(ItemStack.OPTIONAL_STREAM_CODEC, () -> ItemStack.EMPTY).enableSaving(ItemStack.OPTIONAL_CODEC.fieldOf("id").fieldOf("count").fieldOf("components")).build();

	public static final TrackedData<DyeColor> TEXT_COLOR = TrackedData.Builder.create(DyeColor.STREAM_CODEC, () -> DyeColor.WHITE).enableSaving(DyeColor.CODEC.fieldOf("textColor")).build();
	public static final TrackedData<Boolean> HAS_GLOWING_TEXT = TrackedData.Builder.create(ByteBufCodecs.BOOL, () -> false).enableSaving(Codec.BOOL.fieldOf("Boolean")).build();

	public static void registerTrackedData() {
		TrackedDataManager.INSTANCE.registerData(Boatload.location("chest"), CHEST);
		TrackedDataManager.INSTANCE.registerData(Boatload.location("banner"), BANNER);
		TrackedDataManager.INSTANCE.registerData(Boatload.location("cushion"), CUSHION);

		TrackedDataManager.INSTANCE.registerData(Boatload.location("text_color"), TEXT_COLOR);
		TrackedDataManager.INSTANCE.registerData(Boatload.location("has_glowing_text"), HAS_GLOWING_TEXT);
	}
}