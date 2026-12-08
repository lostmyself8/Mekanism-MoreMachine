package com.jerry.mekmm.common.recipe;

import com.jerry.mekmm.common.registries.MoreMachineBlocks;
import com.jerry.mekmm.common.tile.machine.TileEntityStamper;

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

@GameTestHolder("mekmm")
@PrefixGameTestTemplate(false)
public class MetalPressStamperGameTest {

    private static ItemStack mold(String name) {
        return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.fromNamespaceAndPath("immersiveengineering", "mold_" + name)));
    }

    @GameTest(template = "triple_item_swap", timeoutTicks = 500)
    public static void stampsMetalPressDatapackRecipe(GameTestHelper helper) {
        var level = helper.getLevel();
        var recipes = MoreMachineRecipeType.STAMPING.getRecipes(level);
        var ids = recipes.stream().map(RecipeHolder::id).toList();
        if (ModList.get().isLoaded("ae2")) {
            helper.assertTrue(ids.contains(ResourceLocation.parse("mekmm:compat/ae2/stamper/printed_logic_processor")), "Native stamper recipe must remain available");
            helper.assertTrue(ids.contains(ResourceLocation.parse("mekmm:compat/ae2/inscriber/logic_processor_print")), "AE2 bridge must remain available");
        }
        var pressId = ResourceLocation.parse("mekmm:compat/mekmm/test/metal_press");
        if (!ModList.get().isLoaded("immersiveengineering")) {
            helper.assertFalse(ids.contains(pressId), "Metal press recipe requires Immersive Engineering");
            var cache = MoreMachineRecipeType.STAMPING.getInputCache();
            helper.assertTrue(cache.findFirstRecipe(level, new ItemStack(Items.DIAMOND), new ItemStack(Items.SHEARS)) == null,
                    "Unmatched inputs must remain usable without Immersive Engineering");
            helper.succeed();
            return;
        }
        helper.assertTrue(ids.contains(pressId), "Data pack metal press recipe must appear in the stamper recipe list");
        var press = recipes.get(ids.indexOf(pressId)).value();
        var mold = mold("gear");
        var input = new ItemStack(Items.DIAMOND, 5);
        helper.assertTrue(MoreMachineRecipeType.STAMPING.getInputCache().findFirstRecipe(level, input, mold) == press, "Stamper index must select the imported recipe");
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
