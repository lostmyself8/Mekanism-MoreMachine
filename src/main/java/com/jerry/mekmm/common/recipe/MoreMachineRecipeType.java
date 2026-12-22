package com.jerry.mekmm.common.recipe;

import com.jerry.mekmm.api.recipes.PlantingRecipe;
import com.jerry.mekmm.api.recipes.RecyclerRecipe;
import com.jerry.mekmm.api.recipes.StamperRecipe;
import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;
import com.jerry.mekmm.common.recipe.lookup.cache.MoreMachineInputRecipeCache.TripleItem;
import com.jerry.mekmm.mixin.recipe.MekanismRecipeTypeInvoker;

import mekanism.api.chemical.gas.Gas;
import mekanism.api.chemical.gas.GasStack;
import mekanism.api.recipes.ItemStackToItemStackRecipe;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.DoubleItem;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.ItemChemical;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.SingleItem;
import mekanism.common.registration.impl.RecipeTypeRegistryObject;

public class MoreMachineRecipeType {

    public static RecipeTypeRegistryObject<RecyclerRecipe, SingleItem<RecyclerRecipe>> RECYCLING;

    public static RecipeTypeRegistryObject<PlantingRecipe, ItemChemical<Gas, GasStack, PlantingRecipe>> PLANTING;

    public static RecipeTypeRegistryObject<StamperRecipe, DoubleItem<StamperRecipe>> STAMPING;

    public static RecipeTypeRegistryObject<ItemStackToItemStackRecipe, SingleItem<ItemStackToItemStackRecipe>> LATHING;

    public static RecipeTypeRegistryObject<ItemStackToItemStackRecipe, SingleItem<ItemStackToItemStackRecipe>> ROLLING_MILL;

    public static RecipeTypeRegistryObject<TripleItemToItemRecipe, TripleItem<TripleItemToItemRecipe>> PRESSING;

    /** 保留原有的 mekanism 命名空间，让 Mekanism 在配方重载时统一清理各机器的输入缓存。 */
    public static void register() {
        RECYCLING = MekanismRecipeTypeInvoker.mekmm$register("recycling", recipeType -> new SingleItem<>(recipeType, RecyclerRecipe::getInput));

        PLANTING = MekanismRecipeTypeInvoker.mekmm$register("planting", recipeType -> new ItemChemical<>(recipeType, PlantingRecipe::getItemInput, PlantingRecipe::getGasInput));

        STAMPING = MekanismRecipeTypeInvoker.mekmm$register("stamping", recipeType -> new DoubleItem<>(recipeType, StamperRecipe::getInput, StamperRecipe::getMold));

        LATHING = MekanismRecipeTypeInvoker.mekmm$register("lathing", recipeType -> new SingleItem<>(recipeType, ItemStackToItemStackRecipe::getInput));

        ROLLING_MILL = MekanismRecipeTypeInvoker.mekmm$register("rolling_mill", recipeType -> new SingleItem<>(recipeType, ItemStackToItemStackRecipe::getInput));

        PRESSING = MekanismRecipeTypeInvoker.mekmm$register("pressing", recipeType -> new TripleItem<>(recipeType, TripleItemToItemRecipe::getFirstInput, TripleItemToItemRecipe::getSecondInput, TripleItemToItemRecipe::getThirdInput));
    }
}
