package com.jerry.mekmm.common.recipe.lookup;

import com.jerry.mekmm.common.recipe.lookup.cache.MoreMachineInputRecipeCache.TripleItem;

import mekanism.api.recipes.MekanismRecipe;
import mekanism.common.recipe.lookup.ITripleRecipeLookupHandler;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.util.TriPredicate;

/**
 * Connects the presser and its factory to the same three-slot recipe lookup for insertion and processing.
 *
 * @param <RECIPE> recipe whose outer input slots can be exchanged
 */
public interface TripleItemRecipeLookupHandler<RECIPE extends MekanismRecipe & TriPredicate<ItemStack, ItemStack, ItemStack>> extends
                                              ITripleRecipeLookupHandler<ItemStack, ItemStack, ItemStack, RECIPE, TripleItem<RECIPE>> {}
