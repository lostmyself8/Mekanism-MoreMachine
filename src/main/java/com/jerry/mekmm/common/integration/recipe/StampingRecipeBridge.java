package com.jerry.mekmm.common.integration.recipe;

import com.jerry.mekmm.api.recipes.StamperRecipe;

import net.minecraft.world.item.crafting.RecipeManager;

import java.util.List;

/** 将其他模组的模具配方导入 Stamper，供机器和配方查看器共用。 */
public interface StampingRecipeBridge {

    /**
     * 从当前数据包中读取适用于 Stamper 的原料和模具配方。
     *
     * @param recipeManager 当前配方管理器，用于读取数据包重载后的源配方
     * @param existing      已加载的 Stamper 配方，同 ID 时优先保留
     * @return 包含现有配方和新增模具配方的列表
     */
    List<StamperRecipe> appendStamping(RecipeManager recipeManager, List<StamperRecipe> existing);
}
