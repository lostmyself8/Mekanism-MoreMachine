package com.jerry.mekmm.client.jei.machine;

import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;
import com.jerry.mekmm.common.registries.MoreMachineBlocks;

import mekanism.client.gui.element.GuiUpArrow;
import mekanism.client.gui.element.bar.GuiVerticalPowerBar;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.slot.GuiSlot;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.client.jei.BaseRecipeCategory;
import mekanism.client.jei.MekanismJEIRecipeType;
import mekanism.common.inventory.container.slot.SlotOverlay;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import org.jetbrains.annotations.NotNull;

public class PresserRecipeCategory extends BaseRecipeCategory<TripleItemToItemRecipe> {

    private final GuiSlot input;
    private final GuiSlot secondary;
    private final GuiSlot extra;
    private final GuiSlot output;

    public PresserRecipeCategory(IGuiHelper helper, MekanismJEIRecipeType<TripleItemToItemRecipe> recipeType) {
        super(helper, recipeType, MoreMachineBlocks.PRESSER, 28, 15, 144, 57);
        addElement(new GuiUpArrow(this, 68, 38));
        input = addSlot(SlotType.INPUT, 64, 16);
        secondary = addSlot(SlotType.INPUT_2, 64, 35);
        extra = addSlot(SlotType.EXTRA, 64, 54);
        output = addSlot(SlotType.OUTPUT, 116, 35);
        addSlot(SlotType.POWER, 41, 35).with(SlotOverlay.POWER);
        addElement(new GuiVerticalPowerBar(this, FULL_BAR, 164, 15));
        addSimpleProgress(ProgressType.BAR, 86, 38);
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, TripleItemToItemRecipe recipe, @NotNull IFocusGroup focusGroup) {
        initItem(builder, RecipeIngredientRole.INPUT, input, recipe.getFirstInput().getRepresentations());
        initItem(builder, RecipeIngredientRole.INPUT, secondary, recipe.getSecondInput().getRepresentations());
        initItem(builder, RecipeIngredientRole.INPUT, extra, recipe.getThirdInput().getRepresentations());
        initItem(builder, RecipeIngredientRole.OUTPUT, output, recipe.getOutputDefinition());
    }
}
