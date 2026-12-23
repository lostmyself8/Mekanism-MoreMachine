package com.jerry.mekmm.common.integration.ae2;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.api.recipes.StamperRecipe;
import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;
import com.jerry.mekmm.api.recipes.basic.BasicPresserRecipe;
import com.jerry.mekmm.api.recipes.basic.BasicStamperRecipe;
import com.jerry.mekmm.common.integration.recipe.AbstractRecipeBridge;
import com.jerry.mekmm.common.integration.recipe.PressingRecipeBridge;
import com.jerry.mekmm.common.integration.recipe.StampingRecipeBridge;

import mekanism.api.recipes.ingredients.ItemStackIngredient;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import appeng.recipes.AERecipeTypes;
import appeng.recipes.handlers.InscriberRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 按需转换 AE2 压印器配方，缓存及重载由 Mekanism 处理。
 * 双输入配方在 Stamper 中消耗中间原料并保留侧面的模具。
 * 三输入配方在 Presser 中消耗全部原料，上下两侧原料可以互换。
 */
public final class InscriberRecipeBridgeImpl extends AbstractRecipeBridge implements StampingRecipeBridge, PressingRecipeBridge {

    public static final StampingRecipeBridge STAMPING;
    public static final PressingRecipeBridge PRESSING;

    static {
        InscriberRecipeBridgeImpl bridge = new InscriberRecipeBridgeImpl();
        STAMPING = bridge;
        PRESSING = bridge;
    }

    private InscriberRecipeBridgeImpl() {}

    @Override
    public List<RecipeHolder<StamperRecipe>> appendStamping(RecipeManager recipeManager, List<RecipeHolder<StamperRecipe>> existing) {
        Map<ResourceLocation, RecipeHolder<StamperRecipe>> recipes = index(existing);
        for (RecipeHolder<InscriberRecipe> holder : recipeManager.getAllRecipesFor(AERecipeTypes.INSCRIBER)) {
            InscriberRecipe recipe = holder.value();
            boolean topEmpty = recipe.getTopOptional().isEmpty();
            boolean bottomEmpty = recipe.getBottomOptional().isEmpty();
            if (topEmpty == bottomEmpty || valid(holder)) {
                continue;
            }
            Ingredient side = topEmpty ? recipe.getBottomOptional() : recipe.getTopOptional();
            BasicStamperRecipe converted = new BasicStamperRecipe(ingredient(recipe.getMiddleInput()), ingredient(side), recipe.getResultItem());
            append(recipes, new RecipeHolder<>(derivedId(holder.id()), converted));
        }
        return new ArrayList<>(recipes.values());
    }

    @Override
    public List<RecipeHolder<TripleItemToItemRecipe>> appendPressing(RecipeManager recipeManager, List<RecipeHolder<TripleItemToItemRecipe>> existing) {
        Map<ResourceLocation, RecipeHolder<TripleItemToItemRecipe>> recipes = index(existing);
        for (RecipeHolder<InscriberRecipe> holder : recipeManager.getAllRecipesFor(AERecipeTypes.INSCRIBER)) {
            InscriberRecipe recipe = holder.value();
            if (recipe.getTopOptional().isEmpty() || recipe.getBottomOptional().isEmpty() || valid(holder)) {
                continue;
            }
            ItemStackIngredient top = ingredient(recipe.getTopOptional());
            ItemStackIngredient middle = ingredient(recipe.getMiddleInput());
            ItemStackIngredient bottom = ingredient(recipe.getBottomOptional());
            append(recipes, new RecipeHolder<>(derivedId(holder.id()), new BasicPresserRecipe(top, middle, bottom, recipe.getResultItem())));
        }
        return new ArrayList<>(recipes.values());
    }

    private static ItemStackIngredient ingredient(Ingredient ingredient) {
        return IngredientCreatorAccess.item().from(ingredient, 1);
    }

    private static boolean valid(RecipeHolder<InscriberRecipe> holder) {
        if (holder.value().getMiddleInput().isEmpty() || holder.value().getResultItem().isEmpty()) {
            Mekmm.LOGGER.error("Cannot import AE2 inscriber recipe {}: middle ingredient and output must be non-empty", holder.id());
            return true;
        }
        return false;
    }
}
