package com.jerry.mekmm.common.integration.immersiveengineering;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.api.recipes.StamperRecipe;
import com.jerry.mekmm.common.integration.recipe.AbstractRecipeBridge;
import com.jerry.mekmm.common.integration.recipe.StampingRecipeBridge;
import com.jerry.mekmm.common.recipe.impl.StamperIRecipe;

import mekanism.api.recipes.ingredients.creator.IItemStackIngredientCreator;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeManager;

import blusunrize.immersiveengineering.api.crafting.IERecipeTypes;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.api.crafting.cache.IListRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** 将沉浸工程金属冲压机的原料、用量和可重复使用的模具映射到 Stamper。 */
public final class MetalPressRecipeBridgeImpl extends AbstractRecipeBridge implements StampingRecipeBridge {

    public static final StampingRecipeBridge INSTANCE = new MetalPressRecipeBridgeImpl();

    private MetalPressRecipeBridgeImpl() {}

    @Override
    public List<StamperRecipe> appendStamping(RecipeManager recipeManager, List<StamperRecipe> existing) {
        Map<ResourceLocation, StamperRecipe> recipes = index(existing);
        for (Recipe<?> recipe : recipeManager.getAllRecipesFor(IERecipeTypes.METAL_PRESS.get())) {
            if (recipe instanceof IListRecipe list) {
                // 1.20.1 的 IE 使用每个子配方自身的 ID 建立索引。
                for (Recipe<?> child : list.getSubRecipes()) {
                    addRecipe(recipes, child);
                }
            } else {
                addRecipe(recipes, recipe);
            }
        }
        return new ArrayList<>(recipes.values());
    }

    private void addRecipe(Map<ResourceLocation, StamperRecipe> recipes, Recipe<?> source) {
        if (!(source instanceof MetalPressRecipe press)) {
            Mekmm.LOGGER.warn("Skipping recipe {} because it is not a metal press recipe", source.getId());
            return;
        }
        ItemStack output = press.output.get();
        if (output.isEmpty() || press.mold == null || press.mold == Items.AIR || press.input.getCount() <= 0 || press.input.getBaseIngredient().isEmpty()) {
            Mekmm.LOGGER.warn("Skipping metal press recipe {} with an empty input, mold or output", source.getId());
            return;
        }
        IItemStackIngredientCreator items = IngredientCreatorAccess.item();
        append(recipes, new StamperIRecipe(derivedId(source.getId()), items.from(press.input.getBaseIngredient(), press.input.getCount()), items.from(press.mold), output));
    }
}
