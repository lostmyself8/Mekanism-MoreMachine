package com.jerry.datagen.common.recipe.compat;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.api.datagen.recipe.builder.PlantingStationRecipeBuilder;
import com.jerry.mekmm.common.registries.MoreMachineChemicals;

import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.world.item.ItemStack;

import blusunrize.immersiveengineering.common.register.IEItems;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class IERecipeProvider extends CompatRecipeProvider {

    public IERecipeProvider(String modId) {
        super(modId);
    }

    @Override
    protected void registerRecipes(RecipeOutput consumer, String basePath, HolderLookup.Provider registries) {
        PlantingStationRecipeBuilder.planting(
                IngredientCreatorAccess.item().from(IEItems.Misc.HEMP_SEEDS),
                IngredientCreatorAccess.chemicalStack().from(MoreMachineChemicals.NUTRIENT_SOLUTION.asStack(1)),
                new ItemStack(IEItems.Ingredients.HEMP_FIBER),
                new ItemStack(IEItems.Misc.HEMP_SEEDS, 2),
                0.8,
                true).addCondition(modLoaded).build(consumer, Mekmm.rl(basePath + "planting/hemp_seed"));
    }
}
