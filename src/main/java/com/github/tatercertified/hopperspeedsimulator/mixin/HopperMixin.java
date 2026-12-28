/**
 * Copyright (c) 2026 QPCrummer
 * This project is Licensed under <a href="https://github.com/Tater-Certified/Hopper-Speed-Simulator/blob/main/LICENSE">MIT</a>
 */
package com.github.tatercertified.hopperspeedsimulator.mixin;

import com.github.tatercertified.hopperspeedsimulator.HopperSpeedSimGameRules;
import com.github.tatercertified.hopperspeedsimulator.compat.LithiumCompatHopperBlockEntityDataInterface;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(HopperBlockEntity.class)
public abstract class HopperMixin extends RandomizableContainerBlockEntity implements LithiumCompatHopperBlockEntityDataInterface {
    private int transferredItems;
    private Container fromContainer;

    protected HopperMixin(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState) {
        super(type, worldPosition, blockState);
    }

    @Override
    public int getHopperTransferred() {
        return this.transferredItems;
    }

    @Override
    public void setHopperTransferred(int transferred) {
        this.transferredItems = transferred;
    }

    @Override
    public Container getFromContainer() {
        return this.fromContainer;
    }

    @Override
    public void setFromContainer(Container fromContainer) {
        this.fromContainer = fromContainer;
    }

    @Shadow
    private static boolean canTakeItemFromContainer(Container into, Container from, ItemStack itemStack, int slot, Direction direction) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @Shadow
    public static ItemStack addItem(@Nullable Container from, Container container, ItemStack itemStack, @Nullable Direction direction) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    /**
     * Modify the number of ticks the hopper waits after a successful transfer
     */
    @ModifyArg(method = "tryMoveItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;setCooldown(I)V"), index = 0)
    private static int hopperspeedsim$moveWithCustomCooldown(int time, @Local(argsOnly = true) Level level) {
        return ((ServerLevel) level).getGameRules().get(HopperSpeedSimGameRules.TICKS_PER_TRANSFER);
    }

    /**
     * Modify the number of ticks the hopper waits after a successful transfer
     */
    @ModifyArg(method = "tryMoveInItem", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;setCooldown(I)V"), index = 0)
    private static int hopperspeedsim$moveWithCustomCooldown2(int time, @Local(argsOnly = true, index = 1) Container container, @Local(name = "skipTickCount") int skipTickCount) {
        return ((ServerLevel)((HopperBlockEntity)container).getLevel()).getGameRules().get(HopperSpeedSimGameRules.TICKS_PER_TRANSFER) - skipTickCount;
    }

    /**
     * Modify the number of items the hopper tries to push out
     */
    @ModifyArg(method = "ejectItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;removeItem(II)Lnet/minecraft/world/item/ItemStack;"), index = 1)
    private static int hopperspeedsim$ejectMoreItems(int count, @Local(argsOnly = true) Level level) {
        return ((ServerLevel) level).getGameRules().get(HopperSpeedSimGameRules.ITEMS_PER_TRANSFER);
    }

    /**
     * Prevents item duplication if only a partial transfer occurs
     */
    @ModifyArg(method = "ejectItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;setCount(I)V"), index = 0)
    private static int hopperspeedsim$failedEjectCorrectItems(int count, @Local(name = "result") ItemStack result, @Local(name = "itemStack")  ItemStack itemStack) {
        return itemStack.count() + result.count();
    }

    private static boolean tryTakeInMultipleItemFromSlot(final Hopper hopper, final Container container, final int slot, final Direction direction, Level level) {
        ItemStack itemStack = container.getItem(slot);
        if (!itemStack.isEmpty() && canTakeItemFromContainer(hopper, container, itemStack, slot, direction)) {
            int originalCount = itemStack.getCount();
            ItemStack result = addItem(container, hopper, container.removeItem(slot, ((ServerLevel) level).getGameRules().get(HopperSpeedSimGameRules.ITEMS_PER_TRANSFER)), null);
            if (result.isEmpty()) {
                container.setChanged();
                return true;
            }

            itemStack.setCount(result.count());
            if (originalCount == 1) {
                container.setItem(slot, itemStack);
            }
        }

        return false;
    }

    /**
     * Allow taking multiple items out of a container at once
     */
    @Redirect(method = "suckInItems", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/HopperBlockEntity;tryTakeInItemFromSlot(Lnet/minecraft/world/level/block/entity/Hopper;Lnet/minecraft/world/Container;ILnet/minecraft/core/Direction;)Z"))
    private static boolean hopperspeedsim$replaceSuckInItems(Hopper hopper, Container container, int slot, Direction direction, @Local(argsOnly = true) Level level) {
        return tryTakeInMultipleItemFromSlot(hopper, container, slot, direction, level);
    }

    /**
     * Proper handling of if a custom cooldown is set
     */
    @ModifyConstant(method = "isOnCustomCooldown", constant = @Constant(intValue = 8))
    private int hopperspeedsim$setCustomCooldown(int value) {
        return this.getLevel() instanceof ServerLevel serverLevel ? serverLevel.getGameRules().get(HopperSpeedSimGameRules.TICKS_PER_TRANSFER) : value;
    }


}
