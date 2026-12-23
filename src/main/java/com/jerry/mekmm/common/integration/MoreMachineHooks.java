package com.jerry.mekmm.common.integration;

import net.minecraftforge.fml.ModList;

import fr.iglee42.evolvedmekanism.tiers.EMFactoryTier;

public final class MoreMachineHooks {

    private static final String EVOLVED_MEKANISM_MOD_ID = "evolvedmekanism";
    private static final String MEKANISM_GENERATOR_MOD_ID = "mekanismgenerators";
    private static final String APPLIED_ENERGISTICS_MOD_ID = "ae2";
    private static final String IMMERSIVE_ENGINEERING_MOD_ID = "immersiveengineering";
    private static final String MYSTICAL_AGRICULTURE_MOD_ID = "mysticalagriculture";

    public boolean EMLoaded;
    public boolean MGLoaded;
    public boolean AE2Loaded;
    public boolean IELoaded;
    public boolean MALoaded;

    public void hookConstructor() {
        ModList modList = ModList.get();
        EMLoaded = modList.isLoaded(EVOLVED_MEKANISM_MOD_ID) && EMFactoryTier.OVERCLOCKED != null;
        MGLoaded = modList.isLoaded(MEKANISM_GENERATOR_MOD_ID);
        AE2Loaded = modList.isLoaded(APPLIED_ENERGISTICS_MOD_ID);
        IELoaded = modList.isLoaded(IMMERSIVE_ENGINEERING_MOD_ID);
        MALoaded = modList.isLoaded(MYSTICAL_AGRICULTURE_MOD_ID);
    }
}
