package com.jerry.mekmm.mixin.recipe;

import mekanism.api.recipes.MekanismRecipe;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.recipe.lookup.cache.IInputRecipeCache;
import mekanism.common.registration.impl.RecipeTypeRegistryObject;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import java.util.function.Function;

/**
 * 在模组初始化时调用 Mekanism 的配方类型注册入口，使自定义类型参与其缓存管理。
 */
@Mixin(value = MekanismRecipeType.class, remap = false)
public interface MekanismRecipeTypeInvoker {

    /**
     * 注册机器对应的配方类型及输入索引，保留 Mekanism 的注册名和重载行为。
     *
     * @param name              配方类型在 mekanism 命名空间下的路径
     * @param inputCacheCreator 按该机器的输入槽创建查询缓存
     * @return 提供配方列表和输入缓存的注册对象
     */
    @Invoker("register")
    static <RECIPE extends MekanismRecipe, INPUT_CACHE extends IInputRecipeCache> RecipeTypeRegistryObject<RECIPE, INPUT_CACHE> mekmm$register(
                                                                                                                                               String name, Function<MekanismRecipeType<RECIPE, INPUT_CACHE>, INPUT_CACHE> inputCacheCreator) {
        throw new AssertionError("MekanismRecipeType.register invoker was not applied");
    }
}
