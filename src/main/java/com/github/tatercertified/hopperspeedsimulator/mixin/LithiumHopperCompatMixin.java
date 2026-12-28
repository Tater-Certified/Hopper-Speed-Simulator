/**
 * Copyright (c) 2026 QPCrummer
 * This project is Licensed under <a href="https://github.com/Tater-Certified/Hopper-Speed-Simulator/blob/main/LICENSE">MIT</a>
 */
package com.github.tatercertified.hopperspeedsimulator.mixin;

import com.bawnorton.mixinsquared.TargetHandler;
import com.github.tatercertified.hopperspeedsimulator.HopperSpeedSimGameRules;
import com.github.tatercertified.hopperspeedsimulator.compat.LithiumCompatHopperBlockEntityDataInterface;
import com.github.tatercertified.hopperspeedsimulator.compat.LithiumHopperHelperUtils;
import com.github.tatercertified.mixinconstraints.annotations.IfModLoaded;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.Hopper;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;


@IfModLoaded(value = "lithium")
@Mixin(value = HopperBlockEntity.class, priority = 1500)
public abstract class LithiumHopperCompatMixin {

    /**
     * Fix lithium defaulting to a single item per transfer
     */
    @TargetHandler(mixin = "net.caffeinemc.mods.lithium.mixin.block.hopper.HopperBlockEntityMixin", name = "lithiumExtract")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/Container;removeItem(II)Lnet/minecraft/world/item/ItemStack;"))
    private static ItemStack hopperspeedsim$lithiumCompatLithiumExtractRemoveCount(Container instance, int i, int j, Operation<ItemStack> original, @Local(argsOnly = true) Hopper to, @Local(argsOnly = true) Level level) {
        ((LithiumCompatHopperBlockEntityDataInterface)to).setFromContainer(instance);
        return original.call(instance, i, ((ServerLevel) level).getGameRules().get(HopperSpeedSimGameRules.ITEMS_PER_TRANSFER));
    }

    /**
     * Fix lithium using their own tryMoveSingleItem method when I need to move multiple
     */
    @TargetHandler(mixin = "net.caffeinemc.mods.lithium.mixin.block.hopper.HopperBlockEntityMixin", name = "lithiumExtract")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/lithium/common/hopper/HopperHelper;tryMoveSingleItem(Lnet/minecraft/world/Container;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/Direction;)Z"))
    private static boolean hopperspeedsim$lithiumCompatLithiumExtract(Container _to, ItemStack stack, Direction fromDirection, Operation<Boolean> original, @Local(argsOnly = true) Hopper to) {
        if (stack.count() == 1) {
            return original.call(_to, stack, fromDirection);
        } else {
            // At least moved one item
            int transferred = LithiumHopperHelperUtils.tryMoveItems(_to, stack, stack.count(), fromDirection);
            if (transferred == stack.getCount()) {
                // Full move
                return true;
            } else if (transferred > 0) {
                // Partial move
                _to.setChanged();
                ((LithiumCompatHopperBlockEntityDataInterface)to).getFromContainer().setChanged();
            }
            ((LithiumCompatHopperBlockEntityDataInterface)to).setHopperTransferred(transferred);
            return false;
        }
    }

    /**
     * Prevent item loss. I have to do it this way because MixinSquared doesn't support getting local variables (besides args)
     */
    @TargetHandler(mixin = "net.caffeinemc.mods.lithium.mixin.block.hopper.HopperBlockEntityMixin", name = "lithiumExtract")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/ItemStack;setCount(I)V"))
    private static void hopperspeedsim$lithiumCompatSetHopperLeftovers(ItemStack instance, int count, Operation<Void> original, @Local(argsOnly = true) Hopper to, @Local(argsOnly = true) Level level) {
        int refundAmount = ((ServerLevel) level).getGameRules().get(HopperSpeedSimGameRules.ITEMS_PER_TRANSFER) - ((LithiumCompatHopperBlockEntityDataInterface)to).getHopperTransferred();
        original.call(instance, instance.count() + refundAmount);
    }

    /**
     * Prevent item loss. I have to do it this way because MixinSquared doesn't support getting local variables (besides args)
     */
    @TargetHandler(mixin = "net.caffeinemc.mods.lithium.mixin.block.hopper.HopperBlockEntityMixin", name = "lithiumExtract")
    @ModifyArg(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/lithium/common/hopper/LithiumStackList;rollbackModCount(II)V"), index = 0)
    private static int hopperspeedsim$lithiumCompatSetHopperModuloValue(int amount, @Local(argsOnly = true) Hopper to) {
        return ((LithiumCompatHopperBlockEntityDataInterface)to).getHopperTransferred();
    }

    /**
     * Fix lithium using their own tryMoveSingleItem method when I need to move multiple
     */
    @TargetHandler(mixin = "net.caffeinemc.mods.lithium.mixin.block.hopper.HopperBlockEntityMixin", name = "lithiumInsert")
    @WrapOperation(method = "@MixinSquared:Handler", at = @At(value = "INVOKE", target = "Lnet/caffeinemc/mods/lithium/common/hopper/HopperHelper;tryMoveSingleItem(Lnet/minecraft/world/Container;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/Direction;)Z"))
    private static boolean hopperspeedsim$lithiumCompatLithiumInsert(Container _to, ItemStack stack, Direction fromDirection, Operation<Boolean> original, @Local(argsOnly = true) Level level) {
        int moveAmount = ((ServerLevel) level).getGameRules().get(HopperSpeedSimGameRules.ITEMS_PER_TRANSFER);
        if (moveAmount == 1) {
            return original.call(_to, stack, fromDirection);
        } else {
            // At least moved one item
            return LithiumHopperHelperUtils.tryMoveItems(_to, stack, moveAmount, fromDirection) > 0;
        }
    }

    /**
     * Fixes an initial delay to wake up the hoppers when they are supposed to be transferring faster than 8 ticks
     */
    @TargetHandler(mixin = "net.caffeinemc.mods.lithium.mixin.block.hopper.HopperBlockEntityMixin", name = "lithiumInsert")
    @ModifyConstant(method = "@MixinSquared:Handler", constant = {
            @Constant(intValue = 8),
            @Constant(intValue = 7) })
    private static int hopperspeedsim$lithiumCompatModifyTicks(int original, @Local(argsOnly = true) Level level) {
        int ticks = ((ServerLevel) level).getGameRules().get(HopperSpeedSimGameRules.TICKS_PER_TRANSFER);
        return original == 8 ? Math.max(2, ticks) : Math.max(1, ticks - 1);
    }
}
