package com.jerry.mekmm.common;

import com.jerry.mekmm.Mekmm;

import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.text.ILangEntry;

import net.minecraft.Util;

@NothingNullByDefault
public enum MoreMachineLang implements ILangEntry {

    // Gui lang strings
    MEKANISM_MORE_MACHINE("constants", "more_machine"),
    MEKANISM_LARGE_MACHINE("constants", "large_machine"),
    // Charging
    CHARGING_EQUIPS("charging", "equips"),
    CHARGING_INVENTORY("charging", "inventory"),
    CHARGING_CURIOS("charging", "curios"),
    // Factory Type
    RECYCLING("factory", "recycling"),
    PLANTING("factory", "planting"),
    STAMPING("factory", "stamping"),
    LATHING("factory", "lathing"),
    ROLLING_MILL("factory", "rolling_mill"),
    PRESSING("factory", "pressing"),
    REPLICATING("factory", "replicating"),
    // Advanced Factory Type
    OXIDIZING("factory", "oxidizing"),
    DISSOLVING("factory", "dissolving"),
    WASHING("factory", "washing"),
    CRYSTALLIZING("factory", "crystallizing"),
    PRESSURISED_REACTING("factory", "pressurised_reacting"),
    CENTRIFUGING("factory", "centrifuging"),
    LIQUIFYING("factory", "liquifying"),
    PIGMENT_EXTRACTING("factory", "pigment_extracting"),
    PAINTING("factory", "painting"),
    // Generator
    SAME_BLOCK_NEARBY("large_wind_generator", "same_block_nearby"),
    // Descriptions
    DESCRIPTION_RECYCLER("description", "recycler"),
    DESCRIPTION_PLANTING_STATION("description", "planting_station"),
    DESCRIPTION_CNC_STAMPER("description", "cnc_stamper"),
    DESCRIPTION_CNC_LATHE("description", "cnc_lathe"),
    DESCRIPTION_CNC_ROLLING_MILL("description", "cnc_rolling_mill"),
    DESCRIPTION_PRESSER("description", "presser"),
    DESCRIPTION_REPLICATOR("description", "replicator"),
    DESCRIPTION_FLUID_REPLICATOR("description", "fluid_replicator"),
    DESCRIPTION_AMBIENT_GAS_COLLECTOR("description", "ambient_gas_collector"),
    DESCRIPTION_WIRELESS_CHARGING_STATION("description", "wireless_charging_station"),
    DESCRIPTION_AUTHOR_DOLL("description", "author_doll"),
    DESCRIPTION_MODELER_DOLL("description", "modeler_doll"),
    // JEI
    JEI_INFO_UNSTABLE_DIMENSIONAL_GAS("info", "jei.unstable_dimensional_gas"),
    // Tooltip stuff
    IS_BLOCKING("tooltip", "is_blocking"),
    NO_BLOCKING("tooltip", "no_blocking");

    private final String key;

    MoreMachineLang(String type, String path) {
        this(Util.makeDescriptionId(type, Mekmm.rl(path)));
    }

    MoreMachineLang(String key) {
        this.key = key;
    }

    @Override
    public String getTranslationKey() {
        return key;
    }
}
