package com.jerry.mekmm.common.recipe;

import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;
import com.jerry.mekmm.api.recipes.basic.BasicPresserRecipe;
import com.jerry.mekmm.api.recipes.cache.ThreeInputCachedRecipe;
import com.jerry.mekmm.common.content.blocktype.MoreMachineFactoryType;
import com.jerry.mekmm.common.recipe.lookup.cache.MoreMachineInputRecipeCache;
import com.jerry.mekmm.common.registries.MoreMachineBlocks;
import com.jerry.mekmm.common.tile.factory.TileEntityPressingFactory;
import com.jerry.mekmm.common.tile.machine.TileEntityPresser;
import com.jerry.mekmm.common.upgrade.TripleItemToItemUpgradeData;

import mekanism.api.recipes.cache.CachedRecipe.OperationTracker;
import mekanism.api.recipes.ingredients.InputIngredient;
import mekanism.api.recipes.ingredients.creator.IngredientCreatorAccess;
import mekanism.api.recipes.inputs.IInputHandler;
import mekanism.api.recipes.outputs.IOutputHandler;
import mekanism.common.tier.FactoryTier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;

/** Exercises physical slot one/three exchange through recipe, cache, processing and real machines. */
@GameTestHolder("mekmm")
@PrefixGameTestTemplate(false)
public class TripleItemSwapGameTest {

    private static final String TEMPLATE = "triple_item_swap";

    private static ItemStack stack(Item item, int count) {
        return new ItemStack(item, count);
    }

    private static BasicPresserRecipe recipe() {
        return new BasicPresserRecipe(IngredientCreatorAccess.item().from(Items.IRON_INGOT, 3),
                IngredientCreatorAccess.item().from(Items.NETHER_STAR, 1),
                IngredientCreatorAccess.item().from(Items.GOLD_INGOT, 2), stack(Items.DIAMOND, 2));
    }

    @GameTest(template = TEMPLATE)
    public static void recipeMatchesBothOuterOrdersOnly(GameTestHelper helper) {
        var recipe = recipe();
        var first = stack(Items.IRON_INGOT, 3);
        var second = stack(Items.NETHER_STAR, 1);
        var third = stack(Items.GOLD_INGOT, 2);
        helper.assertTrue(recipe.test(first, second, third), "Normal order must match");
        helper.assertTrue(recipe.test(third, second, first), "Outer slots must interchange");
        helper.assertFalse(recipe.test(second, first, third), "Slots one and two must not interchange");
        helper.assertFalse(recipe.test(first, third, second), "Slots two and three must not interchange");
        helper.assertFalse(recipe.test(stack(Items.GOLD_INGOT, 1), second, first), "Swapped amount must be checked");
        helper.assertTrue(recipe.matches(new Inputs(List.of(third, second, first)), helper.getLevel()), "RecipeInput must allow outer exchange");
        helper.assertTrue(recipe.matches(new Inputs(List.of(third, second, first, ItemStack.EMPTY)), helper.getLevel()), "Larger inventory retains matching of its first three slots");
        helper.assertFalse(recipe.test(ItemStack.EMPTY, second, first), "Empty first slot cannot process");
        helper.assertTrue(recipe.testInputTypes(ItemStack.EMPTY, second, first), "Empty outer slot must allow insertion planning");
        helper.assertFalse(recipe.testInputTypes(third, first, ItemStack.EMPTY), "Middle slot stays fixed during insertion planning");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void cacheRespectsOuterPairingAndMiddleSlot(GameTestHelper helper) {
        var recipe = recipe();
        var cache = new SeededCache(recipe);
        var first = stack(Items.IRON_INGOT, 3);
        var second = stack(Items.NETHER_STAR, 1);
        var third = stack(Items.GOLD_INGOT, 2);
        helper.assertTrue(cache.findFirstRecipe(null, first, second, third) == recipe, "Normal indexed lookup");
        helper.assertTrue(cache.findFirstRecipe(null, third, second, first) == recipe, "Swapped indexed lookup");
        helper.assertTrue(cache.findFirstRecipe(null, second, first, third) == null, "Middle slot cannot swap in indexed lookup");
        helper.assertTrue(cache.containsInputA(null, third) && cache.containsInputC(null, first), "Both outer indexes permit exchanged types");
        helper.assertFalse(cache.containsInputB(null, first), "Middle index must retain its own type");
        helper.assertTrue(cache.containsInputABC(null, third, second, first), "First-slot insertion in swapped order");
        helper.assertTrue(cache.containsInputBAC(null, third, second, first), "Middle-slot insertion in swapped order");
        helper.assertTrue(cache.containsInputCAB(null, third, second, first), "Third-slot insertion in swapped order");
        helper.assertTrue(cache.containsInputABC(null, third, second, ItemStack.EMPTY), "Partial swapped insertion");
        helper.assertTrue(cache.containsInputCAB(null, ItemStack.EMPTY, second, first), "Partial swapped extra-slot insertion");
        helper.assertFalse(cache.containsInputABC(null, first, second, first), "Cannot combine two logical first ingredients");
        helper.assertTrue(cache.findFirstRecipe(null, ItemStack.EMPTY, second, first) == null, "Empty inventory lookup must not throw");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void cachedProcessingConsumesPhysicalSlotsAndPreservesLogicalComponents(GameTestHelper helper) {
        var recipe = new BasicPresserRecipe(IngredientCreatorAccess.item().from(Items.IRON_INGOT, 3),
                IngredientCreatorAccess.item().from(Items.NETHER_STAR, 1),
                IngredientCreatorAccess.item().from(Items.GOLD_INGOT, 2), stack(Items.DIAMOND, 2)) {

            @Override
            public @NotNull ItemStack getOutput(@NotNull ItemStack first, @NotNull ItemStack second, @NotNull ItemStack third) {
                helper.assertTrue(first.is(Items.IRON_INGOT) && second.is(Items.NETHER_STAR) && third.is(Items.GOLD_INGOT),
                        "Output receives logical recipe order");
                var output = super.getOutput(first, second, third);
                output.set(DataComponents.CUSTOM_NAME, first.get(DataComponents.CUSTOM_NAME));
                return output;
            }
        };
        var first = new Input(stack(Items.GOLD_INGOT, 5));
        var second = new Input(stack(Items.NETHER_STAR, 3));
        var third = new Input(stack(Items.IRON_INGOT, 7));
        third.stack.set(DataComponents.CUSTOM_NAME, Component.literal("logical first"));
        var output = new Output();
        var cached = ThreeInputCachedRecipe.TripleItemToItem(recipe, () -> true, first, second, third, output)
                .setBaselineMaxOperations(() -> 2);
        cached.process();
        helper.assertTrue(first.stack.getCount() == 1 && second.stack.getCount() == 1 && third.stack.getCount() == 1,
                "Swapped processing consumes 2 gold, 1 star, 3 iron per operation");
        helper.assertTrue(output.results.size() == 1 && output.results.getFirst().getCount() == 4, "Both operations must finish");
        helper.assertTrue(Component.literal("logical first").equals(output.results.getFirst().get(DataComponents.CUSTOM_NAME)),
                "Logical first component must reach output");
        first.stack = stack(Items.IRON_INGOT, 3);
        first.stack.set(DataComponents.CUSTOM_NAME, Component.literal("next batch"));
        second.stack = stack(Items.NETHER_STAR, 1);
        third.stack = stack(Items.GOLD_INGOT, 2);
        cached.process();
        helper.assertTrue(first.stack.isEmpty() && second.stack.isEmpty() && third.stack.isEmpty(), "Existing cached recipe must change orientation");
        helper.assertTrue(output.results.size() == 2 && Component.literal("next batch").equals(output.results.getLast().get(DataComponents.CUSTOM_NAME)),
                "Reused cache must preserve new logical input");
        cached.process();
        helper.assertTrue(output.results.size() == 2, "Empty slots must not create output");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE)
    public static void overlappingIngredientsSelectExecutableAmounts(GameTestHelper helper) {
        var recipe = new BasicPresserRecipe(IngredientCreatorAccess.item().from(Ingredient.of(Items.IRON_INGOT, Items.GOLD_INGOT), 3),
                IngredientCreatorAccess.item().from(Items.NETHER_STAR, 1),
                IngredientCreatorAccess.item().from(Items.IRON_INGOT, 2), stack(Items.DIAMOND, 1));
        var first = new Input(stack(Items.IRON_INGOT, 2));
        var second = new Input(stack(Items.NETHER_STAR, 1));
        var third = new Input(stack(Items.IRON_INGOT, 3));
        var output = new Output();
        helper.assertTrue(recipe.test(first.stack, second.stack, third.stack), "Same item requires amount-aware swapped selection");
        helper.assertTrue(recipe.getNeededFirstInput(first.stack, third.stack) == 2, "Factory must use physical first-slot requirement");
        var sortingRecipe = new BasicPresserRecipe(IngredientCreatorAccess.item().from(Items.IRON_INGOT, 1),
                IngredientCreatorAccess.item().from(Items.NETHER_STAR, 1),
                IngredientCreatorAccess.item().from(Items.IRON_INGOT, 4), stack(Items.DIAMOND, 1));
        helper.assertTrue(sortingRecipe.getNeededFirstInput(stack(Items.IRON_INGOT, 2), stack(Items.IRON_INGOT, 1)) == 4,
                "Factory must aggregate first-slot fragments when only shared third slot determines the feasible direction");
        ThreeInputCachedRecipe.TripleItemToItem(recipe, () -> true, first, second, third, output).process();
        helper.assertTrue(first.stack.isEmpty() && second.stack.isEmpty() && third.stack.isEmpty() && output.results.size() == 1,
                "Overlapping ingredients must execute the quantity-valid direction");
        first.stack = stack(Items.IRON_INGOT, 2);
        second.stack = stack(Items.NETHER_STAR, 1);
        third.stack = stack(Items.IRON_INGOT, 2);
        ThreeInputCachedRecipe.TripleItemToItem(recipe, () -> true, first, second, third, output).process();
        helper.assertTrue(first.stack.getCount() == 2 && third.stack.getCount() == 2 && second.stack.getCount() == 1 && output.results.size() == 1,
                "Insufficient ingredients must consume nothing");
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 650)
    public static void presserProcessesSwappedOuterSlots(GameTestHelper helper) {
        var pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, MoreMachineBlocks.PRESSER.get());
        var tile = (TileEntityPresser) helper.getBlockEntity(pos);
        var data = tile.getUpgradeData(helper.getLevel().registryAccess());
        fillSwapped(data, 2);
        helper.succeedWhen(() -> {
            data.energyContainer.setEnergy(data.energyContainer.getMaxEnergy());
            helper.assertTrue(data.outputSlots.getFirst().getStack().getCount() == 4, "Presser must finish two swapped operations");
            helper.assertTrue(data.inputSlots.getFirst().isEmpty() && data.secondarySlot.isEmpty() && data.tertiarySlot.isEmpty(),
                    "Presser must consume exact physical amounts");
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 650)
    public static void pressingFactorySortsSwappedOuterInputAmounts(GameTestHelper helper) {
        var pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, MoreMachineBlocks.getMoreMachineFactory(FactoryTier.BASIC, MoreMachineFactoryType.PRESSING).get());
        var tile = (TileEntityPressingFactory) helper.getBlockEntity(pos);
        if (!tile.isSorting()) {
            tile.toggleSorting();
        }
        var data = tile.getUpgradeData(helper.getLevel().registryAccess());
        fillSwapped(data, 3);
        helper.succeedWhen(() -> {
            data.energyContainer.setEnergy(data.energyContainer.getMaxEnergy());
            for (int process = 0; process < FactoryTier.BASIC.processes; process++) {
                helper.assertTrue(data.outputSlots.get(process).getStack().getCount() == 2,
                        "Sorting must distribute two physical first items to every process");
                helper.assertTrue(data.inputSlots.get(process).isEmpty(), "Every sorted first input must be consumed");
            }
            helper.assertTrue(data.secondarySlot.isEmpty() && data.tertiarySlot.isEmpty(), "Shared slots must consume their exact amounts");
        });
    }

    private static void fillSwapped(TripleItemToItemUpgradeData data, int operations) {
        data.inputSlots.getFirst().setStack(stack(Items.GOLD_INGOT, 2 * operations));
        data.secondarySlot.setStack(stack(Items.NETHER_STAR, operations));
        data.tertiarySlot.setStack(stack(Items.IRON_INGOT, 3 * operations));
        data.energyContainer.setEnergy(data.energyContainer.getMaxEnergy());
    }

    private record Inputs(List<ItemStack> stacks) implements RecipeInput {

        @Override
        public ItemStack getItem(int slot) {
            return stacks.get(slot);
        }

        @Override
        public int size() {
            return stacks.size();
        }
    }

    /** Seeds the real indexed cache through its supported subclass initialization hook. */
    private static final class SeededCache extends MoreMachineInputRecipeCache.TripleItem<TripleItemToItemRecipe> {

        private SeededCache(TripleItemToItemRecipe recipe) {
            super(MoreMachineRecipeType.PRESSING.get(), TripleItemToItemRecipe::getFirstInput,
                    TripleItemToItemRecipe::getSecondInput, TripleItemToItemRecipe::getThirdInput);
            initCache(List.of(new RecipeHolder<>(ResourceLocation.fromNamespaceAndPath("mekmm", "test/outer_swap"), recipe)));
            initialized = true;
        }
    }

    /** Mutable physical inventory implementing the actual cached recipe input contract. */
    private static final class Input implements IInputHandler<ItemStack> {

        private ItemStack stack;

        private Input(ItemStack stack) {
            this.stack = stack;
        }

        @Override
        public ItemStack getInput() {
            return stack.copy();
        }

        @Override
        public ItemStack getRecipeInput(InputIngredient<ItemStack> ingredient) {
            return ingredient.getMatchingInstance(stack);
        }

        @Override
        public void use(ItemStack input, int operations) {
            stack.shrink(input.getCount() * operations);
        }

        @Override
        public void calculateOperationsCanSupport(OperationTracker tracker, ItemStack input, int multiplier) {
            tracker.updateOperations(stack.getCount() / (input.getCount() * multiplier));
        }
    }

    /** Captures each completed output while enforcing ordinary stack capacity. */
    private static final class Output implements IOutputHandler<ItemStack> {

        private final List<ItemStack> results = new ArrayList<>();

        @Override
        public void handleOutput(ItemStack output, int operations) {
            results.add(output.copyWithCount(output.getCount() * operations));
        }

        @Override
        public void calculateOperationsCanSupport(OperationTracker tracker, ItemStack output) {
            tracker.updateOperations(output.getMaxStackSize() / output.getCount());
        }
    }
}
