/**
 * Copyright (c) 2026 QPCrummer
 * This project is Licensed under <a href="https://github.com/Tater-Certified/Hopper-Speed-Simulator/blob/main/LICENSE">MIT</a>
 */
package com.github.tatercertified.hopperspeedsimulator.mixin;

import com.github.tatercertified.hopperspeedsimulator.HopperSpeedSimGameRules;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(HopperBlockEntity.class)
public abstract class HopperMixin {

    /**
     * Modify the number of ticks the hopper waits after a successful transfer
     * @param time Original time (not used)
     * @param level Level instance from args
     * @return Number of ticks to wait as set by the {@link HopperSpeedSimGameRules#TICKS_PER_TRANSFER}
     */
    @ModifyArg(method = "tryMoveItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;setCooldown(I)V"), index = 0)
    private static int hopperspeedsim$moveWithCustomCooldown(int time, @Local(argsOnly = true) Level level) {
        return ((ServerLevel) level).getGameRules().get(HopperSpeedSimGameRules.TICKS_PER_TRANSFER);
    }

    /**
     * Modify the number of ticks the hopper waits after a successful transfer
     * @param time Original time (not used)
     * @param container HopperBlockEntity instance from args
     * @return Number of ticks to wait as set by the {@link HopperSpeedSimGameRules#TICKS_PER_TRANSFER}
     */
    @ModifyArg(method = "tryMoveInItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;setCooldown(I)V"), index = 0)
    private static int hopperspeedsim$moveWithCustomCooldown2(int time, @Local(argsOnly = true, index = 1) Container container) {
        return ((ServerLevel)((HopperBlockEntity)container).getLevel()).getGameRules().get(HopperSpeedSimGameRules.TICKS_PER_TRANSFER);
    }

    /**
     * Modify the number of items the hopper tries to push out
     * @param count Original number of items (1)
     * @param level Level instance from args
     * @return Number of items set by the {@link HopperSpeedSimGameRules#ITEMS_PER_TRANSFER}
     */
    @ModifyArg(method = "ejectItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;removeItem(II)Lnet/minecraft/world/item/ItemStack;"), index = 1)
    private static int hopperspeedsim$ejectMoreItems(int count, @Local(argsOnly = true) Level level) {
        return ((ServerLevel) level).getGameRules().get(HopperSpeedSimGameRules.ITEMS_PER_TRANSFER);
    }

    /**
     * Prevents item duplication if only a partial transfer occurs
     * @param count Original value (not used)
     * @param result The leftover items from a transfer
     * @return The number of leftover items
     */
    @ModifyArg(method = "ejectItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;setCount(I)V"), index = 0)
    private static int hopperspeedsim$failedEjectCorrectItems(int count, @Local(name = "result") ItemStack result) {
        return result.getCount();
    }

    /**
     * Modify the number of items the hopper tries to push out
     * @param count Original number of items (1)
     * @param hopper Hopper instance to get Level from
     * @return Number of items set by the {@link HopperSpeedSimGameRules#ITEMS_PER_TRANSFER}
     */
    @ModifyArg(method = "tryTakeInItemFromSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Container;removeItem(II)Lnet/minecraft/world/item/ItemStack;"), index = 1)
    private static int hopperspeedsim$takeInMoreItems(int count, @Local(argsOnly = true) Hopper hopper) {
        return ((ServerLevel)((HopperBlockEntity) hopper).getLevel()).getGameRules().get(HopperSpeedSimGameRules.ITEMS_PER_TRANSFER);
    }

    /**
     * Prevents item duplication if only a partial transfer occurs
     * @param count Original value (not used)
     * @param result The leftover items from a transfer
     * @return The number of leftover items
     */
    @ModifyArg(method = "tryTakeInItemFromSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;setCount(I)V"), index = 0)
    private static int hopperspeedsim$failedTakeInMoreCorrectItems(int count, @Local(name = "result") ItemStack result) {
        return result.getCount();
    }
}
