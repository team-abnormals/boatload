package com.teamabnormals.boatload.core.other;

import com.teamabnormals.blueprint.core.util.TagUtil;
import com.teamabnormals.boatload.core.Boatload;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class BoatloadItemTags {
	public static final TagKey<Item> COPPER_CHESTS = TagUtil.itemTag("minecraft", "copper_chests");
	public static final TagKey<Item> BASE_CHESTS_ALLOWED_IN_VEHICLES = TagUtil.itemTag("c", "chests/allowed_in_vehicles");
	public static final TagKey<Item> CHESTS_ALLOWED_IN_VEHICLES = itemTag("chests_allowed_in_vehicles");
	public static final TagKey<Item> ADDITIONAL_CHESTS_ALLOWED_IN_VEHICLES = itemTag("additional_chests_allowed_in_vehicles");
	public static final TagKey<Item> VEHICLES_WITH_CHESTS = itemTag("vehicles_with_chests");

	private static TagKey<Item> itemTag(String name) {
		return TagUtil.itemTag(Boatload.MOD_ID, name);
	}
}
