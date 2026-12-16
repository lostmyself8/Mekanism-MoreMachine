package com.jerry.mekmm.common.integration.mysticalagriculture;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.api.recipes.PlantingRecipe;
import com.jerry.mekmm.common.integration.recipe.AbstractRecipeBridge;
import com.jerry.mekmm.common.integration.recipe.PlantingRecipeBridge;
import com.jerry.mekmm.common.recipe.impl.PlantingIRecipe;
import com.jerry.mekmm.common.registries.MoreMachineGas;

import mekanism.api.recipes.ingredients.ChemicalStackIngredient.GasStackIngredient;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI;
import com.blakebr0.mysticalagriculture.api.crop.Crop;
import com.blakebr0.mysticalagriculture.api.crop.CropTier;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** 根据神秘农业注册的作物等级决定种植站每次收获的精华数量。 */
public final class CropRecipeBridgeImpl extends AbstractRecipeBridge implements PlantingRecipeBridge {

    public static final PlantingRecipeBridge INSTANCE = new CropRecipeBridgeImpl();

    private CropRecipeBridgeImpl() {}

    @Override
    public List<PlantingRecipe> appendPlanting(List<PlantingRecipe> existing) {
        Map<ResourceLocation, PlantingRecipe> recipes = index(existing);
        GasStackIngredient nutrient = IngredientCreatorAccess.gas().from(MoreMachineGas.NUTRIENT_SOLUTION, 1);
        for (Crop crop : MysticalAgricultureAPI.getCropRegistry().getCrops()) {
            if (!crop.isEnabled()) {
                continue;
            }
            ResourceLocation cropId = crop.getId();
            CropTier tier = crop.getTier();
            if (tier == null) {
                Mekmm.LOGGER.warn("Skipping planting recipe for crop {} with no tier", cropId);
                continue;
            }
            Item seeds = crop.getSeedsItem();
            Item essence = crop.getEssenceItem();
            if (seeds == null || seeds == Items.AIR || essence == null || essence == Items.AIR) {
                Mekmm.LOGGER.warn("Skipping planting recipe for crop {} with missing seeds or essence", cropId);
                continue;
            }
            int essenceCount = switch (tier.getValue()) {
                case 1 -> 5;
                case 2 -> 4;
                case 3 -> 3;
                case 4 -> 2;
                default -> 1;
            };
            // 延续原有数据包路径，神秘农业本体直接用作物名，附属模组放在 planting 目录。
            ResourceLocation id = derivedId(cropId.getNamespace().equals(MysticalAgricultureAPI.MOD_ID) ? cropId : cropId.withPrefix("planting/"));
            append(recipes, new PlantingIRecipe(id, IngredientCreatorAccess.item().from(seeds), nutrient, new ItemStack(essence, essenceCount), ItemStack.EMPTY, 0));
        }
        return new ArrayList<>(recipes.values());
    }
}
