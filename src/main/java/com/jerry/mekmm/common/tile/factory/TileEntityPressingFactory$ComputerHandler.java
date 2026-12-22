package com.jerry.mekmm.common.tile.factory;

import mekanism.common.integration.computer.*;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.MethodFactory;

@MethodFactory(target = TileEntityPressingFactory.class)
public class TileEntityPressingFactory$ComputerHandler extends ComputerMethodFactory<TileEntityPressingFactory> {

    public TileEntityPressingFactory$ComputerHandler() {
        register(MethodData.builder("getSecondaryInput", TileEntityPressingFactory$ComputerHandler::secondarySlot$getSecondaryInput).returnType(Object.class).methodDescription("Get the contents of the secondary input slot."));
        register(MethodData.builder("getTertiaryInput", TileEntityPressingFactory$ComputerHandler::tertiarySlot$getTertiaryInput).returnType(Object.class).methodDescription("Get the contents of the tertiary input slot."));
    }

    public static Object secondarySlot$getSecondaryInput(TileEntityPressingFactory subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(ComputerIInventorySlotWrapper.getStack(subject.secondarySlot));
    }

    public static Object tertiarySlot$getTertiaryInput(TileEntityPressingFactory subject, BaseComputerHelper helper) throws ComputerException {
        return helper.convert(ComputerIInventorySlotWrapper.getStack(subject.tertiarySlot));
    }
}
