package com.teamabnormals.boatload.core.mixin;

import com.teamabnormals.blueprint.common.world.storage.tracking.IDataManager;
import com.teamabnormals.boatload.core.other.BoatloadTrackedData;
import com.teamabnormals.boatload.core.registry.BoatloadDataComponents;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.MinecartChest;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.function.Consumer;

@Mixin(EntityType.class)
public abstract class EntityTypeMixin {

	@Inject(method = "createDefaultStackConfig", at = @At("RETURN"), cancellable = true)
	private static <T extends Entity> void createDefaultStackConfig(ServerLevel serverLevel, ItemStack stack, @Nullable Player player, CallbackInfoReturnable<Consumer<T>> cir) {
		Consumer<T> boatloadConsumer = entity -> {
			IDataManager data = (IDataManager) entity;

			if (stack.has(BoatloadDataComponents.CHEST)) {
				ItemStack chestStack = stack.get(BoatloadDataComponents.CHEST).getItem();
				data.setValue(BoatloadTrackedData.CHEST, chestStack);
				if (entity instanceof MinecartChest minecart && chestStack.getItem() instanceof BlockItem blockItem) {
					BlockState state = blockItem.getBlock().defaultBlockState();
					if (blockItem.getBlock() instanceof BarrelBlock) {
						state = state.setValue(BarrelBlock.FACING, Direction.UP);
					}
					minecart.setDisplayBlockState(state);
					minecart.setDisplayOffset(8);
				}
			}

			if (stack.has(BoatloadDataComponents.BANNER)) {
				data.setValue(BoatloadTrackedData.BANNER, stack.get(BoatloadDataComponents.BANNER).getItem());
			}

			if (stack.has(BoatloadDataComponents.CUSHION)) {
				data.setValue(BoatloadTrackedData.CUSHION, stack.get(BoatloadDataComponents.CUSHION).getItem());
			}

			if (stack.has(BoatloadDataComponents.TEXT_COLOR)) {
				data.setValue(BoatloadTrackedData.TEXT_COLOR, stack.get(BoatloadDataComponents.TEXT_COLOR));
				if (stack.has(BoatloadDataComponents.HAS_GLOWING_TEXT)) {
					data.setValue(BoatloadTrackedData.HAS_GLOWING_TEXT, stack.get(BoatloadDataComponents.HAS_GLOWING_TEXT));
				}
			}
		};

		Consumer<T> original = cir.getReturnValue();

		cir.setReturnValue(original == null ? boatloadConsumer : original.andThen(boatloadConsumer));
	}
}
