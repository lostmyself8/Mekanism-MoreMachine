package com.jerry.mekaf.common.tile;

import com.jerry.mekaf.common.content.blocktype.AdvancedFactoryType;
import com.jerry.mekaf.common.registries.AdvancedFactoryBlocks;
import com.jerry.mekaf.common.tile.base.TileEntityAdvancedFactoryBase;

import com.jerry.mekmm.Mekmm;

import mekanism.api.Upgrade;
import mekanism.api.inventory.IInventorySlot;
import mekanism.api.recipes.cache.CachedRecipe;
import mekanism.api.recipes.cache.CachedRecipe.OperationTracker.RecipeError;
import mekanism.api.text.EnumColor;
import mekanism.common.registries.MekanismFluids;
import mekanism.common.registries.MekanismGases;
import mekanism.common.registries.MekanismItems;
import mekanism.common.registries.MekanismPigments;
import mekanism.common.registries.MekanismSlurries;
import mekanism.common.resource.PrimaryResource;
import mekanism.common.tier.FactoryTier;
import mekanism.common.tile.machine.TileEntityPressurizedReactionChamber;
import mekanism.common.util.MekanismUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/** 使用 Mekanism 配方与实际服务端 tick 验证工序耗时、输出匹配和均分后的原料数量。 */
@GameTestHolder(Mekmm.MOD_ID)
@PrefixGameTestTemplate(false)
public class AdvancedFactoryGameTest {

    private static final String TEMPLATE = "empty_factory_test";
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    @GameTest(template = TEMPLATE)
    public static void dissolvingRespectsMergedOutputAndBatchSize(GameTestHelper helper) {
        var factory = (TileEntityDissolvingFactory) place(helper, AdvancedFactoryType.DISSOLVING);
        checkSpeed(helper, factory, 100);
        factory.injectTank.setStack(MekanismGases.SULFURIC_ACID.getStack(100));
        factory.outputSlurryTanks.get(1).setStack(MekanismSlurries.PROCESSED_RESOURCES.get(PrimaryResource.IRON).getDirtySlurry().getStack(1));
        factory.outputGasTanks.get(2).setStack(MekanismGases.OXYGEN.getStack(1));
        factory.inputItemSlots.get(0).setStack(new ItemStack(Items.RAW_IRON, 8));
        helper.succeedWhen(() -> checkCounts(helper, factory.inputItemSlots, 5, 3, 0));
    }

    @GameTest(template = TEMPLATE)
    public static void oxidizingReconsidersDrainedOutputs(GameTestHelper helper) {
        var factory = (TileEntityOxidizingFactory) place(helper, AdvancedFactoryType.OXIDIZING);
        checkSpeed(helper, factory, 100);
        var data = factory.getUpgradeData();
        data.outputTanks.get(1).setStack(MekanismGases.SULFUR_DIOXIDE.getStack(1));
        data.outputTanks.get(2).setStack(MekanismGases.BRINE.getStack(1));
        data.inputSlots.get(0).setStack(new ItemStack(MekanismItems.SULFUR_DUST, 6));
        helper.startSequence().thenWaitUntil(() -> checkCounts(helper, data.inputSlots, 3, 3, 0))
                .thenExecuteAfter(3, () -> data.outputTanks.get(2).setEmpty())
                .thenWaitUntil(() -> checkCounts(helper, data.inputSlots, 2, 2, 2)).thenSucceed();
    }

    @GameTest(template = TEMPLATE)
    public static void extractingRejectsWrongPigment(GameTestHelper helper) {
        var factory = (TileEntityPigmentExtractingFactory) place(helper, AdvancedFactoryType.PIGMENT_EXTRACTING);
        checkSpeed(helper, factory, 100);
        var data = factory.getUpgradeData();
        data.outputTanks.get(1).setStack(MekanismPigments.PIGMENT_COLOR_LOOKUP.get(EnumColor.RED).getStack(1));
        data.outputTanks.get(2).setStack(MekanismPigments.PIGMENT_COLOR_LOOKUP.get(EnumColor.DARK_BLUE).getStack(1));
        data.inputSlots.get(0).setStack(new ItemStack(Items.RED_DYE, 6));
        helper.succeedWhen(() -> checkCounts(helper, data.inputSlots, 3, 3, 0));
    }

    @GameTest(template = TEMPLATE)
    public static void liquifyingMatchesFoodAgainstExistingPaste(GameTestHelper helper) {
        var factory = (TileEntityLiquifyingFactory) place(helper, AdvancedFactoryType.LIQUIFYING);
        checkSpeed(helper, factory, 100);
        var data = factory.getUpgradeData();
        data.outputTanks.get(1).setStack(MekanismFluids.NUTRITIONAL_PASTE.getFluidStack(1));
        data.outputTanks.get(2).setStack(new FluidStack(Fluids.WATER, 1));
        data.inputSlots.get(0).setStack(new ItemStack(Items.APPLE, 6));
        helper.succeedWhen(() -> checkCounts(helper, data.inputSlots, 3, 3, 0));
    }

    @GameTest(template = TEMPLATE)
    public static void reactingKeepsSeparateRecipeDurations(GameTestHelper helper) {
        var factory = (TileEntityPressurizedReactingFactory) place(helper, AdvancedFactoryType.PRESSURISED_REACTING);
        helper.assertTrue(factory.getTicksRequired() == 100, "Wrong initial reaction duration");
        factory.inputFluidTank.setStack(new FluidStack(Fluids.WATER, 2_000));
        factory.inputGasTank.setStack(MekanismGases.OXYGEN.getStack(2_000));
        factory.inputItemSlots.get(0).setStack(new ItemStack(Items.OAK_LOG, 8));
        factory.inputItemSlots.get(1).setStack(new ItemStack(Items.COAL, 2));
        factory.outputItemSlots.get(2).setStack(new ItemStack(Items.DIAMOND));
        helper.startSequence().thenWaitUntil(() -> {
            helper.assertTrue(factory.getTicksRequired(0) == 600 && factory.getTicksRequired(1) == 100, "Recipe durations interfered");
            checkCounts(helper, factory.inputItemSlots, 8, 2, 0);
        }).thenExecute(() -> {
            helper.assertTrue(factory.getBaseTicksRequired() == 100, "Log recipe changed the factory's base duration");
            checkUpgradedDuration(helper, factory, 600);
            helper.assertTrue(factory.getTicksRequired(1) == MekanismUtils.getTicks(factory, 100), "Coal duration changed to log duration");
            factory.outputItemSlots.get(2).setEmpty();
            factory.outputGasTank.setStack(MekanismGases.ETHENE.getStack(1));
            helper.assertFalse(factory.inputProducesOutput(2, new ItemStack(Items.COAL), factory.outputItemSlots.get(2), factory.outputGasTank),
                    "Empty item slot masked incompatible gas");
            factory.outputGasTank.setStack(MekanismGases.HYDROGEN.getStack(1));
            factory.outputItemSlots.get(2).setStack(new ItemStack(MekanismItems.SULFUR_DUST));
        }).thenWaitUntil(() -> checkCounts(helper, factory.inputItemSlots, 8, 1, 1)).thenExecute(() -> {
            factory.onCachedRecipeChanged(null, 1);
            helper.assertTrue(factory.getTicksRequired(0) == MekanismUtils.getTicks(factory, 600), "Clearing coal reset the log duration");
            factory.onCachedRecipeChanged(null, 0);
            helper.assertTrue(factory.getTicksRequired(0) == MekanismUtils.getTicks(factory, 100), "Clearing logs did not restore the upgraded base duration");
        }).thenSucceed();
    }

    @GameTest(template = TEMPLATE)
    public static void washingCombinesUnevenSlurryAmounts(GameTestHelper helper) {
        var factory = (TileEntityWashingFactory) place(helper, AdvancedFactoryType.WASHING);
        var iron = MekanismSlurries.PROCESSED_RESOURCES.get(PrimaryResource.IRON);
        factory.fluidTank.setStack(new FluidStack(Fluids.WATER, 1_000));
        factory.inputSlurryTanks.get(0).setStack(iron.getDirtySlurry().getStack(9));
        factory.inputSlurryTanks.get(1).setStack(iron.getDirtySlurry().getStack(3));
        factory.outputSlurryTanks.get(2).setStack(iron.getCleanSlurry().getStack(1));
        helper.succeedWhen(() -> factory.inputSlurryTanks.forEach(tank -> helper.assertTrue(tank.getStack().equals(iron.getDirtySlurry().getStack(4)), "Dirty slurry was lost or unevenly distributed")));
    }

    @GameTest(template = TEMPLATE)
    public static void washingSkipsOccupiedProcessWithIncompatibleOutput(GameTestHelper helper) {
        var factory = (TileEntityWashingFactory) place(helper, AdvancedFactoryType.WASHING);
        var iron = MekanismSlurries.PROCESSED_RESOURCES.get(PrimaryResource.IRON);
        factory.fluidTank.setStack(new FluidStack(Fluids.WATER, 1_000));
        factory.inputSlurryTanks.get(0).setStack(iron.getDirtySlurry().getStack(1));
        factory.inputSlurryTanks.get(1).setStack(iron.getDirtySlurry().getStack(12));
        factory.outputSlurryTanks.get(0).setStack(MekanismSlurries.PROCESSED_RESOURCES.get(PrimaryResource.GOLD).getCleanSlurry().getStack(1));
        helper.succeedWhen(() -> {
            helper.assertTrue(factory.inputSlurryTanks.get(0).getStored() == 1, "Blocked tank received additional slurry");
            helper.assertTrue(factory.inputSlurryTanks.get(1).getStored() == 6 && factory.inputSlurryTanks.get(2).getStored() == 6,
                    "Usable tanks did not receive the remaining slurry");
        });
    }

    @GameTest(template = TEMPLATE)
    public static void centrifugingPreservesWholeBatches(GameTestHelper helper) {
        var factory = (TileEntityCentrifugingFactory) place(helper, AdvancedFactoryType.CENTRIFUGING);
        factory.inputGasTanks.get(0).setStack(MekanismGases.NUCLEAR_WASTE.getStack(13));
        factory.inputGasTanks.get(1).setStack(MekanismGases.NUCLEAR_WASTE.getStack(21));
        factory.outputGasTanks.get(2).setStack(MekanismGases.PLUTONIUM.getStack(1));
        helper.succeedWhen(() -> {
            for (int i = 0; i < 3; i++) {
                helper.assertTrue(factory.inputGasTanks.get(i).getStack().equals(MekanismGases.NUCLEAR_WASTE.getStack(i == 0 ? 14 : 10)),
                        "Centrifuge split a ten-unit batch or lost the remainder");
            }
        });
    }

    @GameTest(template = TEMPLATE)
    public static void crystallizingKeepsMergedInputsIsolated(GameTestHelper helper) {
        var factory = (TileEntityCrystallizingFactory) place(helper, AdvancedFactoryType.CRYSTALLIZING);
        checkSpeed(helper, factory, 200);
        var iron = MekanismSlurries.PROCESSED_RESOURCES.get(PrimaryResource.IRON).getCleanSlurry();
        factory.inputGasTanks.get(0).setStack(MekanismGases.LITHIUM.getStack(250));
        factory.inputSlurryTanks.get(1).setStack(iron.getStack(450));
        factory.outputItemSlots.get(2).setStack(new ItemStack(MekanismItems.LITHIUM_DUST));
        helper.succeedWhen(() -> {
            helper.assertTrue(factory.inputGasTanks.get(0).getStored() == 150 && factory.inputGasTanks.get(2).getStored() == 100,
                    "Crystallizer split the lithium batch incorrectly");
            helper.assertTrue(factory.inputGasTanks.get(1).isEmpty() && factory.inputSlurryTanks.get(1).getStack().equals(iron.getStack(450)) &&
                    factory.inputSlurryTanks.get(0).isEmpty() && factory.inputSlurryTanks.get(2).isEmpty(), "Merged tank contains more than one chemical");
        });
    }

    @GameTest(template = TEMPLATE)
    public static void centrifugingReportsReducedRateFromSecondProcess(GameTestHelper helper) {
        var factory = (TileEntityCentrifugingFactory) place(helper, AdvancedFactoryType.CENTRIFUGING);
        factory.inputGasTanks.get(1).setStack(MekanismGases.NUCLEAR_WASTE.getStack(100));
        checkProcessWarnings(helper, factory, factory.createNewCachedRecipe(factory.getRecipe(1), 1));
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void washingReportsReducedRateFromSecondProcess(GameTestHelper helper) {
        var factory = (TileEntityWashingFactory) place(helper, AdvancedFactoryType.WASHING);
        factory.fluidTank.setStack(new FluidStack(Fluids.WATER, 1_000));
        factory.inputSlurryTanks.get(1).setStack(MekanismSlurries.PROCESSED_RESOURCES.get(PrimaryResource.IRON).getDirtySlurry().getStack(100));
        checkProcessWarnings(helper, factory, factory.createNewCachedRecipe(factory.getRecipe(1), 1));
        helper.succeed();
    }

    private static void checkProcessWarnings(GameTestHelper helper, TileEntityAdvancedFactoryBase<?> factory, CachedRecipe<?> recipe) {
        helper.assertTrue(factory.getComponent().addUpgrades(Upgrade.SPEED, 1) == 1, "Could not increase operations per tick");
        var energy = factory.getEnergyContainer();
        var reduced = factory.getWarningCheck(RecipeError.NOT_ENOUGH_ENERGY_REDUCED_RATE, 0);
        var stopped = factory.getWarningCheck(RecipeError.NOT_ENOUGH_ENERGY, 0);
        // Mekanism 10.4 的 divideToInt 在单次耗能大于 1 J 时忽略储能的小数部分，需向上取整才能保证完成一次操作。
        var perOperation = energy.getEnergyPerTick();
        energy.setEnergy(perOperation.ceil());
        helper.assertTrue(energy.getEnergy().divideToInt(perOperation) == 1, "Expected enough energy for exactly one operation");
        recipe.process();
        helper.assertTrue(reduced.getAsBoolean() && !stopped.getAsBoolean(), "Second process did not report reduced rate on the power bar");
        recipe.process();
        helper.assertTrue(stopped.getAsBoolean() && !reduced.getAsBoolean(), "Power bar did not switch to insufficient energy");
        energy.setEnergy(energy.getMaxEnergy());
        recipe.process();
        helper.assertFalse(stopped.getAsBoolean() || reduced.getAsBoolean(), "Power bar did not clear at full speed");

        // 从配方回调报告单个输入罐的错误，验证它与全局能量告警的作用范围不同。
        recipe.setPostProcessOperations(tracker -> tracker.resetProgress(RecipeError.NOT_ENOUGH_INPUT)).process();
        helper.assertTrue(factory.getWarningCheck(RecipeError.NOT_ENOUGH_INPUT, 1).getAsBoolean(), "Missing second tank input warning");
        helper.assertFalse(factory.getWarningCheck(RecipeError.NOT_ENOUGH_INPUT, 0).getAsBoolean(), "Input warning leaked to the first tank");
    }

    @GameTest(template = TEMPLATE)
    public static void reactingTracksGasAndFluidWarningsIndependently(GameTestHelper helper) {
        var factory = (TileEntityPressurizedReactingFactory) place(helper, AdvancedFactoryType.PRESSURISED_REACTING);
        factory.inputFluidTank.setStack(new FluidStack(Fluids.WATER, 2_000));
        factory.inputGasTank.setStack(MekanismGases.OXYGEN.getStack(2_000));
        factory.inputItemSlots.get(1).setStack(new ItemStack(Items.COAL, 2));
        factory.getEnergyContainer().setEnergy(factory.getEnergyContainer().getMaxEnergy());
        var recipe = factory.createNewCachedRecipe(factory.getRecipe(1), 1);
        var gas = factory.getWarningCheck(TileEntityPressurizedReactionChamber.NOT_ENOUGH_GAS_INPUT_ERROR, 0);
        var fluid = factory.getWarningCheck(TileEntityPressurizedReactionChamber.NOT_ENOUGH_FLUID_INPUT_ERROR, 0);
        recipe.setPostProcessOperations(tracker -> tracker.resetProgress(TileEntityPressurizedReactionChamber.NOT_ENOUGH_GAS_INPUT_ERROR)).process();
        helper.assertTrue(gas.getAsBoolean() && !fluid.getAsBoolean(), "Gas warning did not reach only the shared gas bar");
        recipe.setPostProcessOperations(tracker -> tracker.resetProgress(TileEntityPressurizedReactionChamber.NOT_ENOUGH_FLUID_INPUT_ERROR)).process();
        helper.assertTrue(fluid.getAsBoolean() && !gas.getAsBoolean(), "Fluid warning did not reach only the shared fluid bar");
        factory.clearRecipeErrors(1);
        helper.assertFalse(gas.getAsBoolean() || fluid.getAsBoolean(), "Shared input warnings did not clear");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void liquifyingOnlyWarnsForFullOutputTank(GameTestHelper helper) {
        var factory = (TileEntityLiquifyingFactory) place(helper, AdvancedFactoryType.LIQUIFYING);
        var data = factory.getUpgradeData();
        data.inputSlots.get(1).setStack(new ItemStack(Items.APPLE));
        var tank = data.outputTanks.get(1);
        tank.setStack(MekanismFluids.NUTRITIONAL_PASTE.getFluidStack(tank.getCapacity()));
        factory.getEnergyContainer().setEnergy(factory.getEnergyContainer().getMaxEnergy());
        var recipe = factory.createNewCachedRecipe(factory.getRecipe(1), 1);
        var full = factory.getWarningCheck(RecipeError.NOT_ENOUGH_OUTPUT_SPACE, 1);
        recipe.process();
        helper.assertTrue(full.getAsBoolean(), "Full paste tank did not report insufficient space");
        helper.assertFalse(factory.getWarningCheck(RecipeError.NOT_ENOUGH_OUTPUT_SPACE, 0).getAsBoolean(), "Empty paste tank reported insufficient space");
        tank.setEmpty();
        recipe.process();
        helper.assertFalse(full.getAsBoolean(), "Draining the paste tank did not clear the warning");
        helper.succeed();
    }

    private static TileEntityAdvancedFactoryBase<?> place(GameTestHelper helper, AdvancedFactoryType type) {
        helper.setBlock(POS, AdvancedFactoryBlocks.getAdvancedFactory(FactoryTier.BASIC, type).getBlock());
        var factory = (TileEntityAdvancedFactoryBase<?>) helper.getBlockEntity(POS);
        if (!factory.isSorting()) {
            factory.toggleSorting();
        }
        return factory;
    }

    private static void checkSpeed(GameTestHelper helper, TileEntityAdvancedFactoryBase<?> factory, int duration) {
        helper.assertTrue(factory.getBaseTicksRequired() == duration, "Wrong base duration for " + factory.getAdvancedFactoryType());
        helper.assertTrue(factory.getTicksRequired() == duration, "Wrong initial duration for " + factory.getAdvancedFactoryType());
        checkUpgradedDuration(helper, factory, duration);
    }

    private static void checkUpgradedDuration(GameTestHelper helper, TileEntityAdvancedFactoryBase<?> factory, int duration) {
        helper.assertTrue(factory.getComponent().addUpgrades(Upgrade.SPEED, 3) == 3, "Could not install speed upgrades");
        helper.assertTrue(factory.getTicksRequired() == MekanismUtils.getTicks(factory, duration), "Wrong upgraded duration for " + factory.getAdvancedFactoryType());
    }

    private static void checkCounts(GameTestHelper helper, List<IInventorySlot> slots, int... counts) {
        for (int i = 0; i < counts.length; i++) {
            helper.assertTrue(slots.get(i).getCount() == counts[i], "Expected " + counts[i] + " items in input " + i + ", found " + slots.get(i).getCount());
        }
    }
}
