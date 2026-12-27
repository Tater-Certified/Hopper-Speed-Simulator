/**
 * Copyright (c) 2026 QPCrummer
 * This project is Licensed under <a href="https://github.com/Tater-Certified/Hopper-Speed-Simulator/blob/main/LICENSE">MIT</a>
 */
package com.github.tatercertified.hopperspeedsimulator.mixin;

import com.github.tatercertified.hopperspeedsimulator.HopperSpeedSimGameRules;
import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleCategory;
import net.minecraft.world.level.gamerules.GameRules;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRules .class)
public abstract class GameRuleRegistrationMixin {
    @Shadow
    private static GameRule<Integer> registerInteger(String id, GameRuleCategory category, int defaultValue, int min) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @Inject(
            method = "<clinit>",
            at =
            @At(
                    value = "FIELD",
                    target =
                            "Lnet/minecraft/world/level/gamerules/GameRules;FIRE_SPREAD_RADIUS_AROUND_PLAYER:Lnet/minecraft/world/level/gamerules/GameRule;",
                    opcode = Opcodes.PUTSTATIC))
    private static void nodim$registerGameRules(CallbackInfo ci) {
        HopperSpeedSimGameRules.ITEMS_PER_TRANSFER = registerInteger("items_per_hopper_transfer", GameRuleCategory.MISC, 1, 1);
        HopperSpeedSimGameRules.TICKS_PER_TRANSFER = registerInteger("ticks_per_hopper_transfer", GameRuleCategory.MISC, 8, 1);
    }
}
