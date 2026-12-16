package com.jerry.mekmm.common.integration.ae2;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.api.recipes.StamperRecipe;
import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;
import com.jerry.mekmm.common.integration.recipe.AbstractRecipeBridge;
import com.jerry.mekmm.common.integration.recipe.PressingRecipeBridge;
import com.jerry.mekmm.common.integration.recipe.StampingRecipeBridge;
import com.jerry.mekmm.common.recipe.impl.PresserIRecipe;
import com.jerry.mekmm.common.recipe.impl.StamperIRecipe;

import mekanism.api.recipes.ingredients.creator.IItemStackIngredientCreator;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;

import appeng.recipes.handlers.InscriberRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 按压印器的输入槽数量转换 AE2 配方。双输入在 Stamper 中保留侧面的模具，
 * 三输入在 Presser 中消耗全部原料，并允许交换上下两侧的原料。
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
    public List<StamperRecipe> appendStamping(RecipeManager recipeManager, List<StamperRecipe> existing) {
        Map<ResourceLocation, StamperRecipe> recipes = index(existing);
        IItemStackIngredientCreator items = IngredientCreatorAccess.item();
        for (InscriberRecipe recipe : recipeManager.getAllRecipesFor(InscriberRecipe.TYPE)) {
            boolean topEmpty = recipe.getTopOptional().isEmpty();
            boolean bottomEmpty = recipe.getBottomOptional().isEmpty();
            if (topEmpty == bottomEmpty || invalid(recipe)) {
                continue;
            }
            Ingredient mold = topEmpty ? recipe.getBottomOptional() : recipe.getTopOptional();
            append(recipes, new StamperIRecipe(derivedId(recipe.getId()), items.from(recipe.getMiddleInput()), items.from(mold), recipe.getResultItem()));
        }
        return new ArrayList<>(recipes.values());
    }

    @Override
    public List<TripleItemToItemRecipe> appendPressing(RecipeManager recipeManager, List<TripleItemToItemRecipe> existing) {
        Map<ResourceLocation, TripleItemToItemRecipe> recipes = index(existing);
        IItemStackIngredientCreator items = IngredientCreatorAccess.item();
        for (InscriberRecipe recipe : recipeManager.getAllRecipesFor(InscriberRecipe.TYPE)) {
            if (recipe.getTopOptional().isEmpty() || recipe.getBottomOptional().isEmpty() || invalid(recipe)) {
                continue;
            }
            append(recipes, new PresserIRecipe(derivedId(recipe.getId()), items.from(recipe.getTopOptional()), items.from(recipe.getMiddleInput()),
                    items.from(recipe.getBottomOptional()), recipe.getResultItem()));
        }
        return new ArrayList<>(recipes.values());
    }

    private static boolean invalid(InscriberRecipe recipe) {
        if (recipe.getMiddleInput().isEmpty() || recipe.getResultItem().isEmpty()) {
            Mekmm.LOGGER.error("Cannot import AE2 inscriber recipe {} with an empty middle ingredient or output", recipe.getId());
            return true;
        }
        return false;
    }
}
