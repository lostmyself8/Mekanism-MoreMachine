package com.jerry.mekmm.common.integration.recipe;

import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;

import net.minecraft.world.item.crafting.RecipeManager;

import java.util.List;

/** 将其他模组的三输入配方导入 Presser，供机器和配方查看器共用。 */
public interface PressingRecipeBridge {

    /**
     * 从当前数据包中读取需要消耗三份原料的配方。
     *
     * @param recipeManager 当前配方管理器，用于读取数据包重载后的源配方
     * @param existing      已加载的 Presser 配方，同 ID 时优先保留
     * @return 包含现有配方和新增三输入配方的列表
     */
    List<TripleItemToItemRecipe> appendPressing(RecipeManager recipeManager, List<TripleItemToItemRecipe> existing);
}
