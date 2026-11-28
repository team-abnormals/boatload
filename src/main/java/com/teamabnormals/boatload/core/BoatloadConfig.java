package com.teamabnormals.boatload.core;

import com.teamabnormals.blueprint.core.annotations.ConfigKey;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import org.apache.commons.lang3.tuple.Pair;

public class BoatloadConfig {

	public static class Common {
		@ConfigKey("furnace_boats")
		public final BooleanValue furnaceBoats;
		@ConfigKey("large_boats")
		public final BooleanValue largeBoats;

		public final BooleanValue bannerBoats;
		public final BooleanValue bannerDropsWhenBroken;

		public final BooleanValue variantChestVehicles;
		public final BooleanValue dynamicVariantChestVehicleRecipe;

		public Common(ModConfigSpec.Builder builder) {
			builder.push("items");
			this.furnaceBoats = builder.define("Furnace boats", true);
			this.largeBoats = builder.define("Large boats", true);
			builder.push("banner_boats");
			this.bannerBoats = builder.comment("If banners can be put on boats by right-clicking").define("Banner boats", true);
			this.bannerDropsWhenBroken = builder.comment("If a boat will drop its equipped banner when broken").comment("If false, the boat will retain the banner as an item and have it the next time it is placed").define("Banner drops when broken", false);
			builder.pop();
			builder.push("chest_vehicles");
			this.variantChestVehicles = builder.comment("If vehicles with chests will render the specific chest variant they were crafted with").define("Variant chest vehicles", true);
			this.dynamicVariantChestVehicleRecipe = builder.comment("If the recipe used to craft vehicles with chests will be determined dynamically", "This is only needed if vehicles with Ender or trapped chests are enabled").define("Dynamic variant chest vehicle recipe", false);
			builder.pop();
			builder.pop();
		}
	}

	public static class Client {
		public final BooleanValue showBannerInTooltip;
		public final BooleanValue showChestNameInTooltip;
		public final BooleanValue dynamicChestVehicleItemName;

		public Client(ModConfigSpec.Builder builder) {
			builder.push("items");
			this.showBannerInTooltip = builder.comment("If a boat item with a banner attached will show the banner info in the tooltip").define("Show banner in tooltip", true);
			builder.push("chest_vehicles");
			this.showChestNameInTooltip = builder.comment("If a vehicle with a chest will show the chest name in the tooltip").define("Show chest name in tooltip", false);
			this.dynamicChestVehicleItemName = builder.comment("If a vehicle with a chest will have a dynamic item name based on the chest", "(i.e. 'Spruce Boat with Acacia Chest'").define("Dynamic chest vehicle item name", true);
			builder.pop();
			builder.pop();
		}
	}

	public static final ModConfigSpec COMMON_SPEC;
	public static final Common COMMON;

	public static final ModConfigSpec CLIENT_SPEC;
	public static final Client CLIENT;

	static {
		Pair<Common, ModConfigSpec> commonSpecPair = new ModConfigSpec.Builder().configure(Common::new);
		COMMON_SPEC = commonSpecPair.getRight();
		COMMON = commonSpecPair.getLeft();

		Pair<Client, ModConfigSpec> clientSpecPair = new ModConfigSpec.Builder().configure(Client::new);
		CLIENT_SPEC = clientSpecPair.getRight();
		CLIENT = clientSpecPair.getLeft();
	}
}