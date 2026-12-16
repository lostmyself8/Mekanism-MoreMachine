package com.jerry.mekmm.common.recipe.impl;

import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;
import com.jerry.mekmm.common.recipe.MoreMachineRecipeType;
import com.jerry.mekmm.common.registries.MoreMachineBlocks;
import com.jerry.mekmm.common.registries.MoreMachineRecipeSerializers;

import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.recipes.ingredients.ItemStackIngredient;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

@NothingNullByDefault
public class PresserIRecipe extends TripleItemToItemRecipe {

    public PresserIRecipe(ResourceLocation id, ItemStackIngredient first, ItemStackIngredient second, ItemStackIngredient third, ItemStack output) {
        super(id, first, second, third, output);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MoreMachineRecipeSerializers.PRESSING.get();
    }

    @Override
    public RecipeType<?> getType() {
        return MoreMachineRecipeType.PRESSING.get();
    }

    @Override
    public String getGroup() {
        return MoreMachineBlocks.PRESSER.getName();
    }

    @Override
    public ItemStack getToastSymbol() {
        return MoreMachineBlocks.PRESSER.getItemStack();
    }
}
