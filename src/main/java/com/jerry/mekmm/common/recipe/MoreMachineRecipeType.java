package com.jerry.mekmm.common.recipe;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.api.recipes.MoreMachineRecipeTypes;
import com.jerry.mekmm.api.recipes.PlantingRecipe;
import com.jerry.mekmm.api.recipes.RecyclerRecipe;
import com.jerry.mekmm.api.recipes.StamperRecipe;
import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;
import com.jerry.mekmm.common.integration.ae2.InscriberRecipeBridgeImpl;
import com.jerry.mekmm.common.integration.immersiveengineering.MetalPressRecipeBridgeImpl;
import com.jerry.mekmm.common.integration.mysticalagriculture.CropRecipeBridgeImpl;
import com.jerry.mekmm.common.recipe.lookup.cache.MoreMachineInputRecipeCache.TripleItem;

import mekanism.api.recipes.ItemStackToItemStackRecipe;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.vanilla_input.SingleItemChemicalRecipeInput;
import mekanism.common.Mekanism;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.recipe.lookup.cache.IInputRecipeCache;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.DoubleItem;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.ItemChemical;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.SingleItem;
import mekanism.common.registration.impl.RecipeTypeRegistryObject;

import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Function;

public class MoreMachineRecipeType<VANILLA_INPUT extends RecipeInput, RECIPE extends MekanismRecipe<VANILLA_INPUT>, INPUT_CACHE extends IInputRecipeCache> extends MekanismRecipeType<VANILLA_INPUT, RECIPE, INPUT_CACHE> {

    public static RecipeTypeRegistryObject<SingleRecipeInput, RecyclerRecipe, SingleItem<RecyclerRecipe>> RECYCLING;

    public static RecipeTypeRegistryObject<SingleItemChemicalRecipeInput, PlantingRecipe, ItemChemical<PlantingRecipe>> PLANTING_STATION;

    public static RecipeTypeRegistryObject<RecipeInput, StamperRecipe, DoubleItem<StamperRecipe>> STAMPING;

    public static RecipeTypeRegistryObject<SingleRecipeInput, ItemStackToItemStackRecipe, SingleItem<ItemStackToItemStackRecipe>> LATHING;

    public static RecipeTypeRegistryObject<SingleRecipeInput, ItemStackToItemStackRecipe, SingleItem<ItemStackToItemStackRecipe>> ROLLING_MILL;

    public static RecipeTypeRegistryObject<RecipeInput, TripleItemToItemRecipe, TripleItem<TripleItemToItemRecipe>> PRESSING;

    private final RecipeAppender<RECIPE> appender;

    private static <I extends RecipeInput, R extends MekanismRecipe<I>, C extends IInputRecipeCache> RecipeTypeRegistryObject<I, R, C> register(ResourceLocation name, Function<ResourceLocation, MoreMachineRecipeType<I, R, C>> factory) {
        if (!Mekanism.MODID.equals(name.getNamespace())) {
            throw new IllegalStateException("Name must be in " + Mekanism.MODID + " namespace");
        }
        return RECIPE_TYPES.registerMek(name.getPath(), factory);
    }

    public MoreMachineRecipeType(ResourceLocation name, Function<MekanismRecipeType<VANILLA_INPUT, RECIPE, INPUT_CACHE>, INPUT_CACHE> inputCacheCreator) {
        this(name, inputCacheCreator, (manager, recipes) -> recipes);
    }

    private MoreMachineRecipeType(ResourceLocation name, Function<MekanismRecipeType<VANILLA_INPUT, RECIPE, INPUT_CACHE>, INPUT_CACHE> inputCacheCreator,
                                  RecipeAppender<RECIPE> appender) {
        super(name, inputCacheCreator);
        this.appender = appender;
    }

    public static void register() {
        RECYCLING = register(MoreMachineRecipeTypes.NAME_RECYCLING, name -> new MoreMachineRecipeType<>(name,
                type -> new SingleItem<>(type, RecyclerRecipe::getInput)));

        PLANTING_STATION = register(MoreMachineRecipeTypes.NAME_PLANTING, name -> new MoreMachineRecipeType<>(name,
                type -> new ItemChemical<>(type, PlantingRecipe::getItemInput, PlantingRecipe::getChemicalInput),
                (manager, recipes) -> Mekmm.hooks.mysticalAgriculture.isLoaded() ? CropRecipeBridgeImpl.INSTANCE.appendPlanting(recipes) : recipes));

        STAMPING = register(MoreMachineRecipeTypes.NAME_STAMPING, name -> new MoreMachineRecipeType<>(name,
                type -> new DoubleItem<>(type, StamperRecipe::getInput, StamperRecipe::getMold), MoreMachineRecipeType::appendStamping));

        LATHING = register(MoreMachineRecipeTypes.NAME_LATHING, name -> new MoreMachineRecipeType<>(name,
                type -> new SingleItem<>(type, ItemStackToItemStackRecipe::getInput)));

        ROLLING_MILL = register(MoreMachineRecipeTypes.NAME_ROLLING_MILL, name -> new MoreMachineRecipeType<>(name,
                type -> new SingleItem<>(type, ItemStackToItemStackRecipe::getInput)));

        PRESSING = register(MoreMachineRecipeTypes.NAME_PRESSING, name -> new MoreMachineRecipeType<>(name,
                type -> new TripleItem<>(type, TripleItemToItemRecipe::getFirstInput, TripleItemToItemRecipe::getSecondInput, TripleItemToItemRecipe::getThirdInput),
                (manager, recipes) -> Mekmm.hooks.appliedEnergistics.isLoaded() ? InscriberRecipeBridgeImpl.PRESSING.appendPressing(manager, recipes) : recipes));
    }

    private static List<RecipeHolder<StamperRecipe>> appendStamping(RecipeManager manager, List<RecipeHolder<StamperRecipe>> recipes) {
        if (Mekmm.hooks.appliedEnergistics.isLoaded()) {
            recipes = InscriberRecipeBridgeImpl.STAMPING.appendStamping(manager, recipes);
        }
        if (Mekmm.hooks.immersiveEngineering.isLoaded()) {
            recipes = MetalPressRecipeBridgeImpl.INSTANCE.appendStamping(manager, recipes);
        }
        return recipes;
    }

    @Override
    protected @NotNull List<RecipeHolder<RECIPE>> getRecipesUncached(@NotNull RecipeManager recipeManager, @Nullable RegistryAccess registryAccess) {
        return appender.append(recipeManager, super.getRecipesUncached(recipeManager, registryAccess));
    }

    /**
     * 注册时为每种机器绑定对应的配方追加逻辑，保留具体配方类型供编译器检查。
     */
    @FunctionalInterface
    private interface RecipeAppender<R extends MekanismRecipe<?>> {

        /**
         * 在 Mekanism 过滤和缓存配方前合并当前加载的兼容配方。
         *
         * @param manager 当前配方管理器，提供本次加载的源配方
         * @param recipes 父类查询得到的本机配方
         * @return 供当前机器使用的完整配方列表
         */
        List<RecipeHolder<R>> append(RecipeManager manager, List<RecipeHolder<R>> recipes);
    }
}
