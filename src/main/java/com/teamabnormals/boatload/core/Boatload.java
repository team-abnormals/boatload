package com.teamabnormals.boatload.core;

import com.teamabnormals.blueprint.core.util.registry.RegistryHelper;
import com.teamabnormals.boatload.core.data.client.BoatloadItemModelProvider;
import com.teamabnormals.boatload.core.data.client.BoatloadLanguageProvider;
import com.teamabnormals.boatload.core.data.client.BoatloadSpriteSourceProvider;
import com.teamabnormals.boatload.core.data.server.BoatloadBlockTagsProvider;
import com.teamabnormals.boatload.core.data.server.BoatloadDataMapProvider;
import com.teamabnormals.boatload.core.data.server.BoatloadItemTagsProvider;
import com.teamabnormals.boatload.core.data.server.BoatloadRecipeProvider;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import com.teamabnormals.boatload.core.other.util.BoatloadChestUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadUtil;
import com.teamabnormals.boatload.core.registry.*;
import com.teamabnormals.boatload.core.registry.helper.BoatloadItemSubRegistryHelper;
import com.teamabnormals.boatload.integration.vanillabackport.VBBoatTypes;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntitySelector;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.data.BlockTagsProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.concurrent.CompletableFuture;

@Mod(Boatload.MOD_ID)
public class Boatload {
	public static final String MOD_ID = "boatload";
	public static final RegistryHelper REGISTRY_HELPER = RegistryHelper.create(MOD_ID, helper -> helper.putSubHelper(Registries.ITEM, new BoatloadItemSubRegistryHelper(helper)));

	public Boatload(IEventBus bus, ModContainer container) {
		BoatloadTrackedData.registerTrackedData();

		BoatloadItems.ITEMS.register(bus);
		BoatloadEntityTypes.ENTITY_TYPES.register(bus);
		BoatloadMenuTypes.MENU_TYPES.register(bus);
		BoatloadDataComponents.DATA_COMPONENTS.register(bus);
		BoatloadConditionSerializers.CONDITION_SERIALIZERS.register(bus);
		BoatloadRecipeSerializers.RECIPE_SERIALIZERS.register(bus);

		bus.addListener(this::commonSetup);
		bus.addListener(this::clientSetup);
		bus.addListener(this::dataSetup);

		container.registerConfig(Type.COMMON, BoatloadConfig.COMMON_SPEC);
		container.registerConfig(Type.CLIENT, BoatloadConfig.CLIENT_SPEC);

		if (BoatloadUtil.hasVanillaBackport()) {
			bus.register(VBBoatTypes.class);
		}
	}

	private void commonSetup(FMLCommonSetupEvent event) {
		EntitySelector.CONTAINER_ENTITY_SELECTOR = entity -> entity instanceof Container && entity.isAlive() && !BoatloadChestUtil.hasEnderChest(entity);
	}

	private void clientSetup(FMLClientSetupEvent event) {
		BoatloadItems.setupTabEditors();
	}

	private void dataSetup(GatherDataEvent event) {
		DataGenerator generator = event.getGenerator();
		PackOutput output = generator.getPackOutput();
		CompletableFuture<Provider> provider = event.getLookupProvider();
		ExistingFileHelper helper = event.getExistingFileHelper();

		boolean server = event.includeServer();
		BlockTagsProvider blockTags = new BoatloadBlockTagsProvider(output, provider, helper);
		generator.addProvider(server, blockTags);
		generator.addProvider(server, new BoatloadItemTagsProvider(output, provider, blockTags.contentsGetter(), helper));
		generator.addProvider(server, new BoatloadRecipeProvider(output, provider));
		generator.addProvider(server, new BoatloadDataMapProvider(output, provider));

		boolean client = event.includeClient();
		generator.addProvider(client, new BoatloadItemModelProvider(output, helper));
		generator.addProvider(client, new BoatloadLanguageProvider(output));
		generator.addProvider(client, new BoatloadSpriteSourceProvider(output, provider, helper));
	}

	public static ResourceLocation location(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}