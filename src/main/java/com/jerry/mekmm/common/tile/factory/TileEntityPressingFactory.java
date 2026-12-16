package com.jerry.mekmm.common.tile.factory;

import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;
import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe.InputOrder;
import com.jerry.mekmm.api.recipes.cache.ThreeInputCachedRecipe;
import com.jerry.mekmm.common.recipe.MoreMachineRecipeType;
import com.jerry.mekmm.common.recipe.lookup.TripleItemRecipeLookupHandler;
import com.jerry.mekmm.common.recipe.lookup.cache.MoreMachineInputRecipeCache.TripleItem;
import com.jerry.mekmm.common.tile.machine.TileEntityPresser;
import com.jerry.mekmm.common.upgrade.TripleItemToItemUpgradeData;

import mekanism.api.IContentsListener;
import mekanism.api.inventory.IInventorySlot;
import mekanism.api.math.MathUtils;
import mekanism.api.providers.IBlockProvider;
import mekanism.api.recipes.cache.CachedRecipe;
import mekanism.api.recipes.cache.CachedRecipe.OperationTracker.RecipeError;
import mekanism.api.recipes.inputs.IInputHandler;
import mekanism.api.recipes.inputs.InputHelper;
import mekanism.common.capabilities.holder.slot.InventorySlotHelper;
import mekanism.common.integration.computer.SpecialComputerMethodWrapper.ComputerIInventorySlotWrapper;
import mekanism.common.integration.computer.annotation.WrappingComputerMethod;
import mekanism.common.inventory.container.slot.ContainerSlotType;
import mekanism.common.inventory.slot.InputInventorySlot;
import mekanism.common.inventory.warning.WarningTracker.WarningType;
import mekanism.common.recipe.IMekanismRecipeTypeProvider;
import mekanism.common.upgrade.IUpgradeData;
import mekanism.common.util.InventoryUtils;
import mekanism.common.util.MekanismUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Set;

public class TileEntityPressingFactory extends TileEntityItemToItemMoreMachineFactory<TripleItemToItemRecipe> implements TripleItemRecipeLookupHandler<TripleItemToItemRecipe> {

    private static final List<RecipeError> TRACKED_ERROR_TYPES = List.of(
            RecipeError.NOT_ENOUGH_ENERGY,
            RecipeError.NOT_ENOUGH_INPUT,
            RecipeError.NOT_ENOUGH_SECONDARY_INPUT,
            TileEntityPresser.NOT_ENOUGH_TERTIARY_INPUT_ERROR,
            RecipeError.NOT_ENOUGH_OUTPUT_SPACE,
            RecipeError.INPUT_DOESNT_PRODUCE_OUTPUT);
    private static final Set<RecipeError> GLOBAL_ERROR_TYPES = Set.of(
            RecipeError.NOT_ENOUGH_ENERGY,
            RecipeError.NOT_ENOUGH_SECONDARY_INPUT,
            TileEntityPresser.NOT_ENOUGH_TERTIARY_INPUT_ERROR);

    private final IInputHandler<@NotNull ItemStack> secondaryInputHandler;
    private final IInputHandler<@NotNull ItemStack> tertiaryInputHandler;

    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getSecondaryInput", docPlaceholder = "secondary input slot")
    InputInventorySlot secondarySlot;
    @WrappingComputerMethod(wrapper = ComputerIInventorySlotWrapper.class, methodNames = "getTertiaryInput", docPlaceholder = "tertiary input slot")
    InputInventorySlot tertiarySlot;

    public TileEntityPressingFactory(IBlockProvider blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state, TRACKED_ERROR_TYPES, GLOBAL_ERROR_TYPES);
        secondaryInputHandler = InputHelper.getInputHandler(secondarySlot, RecipeError.NOT_ENOUGH_SECONDARY_INPUT);
        tertiaryInputHandler = InputHelper.getInputHandler(tertiarySlot, TileEntityPresser.NOT_ENOUGH_TERTIARY_INPUT_ERROR);
    }

    @Override
    protected void addSlots(InventorySlotHelper builder, IContentsListener listener, IContentsListener updateSortingListener) {
        super.addSlots(builder, listener, updateSortingListener);
        builder.addSlot(secondarySlot = InputInventorySlot.at(this::containsRecipeB, markAllMonitorsChanged(listener), 7, 57))
                .tracksWarnings(slot -> slot.warning(WarningType.NO_MATCHING_RECIPE, getWarningCheck(RecipeError.NOT_ENOUGH_SECONDARY_INPUT, 0)));
        builder.addSlot(tertiarySlot = InputInventorySlot.at(this::containsRecipeC, markAllMonitorsChanged(listener), 7, 37))
                .tracksWarnings(slot -> slot.warning(WarningType.NO_MATCHING_RECIPE, getWarningCheck(TileEntityPresser.NOT_ENOUGH_TERTIARY_INPUT_ERROR, 0)));
        tertiarySlot.setSlotType(ContainerSlotType.EXTRA);
    }

    @Override
    protected InputInventorySlot getExtraSlot() {
        return tertiarySlot;
    }

    @Override
    protected void setupItemConfig() {
        TileEntityPresser.setupItemConfig(configComponent, inputSlots, secondarySlot, getExtraSlot(), outputSlots, energySlot);
    }

    @Override
    protected boolean isCachedRecipeValid(@Nullable CachedRecipe<TripleItemToItemRecipe> cached, @NotNull ItemStack stack) {
        if (cached != null) {
            TripleItemToItemRecipe cachedRecipe = cached.getRecipe();
            return cachedRecipe.testInputTypes(stack, secondarySlot.getStack(), tertiarySlot.getStack());
        }
        return false;
    }

    @Override
    protected @Nullable TripleItemToItemRecipe findRecipe(int process, @NotNull ItemStack fallbackInput, @NotNull IInventorySlot outputSlot, @Nullable IInventorySlot secondaryOutputSlot) {
        ItemStack secondary = secondarySlot.getStack();
        ItemStack tertiary = tertiarySlot.getStack();
        TripleItemToItemRecipe recipe = findFirstRecipe(fallbackInput, secondary, tertiary);
        if (recipe == null || outputSlot.isEmpty()) {
            return recipe;
        }
        boolean swapped = recipe.getInputOrder(fallbackInput, tertiary) == InputOrder.SWAPPED;
        ItemStack output = swapped ? recipe.getOutput(tertiary, secondary, fallbackInput) : recipe.getOutput(fallbackInput, secondary, tertiary);
        return InventoryUtils.areItemsStackable(output, outputSlot.getStack()) ? recipe : null;
    }

    @Override
    protected int getNeededInput(TripleItemToItemRecipe recipe, ItemStack inputStack) {
        return MathUtils.clampToInt(recipe.getNeededFirstInput(inputStack, tertiarySlot.getStack()));
    }

    @Override
    public boolean isItemValidForSlot(@NotNull ItemStack stack) {
        return containsRecipeABC(stack, secondarySlot.getStack(), tertiarySlot.getStack());
    }

    @Override
    public boolean isValidInputItem(@NotNull ItemStack stack) {
        return containsRecipeA(stack);
    }

    @Override
    public @NotNull IMekanismRecipeTypeProvider<TripleItemToItemRecipe, TripleItem<TripleItemToItemRecipe>> getRecipeType() {
        return MoreMachineRecipeType.PRESSING;
    }

    @Override
    public @Nullable TripleItemToItemRecipe getRecipe(int cacheIndex) {
        return findFirstRecipe(inputHandlers[cacheIndex], secondaryInputHandler, tertiaryInputHandler);
    }

    @Override
    public @NotNull CachedRecipe<TripleItemToItemRecipe> createNewCachedRecipe(@NotNull TripleItemToItemRecipe recipe, int cacheIndex) {
        return ThreeInputCachedRecipe.TripleItemToItem(recipe, recheckAllRecipeErrors[cacheIndex], inputHandlers[cacheIndex], secondaryInputHandler, tertiaryInputHandler, outputHandlers[cacheIndex])
                .setErrorsChanged(errors -> errorTracker.onErrorsChanged(errors, cacheIndex))
                .setCanHolderFunction(() -> MekanismUtils.canFunction(this))
                .setActive(active -> setActiveState(active, cacheIndex))
                .setEnergyRequirements(energyContainer::getEnergyPerTick, energyContainer)
                .setRequiredTicks(this::getTicksRequired)
                .setOnFinish(this::markForSave)
                .setOperatingTicksChanged(operatingTicks -> progress[cacheIndex] = operatingTicks);
    }

    @Override
    public void parseUpgradeData(@NotNull IUpgradeData upgradeData) {
        super.parseUpgradeData(upgradeData);
        if (upgradeData instanceof TripleItemToItemUpgradeData data) {
            secondarySlot.deserializeNBT(data.secondarySlot.serializeNBT());
            tertiarySlot.deserializeNBT(data.tertiarySlot.serializeNBT());
        }
    }

    @Override
    public @NotNull TripleItemToItemUpgradeData getUpgradeData() {
        return new TripleItemToItemUpgradeData(redstone, getControlType(), getEnergyContainer(), progress, energySlot,
                secondarySlot, tertiarySlot, inputSlots, outputSlots, isSorting(), getComponents());
    }
}
