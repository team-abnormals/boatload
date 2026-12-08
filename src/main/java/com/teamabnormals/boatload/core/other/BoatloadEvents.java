package com.teamabnormals.boatload.core.other;

import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.other.util.BoatloadBannerUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadChestUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadCushionUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadTextUtil;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.function.Consumer;

@EventBusSubscriber(modid = Boatload.MOD_ID)
public class BoatloadEvents {

	@SubscribeEvent
	public static void entityInteract(EntityInteract event) {
		Level level = event.getLevel();
		Player player = event.getEntity();
		ItemStack stack = event.getItemStack();
		InteractionHand hand = event.getHand();

		if (event.getTarget() instanceof VehicleEntity vehicle) {
			if (BoatloadConfig.COMMON.placeItemsInVehicles.get() && BoatloadChestUtil.addChestToVehicle(vehicle, stack, level, player)) {
				cancelInteraction(event, level);
			} else if (BoatloadConfig.COMMON.removeItemsFromVehicles.get() && BoatloadChestUtil.removeChestFromVehicle(vehicle, stack, level, player, hand)) {
				cancelInteraction(event, level);
			} else if (vehicle instanceof Boat && BoatloadConfig.COMMON.bannerBoats.get() && BoatloadBannerUtil.addBannerToBoat(vehicle, stack, level, player, hand)) {
				cancelInteraction(event, level);
			} else if (BoatloadConfig.COMMON.vehicleCushions.get() && BoatloadCushionUtil.addCushionToVehicle(vehicle, stack, level, player, hand)) {
				cancelInteraction(event, level);
			} else if (BoatloadConfig.COMMON.vehicleNaming.get() && BoatloadTextUtil.applyTextEffectsToVehicle(vehicle, stack, level, player)) {
				cancelInteraction(event, level);
			}
		}
	}

	public static void cancelInteraction(EntityInteract event, Level level) {
		event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
		event.setCanceled(true);
	}

	@SubscribeEvent
	public static void onItemTooltip(ItemTooltipEvent event) {
		Consumer<Component> consumer = event.getToolTip()::add;
		if (BoatloadConfig.CLIENT.displayChestNameInTooltip.get()) {
			event.getItemStack().addToTooltip(BoatloadDataComponents.CHEST, event.getContext(), consumer, event.getFlags());
		}

		if (BoatloadConfig.CLIENT.displayCushionNameInTooltip.get()) {
			event.getItemStack().addToTooltip(BoatloadDataComponents.CUSHION, event.getContext(), consumer, event.getFlags());
		}

		if (BoatloadConfig.CLIENT.displayBannerInTooltip.get()) {
			event.getItemStack().addToTooltip(BoatloadDataComponents.BANNER, event.getContext(), consumer, event.getFlags());
		}
	}

	@SubscribeEvent
	public static void onRenderNameTag(RenderNameTagEvent event) {
		if (event.getEntity() instanceof VehicleEntity && !BoatloadConfig.CLIENT.displayVehicleNameTag.get()) {
			event.setCanRender(TriState.FALSE);
		}
	}

	@SubscribeEvent
	public static void onEntityTick(EntityTickEvent.Post event) {
		Entity entity = event.getEntity();
		Level level = entity.level();
		if (level.isClientSide && entity instanceof VehicleEntity && BoatloadChestUtil.hasEnderChest(entity)) {
			if (entity.getRandom().nextFloat() < 0.04F) {
				if (entity instanceof ChestBoat boat) {
					Vec3 vec3 = boat.getVariant().isRaft() ? new Vec3(0.0D, 0.5D, -0.5D) : new Vec3(0.0D, 0.1875D, -0.5D);
					spawnEnderChestParticles(level, entity.position().add(vec3.yRot(-entity.getYRot() * Mth.DEG_TO_RAD)), entity.getRandom());
				} else if (entity instanceof MinecartChest) {
					spawnEnderChestParticles(level, entity.position().add(new Vec3(0.0D, 0.375D, 0.0D)), entity.getRandom());
				}
			}
		}
	}

	private static void spawnEnderChestParticles(Level level, Vec3 pos, RandomSource random) {
		for (int i = 0; i < 3; i++) {
			int j = random.nextInt(2) * 2 - 1;
			int k = random.nextInt(2) * 2 - 1;
			double x = pos.x() + 0.25D * j;
			double y = pos.y() + random.nextFloat();
			double z = pos.z() + 0.25D * k;
			double xSpeed = random.nextFloat() * j;
			double ySpeed = (random.nextFloat() - 0.5D) * 0.125D;
			double zSpeed = random.nextFloat() * k;
			level.addParticle(ParticleTypes.PORTAL, x, y, z, xSpeed, ySpeed, zSpeed);
		}
	}
}