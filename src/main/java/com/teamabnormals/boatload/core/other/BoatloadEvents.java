package com.teamabnormals.boatload.core.other;

import com.teamabnormals.blueprint.client.renderer.HasBlueprintBoatType;
import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.blueprint.core.registry.BlueprintEntityTypes;
import com.teamabnormals.boatload.common.entity.vehicle.FurnaceBoat;
import com.teamabnormals.boatload.core.Boatload;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.other.BoatloadDataMaps.VehicleCushion;
import com.teamabnormals.boatload.core.other.util.BoatloadChestUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadCushionUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadTextUtil;
import com.teamabnormals.boatload.core.other.util.BoatloadUtil;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import com.teamabnormals.boatload.core.registry.BoatloadEntityTypes;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderNameTagEvent;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@EventBusSubscriber(modid = Boatload.MOD_ID)
public class BoatloadEvents {

	@SubscribeEvent
	public static void entityInteract(EntityInteract event) {
		Level level = event.getLevel();
		Player player = event.getEntity();
		ItemStack stack = event.getItemStack();

		if (event.getTarget() instanceof VehicleEntity vehicle) {
			IDataManager data = (IDataManager) vehicle;

			if (stack.is(BoatloadItemTags.ALL_CHESTS_ALLOWED_IN_VEHICLES) || stack.is(Items.FURNACE) || vehicle instanceof Minecart) {
				SoundEvent sound = null;
				if (stack.getItem() instanceof BlockItem blockItem) {
					Block block = blockItem.getBlock();
					SoundType soundType = block.getSoundType(block.defaultBlockState(), level, event.getTarget().blockPosition(), event.getTarget());
					sound = soundType.getPlaceSound();
				}

				if (vehicle instanceof Minecart minecart) {
					CraftingInput input = CraftingInput.of(2, 1, List.of(new ItemStack(Items.MINECART), stack));
					Optional<ItemStack> optional = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level)
							.map(recipe -> recipe.value().assemble(input, level.registryAccess()));

					if (optional.isPresent()) {
						ItemStack output = optional.get();
						if (output.getItem() instanceof MinecartItem minecartItem) {
							ItemStack copyStack = stack.copy();
							copyStack.setCount(1);
							stack.consume(1, player);
							data.setValue(BoatloadTrackedData.CHEST, copyStack);

							if (level instanceof ServerLevel serverLevel) {
								AbstractMinecart newMinecart = AbstractMinecart.createMinecart(serverLevel, vehicle.getX(), vehicle.getY(), vehicle.getZ(), minecartItem.type, output, player);
								BoatloadUtil.convertBoat(minecart, newMinecart);

								if (sound != null) {
									level.playSound(null, newMinecart, sound, SoundSource.PLAYERS, 1.0F, 0.8F);
								}
							}

							event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
							event.setCanceled(true);
						}

					}


				} else if (vehicle instanceof Boat boat) {
					BoatloadBoatType boatType = BoatloadBoatType.getTypeFromBoat(boat);
					if (boatType != null && boat.getDropItem() == boatType.boat().get()) {
						Boat newBoat = null;

						if (stack.is(Items.FURNACE)) {
							newBoat = BoatloadEntityTypes.FURNACE_BOAT.get().create(level);
						} else if (boat.getType() == EntityType.BOAT) {
							newBoat = EntityType.CHEST_BOAT.create(level);
						} else if (boat instanceof HasBlueprintBoatType) {
							newBoat = BlueprintEntityTypes.CHEST_BOAT.get().create(level);
						}

						if (newBoat != null) {
							ItemStack copyStack = stack.copy();
							copyStack.setCount(1);
							stack.consume(1, player);
							data.setValue(BoatloadTrackedData.CHEST, copyStack);

							BoatloadUtil.convertBoat(boat, newBoat);

							if (sound != null) {
								level.playSound(null, newBoat, sound, SoundSource.PLAYERS, 1.0F, 0.8F);
							}

							event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
							event.setCanceled(true);
						}
					}
				}
			} else if ((stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.AXES)) && player.isSecondaryUseActive()) {
				SoundEvent sound = null;
				ItemStack dropStack = !data.getValue(BoatloadTrackedData.CHEST).isEmpty() ? data.getValue(BoatloadTrackedData.CHEST).copy() : vehicle instanceof AbstractMinecart minecart ? new ItemStack(minecart.getDisplayBlockState().getBlock().asItem()) : new ItemStack(Items.FURNACE);
				if (dropStack.getItem() instanceof BlockItem blockItem) {
					BlockState block = blockItem.getBlock().defaultBlockState();
					if (block.is(BlockTags.MINEABLE_WITH_PICKAXE) ? !stack.is(ItemTags.PICKAXES) : !stack.is(ItemTags.AXES)) {
						return;
					}
					SoundType soundType = block.getSoundType(level, event.getTarget().blockPosition(), event.getTarget());
					sound = soundType.getBreakSound();
				}

				if (vehicle instanceof AbstractMinecart minecart && !(vehicle instanceof Minecart)) {
					BlockState state = minecart.getDisplayBlockState();
					Minecart newCart = EntityType.MINECART.create(level);
					if (newCart != null) {
						stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));

						Containers.dropItemStack(level, minecart.getX(), minecart.getY(), minecart.getZ(), new ItemStack(state.getBlock().asItem()));
						if (minecart instanceof Container container && level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
							Containers.dropContents(level, minecart, container);
						}

						data.setValue(BoatloadTrackedData.CHEST, ItemStack.EMPTY);
						BoatloadUtil.convertBoat(minecart, newCart);

						if (sound != null) {
							level.playSound(null, newCart, sound, SoundSource.PLAYERS, 1.0F, 0.8F);
						}

						event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
						event.setCanceled(true);
					}
				} else if (vehicle instanceof Boat boat) {
					BoatloadBoatType boatType = BoatloadBoatType.getTypeFromBoat(boat);
					if (boatType != null && boat.getDropItem() == boatType.chestBoat().get() || boat.getDropItem() == boatType.furnaceBoat().get()) {
						Boat newBoat;
						if (boat instanceof HasBlueprintBoatType) {
							newBoat = BlueprintEntityTypes.BOAT.get().create(level);
						} else {
							newBoat = EntityType.BOAT.create(level);
						}

						if (newBoat != null) {
							stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));

							if (boat instanceof Container container && level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
								Containers.dropItemStack(level, boat.getX(), boat.getY(), boat.getZ(), boat instanceof FurnaceBoat ? new ItemStack(Items.FURNACE) : dropStack);
								Containers.dropContents(level, boat, container);
							}
							data.setValue(BoatloadTrackedData.CHEST, ItemStack.EMPTY);
							BoatloadUtil.convertBoat(boat, newBoat);

							if (sound != null) {
								level.playSound(null, newBoat, sound, SoundSource.PLAYERS, 1.0F, 0.8F);
							}

							event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
							event.setCanceled(true);
						}
					}
				}
			}

			if (vehicle instanceof Boat boat && BoatloadConfig.COMMON.bannerBoats.get()) {
				ItemStack banner = data.getValue(BoatloadTrackedData.BANNER);
				if (stack.getItem() instanceof BannerItem && banner.isEmpty()) {
					level.playSound(null, boat, SoundEvents.WOOD_PLACE, SoundSource.PLAYERS, 1.0F, 0.8F);
					ItemStack copyStack = stack.copy();
					copyStack.setCount(1);
					stack.consume(1, player);
					data.setValue(BoatloadTrackedData.BANNER, copyStack);
					event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
					event.setCanceled(true);
					return;
				}

				if (stack.is(Tags.Items.TOOLS_SHEAR) && !banner.isEmpty()) {
					level.playSound(null, boat, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 1.0F);
					boat.spawnAtLocation(banner, boat.getBbHeight());
					stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));
					data.setValue(BoatloadTrackedData.BANNER, ItemStack.EMPTY);
					event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
					event.setCanceled(true);
					return;
				}
			}

			if (BoatloadConfig.COMMON.vehicleCushions.get()) {
				ItemStack cushion = data.getValue(BoatloadTrackedData.CUSHION);
				Optional<VehicleCushion> vehicleCushion = BoatloadCushionUtil.getVehicleCushion(stack);
				if (cushion.isEmpty() && vehicleCushion.isPresent()) {
					level.playSound(null, vehicle, SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 1.0F, 0.8F);
					ItemStack copyStack = stack.copy();
					copyStack.setCount(1);
					stack.consume(1, player);
					data.setValue(BoatloadTrackedData.CUSHION, copyStack);
					event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
					event.setCanceled(true);
					return;
				}

				if (stack.is(Tags.Items.TOOLS_SHEAR) && !cushion.isEmpty()) {
					level.playSound(null, vehicle, SoundEvents.SHEEP_SHEAR, SoundSource.PLAYERS, 1.0F, 1.0F);
					vehicle.spawnAtLocation(cushion, vehicle.getBbHeight());
					stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));
					data.setValue(BoatloadTrackedData.CUSHION, ItemStack.EMPTY);
					event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
					event.setCanceled(true);
					return;
				}
			}

			if (BoatloadConfig.COMMON.vehicleNaming.get()) {
				if (stack.getItem() instanceof NameTagItem) {
					Component component = stack.get(DataComponents.CUSTOM_NAME);
					if (component != null && !player.level().isClientSide()) {
						vehicle.setCustomName(component);
						stack.consume(1, player);
						event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
						event.setCanceled(true);
						return;
					}
				}

				if (!BoatloadTextUtil.isOarless(vehicle)) {
					if (stack.getItem() instanceof DyeItem dyeItem) {
						DyeColor textColor = data.getValue(BoatloadTrackedData.TEXT_COLOR);
						if (dyeItem.getDyeColor() != textColor) {
							level.playSound(null, vehicle, SoundEvents.DYE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
							stack.consume(1, player);
							data.setValue(BoatloadTrackedData.TEXT_COLOR, dyeItem.getDyeColor());
							event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
							event.setCanceled(true);
							return;
						}
					}

					boolean inkSac = stack.is(Items.INK_SAC);
					boolean glowInkSac = stack.is(Items.GLOW_INK_SAC);
					boolean hasGlowingText = data.getValue(BoatloadTrackedData.HAS_GLOWING_TEXT);
					if ((inkSac && hasGlowingText) || (glowInkSac && !hasGlowingText)) {
						level.playSound(null, vehicle, glowInkSac ? SoundEvents.GLOW_INK_SAC_USE : SoundEvents.INK_SAC_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
						stack.consume(1, player);
						data.setValue(BoatloadTrackedData.HAS_GLOWING_TEXT, !hasGlowingText);
						event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide()));
						event.setCanceled(true);
					}
				}
			}
		}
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