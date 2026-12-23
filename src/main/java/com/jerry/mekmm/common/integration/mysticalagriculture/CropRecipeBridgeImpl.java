package com.jerry.mekmm.common.integration.mysticalagriculture;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.api.recipes.PlantingRecipe;
import com.jerry.mekmm.api.recipes.basic.BasicPlantingRecipe;
import com.jerry.mekmm.common.integration.recipe.AbstractRecipeBridge;
import com.jerry.mekmm.common.integration.recipe.PlantingRecipeBridge;
import com.jerry.mekmm.common.registries.MoreMachineChemicals;

import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;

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
    public List<RecipeHolder<PlantingRecipe>> appendPlanting(List<RecipeHolder<PlantingRecipe>> existing) {
        Map<ResourceLocation, RecipeHolder<PlantingRecipe>> recipes = index(existing);
        ChemicalStackIngredient nutrient = IngredientCreatorAccess.chemicalStack().from(MoreMachineChemicals.NUTRIENT_SOLUTION.asStack(1));
        for (Crop crop : MysticalAgricultureAPI.getCropRegistry().getCrops()) {
            CropTier tier = crop.getTier();
            // 沿用数据包的历史路径：神秘农业本体直接用作物名，附属模组的配方放在 planting 目录。
            ResourceLocation cropId = crop.getId();
            ResourceLocation id = derivedId(cropId.getNamespace().equals(MysticalAgricultureAPI.MOD_ID) ? cropId : cropId.withPrefix("planting/"));
            if (!crop.isEnabled() || tier == null || recipes.containsKey(id)) {
                continue;
            }
            Item seeds = crop.getSeedsItem();
            Item essence = crop.getEssenceItem();
            if (seeds == null || seeds == Items.AIR || essence == null || essence == Items.AIR) {
                Mekmm.LOGGER.warn("Skipping planting recipe for crop {} with missing seeds or essence", crop.getId());
                continue;
            }
            int essenceCount = switch (tier.getValue()) {
                case 1 -> 5;
                case 2 -> 4;
                case 3 -> 3;
                case 4 -> 2;
                default -> 1;
            };
            BasicPlantingRecipe recipe = new BasicPlantingRecipe(IngredientCreatorAccess.item().from(seeds), nutrient,
                    new ItemStack(essence, essenceCount), ItemStack.EMPTY, 0, true);
            recipes.put(id, new RecipeHolder<>(id, recipe));
        }
        return new ArrayList<>(recipes.values());
    }
}
