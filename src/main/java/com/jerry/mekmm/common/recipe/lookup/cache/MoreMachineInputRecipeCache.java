package com.jerry.mekmm.common.recipe.lookup.cache;

import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.recipe.lookup.cache.TripleInputRecipeCache;
import mekanism.common.recipe.lookup.cache.type.ItemInputCache;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.util.TriPredicate;

import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

public class MoreMachineInputRecipeCache {

    private MoreMachineInputRecipeCache() {}

    /** The parent cache indexes each ingredient separately, so query both physical orders for the outer slots. */
    public static class TripleItem<RECIPE extends MekanismRecipe & TriPredicate<ItemStack, ItemStack, ItemStack>> extends
                                  TripleInputRecipeCache<ItemStack, ItemStackIngredient, ItemStack, ItemStackIngredient, ItemStack, ItemStackIngredient, RECIPE, ItemInputCache<RECIPE>, ItemInputCache<RECIPE>, ItemInputCache<RECIPE>> {

        public TripleItem(MekanismRecipeType<RECIPE, ?> recipeType, Function<RECIPE, ItemStackIngredient> inputAExtractor,
                          Function<RECIPE, ItemStackIngredient> inputBExtractor, Function<RECIPE, ItemStackIngredient> inputCExtractor) {
            super(recipeType, inputAExtractor, new ItemInputCache<>(), inputBExtractor, new ItemInputCache<>(), inputCExtractor, new ItemInputCache<>());
        }

        @Override
        public boolean containsInputA(@Nullable Level world, ItemStack input) {
            return super.containsInputA(world, input) || super.containsInputC(world, input);
        }

        @Override
        public boolean containsInputC(@Nullable Level world, ItemStack input) {
            return containsInputA(world, input);
        }

        @Override
        public boolean containsInputABC(@Nullable Level world, ItemStack first, ItemStack second, ItemStack third) {
            return super.containsInputABC(world, first, second, third) || super.containsInputCAB(world, third, second, first);
        }

        @Override
        public boolean containsInputBAC(@Nullable Level world, ItemStack first, ItemStack second, ItemStack third) {
            return super.containsInputBAC(world, first, second, third) || super.containsInputBAC(world, third, second, first);
        }

        @Override
        public boolean containsInputCAB(@Nullable Level world, ItemStack first, ItemStack second, ItemStack third) {
            return containsInputABC(world, third, second, first);
        }

        @Nullable
        @Override
        public RECIPE findFirstRecipe(@Nullable Level world, ItemStack first, ItemStack second, ItemStack third) {
            RECIPE recipe = super.findFirstRecipe(world, first, second, third);
            return recipe == null ? super.findFirstRecipe(world, third, second, first) : recipe;
        }
    }
}
