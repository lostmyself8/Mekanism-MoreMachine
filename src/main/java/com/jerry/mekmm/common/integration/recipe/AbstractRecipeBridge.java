package com.jerry.mekmm.common.integration.recipe;

import com.jerry.mekmm.Mekmm;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public abstract class AbstractRecipeBridge {

    private final String modId;

    protected AbstractRecipeBridge() {
        this(Mekmm.MOD_ID);
    }

    protected AbstractRecipeBridge(String modId) {
        this.modId = modId;
    }

    /**
     * Creates a derived identifier while preserving the original recipe's namespace and path.
     *
     * @param recipeId original recipe identifier
     * @return identifier under {@code mekmm:compat/<source namespace>/<source path>}
     */
    protected ResourceLocation derivedId(ResourceLocation recipeId) {
        Objects.requireNonNull(recipeId, "Source recipe identifier must not be null");
        return ResourceLocation.fromNamespaceAndPath(modId, "compat/" + recipeId.getNamespace() + "/" + recipeId.getPath());
    }

    protected static <R extends Recipe<?>> Map<ResourceLocation, RecipeHolder<R>> index(List<RecipeHolder<R>> existing) {
        Map<ResourceLocation, RecipeHolder<R>> recipes = new LinkedHashMap<>();
        for (RecipeHolder<R> holder : existing) {
            append(recipes, holder);
        }
        return recipes;
    }

    protected static <R extends Recipe<?>> void append(Map<ResourceLocation, RecipeHolder<R>> recipes, RecipeHolder<R> added) {
        RecipeHolder<R> previous = recipes.putIfAbsent(added.id(), added);
        if (previous != null && !previous.value().equals(added.value())) {
            Mekmm.LOGGER.error("Cannot import recipe {}: identifier already belongs to a different recipe; retaining the existing recipe", added.id());
        }
    }
}
