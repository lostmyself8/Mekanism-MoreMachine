package com.jerry.mekmm.client;

import com.jerry.mekaf.client.gui.machine.GuiAdvancedFactory;
import com.jerry.mekaf.common.registries.AdvancedFactoryContainerTypes;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.client.gui.GuiWirelessChargingStation;
import com.jerry.mekmm.client.gui.machine.*;
import com.jerry.mekmm.common.registries.MoreMachineBlocks;
import com.jerry.mekmm.common.registries.MoreMachineContainerTypes;

import mekanism.client.ClientRegistrationUtil;
import mekanism.client.model.baked.ExtensionBakedModel.TransformedBakedModel;
import mekanism.client.render.lib.QuadTransformation;

import net.minecraft.core.registries.Registries;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent.RegisterLayerDefinitions;
import net.minecraftforge.client.event.EntityRenderersEvent.RegisterRenderers;
import net.minecraftforge.client.event.ModelEvent.BakingCompleted;
import net.minecraftforge.client.event.ModelEvent.RegisterAdditional;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.registries.RegisterEvent;

import com.jerry.meklg.client.gui.GuiLargeGasGenerator;
import com.jerry.meklg.client.gui.GuiLargeHeatGenerator;
import com.jerry.meklg.client.gui.GuiLargeWindGenerator;
import com.jerry.meklg.client.model.ModelLargeWindGenerator;
import com.jerry.meklg.client.model.bake.LargeGasBurningGeneratorBakedModel;
import com.jerry.meklg.client.model.bake.LargeHeatGeneratorBakedModel;
import com.jerry.meklg.client.render.RenderLargeWindGenerator;
import com.jerry.meklg.client.render.item.RenderLargeWindGeneratorItem;
import com.jerry.meklg.common.registries.LargeGeneratorsBlocks;
import com.jerry.meklg.common.registries.LargeGeneratorsContainerTypes;
import com.jerry.meklg.common.registries.LargeGeneratorsTileEntityTypes;
import com.jerry.meklm.client.gui.*;
import com.jerry.meklm.client.model.LargeMachineModelCache;
import com.jerry.meklm.client.model.bake.*;
import com.jerry.meklm.client.render.tileentity.RenderLargeAntiprotonicNucleosynthesizer;
import com.jerry.meklm.client.render.tileentity.RenderLargePigmentMixer;
import com.jerry.meklm.common.registries.LargeMachineBlocks;
import com.jerry.meklm.common.registries.LargeMachineContainerTypes;
import com.jerry.meklm.common.registries.LargeMachineTileEntityTypes;

import static mekanism.client.ClientRegistration.addCustomModel;

@Mod.EventBusSubscriber(modid = Mekmm.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientRegistration {

    private ClientRegistration() {}

    @SubscribeEvent
    public static void init(FMLClientSetupEvent event) {
        addCustomModel(MoreMachineBlocks.WIRELESS_CHARGING_STATION, (orig, evt) -> new TransformedBakedModel<Void>(orig,
                QuadTransformation.translate(0, 1, 0)));

        addCustomModel(LargeMachineBlocks.BASIC_MAX_CHEMICAL_TANK, (orig, evt) -> new TransformedBakedModel<Void>(orig,
                QuadTransformation.translate(0, 1, 0)));
        addCustomModel(LargeMachineBlocks.ADVANCED_MAX_CHEMICAL_TANK, (orig, evt) -> new TransformedBakedModel<Void>(orig,
                QuadTransformation.translate(0, 1, 0)));
        addCustomModel(LargeMachineBlocks.ELITE_MAX_CHEMICAL_TANK, (orig, evt) -> new TransformedBakedModel<Void>(orig,
                QuadTransformation.translate(0, 1, 0)));
        addCustomModel(LargeMachineBlocks.ULTIMATE_MAX_CHEMICAL_TANK, (orig, evt) -> new TransformedBakedModel<Void>(orig,
                QuadTransformation.translate(0, 1, 0)));
        addCustomModel(LargeMachineBlocks.LARGE_ROTARY_CONDENSENTRATOR, (orig, evt) -> new LargeRotaryCondensentratorBakedModel(orig));
        addCustomModel(LargeMachineBlocks.LARGE_CHEMICAL_INFUSER, (orig, evt) -> new LargeChemicalInfuserBakedModel(orig));
        addCustomModel(LargeMachineBlocks.LARGE_ELECTROLYTIC_SEPARATOR, (orig, evt) -> new LargeElectrolyticSeparatorBakedModel(orig));
        addCustomModel(LargeMachineBlocks.LARGE_SOLAR_NEUTRON_ACTIVATOR, (orig, evt) -> new LargeSolarNeutronActivatorBakedModel(orig));
        addCustomModel(LargeMachineBlocks.LARGE_ANTIPROTONIC_NUCLEOSYNTHESIZER, (orig, evt) -> new LargeAntiprotonicNucleosynthesizerBakedModel(orig));
        addCustomModel(LargeMachineBlocks.LARGE_PIGMENT_MIXER, (orig, evt) -> new LargePigmentMixerBakedModel(orig));
        if (ModList.get().isLoaded("mekanismgenerators")) {
            addCustomModel(LargeGeneratorsBlocks.LARGE_HEAT_GENERATOR, ((original, evt) -> new LargeHeatGeneratorBakedModel(original)));
            addCustomModel(LargeGeneratorsBlocks.LARGE_GAS_BURNING_GENERATOR, ((original, evt) -> new LargeGasBurningGeneratorBakedModel(original)));
        }
    }

    @SubscribeEvent
    public static void registerRenderers(RegisterRenderers event) {
        ClientRegistrationUtil.bindTileEntityRenderer(event, RenderLargeAntiprotonicNucleosynthesizer::new, LargeMachineTileEntityTypes.LARGE_ANTIPROTONIC_NUCLEOSYNTHESIZER);
        event.registerBlockEntityRenderer(LargeMachineTileEntityTypes.LARGE_PIGMENT_MIXER.get(), RenderLargePigmentMixer::new);
        if (ModList.get().isLoaded("mekanismgenerators")) {
            event.registerBlockEntityRenderer(LargeGeneratorsTileEntityTypes.LARGE_WIND_GENERATOR.get(), RenderLargeWindGenerator::new);
        }
    }

    @SubscribeEvent
    public static void registerLayer(RegisterLayerDefinitions event) {
        if (ModList.get().isLoaded("mekanismgenerators")) {
            event.registerLayerDefinition(ModelLargeWindGenerator.LARGE_WIND_GENERATOR_LAYER, ModelLargeWindGenerator::createLayerDefinition);
        }
    }

    @SubscribeEvent
    public static void registerClientReloadListeners(RegisterClientReloadListenersEvent event) {
        if (ModList.get().isLoaded("mekanismgenerators")) {
            event.registerReloadListener(RenderLargeWindGeneratorItem.RENDERER);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void registerContainers(RegisterEvent event) {
        event.register(Registries.MENU, helper -> {
            ClientRegistrationUtil.registerScreen(MoreMachineContainerTypes.RECYCLER, GuiRecycler::new);
            ClientRegistrationUtil.registerScreen(MoreMachineContainerTypes.PLANTING_STATION, GuiPlantingStation::new);

            ClientRegistrationUtil.registerScreen(MoreMachineContainerTypes.CNC_STAMPER, GuiStamper::new);
            ClientRegistrationUtil.registerElectricScreen(MoreMachineContainerTypes.CNC_LATHE);
            ClientRegistrationUtil.registerElectricScreen(MoreMachineContainerTypes.CNC_ROLLING_MILL);
            ClientRegistrationUtil.registerScreen(MoreMachineContainerTypes.PRESSER, GuiPresser::new);

            ClientRegistrationUtil.registerScreen(MoreMachineContainerTypes.REPLICATOR, GuiReplicator::new);
            ClientRegistrationUtil.registerScreen(MoreMachineContainerTypes.FLUID_REPLICATOR, GuiFluidReplicator::new);

            ClientRegistrationUtil.registerScreen(MoreMachineContainerTypes.AMBIENT_GAS_COLLECTOR, GuiAmbientGasCollector::new);
            ClientRegistrationUtil.registerScreen(MoreMachineContainerTypes.WIRELESS_CHARGING_STATION, GuiWirelessChargingStation::new);

            ClientRegistrationUtil.registerScreen(MoreMachineContainerTypes.MM_FACTORY, GuiMoreMachineFactory::new);
            ClientRegistrationUtil.registerScreen(AdvancedFactoryContainerTypes.ADVANCED_FACTORY, GuiAdvancedFactory::new);
            // Large Machine
            ClientRegistrationUtil.registerScreen(LargeMachineContainerTypes.LARGE_CHEMICAL_TANK, GuiLargeChemicalTank::new);
            ClientRegistrationUtil.registerScreen(LargeMachineContainerTypes.LARGE_ROTARY_CONDENSENTRATOR, GuiLargeRotaryCondensentrator::new);
            ClientRegistrationUtil.registerScreen(LargeMachineContainerTypes.LARGE_CHEMICAL_INFUSER, GuiLargeChemicalInfuser::new);
            ClientRegistrationUtil.registerScreen(LargeMachineContainerTypes.LARGE_ELECTROLYTIC_SEPARATOR, GuiLargeElectrolyticSeparator::new);
            ClientRegistrationUtil.registerScreen(LargeMachineContainerTypes.LARGE_SOLAR_NEUTRON_ACTIVATOR, GuiLargeSolarNeutronActivator::new);
            ClientRegistrationUtil.registerScreen(LargeMachineContainerTypes.LARGE_ANTIPROTONIC_NUCLEOSYNTHESIZER, GuiLargeAntiprotonicNucleosynthesizer::new);
            ClientRegistrationUtil.registerScreen(LargeMachineContainerTypes.LARGE_PIGMENT_MIXER, GuiLargePigmentMixer::new);
            if (ModList.get().isLoaded("mekanismgenerators")) {
                ClientRegistrationUtil.registerScreen(LargeGeneratorsContainerTypes.LARGE_HEAT_GENERATOR, GuiLargeHeatGenerator::new);
                ClientRegistrationUtil.registerScreen(LargeGeneratorsContainerTypes.LARGE_GAS_BURNING_GENERATOR, GuiLargeGasGenerator::new);
                ClientRegistrationUtil.registerScreen(LargeGeneratorsContainerTypes.LARGE_WIND_GENERATOR, GuiLargeWindGenerator::new);
            }
        });
    }

    @SubscribeEvent
    public static void registerAdditionalModels(RegisterAdditional event) {
        LargeMachineModelCache.INSTANCE.setup(event);
    }

    @SubscribeEvent
    public static void onModelBake(BakingCompleted event) {
        LargeMachineModelCache.INSTANCE.onBake(event);
    }
}
