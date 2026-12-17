package com.jerry.mekmm.common.tile.machine;

import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;
import com.jerry.mekmm.api.recipes.cache.ThreeInputCachedRecipe;
import com.jerry.mekmm.common.recipe.MoreMachineRecipeType;
import com.jerry.mekmm.common.recipe.lookup.TripleItemRecipeLookupHandler;
import com.jerry.mekmm.common.recipe.lookup.cache.MoreMachineInputRecipeCache.TripleItem;
import com.jerry.mekmm.common.registries.MoreMachineBlocks;
import com.jerry.mekmm.common.upgrade.TripleItemToItemUpgradeData;
import com.jerry.mekmm.common.util.MoreMachineUtils;

import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.inventory.IInventorySlot;
import mekanism.api.math.FloatingLong;
import mekanism.api.recipes.cache.CachedRecipe;
import mekanism.api.recipes.cache.CachedRecipe.OperationTracker.RecipeError;
import mekanism.api.recipes.inputs.IInputHandler;
import mekanism.api.recipes.inputs.InputHelper;
import mekanism.api.recipes.outputs.IOutputHandler;
import mekanism.api.recipes.outputs.OutputHelper;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.capabilities.holder.energy.EnergyContainerHelper;
import mekanism.common.capabilities.holder.energy.IEnergyContainerHolder;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.capabilities.holder.slot.InventorySlotHelper;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.ComputerMethod;
import mekanism.common.integration.computer.annotation.WrappingComputerMethod;
import mekanism.common.integration.computer.computercraft.ComputerConstants;
import mekanism.common.inventory.container.slot.ContainerSlotType;
import mekanism.common.inventory.slot.EnergyInventorySlot;
import mekanism.common.inventory.slot.InputInventorySlot;
import mekanism.common.inventory.slot.OutputInventorySlot;
import mekanism.common.inventory.warning.WarningTracker.WarningType;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.recipe.IMekanismRecipeTypeProvider;
import mekanism.common.tile.component.TileComponentConfig;
import mekanism.common.tile.component.TileComponentEjector;
import mekanism.common.tile.component.config.ConfigInfo;
import mekanism.common.tile.component.config.DataType;
import mekanism.common.tile.component.config.slot.InventorySlotInfo;
import mekanism.common.tile.prefab.TileEntityProgressMachine;
import mekanism.common.util.MekanismUtils;

import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import lombok.Getter;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TileEntityPresser extends TileEntityProgressMachine<TripleItemToItemRecipe> implements TripleItemRecipeLookupHandler<TripleItemToItemRecipe> {

    public static final RecipeError NOT_ENOUGH_TERTIARY_INPUT_ERROR = RecipeError.create();

    private static final List<RecipeError> TRACKED_ERROR_TYPES = List.of(
            RecipeError.NOT_ENOUGH_ENERGY,
            RecipeError.NOT_ENOUGH_INPUT,
            RecipeError.NOT_ENOUGH_SECONDARY_INPUT,
            NOT_ENOUGH_TERTIARY_INPUT_ERROR,
            RecipeError.NOT_ENOUGH_OUTPUT_SPACE,
            RecipeError.INPUT_DOESNT_PRODUCE_OUTPUT);
    public static final int BASE_TICKS_REQUIRED = 10 * SharedConstants.TICKS_PER_SECOND;

    private final IOutputHandler<@NotNull ItemStack> outputHandler;
    private final IInputHandler<@NotNull ItemStack> primaryInputHandler;
    private final IInputHandler<@NotNull ItemStack> secondaryInputHandler;
    private final IInputHandler<@NotNull ItemStack> tertiaryInputHandler;

    @Getter
    private MachineEnergyContainer<TileEntityPresser> energyContainer;
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getPrimaryInput", docPlaceholder = "primary input slot")
    InputInventorySlot primaryItemInputSlot;
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getSecondaryInput", docPlaceholder = "secondary input slot")
    InputInventorySlot secondaryItemInputSlot;
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getTertiaryInput", docPlaceholder = "tertiary input slot")
    InputInventorySlot tertiaryItemInputSlot;
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getOutput", docPlaceholder = "output slot")
    OutputInventorySlot outputSlot;
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getEnergyItem", docPlaceholder = "energy slot")
    EnergyInventorySlot energySlot;

    public TileEntityPresser(BlockPos pos, BlockState state) {
        super(MoreMachineBlocks.PRESSER, pos, state, TRACKED_ERROR_TYPES, BASE_TICKS_REQUIRED);
        configComponent = new TileComponentConfig(this, TransmissionType.ITEM, TransmissionType.ENERGY);
        setupItemConfig(configComponent, List.of(primaryItemInputSlot), secondaryItemInputSlot, tertiaryItemInputSlot, List.of(outputSlot), energySlot);
        configComponent.setupInputConfig(TransmissionType.ENERGY, energyContainer);

        ejectorComponent = new TileComponentEjector(this);
        ejectorComponent.setOutputData(configComponent, TransmissionType.ITEM);

        primaryInputHandler = InputHelper.getInputHandler(primaryItemInputSlot, RecipeError.NOT_ENOUGH_INPUT);
        secondaryInputHandler = InputHelper.getInputHandler(secondaryItemInputSlot, RecipeError.NOT_ENOUGH_SECONDARY_INPUT);
        tertiaryInputHandler = InputHelper.getInputHandler(tertiaryItemInputSlot, NOT_ENOUGH_TERTIARY_INPUT_ERROR);
        outputHandler = OutputHelper.getOutputHandler(outputSlot, RecipeError.NOT_ENOUGH_OUTPUT_SPACE);
    }

    public static void setupItemConfig(TileComponentConfig config, List<IInventorySlot> primarySlots, IInventorySlot secondarySlot, IInventorySlot tertiarySlot,
                                       List<IInventorySlot> outputSlots, IInventorySlot energySlot) {
        ConfigInfo itemConfig = Objects.requireNonNull(config.getConfig(TransmissionType.ITEM));
        itemConfig.addSlotInfo(DataType.INPUT_1, new InventorySlotInfo(true, false, primarySlots));
        itemConfig.addSlotInfo(DataType.INPUT_2, new InventorySlotInfo(true, false, secondarySlot));
        itemConfig.addSlotInfo(DataType.OUTPUT, new InventorySlotInfo(false, true, outputSlots));
        List<IInventorySlot> ioSlots = new ArrayList<>(primarySlots);
        ioSlots.add(secondarySlot);
        ioSlots.addAll(outputSlots);
        itemConfig.addSlotInfo(DataType.INPUT_OUTPUT, new InventorySlotInfo(true, true, ioSlots));
        itemConfig.addSlotInfo(DataType.EXTRA, new InventorySlotInfo(true, true, tertiarySlot));
        itemConfig.addSlotInfo(DataType.ENERGY, new InventorySlotInfo(true, true, energySlot));
        itemConfig.setDataType(DataType.INPUT_1, RelativeSide.RIGHT);
        itemConfig.setDataType(DataType.INPUT_2, RelativeSide.LEFT);
        itemConfig.setDataType(DataType.EXTRA, RelativeSide.BACK);
        itemConfig.setDataType(DataType.OUTPUT, RelativeSide.FRONT);
    }

    @NotNull
    @Override
    protected IEnergyContainerHolder getInitialEnergyContainers(IContentsListener listener, IContentsListener recipeCacheListener) {
        EnergyContainerHelper builder = EnergyContainerHelper.forSideWithConfig(this::getDirection, this::getConfig);
        builder.addContainer(energyContainer = MachineEnergyContainer.input(this, listener));
        return builder.build();
    }

    @NotNull
    @Override
    protected IInventorySlotHolder getInitialInventory(IContentsListener listener, IContentsListener recipeCacheListener) {
        InventorySlotHelper builder = InventorySlotHelper.forSideWithConfig(this::getDirection, this::getConfig);
        builder.addSlot(primaryItemInputSlot = InputInventorySlot.at(item -> containsRecipeABC(item, secondaryItemInputSlot.getStack(), tertiaryItemInputSlot.getStack()), this::containsRecipeA, recipeCacheListener,
                64, 16)).tracksWarnings(slot -> slot.warning(WarningType.NO_MATCHING_RECIPE, getWarningCheck(RecipeError.NOT_ENOUGH_INPUT)));
        builder.addSlot(secondaryItemInputSlot = InputInventorySlot.at(item -> containsRecipeBAC(primaryItemInputSlot.getStack(), item, tertiaryItemInputSlot.getStack()), this::containsRecipeB, recipeCacheListener,
                64, 35)).tracksWarnings(slot -> slot.warning(WarningType.NO_MATCHING_RECIPE, getWarningCheck(RecipeError.NOT_ENOUGH_SECONDARY_INPUT)));
        builder.addSlot(tertiaryItemInputSlot = InputInventorySlot.at(item -> containsRecipeCAB(primaryItemInputSlot.getStack(), secondaryItemInputSlot.getStack(), item), this::containsRecipeC, recipeCacheListener,
                64, 54)).tracksWarnings(slot -> slot.warning(WarningType.NO_MATCHING_RECIPE, getWarningCheck(NOT_ENOUGH_TERTIARY_INPUT_ERROR)));
        builder.addSlot(outputSlot = OutputInventorySlot.at(listener, 116, 35))
                .tracksWarnings(slot -> slot.warning(WarningType.NO_SPACE_IN_OUTPUT, getWarningCheck(RecipeError.NOT_ENOUGH_OUTPUT_SPACE)));
        builder.addSlot(energySlot = EnergyInventorySlot.fillOrConvert(energyContainer, this::getLevel, listener, 41, 35));
        tertiaryItemInputSlot.setSlotType(ContainerSlotType.EXTRA);
        return builder.build();
    }

    @Override
    protected void onUpdateServer() {
        super.onUpdateServer();
        energySlot.fillContainerOrConvert();
        recipeCacheLookupMonitor.updateAndProcess();
    }

    @Override
    public @NotNull IMekanismRecipeTypeProvider<TripleItemToItemRecipe, TripleItem<TripleItemToItemRecipe>> getRecipeType() {
        return MoreMachineRecipeType.PRESSING;
    }

    @Override
    public @Nullable TripleItemToItemRecipe getRecipe(int cacheIndex) {
        return findFirstRecipe(primaryInputHandler, secondaryInputHandler, tertiaryInputHandler);
    }

    @Override
    public @NotNull CachedRecipe<TripleItemToItemRecipe> createNewCachedRecipe(@NotNull TripleItemToItemRecipe recipe, int cacheIndex) {
        return ThreeInputCachedRecipe.TripleItemToItem(recipe, recheckAllRecipeErrors, primaryInputHandler, secondaryInputHandler, tertiaryInputHandler, outputHandler)
                .setErrorsChanged(this::onErrorsChanged)
                .setCanHolderFunction(() -> MekanismUtils.canFunction(this))
                .setActive(this::setActive)
                .setEnergyRequirements(energyContainer::getEnergyPerTick, energyContainer)
                .setRequiredTicks(this::getTicksRequired)
                .setOnFinish(this::markForSave)
                .setOperatingTicksChanged(this::setOperatingTicks);
    }

    @Override
    public @NotNull TripleItemToItemUpgradeData getUpgradeData() {
        return new TripleItemToItemUpgradeData(redstone, getControlType(), getEnergyContainer(), getOperatingTicks(),
                energySlot, primaryItemInputSlot, secondaryItemInputSlot, tertiaryItemInputSlot, outputSlot, getComponents());
    }

    @Override
    public boolean isConfigurationDataCompatible(BlockEntityType<?> type) {
        return super.isConfigurationDataCompatible(type) || MoreMachineUtils.isSameMMTypeFactory(getBlockType(), type);
    }

    // Methods relating to IComputerTile
    @ComputerMethod(methodDescription = ComputerConstants.DESCRIPTION_GET_ENERGY_USAGE)
    FloatingLong getEnergyUsage() {
        return getActive() ? energyContainer.getEnergyPerTick() : FloatingLong.ZERO;
    }
    // End methods IComputerTile
}
