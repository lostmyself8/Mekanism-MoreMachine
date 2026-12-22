package com.jerry.mekmm.common.tile;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.common.content.blocktype.MoreMachineFactoryType;
import com.jerry.mekmm.common.registries.MoreMachineBlocks;
import com.jerry.mekmm.common.tile.factory.TileEntityPressingFactory;
import com.jerry.mekmm.common.tile.machine.TileEntityPresser;
import com.jerry.mekmm.common.upgrade.TripleItemToItemUpgradeData;

import mekanism.common.item.ItemTierInstaller;
import mekanism.common.registries.MekanismItems;
import mekanism.common.tier.FactoryTier;
import mekanism.common.util.EnumUtils;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;
import net.minecraftforge.items.IItemHandler;

/** 在服务端验证自动化投料、压制工厂的分拣、掉落和升阶。 */
@GameTestHolder(Mekmm.MOD_ID)
@PrefixGameTestTemplate(false)
public class PressingMachineGameTest {

    private static final String TEMPLATE = "empty_factory_test";
    private static final BlockPos POS = new BlockPos(2, 1, 2);

    @GameTest(template = TEMPLATE, timeoutTicks = 500)
    public static void presserAcceptsSwappedInputsFromConfiguredSides(GameTestHelper helper) {
        helper.setBlock(POS, MoreMachineBlocks.PRESSER.getBlock());
        var tile = (TileEntityPresser) helper.getBlockEntity(POS);
        var primary = itemPort(tile, tile.getRightSide());
        var secondary = itemPort(tile, tile.getLeftSide());
        var tertiary = itemPort(tile, tile.getOppositeDirection());
        var output = itemPort(tile, tile.getDirection());
        helper.assertFalse(secondary.insertItem(0, new ItemStack(Items.GOLD_INGOT), true).isEmpty(), "Middle port accepted gold");
        helper.assertTrue(tertiary.insertItem(0, new ItemStack(Items.IRON_INGOT, 6), false).isEmpty(), "Extra port rejected iron");
        helper.assertFalse(primary.insertItem(0, new ItemStack(Items.IRON_INGOT, 6), true).isEmpty(), "Both outer ports accepted iron");
        helper.assertTrue(primary.insertItem(0, new ItemStack(Items.GOLD_INGOT, 4), false).isEmpty(), "Primary port rejected gold");
        helper.assertTrue(secondary.insertItem(0, new ItemStack(Items.NETHER_STAR, 2), false).isEmpty(), "Middle port rejected stars");
        var data = tile.getUpgradeData();
        helper.succeedWhen(() -> {
            power(data);
            helper.assertTrue(ItemStack.matches(output.extractItem(0, 4, true), new ItemStack(Items.DIAMOND, 4)), "Presser did not finish both operations");
            assertInputsConsumed(helper, data);
        });
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 300)
    public static void pressingFactorySortsSwappedInputsIntoCompleteBatches(GameTestHelper helper) {
        helper.setBlock(POS, MoreMachineBlocks.getMoreMachineFactory(FactoryTier.BASIC, MoreMachineFactoryType.PRESSING).getBlock());
        var factory = (TileEntityPressingFactory) helper.getBlockEntity(POS);
        if (!factory.isSorting()) {
            factory.toggleSorting();
        }
        var data = factory.getUpgradeData();
        fillSwapped(data, FactoryTier.BASIC.processes);
        helper.succeedWhen(() -> {
            power(data);
            for (int process = 0; process < FactoryTier.BASIC.processes; process++) {
                helper.assertTrue(ItemStack.matches(data.outputSlots.get(process).getStack(), new ItemStack(Items.DIAMOND, 2)),
                        "Process " + process + " did not receive exactly two gold ingots");
            }
            assertInputsConsumed(helper, data);
        });
    }

    @GameTest(template = TEMPLATE)
    public static void pressingFactoryDropsPreserveAllInputs(GameTestHelper helper) {
        helper.assertTrue(EnumUtils.FACTORY_TIERS.length >= (Mekmm.hooks.EMLoaded ? 9 : 4), "Missing pressing factory tiers");
        for (FactoryTier tier : EnumUtils.FACTORY_TIERS) {
            var block = MoreMachineBlocks.getMoreMachineFactory(tier, MoreMachineFactoryType.PRESSING);
            helper.setBlock(POS, block.getBlock());
            var factory = (TileEntityPressingFactory) helper.getBlockEntity(POS);
            fillSwapped(factory.getUpgradeData(), 1);
            var inputs = factory.getInventorySlots(null);
            helper.assertTrue(inputs.stream().filter(slot -> !slot.isEmpty()).count() == 3, "Expected three occupied input slots for " + tier);
            var drops = Block.getDrops(factory.getBlockState(), helper.getLevel(), factory.getBlockPos(), factory);
            helper.assertTrue(drops.size() == 1 && drops.get(0).is(block.asItem()) && drops.get(0).getCount() == 1, "Expected one pressing factory drop for " + tier);
            helper.setBlock(POS.east(), block.getBlock());
            var restored = (TileEntityPressingFactory) helper.getBlockEntity(POS.east());
            restored.setSustainedInventory(block.asItem().getSustainedInventory(drops.get(0)));
            var slots = restored.getInventorySlots(null);
            helper.assertTrue(slots.size() == inputs.size(), "Wrong inventory size for " + tier);
            for (int slot = 0; slot < slots.size(); slot++) {
                helper.assertTrue(ItemStack.matches(inputs.get(slot).getStack(), slots.get(slot).getStack()), "Dropped factory changed slot " + slot + " for " + tier);
            }
        }
        helper.succeed();
    }

    @GameTest(template = TEMPLATE, timeoutTicks = 300)
    public static void tierInstallersPreserveInFlightPressing(GameTestHelper helper) {
        helper.setBlock(POS, MoreMachineBlocks.PRESSER.getBlock());
        var presser = (TileEntityPresser) helper.getBlockEntity(POS);
        var data = presser.getUpgradeData();
        fillSwapped(data, 1);
        data.outputSlots.get(0).setStack(new ItemStack(Items.DIAMOND));
        helper.startSequence().thenWaitUntil(() -> {
            power(data);
            helper.assertTrue(presser.getOperatingTicks() >= 10, "Presser did not start");
        }).thenExecute(() -> {
            int progress = presser.getOperatingTicks();
            var basic = upgrade(helper, MekanismItems.BASIC_TIER_INSTALLER.get(), FactoryTier.BASIC, progress);
            if (!basic.isSorting()) {
                basic.toggleSorting();
            }
            upgrade(helper, MekanismItems.ADVANCED_TIER_INSTALLER.get(), FactoryTier.ADVANCED, progress);
            upgrade(helper, MekanismItems.ELITE_TIER_INSTALLER.get(), FactoryTier.ELITE, progress);
            upgrade(helper, MekanismItems.ULTIMATE_TIER_INSTALLER.get(), FactoryTier.ULTIMATE, progress);
        }).thenWaitUntil(() -> {
            var upgraded = ((TileEntityPressingFactory) helper.getBlockEntity(POS)).getUpgradeData();
            power(upgraded);
            helper.assertTrue(ItemStack.matches(upgraded.outputSlots.get(0).getStack(), new ItemStack(Items.DIAMOND, 3)), "Upgraded operation failed to finish");
            assertInputsConsumed(helper, upgraded);
        }).thenSucceed();
    }

    private static TileEntityPressingFactory upgrade(GameTestHelper helper, ItemTierInstaller installer, FactoryTier tier, int progress) {
        var player = helper.makeMockSurvivalPlayer();
        var stack = new ItemStack(installer);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        var pos = helper.absolutePos(POS);
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        var result = installer.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, hit));
        helper.assertTrue(result.consumesAction() && stack.isEmpty(), "Tier installer failed for " + tier);
        helper.assertBlockPresent(MoreMachineBlocks.getMoreMachineFactory(tier, MoreMachineFactoryType.PRESSING).getBlock(), POS);
        var factory = (TileEntityPressingFactory) helper.getBlockEntity(POS);
        var data = factory.getUpgradeData();
        helper.assertTrue(data.inputSlots.size() == tier.processes && data.outputSlots.size() == tier.processes, "Wrong process count for " + tier);
        helper.assertTrue(factory.getProgress(0) == progress && !data.energyContainer.getEnergy().isZero(), "Progress or energy lost at " + tier);
        helper.assertTrue(tier == FactoryTier.BASIC || factory.isSorting(), "Sorting state lost at " + tier);
        helper.assertTrue(ItemStack.matches(data.inputSlots.get(0).getStack(), new ItemStack(Items.GOLD_INGOT, 2)) && ItemStack.matches(data.secondarySlot.getStack(), new ItemStack(Items.NETHER_STAR)) && ItemStack.matches(data.tertiarySlot.getStack(), new ItemStack(Items.IRON_INGOT, 3)) && ItemStack.matches(data.outputSlots.get(0).getStack(), new ItemStack(Items.DIAMOND)), "Inventory changed at " + tier);
        return factory;
    }

    private static IItemHandler itemPort(TileEntityPresser tile, Direction side) {
        return tile.getCapability(ForgeCapabilities.ITEM_HANDLER, side).orElseThrow(() -> new IllegalStateException("Missing item port " + side));
    }

    private static void fillSwapped(TripleItemToItemUpgradeData data, int operations) {
        data.inputSlots.get(0).setStack(new ItemStack(Items.GOLD_INGOT, 2 * operations));
        data.secondarySlot.setStack(new ItemStack(Items.NETHER_STAR, operations));
        data.tertiarySlot.setStack(new ItemStack(Items.IRON_INGOT, 3 * operations));
        power(data);
    }

    private static void power(TripleItemToItemUpgradeData data) {
        data.energyContainer.setEnergy(data.energyContainer.getMaxEnergy());
    }

    private static void assertInputsConsumed(GameTestHelper helper, TripleItemToItemUpgradeData data) {
        helper.assertTrue(data.inputSlots.stream().allMatch(slot -> slot.isEmpty()) && data.secondarySlot.isEmpty() && data.tertiarySlot.isEmpty(),
                "Pressing left unconsumed items in the physical input slots");
    }
}
