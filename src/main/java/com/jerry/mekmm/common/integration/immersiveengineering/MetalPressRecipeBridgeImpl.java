package com.jerry.mekmm.common.integration.immersiveengineering;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.api.recipes.StamperRecipe;
import com.jerry.mekmm.api.recipes.basic.BasicStamperRecipe;
import com.jerry.mekmm.common.integration.recipe.AbstractRecipeBridge;
import com.jerry.mekmm.common.integration.recipe.StampingRecipeBridge;

import mekanism.api.recipes.ingredients.creator.IItemStackIngredientCreator;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import blusunrize.immersiveengineering.api.crafting.IERecipeTypes;
import blusunrize.immersiveengineering.api.crafting.MetalPressRecipe;
import blusunrize.immersiveengineering.api.crafting.cache.IListRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** 将沉浸工程金属冲压配方中的原料和可重复使用的模具映射到 Stamper 对应槽位。 */
public final class MetalPressRecipeBridgeImpl extends AbstractRecipeBridge implements StampingRecipeBridge {

    public static final StampingRecipeBridge INSTANCE = new MetalPressRecipeBridgeImpl();

    private MetalPressRecipeBridgeImpl() {}

    @Override
    public List<RecipeHolder<StamperRecipe>> appendStamping(RecipeManager recipeManager, List<RecipeHolder<StamperRecipe>> existing) {
        Map<ResourceLocation, RecipeHolder<StamperRecipe>> recipes = index(existing);
        for (RecipeHolder<?> holder : recipeManager.getAllRecipesFor(IERecipeTypes.METAL_PRESS.get())) {
            if (holder.value() instanceof IListRecipe list) {
                List<Recipe<?>> children = list.getSubRecipes();
                // IE 的 CachedRecipeList 使用补零序号作为子配方的 ID 后缀。
                String format = "%0" + Math.min(5, Integer.toString(children.size()).length()) + "d";
                for (int i = 0; i < children.size(); i++) {
                    addRecipe(recipes, holder.id().withSuffix(String.format(Locale.ROOT, format, i)), children.get(i));
                }
            } else {
                addRecipe(recipes, holder.id(), holder.value());
            }
        }
        return new ArrayList<>(recipes.values());
    }

    private void addRecipe(Map<ResourceLocation, RecipeHolder<StamperRecipe>> recipes, ResourceLocation id, Recipe<?> source) {
        if (!(source instanceof MetalPressRecipe press)) {
            Mekmm.LOGGER.warn("Skipping metal press recipe {} with unexpected recipe class {}", id, source.getClass().getName());
            return;
        }
        ItemStack output = press.output.get();
        if (output.isEmpty() || press.mold == Items.AIR || press.input.getCount() <= 0 || press.input.getBaseIngredient().isEmpty()) {
            Mekmm.LOGGER.warn("Skipping metal press recipe {} with an empty input, mold or output", id);
            return;
        }
        IItemStackIngredientCreator items = IngredientCreatorAccess.item();
        BasicStamperRecipe converted = new BasicStamperRecipe(items.from(press.input.getBaseIngredient(), press.input.getCount()), items.from(press.mold), output);
        append(recipes, new RecipeHolder<>(derivedId(id), converted));
    }
}
