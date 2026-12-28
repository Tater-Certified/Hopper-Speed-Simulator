/**
 * Copyright (c) 2026 QPCrummer
 * This project is Licensed under <a href="https://github.com/Tater-Certified/Hopper-Speed-Simulator/blob/main/LICENSE">MIT</a>
 */
package com.github.tatercertified.hopperspeedsimulator.compat;

import net.minecraft.world.Container;

public interface LithiumCompatHopperBlockEntityDataInterface {
    int getHopperTransferred();
    void setHopperTransferred(int transferred);
    Container getFromContainer();
    void setFromContainer(Container fromContainer);
}
