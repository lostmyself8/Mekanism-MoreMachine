package com.jerry.mekmm.common.integration.recipe;

import com.jerry.mekmm.api.recipes.PlantingRecipe;

import java.util.List;

/** 将其他模组注册的作物转换为种植站配方。 */
public interface PlantingRecipeBridge {

    /**
     * 按当前作物注册信息追加种植站配方。
     *
     * @param existing 已加载的种植站配方，同 ID 时优先保留
     * @return 包含现有配方和新增作物配方的列表
     */
    List<PlantingRecipe> appendPlanting(List<PlantingRecipe> existing);
}
