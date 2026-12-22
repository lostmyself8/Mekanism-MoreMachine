package com.jerry.mekmm.common.tile;

import com.jerry.mekmm.Mekmm;

import mekanism.api.Action;
import mekanism.api.chemical.gas.IGasHandler;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismGases;
import mekanism.common.tile.TileEntityChemicalTank;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import com.jerry.meklg.common.registries.LargeGeneratorsBlocks;
import com.jerry.meklg.common.tile.TileEntityLargeWindGenerator;
import com.jerry.meklm.common.registries.LargeMachineBlocks;
import com.jerry.meklm.common.tile.machine.TileEntityLargeChemicalInfuser;
import com.jerry.meklm.common.tile.machine.TileEntityLargeElectrolyticSeparator;

import java.util.Objects;

/** 经由真实包围方块和服务端 tick 检查气体端口、主动推送与风机的区块检测。 */
@GameTestHolder(Mekmm.MOD_ID)
@PrefixGameTestTemplate(false)
public class LargeMachineGameTest {

    private static final BlockPos CENTER = new BlockPos(2, 1, 2);

    @GameTest(template = "empty_factory_test")
    public static void infuserRearPortsFeedSeparateInputs(GameTestHelper helper) {
        place(helper, CENTER, LargeMachineBlocks.LARGE_CHEMICAL_INFUSER.getBlock(), Direction.NORTH);
        var infuser = (TileEntityLargeChemicalInfuser) helper.getBlockEntity(CENTER);
        Direction back = infuser.getOppositeDirection();
        var leftPos = CENTER.relative(back).relative(infuser.getLeftSide());
        var rightPos = CENTER.relative(back).relative(infuser.getRightSide());
        var left = gasPort(helper, leftPos, back);
        var right = gasPort(helper, rightPos, back);
        var chlorine = MekanismGases.CHLORINE.getStack(8);
        var hydrogen = MekanismGases.HYDROGEN.getStack(7);
        helper.assertTrue(right.insertChemical(chlorine, Action.EXECUTE).isEmpty(), "Rear right port rejected chlorine");
        helper.assertTrue(infuser.leftTank.isEmpty() && infuser.rightTank.getStack().equals(chlorine), "Rear right port filled the wrong tank");
        helper.assertTrue(left.insertChemical(hydrogen, Action.EXECUTE).isEmpty(), "Rear left port rejected hydrogen");
        helper.assertTrue(gasPort(helper, leftPos, infuser.getLeftSide()).getChemicalInTank(0).equals(hydrogen), "Left side disagrees with rear left port");
        helper.assertTrue(gasPort(helper, rightPos, infuser.getRightSide()).getChemicalInTank(0).equals(chlorine), "Right side disagrees with rear right port");
        helper.assertTrue(left.extractChemical(1, Action.SIMULATE).isEmpty(), "Infuser allowed extracting an input");
        Direction front = infuser.getDirection();
        var outputPos = CENTER.relative(front).relative(infuser.getLeftSide());
        var product = MekanismGases.HYDROGEN_CHLORIDE.getStack(12);
        infuser.centerTank.setStack(product.copy());
        helper.assertTrue(gasPort(helper, outputPos, front).extractChemical(12, Action.SIMULATE).equals(product), "Front port lost the output tank");
        var receiver = placeReceiver(helper, outputPos, front);
        helper.succeedWhen(() -> helper.assertTrue(infuser.centerTank.isEmpty() && receiver.getGasTank().getStack().equals(product),
                "Infuser did not eject through its front port"));
    }

    @GameTest(template = "empty_factory_test")
    public static void separatorFrontPortsExtractAndEjectIndependently(GameTestHelper helper) {
        place(helper, CENTER, LargeMachineBlocks.LARGE_ELECTROLYTIC_SEPARATOR.getBlock(), Direction.EAST);
        var separator = (TileEntityLargeElectrolyticSeparator) helper.getBlockEntity(CENTER);
        Direction front = separator.getDirection();
        var leftPos = CENTER.relative(front).relative(separator.getLeftSide());
        var rightPos = CENTER.relative(front).relative(separator.getRightSide());
        var left = gasPort(helper, leftPos, front);
        var right = gasPort(helper, rightPos, front);
        helper.assertFalse(helper.getBlockEntity(leftPos).getCapability(Capabilities.GAS_HANDLER, separator.getLeftSide()).isPresent(),
                "Separator exposed a front port on its lateral face");
        separator.leftTank.setStack(MekanismGases.HYDROGEN.getStack(12));
        separator.rightTank.setStack(MekanismGases.OXYGEN.getStack(6));
        helper.assertTrue(right.extractChemical(2, Action.EXECUTE).equals(MekanismGases.OXYGEN.getStack(2)), "Right port extracted the wrong gas");
        helper.assertTrue(left.extractChemical(3, Action.EXECUTE).equals(MekanismGases.HYDROGEN.getStack(3)), "Left port extracted the wrong gas");
        var leftReceiver = placeReceiver(helper, leftPos, front);
        var rightReceiver = placeReceiver(helper, rightPos, front);
        helper.succeedWhen(() -> {
            helper.assertTrue(separator.leftTank.isEmpty() && separator.rightTank.isEmpty(), "Separator did not eject both tanks");
            helper.assertTrue(leftReceiver.getGasTank().getStack().equals(MekanismGases.HYDROGEN.getStack(9)), "Left output went to the wrong receiver");
            helper.assertTrue(rightReceiver.getGasTank().getStack().equals(MekanismGases.OXYGEN.getStack(4)), "Right output went to the wrong receiver");
        });
    }

    @GameTest(template = "empty_wind_test", timeoutTicks = 120)
    public static void windGeneratorDetectsAndForgetsNeighbourInNextChunk(GameTestHelper helper) {
        var first = new BlockPos(4, 1, 5);
        var neighbour = first.east(16);
        var wind = LargeGeneratorsBlocks.LARGE_WIND_GENERATOR.getBlock();
        place(helper, first, wind, Direction.NORTH);
        var generator = (TileEntityLargeWindGenerator) helper.getBlockEntity(first);
        helper.startSequence().thenExecuteAfter(25, () -> {
            helper.assertFalse(generator.hasSameGeneratorNearby(), "Wind generator counted itself or a bounding block");
            place(helper, neighbour, wind, Direction.NORTH);
        }).thenWaitUntil(() -> {
            var other = (TileEntityLargeWindGenerator) helper.getBlockEntity(neighbour);
            helper.assertTrue(generator.hasSameGeneratorNearby() && other.hasSameGeneratorNearby(), "Wind generators did not detect each other across chunks");
        }).thenExecute(() -> helper.destroyBlock(neighbour))
                .thenWaitUntil(() -> helper.assertFalse(generator.hasSameGeneratorNearby(), "Removed generator still blocked its neighbour"))
                .thenSucceed();
    }

    private static IGasHandler gasPort(GameTestHelper helper, BlockPos pos, Direction side) {
        var handler = helper.getBlockEntity(pos).getCapability(Capabilities.GAS_HANDLER, side)
                .orElseThrow(() -> new IllegalStateException("Missing gas port at " + pos + " on " + side));
        helper.assertTrue(handler.getTanks() == 1, "Gas port at " + pos + " exposed multiple tanks");
        return handler;
    }

    private static TileEntityChemicalTank placeReceiver(GameTestHelper helper, BlockPos port, Direction front) {
        var pos = port.relative(front);
        place(helper, pos, MekanismBlocks.BASIC_CHEMICAL_TANK.getBlock(), front);
        return (TileEntityChemicalTank) helper.getBlockEntity(pos);
    }

    private static void place(GameTestHelper helper, BlockPos pos, Block block, Direction facing) {
        var state = Objects.requireNonNull(Attribute.setFacing(block.defaultBlockState(), facing));
        helper.setBlock(pos, state);
        // GameTestHelper.setBlock 不调用物品放置回调，需显式生成 Mekanism 包围方块。
        block.setPlacedBy(helper.getLevel(), helper.absolutePos(pos), state, null, new ItemStack(block));
    }
}
