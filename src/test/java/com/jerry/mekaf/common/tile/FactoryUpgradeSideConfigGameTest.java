package com.jerry.mekaf.common.tile;

import com.jerry.mekaf.common.content.blocktype.AdvancedFactoryType;
import com.jerry.mekaf.common.registries.AdvancedFactoryBlocks;
import com.jerry.mekaf.common.tile.factory.TileEntityCentrifugingFactory;
import com.jerry.mekaf.common.tile.factory.TileEntityCrystallizingFactory;
import com.jerry.mekaf.common.tile.factory.TileEntityDissolvingFactory;
import com.jerry.mekaf.common.tile.factory.TileEntityItemStackToChemicalStackFactory;

import com.jerry.mekmm.common.content.blocktype.MoreMachineFactoryType;
import com.jerry.mekmm.common.registries.MoreMachineBlocks;
import com.jerry.mekmm.common.tile.factory.TileEntityPlantingFactory;

import mekanism.api.RelativeSide;
import mekanism.common.attachments.component.AttachedSideConfig;
import mekanism.common.attachments.component.AttachedSideConfig.LightConfigInfo;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.registries.MekanismItems;
import mekanism.common.tier.FactoryTier;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.machine.TileEntityChemicalCrystallizer;
import mekanism.common.tile.machine.TileEntityChemicalDissolutionChamber;
import mekanism.common.tile.machine.TileEntityChemicalOxidizer;
import mekanism.common.tile.machine.TileEntityIsotopicCentrifuge;
import mekanism.common.tile.machine.TileEntityPigmentExtractor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.HopperBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.EnumMap;
import java.util.Map;

@GameTestHolder("mekmm")
@PrefixGameTestTemplate(false)
public class FactoryUpgradeSideConfigGameTest {

    private static final String TEMPLATE = "triple_item_swap";

    private static InteractionResult applyInstaller(GameTestHelper helper, BlockPos relativePos, ItemStack installer) {
        BlockPos absolutePos = helper.absolutePos(relativePos);
        var player = helper.makeMockPlayer(GameType.CREATIVE);
        player.setItemInHand(InteractionHand.MAIN_HAND, installer);
        var hit = new BlockHitResult(Vec3.atCenterOf(absolutePos), Direction.NORTH, absolutePos, false);
        return installer.getItem().useOn(new UseOnContext(helper.getLevel(), player, InteractionHand.MAIN_HAND, installer, hit));
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 100)
    public static void oxidizerUpgradeRemapsInputOutputAndPreservesHopperInput(GameTestHelper helper) {
        BlockPos machinePos = new BlockPos(2, 1, 2);
        helper.setBlock(machinePos, MekanismBlocks.CHEMICAL_OXIDIZER.get());
        TileEntityChemicalOxidizer oxidizer = (TileEntityChemicalOxidizer) helper.getBlockEntity(machinePos);
        ConfigInfo itemConfig = oxidizer.getConfig().getConfig(TransmissionType.ITEM);
        helper.assertTrue(itemConfig != null, "Oxidizer must have an ITEM side config");
        itemConfig.setDataType(DataType.INPUT_OUTPUT, RelativeSide.LEFT);
        itemConfig.setDataType(DataType.OUTPUT, RelativeSide.RIGHT);
        itemConfig.setDataType(DataType.INPUT, RelativeSide.TOP);
        itemConfig.setDataType(DataType.ENERGY, RelativeSide.BACK);
        itemConfig.setDataType(DataType.NONE, RelativeSide.FRONT);
        oxidizer.getConfig().sideChanged(TransmissionType.ITEM, RelativeSide.LEFT);
        oxidizer.getConfig().sideChanged(TransmissionType.ITEM, RelativeSide.RIGHT);

        Direction leftWorldSide = RelativeSide.LEFT.getDirection(oxidizer.getDirection());
        BlockPos hopperPos = machinePos.relative(leftWorldSide);
        helper.setBlock(hopperPos, Blocks.HOPPER.defaultBlockState().setValue(HopperBlock.FACING, leftWorldSide.getOpposite()));
        HopperBlockEntity hopper = (HopperBlockEntity) helper.getBlockEntity(hopperPos);
        hopper.setItem(0, new ItemStack(Items.REDSTONE, 4));

        InteractionResult result = applyInstaller(helper, machinePos, new ItemStack(MekanismItems.BASIC_TIER_INSTALLER.get()));
        helper.assertTrue(result == InteractionResult.CONSUME, "Basic tier installer must upgrade Chemical Oxidizer");

        var upgraded = helper.getBlockEntity(machinePos);
        helper.assertTrue(upgraded instanceof TileEntityItemStackToChemicalStackFactory, "Upgraded block must be Oxidizing Factory");
        TileEntityItemStackToChemicalStackFactory factory = (TileEntityItemStackToChemicalStackFactory) upgraded;
        ConfigInfo factoryItemConfig = factory.getConfig().getConfig(TransmissionType.ITEM);
        helper.assertTrue(factoryItemConfig != null, "Oxidizing Factory must have an ITEM side config");
        helper.assertTrue(factoryItemConfig.getDataType(RelativeSide.LEFT) == DataType.INPUT,
                "Unsupported ITEM INPUT_OUTPUT on Oxidizing Factory must remap to INPUT, got " + factoryItemConfig.getDataType(RelativeSide.LEFT));
        helper.assertTrue(factoryItemConfig.getDataType(RelativeSide.RIGHT) == DataType.NONE,
                "Unsupported ITEM OUTPUT on Oxidizing Factory must remap to NONE, got " + factoryItemConfig.getDataType(RelativeSide.RIGHT));
        helper.assertTrue(factoryItemConfig.getDataType(RelativeSide.TOP) == DataType.INPUT, "Supported ITEM INPUT must be preserved");
        helper.assertTrue(factoryItemConfig.getDataType(RelativeSide.BACK) == DataType.ENERGY, "Supported ITEM ENERGY must be preserved");
        helper.assertTrue(factoryItemConfig.getDataType(RelativeSide.FRONT) == DataType.NONE, "ITEM NONE must be preserved");

        IItemHandler handler = helper.getLevel().getCapability(Capabilities.ITEM.block(), helper.absolutePos(machinePos), leftWorldSide);
        helper.assertTrue(handler != null, "ITEM capability on remapped LEFT side must remain exposed after tier upgrade");

        helper.succeedWhen(() -> {
            int inserted = 0;
            for (var slot : factory.getInventorySlots(null)) {
                ItemStack stack = slot.getStack();
                if (stack.is(Items.REDSTONE)) {
                    inserted += stack.getCount();
                }
            }
            helper.assertTrue(inserted >= 1, "Hopper must continue inserting redstone into upgraded Oxidizing Factory");
        });
    }

    @GameTest(template = TEMPLATE)
    public static void dissolvingAndPigmentExtractingUpgradesRemapUnsupportedItemSides(GameTestHelper helper) {
        BlockPos dissolutionPos = new BlockPos(1, 1, 1);
        helper.setBlock(dissolutionPos, MekanismBlocks.CHEMICAL_DISSOLUTION_CHAMBER.get());
        TileEntityChemicalDissolutionChamber dissolution = (TileEntityChemicalDissolutionChamber) helper.getBlockEntity(dissolutionPos);
        ConfigInfo dissolutionItem = dissolution.getConfig().getConfig(TransmissionType.ITEM);
        ConfigInfo dissolutionChem = dissolution.getConfig().getConfig(TransmissionType.CHEMICAL);
        dissolutionItem.setDataType(DataType.INPUT_OUTPUT, RelativeSide.LEFT);
        dissolutionItem.setDataType(DataType.OUTPUT, RelativeSide.RIGHT);
        dissolutionItem.setDataType(DataType.EXTRA, RelativeSide.BOTTOM);
        dissolutionItem.setDataType(DataType.ENERGY, RelativeSide.BACK);
        dissolutionChem.setDataType(DataType.INPUT_OUTPUT, RelativeSide.FRONT);

        helper.assertTrue(applyInstaller(helper, dissolutionPos, new ItemStack(MekanismItems.BASIC_TIER_INSTALLER.get())) == InteractionResult.CONSUME,
                "Basic tier installer must upgrade Dissolution Chamber");
        TileEntityDissolvingFactory dissolvingFactory = (TileEntityDissolvingFactory) helper.getBlockEntity(dissolutionPos);
        ConfigInfo upgradedDissolutionItem = dissolvingFactory.getConfig().getConfig(TransmissionType.ITEM);
        ConfigInfo upgradedDissolutionChem = dissolvingFactory.getConfig().getConfig(TransmissionType.CHEMICAL);
        helper.assertTrue(upgradedDissolutionItem.getDataType(RelativeSide.LEFT) == DataType.INPUT,
                "Dissolving Factory must remap ITEM INPUT_OUTPUT to INPUT");
        helper.assertTrue(upgradedDissolutionItem.getDataType(RelativeSide.RIGHT) == DataType.NONE,
                "Dissolving Factory must remap ITEM OUTPUT to NONE");
        helper.assertTrue(upgradedDissolutionItem.getDataType(RelativeSide.BOTTOM) == DataType.EXTRA,
                "Dissolving Factory must preserve ITEM EXTRA");
        helper.assertTrue(upgradedDissolutionItem.getDataType(RelativeSide.BACK) == DataType.ENERGY,
                "Dissolving Factory must preserve ITEM ENERGY");
        helper.assertTrue(upgradedDissolutionChem.getDataType(RelativeSide.FRONT) == DataType.INPUT_OUTPUT,
                "Dissolving Factory must preserve supported CHEMICAL INPUT_OUTPUT");
        Direction dissolutionLeft = RelativeSide.LEFT.getDirection(dissolvingFactory.getDirection());
        helper.assertTrue(helper.getLevel().getCapability(Capabilities.ITEM.block(), helper.absolutePos(dissolutionPos), dissolutionLeft) != null,
                "Dissolving Factory must expose ITEM capability on remapped INPUT side");

        BlockPos extractorPos = new BlockPos(3, 1, 1);
        helper.setBlock(extractorPos, MekanismBlocks.PIGMENT_EXTRACTOR.get());
        TileEntityPigmentExtractor extractor = (TileEntityPigmentExtractor) helper.getBlockEntity(extractorPos);
        ConfigInfo extractorItem = extractor.getConfig().getConfig(TransmissionType.ITEM);
        extractorItem.setDataType(DataType.INPUT_OUTPUT, RelativeSide.LEFT);
        extractorItem.setDataType(DataType.OUTPUT, RelativeSide.RIGHT);

        helper.assertTrue(applyInstaller(helper, extractorPos, new ItemStack(MekanismItems.BASIC_TIER_INSTALLER.get())) == InteractionResult.CONSUME,
                "Basic tier installer must upgrade Pigment Extractor");
        TileEntityItemStackToChemicalStackFactory pigmentFactory = (TileEntityItemStackToChemicalStackFactory) helper.getBlockEntity(extractorPos);
        ConfigInfo upgradedExtractorItem = pigmentFactory.getConfig().getConfig(TransmissionType.ITEM);
        helper.assertTrue(upgradedExtractorItem.getDataType(RelativeSide.LEFT) == DataType.INPUT,
                "Pigment Extracting Factory must remap ITEM INPUT_OUTPUT to INPUT");
        helper.assertTrue(upgradedExtractorItem.getDataType(RelativeSide.RIGHT) == DataType.NONE,
                "Pigment Extracting Factory must remap ITEM OUTPUT to NONE");
        Direction pigmentLeft = RelativeSide.LEFT.getDirection(pigmentFactory.getDirection());
        helper.assertTrue(helper.getLevel().getCapability(Capabilities.ITEM.block(), helper.absolutePos(extractorPos), pigmentLeft) != null,
                "Pigment Extracting Factory must expose ITEM capability on remapped INPUT side");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void crystallizerAndCentrifugeUpgradesRemapUnsupportedItemSides(GameTestHelper helper) {
        BlockPos crystallizerPos = new BlockPos(1, 1, 1);
        helper.setBlock(crystallizerPos, MekanismBlocks.CHEMICAL_CRYSTALLIZER.get());
        TileEntityChemicalCrystallizer crystallizer = (TileEntityChemicalCrystallizer) helper.getBlockEntity(crystallizerPos);
        ConfigInfo crystallizerItem = crystallizer.getConfig().getConfig(TransmissionType.ITEM);
        crystallizerItem.setDataType(DataType.INPUT_OUTPUT, RelativeSide.RIGHT);
        crystallizerItem.setDataType(DataType.INPUT, RelativeSide.LEFT);
        crystallizerItem.setDataType(DataType.ENERGY, RelativeSide.BACK);

        helper.assertTrue(applyInstaller(helper, crystallizerPos, new ItemStack(MekanismItems.BASIC_TIER_INSTALLER.get())) == InteractionResult.CONSUME,
                "Basic tier installer must upgrade Chemical Crystallizer");
        TileEntityCrystallizingFactory crystallizingFactory = (TileEntityCrystallizingFactory) helper.getBlockEntity(crystallizerPos);
        ConfigInfo upgradedCrystallizerItem = crystallizingFactory.getConfig().getConfig(TransmissionType.ITEM);
        helper.assertTrue(upgradedCrystallizerItem.getDataType(RelativeSide.RIGHT) == DataType.OUTPUT,
                "Crystallizing Factory must remap ITEM INPUT_OUTPUT to OUTPUT");
        helper.assertTrue(upgradedCrystallizerItem.getDataType(RelativeSide.LEFT) == DataType.NONE,
                "Crystallizing Factory must remap unsupported ITEM INPUT to NONE");
        helper.assertTrue(upgradedCrystallizerItem.getDataType(RelativeSide.BACK) == DataType.ENERGY,
                "Crystallizing Factory must preserve ITEM ENERGY");
        Direction rightSide = RelativeSide.RIGHT.getDirection(crystallizingFactory.getDirection());
        IItemHandler outputHandler = helper.getLevel().getCapability(Capabilities.ITEM.block(), helper.absolutePos(crystallizerPos), rightSide);
        helper.assertTrue(outputHandler != null, "Crystallizing Factory must expose ITEM capability on remapped OUTPUT side");
        crystallizingFactory.outputSlot[0].setStack(new ItemStack(Items.IRON_INGOT, 2));
        ItemStack extracted = outputHandler.extractItem(0, 1, false);
        helper.assertTrue(extracted.is(Items.IRON_INGOT) && extracted.getCount() == 1,
                "Remapped OUTPUT side on Crystallizing Factory must allow extracting crystallized output");

        BlockPos centrifugePos = new BlockPos(3, 1, 1);
        helper.setBlock(centrifugePos, MekanismBlocks.ISOTOPIC_CENTRIFUGE.get());
        TileEntityIsotopicCentrifuge centrifuge = (TileEntityIsotopicCentrifuge) helper.getBlockEntity(centrifugePos);
        ConfigInfo centrifugeItem = centrifuge.getConfig().getConfig(TransmissionType.ITEM);
        ConfigInfo centrifugeChem = centrifuge.getConfig().getConfig(TransmissionType.CHEMICAL);
        centrifugeItem.setDataType(DataType.INPUT_OUTPUT, RelativeSide.LEFT);
        centrifugeItem.setDataType(DataType.INPUT, RelativeSide.FRONT);
        centrifugeItem.setDataType(DataType.OUTPUT, RelativeSide.RIGHT);
        centrifugeItem.setDataType(DataType.ENERGY, RelativeSide.BACK);
        centrifugeChem.setDataType(DataType.INPUT_OUTPUT, RelativeSide.LEFT);

        helper.assertTrue(applyInstaller(helper, centrifugePos, new ItemStack(MekanismItems.BASIC_TIER_INSTALLER.get())) == InteractionResult.CONSUME,
                "Basic tier installer must upgrade Isotopic Centrifuge");
        TileEntityCentrifugingFactory centrifugingFactory = (TileEntityCentrifugingFactory) helper.getBlockEntity(centrifugePos);
        ConfigInfo upgradedCentrifugeItem = centrifugingFactory.getConfig().getConfig(TransmissionType.ITEM);
        ConfigInfo upgradedCentrifugeChem = centrifugingFactory.getConfig().getConfig(TransmissionType.CHEMICAL);
        helper.assertTrue(upgradedCentrifugeItem.getDataType(RelativeSide.LEFT) == DataType.NONE,
                "Centrifuging Factory must remap unsupported ITEM INPUT_OUTPUT to NONE");
        helper.assertTrue(upgradedCentrifugeItem.getDataType(RelativeSide.FRONT) == DataType.NONE,
                "Centrifuging Factory must remap unsupported ITEM INPUT to NONE");
        helper.assertTrue(upgradedCentrifugeItem.getDataType(RelativeSide.RIGHT) == DataType.NONE,
                "Centrifuging Factory must remap unsupported ITEM OUTPUT to NONE");
        helper.assertTrue(upgradedCentrifugeItem.getDataType(RelativeSide.BACK) == DataType.ENERGY,
                "Centrifuging Factory must preserve ITEM ENERGY");
        helper.assertTrue(upgradedCentrifugeChem.getDataType(RelativeSide.LEFT) == DataType.INPUT_OUTPUT,
                "Centrifuging Factory must preserve supported CHEMICAL INPUT_OUTPUT");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void configurationCardComponentsAndLoadSanitizeUnsupportedSides(GameTestHelper helper) {
        var provider = helper.getLevel().registryAccess();
        var player = helper.makeMockPlayer(GameType.CREATIVE);

        BlockPos oxidizerPos = new BlockPos(1, 1, 1);
        helper.setBlock(oxidizerPos, MekanismBlocks.CHEMICAL_OXIDIZER.get());
        TileEntityChemicalOxidizer oxidizer = (TileEntityChemicalOxidizer) helper.getBlockEntity(oxidizerPos);
        ConfigInfo oxidizerItem = oxidizer.getConfig().getConfig(TransmissionType.ITEM);
        oxidizerItem.setDataType(DataType.INPUT_OUTPUT, RelativeSide.LEFT);
        oxidizerItem.setDataType(DataType.OUTPUT, RelativeSide.RIGHT);
        CompoundTag configCardData = oxidizer.getConfigurationData(provider, player);

        BlockPos factoryPos = new BlockPos(3, 1, 1);
        helper.setBlock(factoryPos, AdvancedFactoryBlocks.getAdvancedFactory(FactoryTier.BASIC, AdvancedFactoryType.OXIDIZING).get());
        TileEntityItemStackToChemicalStackFactory factory = (TileEntityItemStackToChemicalStackFactory) helper.getBlockEntity(factoryPos);
        factory.setConfigurationData(provider, player, configCardData);
        ConfigInfo factoryItem = factory.getConfig().getConfig(TransmissionType.ITEM);
        helper.assertTrue(factoryItem.getDataType(RelativeSide.LEFT) == DataType.INPUT,
                "Configuration card transfer must remap ITEM INPUT_OUTPUT to INPUT");
        helper.assertTrue(factoryItem.getDataType(RelativeSide.RIGHT) == DataType.NONE,
                "Configuration card transfer must remap ITEM OUTPUT to NONE");

        Map<RelativeSide, DataType> rawItemSides = new EnumMap<>(RelativeSide.class);
        rawItemSides.put(RelativeSide.LEFT, DataType.INPUT_OUTPUT);
        rawItemSides.put(RelativeSide.RIGHT, DataType.OUTPUT);
        rawItemSides.put(RelativeSide.BACK, DataType.ENERGY);
        Map<TransmissionType, LightConfigInfo> rawConfigs = new EnumMap<>(TransmissionType.class);
        rawConfigs.put(TransmissionType.ITEM, new LightConfigInfo(rawItemSides, false));
        DataComponentMap components = DataComponentMap.builder()
                .set(MekanismDataComponents.SIDE_CONFIG.value(), new AttachedSideConfig(rawConfigs))
                .build();
        factory.applyComponents(components, net.minecraft.core.component.DataComponentPatch.EMPTY);
        helper.assertTrue(factoryItem.getDataType(RelativeSide.LEFT) == DataType.INPUT,
                "Applying SIDE_CONFIG component must remap ITEM INPUT_OUTPUT to INPUT");
        helper.assertTrue(factoryItem.getDataType(RelativeSide.RIGHT) == DataType.NONE,
                "Applying SIDE_CONFIG component must remap ITEM OUTPUT to NONE");
        helper.assertTrue(factoryItem.getDataType(RelativeSide.BACK) == DataType.ENERGY,
                "Applying SIDE_CONFIG component must preserve ITEM ENERGY");

        // Simulate loading an older world save whose NBT already persisted unsupported INPUT_OUTPUT/OUTPUT sides
        factoryItem.setDataType(DataType.INPUT_OUTPUT, RelativeSide.LEFT);
        factoryItem.setDataType(DataType.OUTPUT, RelativeSide.RIGHT);
        CompoundTag savedTag = factory.saveWithoutMetadata(provider);
        factoryItem.setDataType(DataType.NONE, RelativeSide.LEFT);
        factory.loadWithComponents(savedTag, provider);
        helper.assertTrue(factoryItem.getDataType(RelativeSide.LEFT) == DataType.INPUT,
                "Loading saved factory NBT must remap persisted ITEM INPUT_OUTPUT to INPUT");
        helper.assertTrue(factoryItem.getDataType(RelativeSide.RIGHT) == DataType.NONE,
                "Loading saved factory NBT must remap persisted ITEM OUTPUT to NONE");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void higherTierUpgradeAndMoreMachineFactorySanitization(GameTestHelper helper) {
        var provider = helper.getLevel().registryAccess();

        BlockPos oxidizerFactoryPos = new BlockPos(1, 1, 1);
        helper.setBlock(oxidizerFactoryPos, AdvancedFactoryBlocks.getAdvancedFactory(FactoryTier.BASIC, AdvancedFactoryType.OXIDIZING).get());
        TileEntityItemStackToChemicalStackFactory basicFactory = (TileEntityItemStackToChemicalStackFactory) helper.getBlockEntity(oxidizerFactoryPos);
        ConfigInfo basicItem = basicFactory.getConfig().getConfig(TransmissionType.ITEM);
        ConfigInfo basicChem = basicFactory.getConfig().getConfig(TransmissionType.CHEMICAL);
        basicItem.setDataType(DataType.INPUT, RelativeSide.LEFT);
        basicItem.setDataType(DataType.ENERGY, RelativeSide.BACK);
        basicItem.setDataType(DataType.NONE, RelativeSide.RIGHT);
        basicChem.setDataType(DataType.OUTPUT, RelativeSide.RIGHT);

        helper.assertTrue(applyInstaller(helper, oxidizerFactoryPos, new ItemStack(MekanismItems.ADVANCED_TIER_INSTALLER.get())) == InteractionResult.CONSUME,
                "Advanced tier installer must upgrade Basic Oxidizing Factory");
        TileEntityItemStackToChemicalStackFactory advancedFactory = (TileEntityItemStackToChemicalStackFactory) helper.getBlockEntity(oxidizerFactoryPos);
        helper.assertTrue(advancedFactory.tier == FactoryTier.ADVANCED, "Upgraded factory must be ADVANCED tier");
        ConfigInfo advancedItem = advancedFactory.getConfig().getConfig(TransmissionType.ITEM);
        ConfigInfo advancedChem = advancedFactory.getConfig().getConfig(TransmissionType.CHEMICAL);
        helper.assertTrue(advancedItem.getDataType(RelativeSide.LEFT) == DataType.INPUT, "Higher-tier upgrade must keep ITEM INPUT");
        helper.assertTrue(advancedItem.getDataType(RelativeSide.BACK) == DataType.ENERGY, "Higher-tier upgrade must keep ITEM ENERGY");
        helper.assertTrue(advancedItem.getDataType(RelativeSide.RIGHT) == DataType.NONE, "Higher-tier upgrade must keep ITEM NONE");
        helper.assertTrue(advancedChem.getDataType(RelativeSide.RIGHT) == DataType.OUTPUT, "Higher-tier upgrade must keep CHEMICAL OUTPUT");

        BlockPos plantingFactoryPos = new BlockPos(3, 1, 1);
        helper.setBlock(plantingFactoryPos, MoreMachineBlocks.getMoreMachineFactory(FactoryTier.BASIC, MoreMachineFactoryType.PLANTING_STATION).get());
        TileEntityPlantingFactory plantingFactory = (TileEntityPlantingFactory) helper.getBlockEntity(plantingFactoryPos);
        ConfigInfo plantingChem = plantingFactory.getConfig().getConfig(TransmissionType.CHEMICAL);
        ConfigInfo plantingItem = plantingFactory.getConfig().getConfig(TransmissionType.ITEM);
        plantingChem.setDataType(DataType.INPUT_OUTPUT, RelativeSide.LEFT);
        plantingChem.setDataType(DataType.OUTPUT, RelativeSide.RIGHT);
        plantingItem.setDataType(DataType.INPUT_OUTPUT, RelativeSide.FRONT);
        CompoundTag savedPlanting = plantingFactory.saveWithoutMetadata(provider);
        plantingChem.setDataType(DataType.NONE, RelativeSide.LEFT);
        plantingFactory.loadWithComponents(savedPlanting, provider);
        helper.assertTrue(plantingChem.getDataType(RelativeSide.LEFT) == DataType.INPUT,
                "Planting Factory must remap unsupported CHEMICAL INPUT_OUTPUT to INPUT");
        helper.assertTrue(plantingChem.getDataType(RelativeSide.RIGHT) == DataType.NONE,
                "Planting Factory must remap unsupported CHEMICAL OUTPUT to NONE");
        helper.assertTrue(plantingItem.getDataType(RelativeSide.FRONT) == DataType.INPUT_OUTPUT,
                "Planting Factory must preserve supported ITEM INPUT_OUTPUT");
        helper.succeed();
    }
}
