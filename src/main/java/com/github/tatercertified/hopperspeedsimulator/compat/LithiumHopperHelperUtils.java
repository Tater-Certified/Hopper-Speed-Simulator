/**
 * Copyright (c) 2026 QPCrummer
 * This project is Licensed under <a href="https://github.com/Tater-Certified/Hopper-Speed-Simulator/blob/main/LICENSE">MIT</a>
 */
package com.github.tatercertified.hopperspeedsimulator.compat;

import net.caffeinemc.mods.lithium.api.inventory.LithiumTransferConditionInventory;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class LithiumHopperHelperUtils {
    /**
     * Best-effort attempt at a multiple-item port of the Lithium optimization found in {@link net.caffeinemc.mods.lithium.common.hopper.HopperHelper}
     */
    public static int tryMoveItems(Container to, ItemStack stack, int maxAmount, @Nullable Direction fromDirection) {
        if (stack.isEmpty() || maxAmount <= 0) {
            return 0;
        }

        int remainingToMove = Math.min(stack.getCount(), maxAmount);
        int totalMoved = 0;

        boolean requiresSize1Test = ((LithiumTransferConditionInventory) to).lithium$itemInsertionTestRequiresStackSize1();
        ItemStack size1Checker = null;

        WorldlyContainer toSided = to instanceof WorldlyContainer sided ? sided : null;
        int[] slots = (toSided != null && fromDirection != null)
                ? toSided.getSlotsForFace(fromDirection)
                : null;

        int slotCount = slots != null ? slots.length : to.getContainerSize();
        boolean dirty = false;

        for (int i = 0; i < slotCount && remainingToMove > 0; i++) {
            int targetSlot = slots != null ? slots[i] : i;

            ItemStack checker = stack;
            if (requiresSize1Test && stack.getCount() > 1) {
                if (size1Checker == null) {
                    size1Checker = stack.copyWithCount(1);
                }
                checker = size1Checker;
            }

            int moved = tryMoveItemsToSlot(to, toSided, stack, checker, targetSlot, remainingToMove, fromDirection);
            if (moved > 0) {
                totalMoved += moved;
                remainingToMove -= moved;
                dirty = true;
            }
        }

        if (dirty) {
            to.setChanged();
        }
        return totalMoved;
    }

    private static int tryMoveItemsToSlot(
            Container to,
            @Nullable WorldlyContainer toSided,
            ItemStack transferStack,
            ItemStack transferChecker,
            int targetSlot,
            int maxToInsert,
            @Nullable Direction fromDirection
    ) {
        if (maxToInsert <= 0 || transferStack.isEmpty()) {
            return 0;
        }

        if (!to.canPlaceItem(targetSlot, transferChecker)
                || (toSided != null && !toSided.canPlaceItemThroughFace(targetSlot, transferChecker, fromDirection))) {
            return 0;
        }

        ItemStack toStack = to.getItem(targetSlot);
        int containerSlotLimit = to.getMaxStackSize();

        if (toStack.isEmpty()) {
            int maxForItem = Math.min(containerSlotLimit, transferStack.getMaxStackSize());
            int toMove = Math.min(maxToInsert, maxForItem);
            if (toMove <= 0) {
                return 0;
            }

            ItemStack inserted = transferStack.split(toMove);
            to.setItem(targetSlot, inserted);
            return toMove;
        }

        int currentCount = toStack.getCount();
        int maxForStack = Math.min(containerSlotLimit, toStack.getMaxStackSize());
        int spaceAvailable = maxForStack - currentCount;

        if (spaceAvailable > 0 && ItemStack.isSameItemSameComponents(toStack, transferStack)) {
            int toMove = Math.min(maxToInsert, spaceAvailable);
            transferStack.shrink(toMove);
            toStack.grow(toMove);
            return toMove;
        }

        return 0;
    }
}
