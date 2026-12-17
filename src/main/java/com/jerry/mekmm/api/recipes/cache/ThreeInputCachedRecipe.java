package com.jerry.mekmm.api.recipes.cache;

import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;
import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe.InputOrder;

import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.recipes.cache.CachedRecipe;
import mekanism.api.recipes.inputs.IInputHandler;
import mekanism.api.recipes.outputs.IOutputHandler;

import net.minecraft.world.item.ItemStack;

import java.util.Objects;
import java.util.function.BooleanSupplier;

/** Keeps consumption attached to physical slots while presenting logical input order to recipe outputs. */
@NothingNullByDefault
public final class ThreeInputCachedRecipe<RECIPE extends TripleItemToItemRecipe> extends CachedRecipe<RECIPE> {

    private final IInputHandler<ItemStack> primaryInputHandler;
    private final IInputHandler<ItemStack> secondaryInputHandler;
    private final IInputHandler<ItemStack> tertiaryInputHandler;
    private final IOutputHandler<ItemStack> outputHandler;
    private ItemStack primaryInput = ItemStack.EMPTY;
    private ItemStack secondaryInput = ItemStack.EMPTY;
    private ItemStack tertiaryInput = ItemStack.EMPTY;
    private ItemStack output = ItemStack.EMPTY;

    private ThreeInputCachedRecipe(RECIPE recipe, BooleanSupplier recheckAllErrors, IInputHandler<ItemStack> primaryInputHandler,
                                   IInputHandler<ItemStack> secondaryInputHandler, IInputHandler<ItemStack> tertiaryInputHandler, IOutputHandler<ItemStack> outputHandler) {
        super(recipe, recheckAllErrors);
        this.primaryInputHandler = Objects.requireNonNull(primaryInputHandler, "Primary input handler cannot be null.");
        this.secondaryInputHandler = Objects.requireNonNull(secondaryInputHandler, "Secondary input handler cannot be null.");
        this.tertiaryInputHandler = Objects.requireNonNull(tertiaryInputHandler, "Tertiary input handler cannot be null.");
        this.outputHandler = Objects.requireNonNull(outputHandler, "Output handler cannot be null.");
    }

    public static <RECIPE extends TripleItemToItemRecipe> ThreeInputCachedRecipe<RECIPE> TripleItemToItem(RECIPE recipe, BooleanSupplier recheckAllErrors,
                                                                                                          IInputHandler<ItemStack> primaryInputHandler, IInputHandler<ItemStack> secondaryInputHandler, IInputHandler<ItemStack> tertiaryInputHandler, IOutputHandler<ItemStack> outputHandler) {
        return new ThreeInputCachedRecipe<>(recipe, recheckAllErrors, primaryInputHandler, secondaryInputHandler, tertiaryInputHandler, outputHandler);
    }

    @Override
    protected void calculateOperationsThisTick(OperationTracker tracker) {
        super.calculateOperationsThisTick(tracker);
        if (!tracker.shouldContinueChecking()) {
            return;
        }
        InputOrder order = recipe.getInputOrder(primaryInputHandler.getInput(), tertiaryInputHandler.getInput());
        if (order == InputOrder.NONE) {
            tracker.mismatchedRecipe();
            return;
        }
        boolean swapped = order == InputOrder.SWAPPED;
        primaryInput = primaryInputHandler.getRecipeInput(swapped ? recipe.getThirdInput() : recipe.getFirstInput());
        secondaryInput = secondaryInputHandler.getRecipeInput(recipe.getSecondInput());
        tertiaryInput = tertiaryInputHandler.getRecipeInput(swapped ? recipe.getFirstInput() : recipe.getThirdInput());
        if (primaryInput.isEmpty() || secondaryInput.isEmpty() || tertiaryInput.isEmpty()) {
            tracker.mismatchedRecipe();
            return;
        }
        primaryInputHandler.calculateOperationsCanSupport(tracker, primaryInput);
        if (tracker.shouldContinueChecking()) {
            secondaryInputHandler.calculateOperationsCanSupport(tracker, secondaryInput);
        }
        if (tracker.shouldContinueChecking()) {
            tertiaryInputHandler.calculateOperationsCanSupport(tracker, tertiaryInput);
        }
        if (tracker.shouldContinueChecking()) {
            output = swapped ? recipe.getOutput(tertiaryInput, secondaryInput, primaryInput) : recipe.getOutput(primaryInput, secondaryInput, tertiaryInput);
            outputHandler.calculateOperationsCanSupport(tracker, output);
        }
    }

    @Override
    public boolean isInputValid() {
        return recipe.test(primaryInputHandler.getInput(), secondaryInputHandler.getInput(), tertiaryInputHandler.getInput());
    }

    @Override
    protected void finishProcessing(int operations) {
        primaryInputHandler.use(primaryInput, operations);
        secondaryInputHandler.use(secondaryInput, operations);
        tertiaryInputHandler.use(tertiaryInput, operations);
        outputHandler.handleOutput(output, operations);
    }
}
