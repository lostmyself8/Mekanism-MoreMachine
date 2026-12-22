package com.jerry.mekmm.common.recipe;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;
import com.jerry.mekmm.api.recipes.cache.ThreeInputCachedRecipe;
import com.jerry.mekmm.common.recipe.impl.PresserIRecipe;
import com.jerry.mekmm.common.registries.MoreMachineRecipeSerializers;
import com.jerry.mekmm.common.tile.machine.TileEntityPresser;

import mekanism.api.recipes.cache.CachedRecipe;
import mekanism.api.recipes.cache.CachedRecipe.OperationTracker.RecipeError;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import mekanism.api.recipes.inputs.InputHelper;
import mekanism.api.recipes.outputs.OutputHelper;
import mekanism.common.inventory.slot.BasicInventorySlot;

import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.registries.ForgeRegistries;

import io.netty.buffer.Unpooled;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;

/** 覆盖数据包、网络同步、索引查询和加工缓存中的外侧输入互换。 */
@GameTestHolder(Mekmm.MOD_ID)
@PrefixGameTestTemplate(false)
public class TripleItemSwapGameTest {

    private static final String TEMPLATE = "empty_factory_test";

    @GameTest(template = TEMPLATE)
    public static void ae2ProcessorRecipesFollowModAvailability(GameTestHelper helper) {
        boolean loaded = ModList.get().isLoaded("ae2");
        var level = helper.getLevel();
        var pressing = MoreMachineRecipeType.PRESSING;
        var cache = pressing.getInputCache();
        for (String processor : List.of("logic_processor", "calculation_processor", "engineering_processor")) {
            var id = Mekmm.rl("compat/ae2/inscriber/" + processor);
            var recipe = pressing.findFirst(level, candidate -> candidate.getId().equals(id));
            helper.assertTrue((recipe != null) == loaded, "Wrong AE2 loading condition for " + id);
            helper.assertTrue(MoreMachineRecipeType.STAMPING.findFirst(level, candidate -> candidate.getId().equals(id)) == null,
                    "Three inputs must never be routed to the stamper " + id);
            if (loaded) {
                var printed = ae2Stack("printed_" + processor);
                var silicon = ae2Stack("printed_silicon");
                var redstone = new ItemStack(Items.REDSTONE);
                helper.assertTrue(cache.findFirstRecipe(level, printed, redstone, silicon) == recipe, "Missing pressed processor " + id);
                helper.assertTrue(cache.findFirstRecipe(level, silicon, redstone, printed) == recipe, "Swapped AE2 inputs failed for " + id);
                helper.assertTrue(cache.findFirstRecipe(level, redstone, printed, silicon) == null, "AE2 middle input moved for " + id);
                helper.assertTrue(ItemStack.matches(recipe.getOutput(printed, redstone, silicon), ae2Stack(processor)), "Incorrect processor output for " + id);
            }
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void ae2InscriberAcceptsEitherMoldPosition(GameTestHelper helper) {
        var level = helper.getLevel();
        var stamping = MoreMachineRecipeType.STAMPING;
        var pressing = MoreMachineRecipeType.PRESSING;
        var top = Mekmm.rl("compat/ae2/inscriber/logic_processor_print");
        var bottom = Mekmm.rl("compat/mekmm/test/inscriber_bottom");
        var single = Mekmm.rl("compat/ae2/inscriber/ender_dust");
        helper.assertTrue(pressing.findFirst(level, recipe -> List.of(top, bottom, single).contains(recipe.getId())) == null,
                "Inscriber recipes with fewer than three inputs must not be pressed");
        helper.assertTrue(stamping.findFirst(level, recipe -> recipe.getId().equals(single)) == null, "Single inputs have no mold");
        var amethyst = new ItemStack(Items.AMETHYST_SHARD);
        var mold = new ItemStack(Items.SHEARS);
        var custom = stamping.getInputCache().findFirstRecipe(level, amethyst, mold);
        if (ModList.get().isLoaded("ae2")) {
            var gold = new ItemStack(Items.GOLD_INGOT);
            var plate = ae2Stack("logic_processor_press");
            var print = stamping.getInputCache().findFirstRecipe(level, gold, plate);
            helper.assertTrue(print != null && print.getId().equals(top), "Missing top-mold AE2 print");
            helper.assertTrue(ItemStack.matches(print.getOutput(gold, plate), ae2Stack("printed_logic_processor")), "Wrong AE2 print");
            helper.assertTrue(custom != null && custom.getId().equals(bottom), "Missing bottom-mold data pack recipe");
            helper.assertTrue(ItemStack.matches(custom.getOutput(amethyst, mold), new ItemStack(Items.EMERALD, 2)), "Wrong data pack output");
        } else {
            helper.assertTrue(custom == null && stamping.findFirst(level, recipe -> recipe.getId().equals(top)) == null,
                    "The stamper imported inscriber recipes without AE2");
        }
        helper.succeed();
    }

    private static ItemStack ae2Stack(String name) {
        var id = ResourceLocation.fromNamespaceAndPath("ae2", name);
        return new ItemStack(Objects.requireNonNull(ForgeRegistries.ITEMS.getValue(id), "Missing item " + id));
    }

    @GameTest(template = TEMPLATE)
    public static void pressingRecipeAndIndexKeepMiddleSlotFixed(GameTestHelper helper) {
        var level = helper.getLevel();
        var recipe = (TripleItemToItemRecipe) level.getRecipeManager().byKey(Mekmm.rl("test/outer_swap")).orElseThrow();
        var iron = new ItemStack(Items.IRON_INGOT, 3);
        var star = new ItemStack(Items.NETHER_STAR);
        var gold = new ItemStack(Items.GOLD_INGOT, 2);
        var cache = MoreMachineRecipeType.PRESSING.getInputCache();
        helper.assertTrue(cache.findFirstRecipe(level, iron, star, gold) == recipe, "Normal input order missed the data pack recipe");
        helper.assertTrue(cache.findFirstRecipe(level, gold, star, iron) == recipe, "Swapped input order missed the data pack recipe");
        helper.assertTrue(cache.findFirstRecipe(level, star, iron, gold) == null, "First and second slots interchanged");
        helper.assertTrue(cache.findFirstRecipe(level, iron, gold, star) == null, "Second and third slots interchanged");
        helper.assertTrue(cache.findFirstRecipe(level, ItemStack.EMPTY, star, iron) == null, "Incomplete inputs matched");
        helper.assertTrue(cache.containsInputA(level, gold) && cache.containsInputC(level, iron), "Swapped outer ingredients cannot be inserted");
        helper.assertTrue(cache.containsInputABC(level, gold, star, ItemStack.EMPTY), "Partial insertion into the first slot failed");
        helper.assertTrue(cache.containsInputCAB(level, ItemStack.EMPTY, star, iron), "Partial insertion into the third slot failed");
        helper.assertTrue(cache.containsInputBAC(level, gold, star, iron), "Insertion into the middle slot failed");
        helper.assertFalse(cache.containsInputABC(level, iron, star, iron), "Both outer slots accepted the same logical ingredient");
        helper.assertFalse(recipe.testInputTypes(gold, iron, ItemStack.EMPTY), "Insertion planning allowed an invalid middle ingredient");

        var serializer = MoreMachineRecipeSerializers.PRESSING.get();
        var buffer = new FriendlyByteBuf(Unpooled.buffer());
        try {
            serializer.toNetwork(buffer, recipe);
            var synced = serializer.fromNetwork(recipe.getId(), buffer);
            helper.assertTrue(synced != null && synced.test(gold, star, iron), "Network synchronization lost swapped input support");
            helper.assertFalse(synced.test(new ItemStack(Items.GOLD_INGOT), star, iron), "Network synchronization lost the gold amount");
            helper.assertTrue(ItemStack.matches(synced.getOutput(iron, star, gold), new ItemStack(Items.DIAMOND, 2)), "Incorrect synced output");
        } finally {
            buffer.release();
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void cachedPressingUsesLogicalOrderAcrossBatches(GameTestHelper helper) {
        var items = IngredientCreatorAccess.item();
        var recipe = new PresserIRecipe(Mekmm.rl("test/named_input"), items.from(Items.IRON_INGOT, 3), items.from(Items.NETHER_STAR),
                items.from(Items.GOLD_INGOT, 2), new ItemStack(Items.DIAMOND, 2)) {

            @Override
            public @NotNull ItemStack getOutput(@NotNull ItemStack first, @NotNull ItemStack second, @NotNull ItemStack third) {
                helper.assertTrue(first.is(Items.IRON_INGOT) && second.is(Items.NETHER_STAR) && third.is(Items.GOLD_INGOT), "Wrong logical input order");
                return super.getOutput(first, second, third).setHoverName(first.getHoverName());
            }
        };
        var slots = new PressingSlots();
        var cached = slots.createCachedRecipe(recipe).setBaselineMaxOperations(() -> 2);
        var firstName = Component.literal("swapped");
        slots.first.setStack(new ItemStack(Items.GOLD_INGOT, 5));
        slots.second.setStack(new ItemStack(Items.NETHER_STAR, 3));
        slots.third.setStack(new ItemStack(Items.IRON_INGOT, 7).setHoverName(firstName));
        cached.process();
        helper.assertTrue(slots.first.getCount() == 1 && slots.second.getCount() == 1 && slots.third.getCount() == 1, "Wrong consumption over two operations");
        helper.assertTrue(ItemStack.matches(slots.output.getStack(), new ItemStack(Items.DIAMOND, 4).setHoverName(firstName)), "Swapped output lost first input NBT");

        var nextName = Component.literal("normal");
        slots.output.setStack(ItemStack.EMPTY);
        slots.first.setStack(new ItemStack(Items.IRON_INGOT, 3).setHoverName(nextName));
        slots.third.setStack(new ItemStack(Items.GOLD_INGOT, 2));
        cached.process();
        helper.assertTrue(slots.first.isEmpty() && slots.second.isEmpty() && slots.third.isEmpty(), "Cached recipe failed to change input order");
        cached.process();
        helper.assertTrue(ItemStack.matches(slots.output.getStack(), new ItemStack(Items.DIAMOND, 2).setHoverName(nextName)), "Output reused stale inputs");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void overlappingPressingIngredientsRespectAvailableAmounts(GameTestHelper helper) {
        var items = IngredientCreatorAccess.item();
        var recipe = new PresserIRecipe(Mekmm.rl("test/overlap"), items.from(Ingredient.of(Items.IRON_INGOT, Items.GOLD_INGOT), 3),
                items.from(Items.NETHER_STAR), items.from(Items.IRON_INGOT, 2), new ItemStack(Items.DIAMOND));
        var slots = new PressingSlots();
        slots.first.setStack(new ItemStack(Items.IRON_INGOT, 2));
        slots.second.setStack(new ItemStack(Items.NETHER_STAR));
        slots.third.setStack(new ItemStack(Items.IRON_INGOT, 2));
        slots.createCachedRecipe(recipe).process();
        helper.assertTrue(slots.first.getCount() == 2 && slots.second.getCount() == 1 && slots.third.getCount() == 2 && slots.output.isEmpty(),
                "An incomplete operation consumed inputs");
        slots.third.setStack(new ItemStack(Items.IRON_INGOT, 3));
        helper.assertTrue(recipe.getNeededFirstInput(slots.first.getStack(), slots.third.getStack()) == 2, "Sorting used the wrong physical amount");
        slots.createCachedRecipe(recipe).process();
        helper.assertTrue(slots.first.isEmpty() && slots.second.isEmpty() && slots.third.isEmpty() && slots.output.getStack().is(Items.DIAMOND),
                "Overlapping ingredients did not select the executable order");
        var fragmented = new PresserIRecipe(Mekmm.rl("test/fragments"), items.from(Items.IRON_INGOT), items.from(Items.NETHER_STAR),
                items.from(Items.IRON_INGOT, 4), new ItemStack(Items.DIAMOND));
        helper.assertTrue(fragmented.getNeededFirstInput(new ItemStack(Items.IRON_INGOT, 2), new ItemStack(Items.IRON_INGOT)) == 4,
                "Sorting must combine fragments when only the shared slot has enough for the smaller requirement");
        helper.succeed();
    }

    private static final class PressingSlots {

        private final BasicInventorySlot first = BasicInventorySlot.at(null, 0, 0);
        private final BasicInventorySlot second = BasicInventorySlot.at(null, 0, 0);
        private final BasicInventorySlot third = BasicInventorySlot.at(null, 0, 0);
        private final BasicInventorySlot output = BasicInventorySlot.at(null, 0, 0);

        private CachedRecipe<TripleItemToItemRecipe> createCachedRecipe(TripleItemToItemRecipe recipe) {
            return ThreeInputCachedRecipe.TripleItemToItem(recipe, () -> true, InputHelper.getInputHandler(first, RecipeError.NOT_ENOUGH_INPUT),
                    InputHelper.getInputHandler(second, RecipeError.NOT_ENOUGH_SECONDARY_INPUT),
                    InputHelper.getInputHandler(third, TileEntityPresser.NOT_ENOUGH_TERTIARY_INPUT_ERROR),
                    OutputHelper.getOutputHandler(output, RecipeError.NOT_ENOUGH_OUTPUT_SPACE));
        }
    }
}
