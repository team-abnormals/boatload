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

		public final BooleanValue boatFallDamage;
		public final BooleanValue boatSounds;
		public final BooleanValue placeItemsInVehicles;
		public final BooleanValue removeItemsFromVehicles;

		public final BooleanValue bannerBoats;
		public final BooleanValue bannerBoatCraftingRecipe;
		public final BooleanValue bannerDropsWhenBroken;

		public final BooleanValue variantChestVehicles;
		public final BooleanValue additionalChestVehicles;
		public final BooleanValue additionalChestVehiclesInCreative;

		public final BooleanValue vehicleNaming;
		public final BooleanValue dynamicChestVehicleItemName;

		public final BooleanValue vehicleCushions;
		public final BooleanValue vehicleCushionCraftingRecipe;
		public final BooleanValue vehicleCushionsDropWhenBroken;
		public final BooleanValue vehicleCushionsPreventRiders;

		public Common(ModConfigSpec.Builder builder) {
			builder.push("items");
			builder.push("boats");
			this.furnaceBoats = builder.define("Furnace boats", true);
			this.largeBoats = builder.define("Large boats", true);
			this.boatFallDamage = builder.comment("If rarely, when boats fall, they break into planks and sticks (vanilla feature, removed in 1.21.1)").define("Boat fall damage", false);
			this.boatSounds = builder.comment("If Boats should have place, hit, and break sounds", "These sounds are taken from their plank's sounds").define("Boat sounds", true);
			builder.push("banners");
			this.bannerBoats = builder.comment("If banners can be put on boats by right-clicking to look like a sail").define("Banner boats", true);
			this.bannerBoatCraftingRecipe = builder.comment("If banners can be put on boats in the crafting table").define("Banner boat crafting recipe", true);
			this.bannerDropsWhenBroken = builder.comment("If a boat will drop its equipped banner when broken", "If false, the boat will retain the banner as an item and have it the next time it is placed").define("Boat banners drop when broken", false);
			builder.pop();
			builder.pop();
			builder.push("vehicles").comment("In this context, 'vehicle' refers to both boats and minecarts, not just boats");
			this.vehicleNaming = builder.comment("If named vehicles will display their name on either side of their model", "The text can also be dyed with dyes and made to glow with glow ink").define("Vehicle naming", true);
			this.dynamicChestVehicleItemName = builder.comment("If a vehicle item with a chest will have a dynamic item name based on the chest", "(i.e. 'Spruce Boat with Acacia Chest'", "This will likely not work properly for many languages").define("Dynamic chest vehicle item name", true);
			builder.push("chests");
			this.variantChestVehicles = builder.comment("If vehicles with chests will render the specific chest variant they were crafted with").define("Variant chest vehicles", true);
			this.additionalChestVehicles = builder.comment("If additional non-wooden chests can be put in vehicles", "Anything in #boatload:additional_chests_allowed_in_vehicles, which by default is only Ender Chests").define("Additional chests vehicles", true);
			this.additionalChestVehiclesInCreative = builder.comment("If the aforementioned additional chest vehicles will show up in Creative mode").define("Additional chest vehicle in Creative", true);
			this.placeItemsInVehicles = builder.comment("If shift right-clicking a vehicle with a chest, furnace, or other allowed content in hand will place it in the vehicle in-world").define("Place items in vehicles", true);
			this.removeItemsFromVehicles = builder.comment("If shift right-clicking a vehicle that has a chest, furnace, or other content with a pickaxe or axe respectively will remove it in-world ").define("Remove items from vehicles", true);
			builder.pop();
			builder.push("cushions");
			this.vehicleCushions = builder.comment("If wool carpets can be put on vehicles by right-clicking to give the boat a cushion", "This will be changed to use actual cushions in 26.3+").define("Vehicle cushions", true);
			this.vehicleCushionCraftingRecipe = builder.comment("If cushions can be put on vehicles in the crafting table").define("Vehicle cushion crafting recipe", true);
			this.vehicleCushionsDropWhenBroken = builder.comment("If a vehicle will drop its equipped cushion when broken", "If false, the vehicle will retain the cushion as an item and have it the next time it is placed").define("Vehicle cushions drop when broken", false);
			this.vehicleCushionsPreventRiders = builder.comment("If non-player entities can not get into vehicles with cushions").define("Vehicle cushions prevent riders", true);
			builder.pop();
			builder.pop();
			builder.pop();
		}
	}

	public static class Client {
		public final BooleanValue boatModelCorners;
		public final BooleanValue displayBannerInTooltip;
		public final BooleanValue displayBannerOverlay;
		public final BooleanValue displayChestNameInTooltip;
		public final BooleanValue displayChestVariantOverlay;
		public final BooleanValue displayCushionNameInTooltip;
		public final BooleanValue displayCushionOverlay;
		public final BooleanValue displayVehicleNameTag;

		public Client(ModConfigSpec.Builder builder) {
			builder.push("items");
			builder.push("boats");
			this.boatModelCorners = builder.comment("If the model of boats and large boats should have their corners filled in, for a more cubed look (requires restart)").define("Boat model corners", false);
			builder.push("banners");
			this.displayBannerInTooltip = builder.comment("If a boat item with a banner will display the banner info in the tooltip").define("Display banner in tooltip", true);
			this.displayBannerOverlay = builder.comment("If a boat item with a banner will display an overlay of the banner on its item model (may require restart)").define("Display banner overlay", true);
			builder.pop();
			builder.pop();
			builder.push("vehicles").comment("In this context, 'vehicle' refers to both boats and minecarts, not just boats");
			this.displayVehicleNameTag = builder.comment("If a named vehicle will render a name tag when hovering over the entity", "This occurs in vanilla, but is disabled here because of the vehicle naming feature").define("Display vehicle name tag", false);
			builder.push("chests");
			this.displayChestNameInTooltip = builder.comment("If a vehicle item with a chest will display the chest name in the tooltip").define("Display chest name in tooltip", false);
			this.displayChestVariantOverlay = builder.comment("If a vehicle item with a chest will display an overlay of the chest on its item model (may require restart)").define("Display chest variant overlay", true);
			builder.pop();
			builder.push("cushions");
			this.displayCushionNameInTooltip = builder.comment("If a vehicle item with a cushion will display the cushion name in the tooltip").define("Display cushion name in tooltip", true);
			this.displayCushionOverlay = builder.comment("If a vehicle item with a cushion will display an overlay of the cushion on its item model (may require restart)").define("Display cushion overlay", true);
			builder.pop();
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