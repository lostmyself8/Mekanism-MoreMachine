package com.jerry.mekmm;

import com.jerry.mekaf.common.registries.AdvancedFactoryBlocks;
import com.jerry.mekaf.common.registries.AdvancedFactoryContainerTypes;
import com.jerry.mekaf.common.registries.AdvancedFactoryTileEntityTypes;

import com.jerry.mekmm.common.config.MoreMachineConfig;
import com.jerry.mekmm.common.integration.MoreMachineHooks;
import com.jerry.mekmm.common.network.MoreMachinePacketHandler;
import com.jerry.mekmm.common.recipe.MoreMachineRecipeType;
import com.jerry.mekmm.common.registries.*;

import mekanism.common.Mekanism;
import mekanism.common.base.IModModule;
import mekanism.common.lib.Version;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModContainer;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

import com.jerry.meklg.common.registries.LargeGeneratorsBlocks;
import com.jerry.meklg.common.registries.LargeGeneratorsContainerTypes;
import com.jerry.meklg.common.registries.LargeGeneratorsTileEntityTypes;
import com.jerry.meklm.common.registries.LargeMachineBlocks;
import com.jerry.meklm.common.registries.LargeMachineContainerTypes;
import com.jerry.meklm.common.registries.LargeMachineTileEntityTypes;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(Mekmm.MOD_ID)
public class Mekmm implements IModModule {

    public static final String MOD_ID = "mekmm";
    public static final String MOD_NAME = "MekanismMoreMachine";
    public static final Logger LOGGER = LogManager.getLogger(MOD_NAME);

    /**
     * Mekanism More Machine Packet Pipeline
     */
    private final MoreMachinePacketHandler packetHandler;

    /**
     * Mekanism More Machine mod instance
     */
    public static Mekmm instance;

    /**
     * Mekanism More Machine hooks instance
     */
    public static final MoreMachineHooks hooks = new MoreMachineHooks();

    /**
     * Mekanism More Machine version number
     */
    public final Version versionNumber;

    public Mekmm(FMLJavaModLoadingContext context) {
        hooks.hookConstructor();
        Mekanism.addModule(instance = this);

        IEventBus modEventBus = context.getModEventBus();
        ModContainer modContainer = context.getContainer();
        modEventBus.addListener(this::commonSetup);
        MoreMachineRecipeType.register();
        MoreMachineConfig.registerConfigs(modContainer);
        versionNumber = new Version(modContainer);

        MoreMachineItems.MM_ITEMS.register(modEventBus);
        MoreMachineBlocks.MM_BLOCKS.register(modEventBus);
        MoreMachineTileEntityTypes.MM_TILE_ENTITY_TYPES.register(modEventBus);
        MoreMachineContainerTypes.MM_CONTAINER_TYPES.register(modEventBus);
        MoreMachineCreativeTabs.MM_CREATIVE_TABS.register(modEventBus);
        MoreMachineRecipeSerializers.MM_RECIPE_SERIALIZERS.register(modEventBus);
        MoreMachineGas.MM_GASES.register(modEventBus);

        registerAdvancedFactory(modEventBus);
        registerLargeMachine(modEventBus);
        registerLargeGenerator(modEventBus);

        packetHandler = new MoreMachinePacketHandler();
    }

    public static MoreMachinePacketHandler packetHandler() {
        return instance.packetHandler;
    }

    public static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        packetHandler.initialize();
    }

    // 注册高级工厂
    private void registerAdvancedFactory(IEventBus modEventBus) {
        AdvancedFactoryBlocks.AF_BLOCKS.register(modEventBus);
        AdvancedFactoryTileEntityTypes.AF_TILE_ENTITY_TYPES.register(modEventBus);
        AdvancedFactoryContainerTypes.AF_CONTAINER_TYPES.register(modEventBus);
    }

    // 注册大型机器
    private void registerLargeMachine(IEventBus modEventBus) {
        LargeMachineBlocks.LM_BLOCKS.register(modEventBus);
        LargeMachineTileEntityTypes.LM_TILE_ENTITY_TYPES.register(modEventBus);
        LargeMachineContainerTypes.LM_CONTAINER_TYPES.register(modEventBus);
    }

    // 注册大型发电机
    private void registerLargeGenerator(IEventBus modEventBus) {
        if (hooks.MGLoaded) {
            LargeGeneratorsBlocks.LG_BLOCKS.register(modEventBus);
            LargeGeneratorsTileEntityTypes.LG_TILE_ENTITY_TYPES.register(modEventBus);
            LargeGeneratorsContainerTypes.LG_CONTAINER_TYPES.register(modEventBus);
        }
    }

    @Override
    public Version getVersion() {
        return versionNumber;
    }

    @Override
    public String getName() {
        return "MoreMachine";
    }

    @Override
    public void resetClient() {}
}
