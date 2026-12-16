package com.jerry.mekmm.generated.mekmm;

import com.jerry.mekmm.common.tile.TileEntityWirelessChargingStation;
import com.jerry.mekmm.common.tile.TileEntityWirelessChargingStation$ComputerHandler;
import com.jerry.mekmm.common.tile.factory.TileEntityMoreMachineFactory;
import com.jerry.mekmm.common.tile.factory.TileEntityMoreMachineFactory$ComputerHandler;
import com.jerry.mekmm.common.tile.factory.TileEntityPlantingFactory;
import com.jerry.mekmm.common.tile.factory.TileEntityPlantingFactory$ComputerHandler;
import com.jerry.mekmm.common.tile.factory.TileEntityPressingFactory;
import com.jerry.mekmm.common.tile.factory.TileEntityPressingFactory$ComputerHandler;
import com.jerry.mekmm.common.tile.factory.TileEntityReplicatingFactory;
import com.jerry.mekmm.common.tile.factory.TileEntityReplicatingFactory$ComputerHandler;
import com.jerry.mekmm.common.tile.factory.TileEntityStampingFactory;
import com.jerry.mekmm.common.tile.factory.TileEntityStampingFactory$ComputerHandler;
import com.jerry.mekmm.common.tile.machine.TileEntityAmbientGasCollector;
import com.jerry.mekmm.common.tile.machine.TileEntityAmbientGasCollector$ComputerHandler;
import com.jerry.mekmm.common.tile.machine.TileEntityFluidReplicator;
import com.jerry.mekmm.common.tile.machine.TileEntityFluidReplicator$ComputerHandler;
import com.jerry.mekmm.common.tile.machine.TileEntityPlantingStation;
import com.jerry.mekmm.common.tile.machine.TileEntityPlantingStation$ComputerHandler;
import com.jerry.mekmm.common.tile.machine.TileEntityPresser;
import com.jerry.mekmm.common.tile.machine.TileEntityPresser$ComputerHandler;
import com.jerry.mekmm.common.tile.machine.TileEntityRecycler;
import com.jerry.mekmm.common.tile.machine.TileEntityRecycler$ComputerHandler;
import com.jerry.mekmm.common.tile.machine.TileEntityReplicator;
import com.jerry.mekmm.common.tile.machine.TileEntityReplicator$ComputerHandler;
import com.jerry.mekmm.common.tile.machine.TileEntityStamper;
import com.jerry.mekmm.common.tile.machine.TileEntityStamper$ComputerHandler;

import mekanism.common.integration.computer.FactoryRegistry;
import mekanism.common.integration.computer.IComputerMethodRegistry;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.prefab.TileEntityProgressMachine;

public class ComputerMethodRegistry_mekmm implements IComputerMethodRegistry {

    @Override
    public void register() {
        FactoryRegistry.register(TileEntityMoreMachineFactory.class, TileEntityMoreMachineFactory$ComputerHandler::new, TileEntityMekanism.class);
        FactoryRegistry.register(TileEntityPlantingFactory.class, TileEntityPlantingFactory$ComputerHandler::new, TileEntityMoreMachineFactory.class, TileEntityMekanism.class);
        FactoryRegistry.register(TileEntityPressingFactory.class, TileEntityPressingFactory$ComputerHandler::new, TileEntityMoreMachineFactory.class, TileEntityMekanism.class);
        FactoryRegistry.register(TileEntityReplicatingFactory.class, TileEntityReplicatingFactory$ComputerHandler::new, TileEntityMoreMachineFactory.class, TileEntityMekanism.class);
        FactoryRegistry.register(TileEntityStampingFactory.class, TileEntityStampingFactory$ComputerHandler::new, TileEntityMoreMachineFactory.class, TileEntityMekanism.class);
        FactoryRegistry.register(TileEntityAmbientGasCollector.class, TileEntityAmbientGasCollector$ComputerHandler::new, TileEntityMekanism.class);
        FactoryRegistry.register(TileEntityFluidReplicator.class, TileEntityFluidReplicator$ComputerHandler::new, TileEntityProgressMachine.class, TileEntityMekanism.class);
        FactoryRegistry.register(TileEntityPlantingStation.class, TileEntityPlantingStation$ComputerHandler::new, TileEntityProgressMachine.class, TileEntityMekanism.class);
        FactoryRegistry.register(TileEntityPresser.class, TileEntityPresser$ComputerHandler::new, TileEntityProgressMachine.class, TileEntityMekanism.class);
        FactoryRegistry.register(TileEntityRecycler.class, TileEntityRecycler$ComputerHandler::new, TileEntityProgressMachine.class, TileEntityMekanism.class);
        FactoryRegistry.register(TileEntityReplicator.class, TileEntityReplicator$ComputerHandler::new, TileEntityProgressMachine.class, TileEntityMekanism.class);
        FactoryRegistry.register(TileEntityStamper.class, TileEntityStamper$ComputerHandler::new, TileEntityProgressMachine.class, TileEntityMekanism.class);
        FactoryRegistry.register(TileEntityWirelessChargingStation.class, TileEntityWirelessChargingStation$ComputerHandler::new, TileEntityMekanism.class);
    }
}
