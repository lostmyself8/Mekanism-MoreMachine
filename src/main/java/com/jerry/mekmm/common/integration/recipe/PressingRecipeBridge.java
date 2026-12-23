package com.jerry.mekmm.common.integration.recipe;

import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;

import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import java.util.List;

/**
 * 将其他模组的机器配方导入 Presser，供不同来源共用同一配方追加接口。
 */
public interface PressingRecipeBridge {

    /**
     * 读取当前加载的源配方，将适用于 Presser 的配方追加到结果中。
     *
     * @param recipeManager 当前配方管理器，用于读取数据包重载后的源配方
     * @param existing      已有的 Presser 配方，遇到同 ID 时优先保留
     * @return 包含已有配方及转换配方的新列表
     */
    List<RecipeHolder<TripleItemToItemRecipe>> appendPressing(RecipeManager recipeManager, List<RecipeHolder<TripleItemToItemRecipe>> existing);
}
