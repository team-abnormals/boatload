package com.teamabnormals.boatload.core.other.util;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.teamabnormals.blueprint.client.renderer.HasBlueprintBoatType;
import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.blueprint.core.other.tags.BlueprintItemTags;
import com.teamabnormals.blueprint.core.registry.BlueprintEntityTypes;
import com.teamabnormals.boatload.common.entity.vehicle.FurnaceBoat;
import com.teamabnormals.boatload.core.BoatloadConfig;
import com.teamabnormals.boatload.core.api.BoatloadBoatType;
import com.teamabnormals.boatload.core.api.ItemStackWrapper;
import com.teamabnormals.boatload.core.other.BoatloadItemTags;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import com.teamabnormals.boatload.core.registry.BoatloadEntityTypes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.Minecart;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MinecartItem;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

public class BoatloadChestUtil {
	public static final Component ENDER_CHEST_BOAT_TITLE = Component.translatable("container.boatload.ender_chest_boat");
	public static final Component ENDER_CHEST_MINECART_TITLE = Component.translatable("container.boatload.ender_chest_minecart");
	public static final String WITH_KEY = "tooltip.boatload.with";

	public static boolean hasEnderChest(Entity vehicle) {
		ItemStack stack = ((IDataManager) vehicle).getValue(BoatloadTrackedData.CHEST);
		return stack.is(Items.ENDER_CHEST) && BoatloadConfig.COMMON.additionalChestVehicles.get();
	}

	public static OptionalInt openEnderChest(Player player, VehicleEntity vehicle) {
		Component name = vehicle instanceof Minecart ? ENDER_CHEST_MINECART_TITLE : ENDER_CHEST_BOAT_TITLE;
		if (BoatloadConfig.CLIENT.dynamicChestVehicleItemName.get()) {
			ItemLike item = null;
			if (vehicle instanceof AbstractMinecart) {
				item = Items.MINECART;
			} else if (vehicle instanceof Boat boat) {
				item = BoatloadBoatType.getTypeFromBoat(boat).boat().get();
			}

			if (item != null) {
				name = getDynamicChestBoatName(item, ItemStackWrapper.of(Items.ENDER_CHEST));
			}
		}

		return player.openMenu(new SimpleMenuProvider((i, inventory, p) -> ChestMenu.threeRows(i, inventory, p.getEnderChestInventory()), name));
	}

	public static Component getDynamicChestBoatName(ItemLike item, ItemStackWrapper chest) {
		return Component.translatable(WITH_KEY, new ItemStack(item).getHoverName(), chest.getItem().getHoverName());
	}

	public static void applyVehicleComponents(ItemStack result, ItemStack inputStack) {
		if ((result.is(ItemTags.BOATS) || result.getItem() instanceof MinecartItem) && (inputStack.is(ItemTags.BOATS) || inputStack.getItem() instanceof MinecartItem)) {
			result.applyComponents(inputStack.getComponents());
		}
	}

	public static void applyChestComponent(ItemStack result, ItemStack inputStack) {
		if (result.is(BoatloadItemTags.VEHICLES_WITH_CHESTS) && BoatloadConfig.COMMON.variantChestVehicles.get() && inputStack.is(BoatloadItemTags.ALL_CHESTS_ALLOWED_IN_VEHICLES)) {
			result.set(BoatloadDataComponents.CHEST, new ItemStackWrapper(inputStack.copy()));
		}
	}

	public static ItemStack replaceChestResult(ItemStack result, ItemStack inputStack) {
		if (result.is(Items.CHEST) && inputStack.is(BoatloadItemTags.VEHICLES_WITH_CHESTS)) {
			ItemStackWrapper chest = inputStack.get(BoatloadDataComponents.CHEST);
			if (chest != null && !chest.getItem().isEmpty()) {
				return chest.getItem().copyWithCount(result.getCount());
			}
		}
		return result;
	}

	public static boolean shouldShowOriginalChest() {
		return !BoatloadConfig.COMMON.variantChestVehicles.get() && !BoatloadConfig.COMMON.additionalChestVehicles.get();
	}

	public static void renderChest(Boat boat, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
		if (shouldShowOriginalChest())
			return;

		ItemStack stack = ((IDataManager) boat).getValue(BoatloadTrackedData.CHEST);
		if (stack.is(BlueprintItemTags.CHESTS_ALLOWED_IN_VEHICLES) && !BoatloadConfig.COMMON.variantChestVehicles.get())
			stack = new ItemStack(Items.CHEST);

		if (stack.is(BoatloadItemTags.ADDITIONAL_CHESTS_ALLOWED_IN_VEHICLES) && !BoatloadConfig.COMMON.additionalChestVehicles.get())
			stack = new ItemStack(Items.CHEST);

		if (stack.isEmpty()) {
			stack = new ItemStack(Items.CHEST);
		}

		if (stack.getItem() instanceof BlockItem block) {
			BlockState state = block.getBlock().defaultBlockState();
			if (state.getRenderShape() == RenderShape.INVISIBLE)
				return;

			boolean barrel = block.getBlock() instanceof BarrelBlock;
			boolean raft = boat.getVariant().isRaft();
			float scale = 12.0F / (barrel ? 16.0F : 14.0F);

			if (barrel) {
				state = state.setValue(BarrelBlock.FACING, Direction.UP);
			}

			poseStack.pushPose();
			poseStack.scale(scale, scale, scale);
			poseStack.translate(0.5D, (raft ? 2.45D : -3.5D) / 16.0F, 1.0D + scale * 0.1D - 0.00238D);

			if (barrel) {
				poseStack.translate(0.0D, raft ? 0.021874D : -0.03125D, 0.09405D);
			}

			poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
			Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, poseStack, buffer, packedLight, OverlayTexture.NO_OVERLAY);
			poseStack.popPose();
		}
	}

	public static boolean addChestToVehicle(VehicleEntity vehicle, ItemStack stack, Level level, Player player) {
		if (!player.isSecondaryUseActive() || (!stack.is(BoatloadItemTags.ALL_CHESTS_ALLOWED_IN_VEHICLES) && !stack.is(Items.FURNACE) && !(vehicle instanceof Minecart))) {
			return false;
		}

		IDataManager data = (IDataManager) vehicle;
		SoundType sound = BoatloadUtil.getSoundType(stack, level, vehicle);
		if (vehicle instanceof Minecart minecart) {
			CraftingInput input = CraftingInput.of(2, 1, List.of(new ItemStack(Items.MINECART), stack));
			Optional<ItemStack> output = level.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, input, level).map(recipe -> recipe.value().assemble(input, level.registryAccess()));

			if (output.isPresent() && output.get().getItem() instanceof MinecartItem minecartItem) {
				data.setValue(BoatloadTrackedData.CHEST, BoatloadUtil.consumeAndCopy(stack, player));
				if (level instanceof ServerLevel serverLevel) {
					AbstractMinecart newCart = AbstractMinecart.createMinecart(serverLevel, vehicle.getX(), vehicle.getY(), vehicle.getZ(), minecartItem.type, output.get(), player);
					BoatloadUtil.convertBoat(minecart, newCart);
					level.playSound(null, newCart, sound.getPlaceSound(), SoundSource.PLAYERS, 1.0F, 0.8F);
				}
				return true;
			}
		} else if (vehicle instanceof Boat boat) {
			BoatloadBoatType boatType = BoatloadBoatType.getTypeFromBoat(boat);
			if (boatType == null || boat.getDropItem() != boatType.boat().get()) {
				return false;
			}

			Boat newBoat = null;
			if (stack.is(Items.FURNACE)) {
				newBoat = BoatloadEntityTypes.FURNACE_BOAT.get().create(level);
			} else if (boat.getType() == EntityType.BOAT) {
				newBoat = EntityType.CHEST_BOAT.create(level);
			} else if (boat instanceof HasBlueprintBoatType) {
				newBoat = BlueprintEntityTypes.CHEST_BOAT.get().create(level);
			}

			if (newBoat != null) {
				data.setValue(BoatloadTrackedData.CHEST, BoatloadUtil.consumeAndCopy(stack, player));
				BoatloadUtil.convertBoat(boat, newBoat);
				level.playSound(null, newBoat, sound.getPlaceSound(), SoundSource.PLAYERS, 1.0F, 0.8F);
				return true;
			}
		}
		return false;
	}

	public static boolean removeChestFromVehicle(VehicleEntity vehicle, ItemStack stack, Level level, Player player, InteractionHand hand) {
		if (!player.isSecondaryUseActive() || !stack.is(ItemTags.HOES) || vehicle instanceof Minecart) {
			return false;
		}

		IDataManager data = (IDataManager) vehicle;
		ItemStack chest = data.getValue(BoatloadTrackedData.CHEST);
		BoatloadBoatType typeForDrop = vehicle instanceof Boat boat ? BoatloadBoatType.getTypeFromBoat(boat) : null;
		boolean chestBoat = typeForDrop != null && ((Boat) vehicle).getDropItem() == typeForDrop.chestBoat().get();
		ItemStack dropStack = !chest.isEmpty() ? chest.copy() : chestBoat || vehicle instanceof MinecartChest ? new ItemStack(Items.CHEST) : vehicle instanceof AbstractMinecart minecart ? new ItemStack(minecart.getDisplayBlockState().getBlock().asItem()) : new ItemStack(Items.FURNACE);
		SoundType sound = BoatloadUtil.getSoundType(dropStack, level, vehicle);

		if (vehicle instanceof AbstractMinecart minecart) {
			Minecart newCart = EntityType.MINECART.create(level);
			if (newCart != null) {
				stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
				Containers.dropItemStack(level, minecart.getX(), minecart.getY(), minecart.getZ(), dropStack);
				if (minecart instanceof Container container && level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
					Containers.dropContents(level, minecart, container);
				}
				data.setValue(BoatloadTrackedData.CHEST, ItemStack.EMPTY);
				BoatloadUtil.convertBoat(minecart, newCart);
				level.playSound(null, newCart, sound.getBreakSound(), SoundSource.PLAYERS, 1.0F, 0.8F);
				return true;
			}
		} else if (vehicle instanceof Boat boat) {
			BoatloadBoatType boatType = BoatloadBoatType.getTypeFromBoat(boat);
			if (boatType != null && (boat.getDropItem() == boatType.chestBoat().get() || boat.getDropItem() == boatType.furnaceBoat().get())) {
				Boat newBoat = boat instanceof HasBlueprintBoatType ? BlueprintEntityTypes.BOAT.get().create(level) : EntityType.BOAT.create(level);
				if (newBoat != null) {
					stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
					if (boat instanceof Container container && level.getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
						Containers.dropItemStack(level, boat.getX(), boat.getY(), boat.getZ(), boat instanceof FurnaceBoat ? new ItemStack(Items.FURNACE) : dropStack);
						Containers.dropContents(level, boat, container);
					}
					data.setValue(BoatloadTrackedData.CHEST, ItemStack.EMPTY);
					BoatloadUtil.convertBoat(boat, newBoat);
					level.playSound(null, newBoat, sound.getBreakSound(), SoundSource.PLAYERS, 1.0F, 0.8F);
					return true;
				}
			}
		}
		return false;
	}
}
