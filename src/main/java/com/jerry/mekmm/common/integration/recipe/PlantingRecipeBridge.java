package com.jerry.mekmm.common.integration.recipe;

import com.jerry.mekmm.api.recipes.PlantingRecipe;

import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

/** 将其他模组的作物转换为种植站配方。 */
public interface PlantingRecipeBridge {

    /**
     * 按当前作物注册信息追加种植站配方。
     *
     * @param existing 已加载的种植站配方，同 ID 的现有配方优先
     * @return 包含现有配方和新增作物配方的列表
     */
    List<RecipeHolder<PlantingRecipe>> appendPlanting(List<RecipeHolder<PlantingRecipe>> existing);
}
