package com.jerry.mekmm.common.recipe;

import com.jerry.mekmm.api.recipes.MoreMachineRecipeTypes;
import com.jerry.mekmm.api.recipes.PlantingRecipe;
import com.jerry.mekmm.api.recipes.RecyclerRecipe;
import com.jerry.mekmm.api.recipes.StamperRecipe;
import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;
import com.jerry.mekmm.common.recipe.lookup.cache.MoreMachineInputRecipeCache.TripleItem;
import com.jerry.mekmm.mixin.recipe.MekanismRecipeTypeInvoker;

import mekanism.api.recipes.ItemStackToItemStackRecipe;
import mekanism.api.recipes.vanilla_input.SingleItemChemicalRecipeInput;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.DoubleItem;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.ItemChemical;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.SingleItem;
import mekanism.common.registration.impl.RecipeTypeRegistryObject;

import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.SingleRecipeInput;

public class MoreMachineRecipeType {

    public static RecipeTypeRegistryObject<SingleRecipeInput, RecyclerRecipe, SingleItem<RecyclerRecipe>> RECYCLING;

    public static RecipeTypeRegistryObject<SingleItemChemicalRecipeInput, PlantingRecipe, ItemChemical<PlantingRecipe>> PLANTING_STATION;

    public static RecipeTypeRegistryObject<RecipeInput, StamperRecipe, DoubleItem<StamperRecipe>> STAMPING;

    public static RecipeTypeRegistryObject<SingleRecipeInput, ItemStackToItemStackRecipe, SingleItem<ItemStackToItemStackRecipe>> LATHING;

    public static RecipeTypeRegistryObject<SingleRecipeInput, ItemStackToItemStackRecipe, SingleItem<ItemStackToItemStackRecipe>> ROLLING_MILL;

    public static RecipeTypeRegistryObject<RecipeInput, TripleItemToItemRecipe, TripleItem<TripleItemToItemRecipe>> PRESSING;

    public static void register() {
        RECYCLING = MekanismRecipeTypeInvoker.mekmm$register(MoreMachineRecipeTypes.NAME_RECYCLING, recipeType -> new SingleItem<>(recipeType, RecyclerRecipe::getInput));

        PLANTING_STATION = MekanismRecipeTypeInvoker.mekmm$register(MoreMachineRecipeTypes.NAME_PLANTING, recipeType -> new ItemChemical<>(recipeType, PlantingRecipe::getItemInput, PlantingRecipe::getChemicalInput));

        STAMPING = MekanismRecipeTypeInvoker.mekmm$register(MoreMachineRecipeTypes.NAME_STAMPING, recipeType -> new DoubleItem<>(recipeType, StamperRecipe::getInput, StamperRecipe::getMold));

        LATHING = MekanismRecipeTypeInvoker.mekmm$register(MoreMachineRecipeTypes.NAME_LATHING, recipeType -> new SingleItem<>(recipeType, ItemStackToItemStackRecipe::getInput));

        ROLLING_MILL = MekanismRecipeTypeInvoker.mekmm$register(MoreMachineRecipeTypes.NAME_ROLLING_MILL, recipeType -> new SingleItem<>(recipeType, ItemStackToItemStackRecipe::getInput));

        PRESSING = MekanismRecipeTypeInvoker.mekmm$register(MoreMachineRecipeTypes.NAME_PRESSING, recipeType -> new TripleItem<>(recipeType, TripleItemToItemRecipe::getFirstInput, TripleItemToItemRecipe::getSecondInput, TripleItemToItemRecipe::getThirdInput));
    }
}
