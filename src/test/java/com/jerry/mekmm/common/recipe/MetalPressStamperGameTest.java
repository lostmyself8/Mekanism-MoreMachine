package com.jerry.mekmm.common.recipe;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.common.integration.immersiveengineering.MetalPressRecipeBridgeImpl;
import com.jerry.mekmm.common.recipe.impl.StamperIRecipe;
import com.jerry.mekmm.common.registries.MoreMachineBlocks;
import com.jerry.mekmm.common.tile.machine.TileEntityStamper;

import mekanism.common.recipe.MekanismRecipeType;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.List;
import java.util.Objects;

/** 验证金属冲压数据包配方在冲压机中的实际耗材、模具和产物。 */
@GameTestHolder(Mekmm.MOD_ID)
@PrefixGameTestTemplate(false)
public class MetalPressStamperGameTest {

    private static final ResourceLocation PRESS_ID = Mekmm.rl("compat/mekmm/test/metal_press");

    @GameTest(template = "empty_factory_test", timeoutTicks = 500)
    public static void stampsMetalPressDatapackRecipe(GameTestHelper helper) {
        var level = helper.getLevel();
        var stamping = MoreMachineRecipeType.STAMPING;
        var press = stamping.findFirst(level, recipe -> recipe.getId().equals(PRESS_ID));
        var cache = stamping.getInputCache();
        var input = new ItemStack(Items.DIAMOND, 5);
        if (!ModList.get().isLoaded("immersiveengineering")) {
            helper.assertTrue(press == null, "Metal press recipes require Immersive Engineering");
            helper.assertTrue(cache.findFirstRecipe(level, input, new ItemStack(Items.SHEARS)) == null, "Unmatched input selected a recipe");
            helper.succeed();
            return;
        }
        var gear = ResourceLocation.fromNamespaceAndPath("immersiveengineering", "mold_gear");
        var mold = new ItemStack(Objects.requireNonNull(ForgeRegistries.ITEMS.getValue(gear), "Missing mold " + gear));
        helper.assertTrue(press != null && cache.findFirstRecipe(level, input, mold) == press, "Metal press recipe was not indexed");
        helper.assertFalse(press.test(input.copyWithCount(2), mold), "Metal press ingredient requires three diamonds");

        var pos = new BlockPos(2, 1, 2);
        helper.setBlock(pos, MoreMachineBlocks.CNC_STAMPER.getBlock());
        var tile = (TileEntityStamper) helper.getBlockEntity(pos);
        var slots = tile.getUpgradeData();
        slots.inputSlots.get(0).setStack(input);
        slots.moldSlot.setStack(mold.copy());
        var rods = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("forge", "rods/iron"));
        helper.succeedWhen(() -> {
            slots.energyContainer.setEnergy(slots.energyContainer.getMaxEnergy());
            var result = slots.outputSlots.get(0).getStack();
            helper.assertTrue(result.is(rods) && result.getCount() == 2, "Stamper must produce two iron rods from the result tag");
            helper.assertTrue(slots.inputSlots.get(0).getCount() == 2, "Stamper must consume three diamonds");
            helper.assertTrue(ItemStack.matches(slots.moldSlot.getStack(), mold), "Metal press mold must be retained");
        });
    }

    @GameTest(template = "empty_factory_test", batch = "recipe_reload")
    public static void stamperRebuildsItsIndexAndRespectsExistingRecipes(GameTestHelper helper) {
        var level = helper.getLevel();
        var stamping = MoreMachineRecipeType.STAMPING;
        var before = stamping.getRecipes(level);
        var press = stamping.findFirst(level, recipe -> recipe.getId().equals(PRESS_ID));
        MekanismRecipeType.clearCache();
        var after = stamping.getRecipes(level);
        helper.assertTrue(before.size() == after.size(), "Reload changed the number of stamping recipes");
        helper.assertTrue(after.stream().map(recipe -> recipe.getId()).distinct().count() == after.size(), "Duplicate stamper recipe IDs after reload");
        if (ModList.get().isLoaded("immersiveengineering")) {
            var refreshed = stamping.findFirst(level, recipe -> recipe.getId().equals(PRESS_ID));
            helper.assertTrue(press != null && refreshed != null && refreshed != press, "Reload reused the previous imported recipe");
            var input = new ItemStack(Items.DIAMOND, 3);
            var mold = refreshed.getMold().getRepresentations().get(0);
            helper.assertTrue(stamping.getInputCache().findFirstRecipe(level, input, mold) == refreshed, "Index still refers to the previous import");

            // 单独合并一次同 ID 配方，避免每次服务端加载数据包都会触发预期的冲突日志。
            var existing = new StamperIRecipe(PRESS_ID, press.getInput(), press.getMold(), new ItemStack(Items.EMERALD));
            var merged = MetalPressRecipeBridgeImpl.INSTANCE.appendStamping(level.getRecipeManager(), List.of(existing));
            var matching = merged.stream().filter(recipe -> recipe.getId().equals(PRESS_ID)).toList();
            helper.assertTrue(matching.size() == 1 && matching.get(0) == existing, "The metal press import replaced an existing recipe");
        }
        helper.succeed();
    }
}
