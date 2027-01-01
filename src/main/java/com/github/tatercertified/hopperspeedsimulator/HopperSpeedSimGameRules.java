/**
 * Copyright (c) 2026 QPCrummer
 * This project is Licensed under <a href="https://github.com/Tater-Certified/Hopper-Speed-Simulator/blob/main/LICENSE">MIT</a>
 */
package com.github.tatercertified.hopperspeedsimulator;

import net.minecraft.world.level.gamerules.GameRule;

/**
 * Stores all GameRules for Hopper Speed Sim
 */
public class HopperSpeedSimGameRules {
    /**
     * The number of ticks to wait between successful hopper transfers.
     * Min value is 1 tick for transfer every tick.
     */
    public static GameRule<Integer> TICKS_PER_TRANSFER;

    /**
     * The maximum number of items to transfer per hopper transfer.
     * Min value is 1 item. Values over the max item stack size have no effect
     */
    public static GameRule<Integer> ITEMS_PER_TRANSFER;
}
