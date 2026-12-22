package com.jerry.mekmm.api.datagen.recipe.builder;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.api.MoreMachineSerializationConstants;

import mekanism.api.JsonConstants;
import mekanism.api.SerializerHelper;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.datagen.recipe.MekanismRecipeBuilder;
import mekanism.api.recipes.ingredients.ItemStackIngredient;

import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import com.google.gson.JsonObject;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

@NothingNullByDefault
public class TripleItemToItemRecipeBuilder extends MekanismRecipeBuilder<TripleItemToItemRecipeBuilder> {

    private final ItemStackIngredient first;
    private final ItemStackIngredient second;
    private final ItemStackIngredient third;
    private final ItemStack output;

    protected TripleItemToItemRecipeBuilder(ItemStackIngredient first, ItemStackIngredient second, ItemStackIngredient third, ItemStack output) {
        super(Mekmm.rl("pressing"));
        this.first = first;
        this.second = second;
        this.third = third;
        this.output = output;
    }

    /**
     * Creates a Pressing recipe builder.
     *
     * @param first  First outer input.
     * @param second Fixed center input.
     * @param third  Other outer input.
     * @param output Output.
     */
    public static TripleItemToItemRecipeBuilder pressing(ItemStackIngredient first, ItemStackIngredient second, ItemStackIngredient third, ItemStack output) {
        if (output.isEmpty()) {
            throw new IllegalArgumentException("This pressing recipe requires a non empty item output.");
        }
        return new TripleItemToItemRecipeBuilder(first, second, third, output);
    }

    @Override
    protected TripleItemToItemRecipeResult getResult(ResourceLocation id) {
        return new TripleItemToItemRecipeResult(id);
    }

    /**
     * Builds this recipe using the output item's name as the recipe name.
     *
     * @param consumer Finished Recipe Consumer.
     */
    public void build(Consumer<FinishedRecipe> consumer) {
        build(consumer, output.getItem());
    }

    public class TripleItemToItemRecipeResult extends RecipeResult {

        protected TripleItemToItemRecipeResult(ResourceLocation id) {
            super(id);
        }

        @Override
        public void serializeRecipeData(@NotNull JsonObject json) {
            json.add(MoreMachineSerializationConstants.PRIMARY_INPUT, first.serialize());
            json.add(MoreMachineSerializationConstants.SECONDARY_INPUT, second.serialize());
            json.add(MoreMachineSerializationConstants.TERTIARY_INPUT, third.serialize());
            json.add(JsonConstants.OUTPUT, SerializerHelper.serializeItemStack(output));
        }
    }
}
