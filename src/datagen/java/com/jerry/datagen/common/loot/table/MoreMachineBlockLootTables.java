package com.jerry.datagen.common.loot.table;

import com.jerry.mekaf.common.registries.AdvancedFactoryBlocks;

import com.jerry.mekmm.common.content.blocktype.MoreMachineFactoryType;
import com.jerry.mekmm.common.registries.MoreMachineBlocks;

import mekanism.common.tier.FactoryTier;
import mekanism.common.util.EnumUtils;

import net.minecraftforge.common.crafting.conditions.ModLoadedCondition;
import net.minecraftforge.fml.ModList;

import com.jerry.meklg.common.registries.LargeGeneratorsBlocks;
import com.jerry.meklm.common.registries.LargeMachineBlocks;
import fr.iglee42.evolvedmekanism.EvolvedMekanism;

import java.util.List;

public class MoreMachineBlockLootTables extends BaseBlockLootTables {

    @Override
    protected void generate() {
        // 先注册带条件的掉落表，后续批量生成时会跳过已注册的方块。
        if (ModList.get().isLoaded(EvolvedMekanism.MODID)) {
            ModLoadedCondition emLoaded = new ModLoadedCondition(EvolvedMekanism.MODID);
            for (FactoryTier tier : EnumUtils.FACTORY_TIERS) {
                if (EvolvedMekanism.isEvolvedMekanismTier(tier.getBaseTier())) {
                    dropSelfWithContents(emLoaded, List.of(MoreMachineBlocks.getMoreMachineFactory(tier, MoreMachineFactoryType.PRESSING)));
                }
            }
        }
        dropSelfWithContents(MoreMachineBlocks.MM_BLOCKS.getAllBlocks());
        dropSelfWithContents(AdvancedFactoryBlocks.AF_BLOCKS.getAllBlocks());
        dropSelfWithContents(LargeMachineBlocks.LM_BLOCKS.getAllBlocks());
        dropSelfWithContents(new ModLoadedCondition("mekanismgenerators"), LargeGeneratorsBlocks.LG_BLOCKS.getAllBlocks());
    }
}
