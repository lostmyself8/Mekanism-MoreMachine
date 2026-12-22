package com.jerry.mekmm.common.recipe;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.api.recipes.PlantingRecipe;
import com.jerry.mekmm.common.registries.MoreMachineGas;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.blakebr0.mysticalagriculture.api.MysticalAgricultureAPI;

import java.util.function.Function;
import java.util.stream.Collectors;

/** 按实际注册的作物验证种植站索引、营养液用量和等级产出。 */
@GameTestHolder(Mekmm.MOD_ID)
@PrefixGameTestTemplate(false)
public class CropPlantingGameTest {

    @GameTest(template = "empty_factory_test")
    public static void appliesCropTierToPlantingOutput(GameTestHelper helper) {
        var level = helper.getLevel();
        var planting = MoreMachineRecipeType.PLANTING;
        var sapling = new ItemStack(Items.OAK_SAPLING);
        var nutrient = MoreMachineGas.NUTRIENT_SOLUTION.getStack(1);
        var nativeRecipe = level.getRecipeManager().byKey(Mekmm.rl("planting/sapling/oak_sapling")).orElseThrow();
        helper.assertTrue(planting.getInputCache().findFirstRecipe(level, sapling, nutrient) == nativeRecipe, "Missing native oak planting recipe");
        if (ModList.get().isLoaded("mysticalagriculture")) {
            InstalledCrops.verify(helper);
        } else {
            helper.assertTrue(planting.findFirst(level, recipe -> recipe.getId().getPath().startsWith("compat/mysticalagriculture/")) == null,
                    "Mystical Agriculture is absent but crop recipes are present");
        }
        helper.succeed();
    }

    /** 仅在模组存在时加载作物 API。 */
    private static final class InstalledCrops {

        private static void verify(GameTestHelper helper) {
            var level = helper.getLevel();
            var planting = MoreMachineRecipeType.PLANTING;
            var recipes = planting.getRecipes(level).stream().collect(Collectors.toMap(PlantingRecipe::getId, Function.identity()));
            var nutrient = MoreMachineGas.NUTRIENT_SOLUTION.getStack(1);
            int checked = 0;
            int highTierAdditions = 0;
            for (var crop : MysticalAgricultureAPI.getCropRegistry().getCrops()) {
                var source = crop.getId();
                boolean nativeCrop = source.getNamespace().equals("mysticalagriculture");
                var id = Mekmm.rl("compat/" + source.getNamespace() + (nativeCrop ? "/" : "/planting/") + source.getPath());
                var recipe = recipes.get(id);
                if (!crop.isEnabled() || crop.getTier() == null) {
                    helper.assertTrue(recipe == null, "Disabled or tierless crop " + source);
                    continue;
                }
                Item seeds = crop.getSeedsItem();
                Item essence = crop.getEssenceItem();
                if (seeds == null || seeds == Items.AIR || essence == null || essence == Items.AIR) {
                    helper.assertTrue(recipe == null, "Crop with no seeds or essence " + source);
                    continue;
                }
                var seed = new ItemStack(seeds);
                helper.assertTrue(recipe != null && planting.getInputCache().findFirstRecipe(level, seed, nutrient) == recipe, "Missing indexed crop " + source);
                helper.assertTrue(recipe.getGasInput().getNeededAmount(nutrient) == 1 && recipe.getItemInput().getNeededAmount(seed) == 1,
                        "Wrong seed or nutrient cost for " + source);
                int tier = crop.getTier().getValue();
                int quantity = tier >= 1 && tier <= 4 ? 6 - tier : 1;
                var result = recipe.getOutput(seed, nutrient);
                helper.assertTrue(ItemStack.matches(result.getMainOutput(), new ItemStack(essence, quantity)), "Wrong essence yield for " + source);
                helper.assertTrue(recipe.getSecondaryChance() == 0 && result.getSecondaryOutput().isEmpty(), "Unexpected secondary harvest for " + source);
                checked++;
                if (source.getNamespace().equals("mysticalagradditions") && tier > 5) {
                    highTierAdditions++;
                }
            }
            helper.assertTrue(checked > 0, "Expected enabled Mystical Agriculture crops");
            if (ModList.get().isLoaded("mysticalagradditions")) {
                helper.assertTrue(highTierAdditions > 0, "Expected an enabled Mystical Agradditions crop above tier 5");
            }
            Mekmm.LOGGER.info("Verified {} planting recipes, including {} Mystical Agradditions crops above tier 5", checked, highTierAdditions);
        }
    }
}
