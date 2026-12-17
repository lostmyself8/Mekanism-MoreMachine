package com.jerry.mekmm.common.recipe.serializer;

import com.jerry.mekmm.api.MoreMachineSerializationConstants;
import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;

import mekanism.api.JsonConstants;
import mekanism.api.SerializerHelper;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import mekanism.common.Mekanism;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;

import com.google.gson.JsonObject;
import com.google.gson.JsonSyntaxException;
import org.jetbrains.annotations.NotNull;

public class TripleItemToItemRecipeSerializer<RECIPE extends TripleItemToItemRecipe> implements RecipeSerializer<RECIPE> {

    private final IFactory<RECIPE> factory;

    public TripleItemToItemRecipeSerializer(IFactory<RECIPE> factory) {
        this.factory = factory;
    }

    @NotNull
    @Override
    public RECIPE fromJson(@NotNull ResourceLocation recipeId, @NotNull JsonObject json) {
        ItemStackIngredient first = IngredientCreatorAccess.item().deserialize(json.get(MoreMachineSerializationConstants.PRIMARY_INPUT));
        ItemStackIngredient second = IngredientCreatorAccess.item().deserialize(json.get(MoreMachineSerializationConstants.SECONDARY_INPUT));
        ItemStackIngredient third = IngredientCreatorAccess.item().deserialize(json.get(MoreMachineSerializationConstants.TERTIARY_INPUT));
        ItemStack output = SerializerHelper.getItemStack(json, JsonConstants.OUTPUT);
        if (output.isEmpty()) {
            throw new JsonSyntaxException("Pressing recipe output must not be empty.");
        }
        return this.factory.create(recipeId, first, second, third, output);
    }

    @Override
    public RECIPE fromNetwork(@NotNull ResourceLocation recipeId, @NotNull FriendlyByteBuf buffer) {
        try {
            ItemStackIngredient first = IngredientCreatorAccess.item().read(buffer);
            ItemStackIngredient second = IngredientCreatorAccess.item().read(buffer);
            ItemStackIngredient third = IngredientCreatorAccess.item().read(buffer);
            ItemStack output = buffer.readItem();
            return this.factory.create(recipeId, first, second, third, output);
        } catch (Exception e) {
            Mekanism.logger.error("Error reading pressing recipe from packet.", e);
            throw e;
        }
    }

    @Override
    public void toNetwork(@NotNull FriendlyByteBuf buffer, @NotNull RECIPE recipe) {
        try {
            recipe.write(buffer);
        } catch (Exception e) {
            Mekanism.logger.error("Error writing pressing recipe to packet.", e);
            throw e;
        }
    }

    /** Constructs the registered recipe implementation when reading data packs and synchronizing clients. */
    @FunctionalInterface
    public interface IFactory<RECIPE extends TripleItemToItemRecipe> {

        /** Creates a recipe with its three ingredients in logical JSON order and a non-empty result. */
        RECIPE create(ResourceLocation id, ItemStackIngredient first, ItemStackIngredient second, ItemStackIngredient third, ItemStack output);
    }
}
