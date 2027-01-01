/**
 * Copyright (c) 2026 QPCrummer
 * This project is Licensed under <a href="https://github.com/Tater-Certified/Hopper-Speed-Simulator/blob/main/LICENSE">MIT</a>
 */
package com.github.tatercertified.hopperspeedsimulator.compat;

import net.minecraft.world.Container;

public interface LithiumCompatHopperBlockEntityDataInterface {
    int getHopperRefundAmount();
    void setHopperRefundAmount(int amount);
    Container getFromContainer();
    void setFromContainer(Container fromContainer);
}
