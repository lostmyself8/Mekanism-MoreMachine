package com.jerry.datagen.common.recipe.compat;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.api.datagen.recipe.builder.PlantingStationRecipeBuilder;
import com.jerry.mekmm.common.registries.MoreMachineGas;

import mekanism.api.annotations.ParametersAreNotNullByDefault;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.world.item.ItemStack;

import blusunrize.immersiveengineering.common.register.IEItems;

import java.util.function.Consumer;

@ParametersAreNotNullByDefault
public class IERecipeProvider extends CompatRecipeProvider {

    public IERecipeProvider(String modId) {
        super(modId);
    }

    @Override
    protected void registerRecipes(Consumer<FinishedRecipe> consumer, String basePath) {
        PlantingStationRecipeBuilder.planting(
                IngredientCreatorAccess.item().from(IEItems.Misc.HEMP_SEEDS),
                IngredientCreatorAccess.gas().from(MoreMachineGas.NUTRIENT_SOLUTION, 1),
                new ItemStack(IEItems.Ingredients.HEMP_FIBER)).addCondition(modLoaded).build(consumer, Mekmm.rl(basePath + "planting/hemp_seed"));
    }
}
