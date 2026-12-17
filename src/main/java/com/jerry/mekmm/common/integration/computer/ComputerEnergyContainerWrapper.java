package com.jerry.mekmm.common.integration.computer;

import mekanism.api.math.FloatingLong;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper;
import mekanism.common.integration.computer.annotation.WrappingComputerMethod.WrappingComputerMethodHelp;
import mekanism.common.integration.computer.annotation.WrappingComputerMethod.WrappingComputerMethodIndex;

public class ComputerEnergyContainerWrapper extends SpecialComputerMethodWrapper {

    @WrappingComputerMethodIndex(0)
    @WrappingComputerMethodHelp("Get the capacity of the %s.")
    public static FloatingLong getCapacity(MachineEnergyContainer<?> container) {
        return container.getMaxEnergy();
    }
}
