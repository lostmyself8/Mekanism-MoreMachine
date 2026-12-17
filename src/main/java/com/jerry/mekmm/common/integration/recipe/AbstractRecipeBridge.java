package com.jerry.mekmm.common.integration.recipe;

import com.jerry.mekmm.Mekmm;

import mekanism.api.recipes.MekanismRecipe;

import net.minecraft.resources.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * 为外部配方生成稳定的兼容 ID，并按数据包优先的顺序合并同一机器的配方。
 */
public abstract class AbstractRecipeBridge {

    private final String modId;

    protected AbstractRecipeBridge() {
        this(Mekmm.MOD_ID);
    }

    protected AbstractRecipeBridge(String modId) {
        Objects.requireNonNull(modId, "Recipe bridge mod ID cannot be null");
        if (modId.isEmpty() || !ResourceLocation.isValidNamespace(modId)) {
            throw new IllegalArgumentException("Invalid recipe bridge mod ID: " + modId);
        }
        this.modId = modId;
    }

    /**
     * 保留源配方的命名空间和完整路径，避免不同模组的同名配方互相覆盖。
     */
    protected ResourceLocation derivedId(ResourceLocation source) {
        Objects.requireNonNull(source, "Source recipe ID cannot be null");
        return ResourceLocation.fromNamespaceAndPath(modId, "compat/" + source.getNamespace() + "/" + source.getPath());
    }

    /**
     * 每次从当前配方列表建立索引，既保留已有顺序，也不跨数据包重载持有旧配方。
     */
    protected static <R extends MekanismRecipe> Map<ResourceLocation, R> index(List<R> existing) {
        Map<ResourceLocation, R> recipes = new LinkedHashMap<>();
        for (R recipe : existing) {
            append(recipes, recipe);
        }
        return recipes;
    }

    /**
     * 同 ID 时保留先加载的配方，记录冲突以便排查数据包或附属模组的问题。
     */
    protected static <R extends MekanismRecipe> void append(Map<ResourceLocation, R> recipes, R added) {
        R previous = recipes.putIfAbsent(added.getId(), added);
        if (previous != null && !previous.equals(added)) {
            Mekmm.LOGGER.error("Cannot import recipe {} because its ID is already in use. Retaining the existing recipe", added.getId());
        }
    }
}
