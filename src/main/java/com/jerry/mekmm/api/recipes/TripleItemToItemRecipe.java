package com.jerry.mekmm.api.recipes;

import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.ItemStackIngredient;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.common.util.TriPredicate;

import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;

import java.util.List;

@NothingNullByDefault
public abstract class TripleItemToItemRecipe extends MekanismRecipe<RecipeInput> implements TriPredicate<@NotNull ItemStack, @NotNull ItemStack, @NotNull ItemStack> {

    /**
     * Gets the first item input ingredient.
     */
    public abstract ItemStackIngredient getFirstInput();

    /**
     * Gets the second item input ingredient.
     */
    public abstract ItemStackIngredient getSecondInput();

    /**
     * Gets the third item input ingredient.
     */
    public abstract ItemStackIngredient getThirdInput();

    @Override
    public abstract boolean test(ItemStack first, ItemStack second, ItemStack third);

    /**
     * Maps the first and third physical slots to the recipe's logical inputs without moving either stack.
     * A complete normal match takes precedence; otherwise a complete swapped match takes precedence over a
     * type-only match. This lets overlapping ingredients with different amounts select an executable orientation.
     * Empty slots are accepted only by the type checks so factories can plan insertion and sorting before filling them.
     *
     * @param first stack in physical input slot one
     * @param third stack in physical input slot three
     * @return matching orientation, or {@link InputOrder#NONE} when the occupied slots cannot match this recipe
     */
    public final InputOrder getInputOrder(ItemStack first, ItemStack third) {
        if (getFirstInput().test(first) && getThirdInput().test(third)) {
            return InputOrder.NORMAL;
        } else if (getFirstInput().test(third) && getThirdInput().test(first)) {
            return InputOrder.SWAPPED;
        } else if ((first.isEmpty() || getFirstInput().testType(first)) && (third.isEmpty() || getThirdInput().testType(third))) {
            return InputOrder.NORMAL;
        } else if ((first.isEmpty() || getThirdInput().testType(first)) && (third.isEmpty() || getFirstInput().testType(third))) {
            return InputOrder.SWAPPED;
        }
        return InputOrder.NONE;
    }

    /**
     * Checks an incomplete physical inventory for insertion and cached factory recipe validation.
     * Non-empty first and third slots must match the same orientation, and the second slot is never exchanged.
     *
     * @param first  stack in physical input slot one, which may be empty
     * @param second stack in physical input slot two, which may be empty
     * @param third  stack in physical input slot three, which may be empty
     * @return whether every occupied slot can belong to this recipe, ignoring required amounts
     */
    public final boolean testInputTypes(ItemStack first, ItemStack second, ItemStack third) {
        return getInputOrder(first, third) != InputOrder.NONE && (second.isEmpty() || getSecondInput().testType(second));
    }

    /**
     * Returns the amount a factory must keep in its first physical slot for one operation in the selected orientation.
     * When neither orientation has enough first-slot items yet, prefers the orientation supported by the shared
     * third-slot stock so sorting can gather enough items for an operation.
     *
     * @param first stack that is being distributed among factory input slots
     * @param third current stack in the factory's shared third input slot
     * @return required first-slot amount, or zero when the pair does not match or the first slot is empty
     */
    public final long getNeededFirstInput(ItemStack first, ItemStack third) {
        InputOrder order = getInputOrder(first, third);
        if (order == InputOrder.NORMAL && !getThirdInput().test(third) && getFirstInput().test(third) && getThirdInput().testType(first)) {
            order = InputOrder.SWAPPED;
        }
        return switch (order) {
            case NORMAL -> getFirstInput().getNeededAmount(first);
            case SWAPPED -> getThirdInput().getNeededAmount(first);
            case NONE -> 0;
        };
    }

    @Override
    public boolean matches(RecipeInput input, Level level) {
        // Don't match incomplete recipes or ones that don't match
        return !isIncomplete() && test(input.getItem(0), input.getItem(1), input.getItem(2));
    }

    /**
     * For JEI, gets the output representations to display.
     *
     * @return Representation of the output, <strong>MUST NOT</strong> be modified.
     */
    public abstract List<ItemStack> getOutputDefinition();

    /**
     * Gets a new output based on the given inputs.
     *
     * @param first  Specific first item input.
     * @param second Specific second item input.
     * @param third  Specific third item input.
     *
     * @return New output.
     *
     * @apiNote While Mekanism does not currently make use of the inputs, it is important to support it and pass the
     *          proper value in case any addons define input based
     *          outputs where things like NBT may be different.
     * @implNote The passed in inputs should <strong>NOT</strong> be modified.
     */
    @Contract(value = "_, _, _ -> new", pure = true)
    public abstract ItemStack getOutput(ItemStack first, ItemStack second, ItemStack third);

    @Override
    public abstract ItemStack getResultItem(Provider provider);

    @Override
    public boolean isIncomplete() {
        return getFirstInput().hasNoMatchingInstances() || getSecondInput().hasNoMatchingInstances() || getThirdInput().hasNoMatchingInstances();
    }

    /**
     * 描述已占用的实际槽位与配方逻辑输入的对应关系，用于配方查询、加工和分拣。
     */
    public enum InputOrder {
        // 实际输入一槽和输入三槽（额外槽）分别匹配配方的第一种和第三种原料。
        NORMAL,
        // 实际输入一槽匹配配方的第三种原料，输入三槽（额外槽）匹配第一种原料。
        SWAPPED,
        // 正向和交换方向均无法同时匹配已占用的输入一槽和输入三槽（额外槽）。
        NONE
    }
}
