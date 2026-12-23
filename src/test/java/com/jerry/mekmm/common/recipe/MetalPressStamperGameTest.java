package com.jerry.mekmm.common.recipe;

import com.jerry.mekmm.api.recipes.StamperRecipe;
import com.jerry.mekmm.common.registries.MoreMachineBlocks;
import com.jerry.mekmm.common.tile.machine.TileEntityStamper;

import mekanism.common.recipe.MekanismRecipeType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@GameTestHolder("mekmm")
@PrefixGameTestTemplate(false)
public class MetalPressStamperGameTest {

    private static final ResourceLocation NATIVE_ID = ResourceLocation.parse("mekmm:test/native_stamper");
    private static final ResourceLocation INSCRIBER_ID = ResourceLocation.parse("mekmm:compat/ae2/inscriber/logic_processor_print");
    private static final ResourceLocation METAL_PRESS_ID = ResourceLocation.parse("mekmm:compat/mekmm/test/metal_press");

    private static ItemStack mold(String name) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("immersiveengineering", "mold_" + name)));
    }

    private static Map<ResourceLocation, StamperRecipe> checkRecipes(GameTestHelper helper) {
        var level = helper.getLevel();
        var type = MoreMachineRecipeType.STAMPING;
        var recipes = type.getRecipes(level).stream().collect(Collectors.toMap(RecipeHolder::id, RecipeHolder::value));
        var cache = type.getInputCache();
        var nativeRecipe = recipes.get(NATIVE_ID);
        helper.assertTrue(nativeRecipe != null && cache.findFirstRecipe(level, new ItemStack(Items.PAPER), new ItemStack(Items.BRICK)) == nativeRecipe,
                "Native stamper recipe must remain indexed");
        var inscriber = recipes.get(INSCRIBER_ID);
        helper.assertTrue((inscriber != null) == ModList.get().isLoaded("ae2"), "Inscriber recipe must be present exactly when AE2 is loaded");
        if (inscriber != null) {
            helper.assertTrue(cache.findFirstRecipe(level, new ItemStack(Items.GOLD_INGOT), inscriber.getMold().getRepresentations().getFirst()) == inscriber,
                    "Stamper index must select the imported inscriber recipe");
        }
        var press = recipes.get(METAL_PRESS_ID);
        if (ModList.get().isLoaded("immersiveengineering")) {
            helper.assertTrue(press != null && cache.findFirstRecipe(level, new ItemStack(Items.DIAMOND, 5), mold("gear")) == press,
                    "Stamper index must select the imported metal press recipe");
        } else {
            helper.assertTrue(press == null, "Metal press recipe requires Immersive Engineering");
            helper.assertTrue(cache.findFirstRecipe(level, new ItemStack(Items.DIAMOND), new ItemStack(Items.SHEARS)) == null,
                    "Unmatched inputs must remain usable without Immersive Engineering");
        }
        return recipes;
    }

    // 清理 Mekanism 的全局缓存时，避免与其他机器的加工测试并发。
    @GameTest(template = "triple_item_swap", batch = "stamper_recipe_reload", timeoutTicks = 500)
    public static void stampsMetalPressDatapackRecipe(GameTestHelper helper) {
        var before = checkRecipes(helper);
        MekanismRecipeType.clearCache();
        var after = checkRecipes(helper);
        helper.assertTrue(before.keySet().equals(after.keySet()), "Stamper recipe IDs changed after clearing the cache");
        for (var id : List.of(INSCRIBER_ID, METAL_PRESS_ID)) {
            if (before.containsKey(id)) {
                helper.assertTrue(before.get(id) != after.get(id), "Expected a rebuilt recipe for " + id);
            }
        }
        var press = after.get(METAL_PRESS_ID);
        if (press == null) {
            helper.succeed();
            return;
        }
        var level = helper.getLevel();
        var mold = mold("gear");
        var input = new ItemStack(Items.DIAMOND, 5);
        helper.assertFalse(press.test(input.copyWithCount(2), mold), "Metal press ingredient requires three diamonds");
        var pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, MoreMachineBlocks.CNC_STAMPER.get());
        var tile = (TileEntityStamper) helper.getBlockEntity(pos);
        var slots = tile.getUpgradeData(level.registryAccess());
        slots.inputSlots.getFirst().setStack(input);
        slots.extraSlot.setStack(mold.copy());
        var rods = TagKey.create(Registries.ITEM, ResourceLocation.parse("c:rods/iron"));
        helper.succeedWhen(() -> {
            slots.energyContainer.setEnergy(slots.energyContainer.getMaxEnergy());
            var result = slots.outputSlots.getFirst().getStack();
            helper.assertTrue(result.is(rods) && result.getCount() == 2, "Stamper must produce two iron rods from the result tag");
            helper.assertTrue(slots.inputSlots.getFirst().getCount() == 2, "Stamper must consume three diamonds");
            helper.assertTrue(ItemStack.matches(slots.extraSlot.getStack(), mold), "Metal press mold must be retained");
        });
    }
}
