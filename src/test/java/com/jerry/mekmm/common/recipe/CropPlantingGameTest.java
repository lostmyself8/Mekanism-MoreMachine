package com.jerry.mekmm.common.recipe;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.common.registries.MoreMachineChemicals;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI;

import java.util.stream.Collectors;

@GameTestHolder("mekmm")
@PrefixGameTestTemplate(false)
public class CropPlantingGameTest {

    @GameTest(template = "triple_item_swap")
    public static void appliesCropTierToPlantingOutput(GameTestHelper helper) {
        var recipes = MoreMachineRecipeType.PLANTING_STATION.getRecipes(helper.getLevel());
        helper.assertFalse(recipes.isEmpty(), "Planting station must have its native recipes");
        if (!ModList.get().isLoaded("mysticalagriculture")) {
            helper.assertFalse(recipes.stream().anyMatch(holder -> holder.id().getPath().startsWith("compat/mysticalagriculture/")),
                    "No Mystical Agriculture recipes should be present");
        } else {
            InstalledCrops.verify(helper);
        }
        helper.succeed();
    }

    private static final class InstalledCrops {

        private static void verify(GameTestHelper helper) {
            var level = helper.getLevel();
            var type = MoreMachineRecipeType.PLANTING_STATION;
            var recipes = type.getRecipes(level).stream().collect(Collectors.toMap(RecipeHolder::id, RecipeHolder::value));
            var nutrient = MoreMachineChemicals.NUTRIENT_SOLUTION.asStack(1);
            int checked = 0;
            int highTierAdditions = 0;
            for (var crop : MysticalAgricultureAPI.getCropRegistry().getCrops()) {
                var source = crop.getId();
                boolean nativeCrop = source.getNamespace().equals("mysticalagriculture");
                ResourceLocation id = Mekmm.rl("compat/" + source.getNamespace() + (nativeCrop ? "/" : "/planting/") + source.getPath());
                var recipe = recipes.get(id);
                if (!crop.isEnabled() || crop.getTier() == null) {
                    helper.assertTrue(recipe == null, "Disabled or tierless crop " + source);
                    continue;
                }
                if (crop.getSeedsItem() == null || crop.getEssenceItem() == null || crop.getEssenceItem() == Items.AIR) {
                    continue;
                }
                var seed = new ItemStack(crop.getSeedsItem());
                int tier = crop.getTier().getValue();
                int quantity = tier >= 1 && tier <= 4 ? 6 - tier : 1;
                helper.assertTrue(recipe != null && type.getInputCache().findFirstRecipe(level, seed, nutrient) == recipe, "Indexed crop " + source);
                helper.assertTrue(recipe.perTickUsage() && recipe.getChemicalInput().getNeededAmount(nutrient) == 1 && recipe.getItemInput().getNeededAmount(seed) == 1, "Seed and nutrient usage for " + source);
                var result = recipe.getOutput(seed, nutrient);
                helper.assertTrue(ItemStack.matches(result.getMainOutput(), new ItemStack(crop.getEssenceItem(), quantity)) && recipe.getSecondaryChance() == 0 && result.getSecondaryOutput().isEmpty(), "Harvest for " + source);
                checked++;
                if (source.getNamespace().equals("mysticalagradditions") && tier > 5) {
                    highTierAdditions++;
                }
            }
            helper.assertTrue(checked > 0, "Expected enabled Mystical Agriculture crops");
            if (ModList.get().isLoaded("mysticalagradditions")) {
                helper.assertTrue(highTierAdditions > 0, "Expected an enabled tier 6 or higher Mystical Agradditions crop");
            }
            Mekmm.LOGGER.info("Verified {} planting recipes, including {} Mystical Agradditions crops above tier 5", checked, highTierAdditions);
        }
    }
}
