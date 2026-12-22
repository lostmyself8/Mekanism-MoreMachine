package com.jerry.mekmm.client.jei;

import com.jerry.mekaf.client.jei.AdvancedFactoryCatalystRegistryHelper;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.client.jei.machine.*;
import com.jerry.mekmm.common.recipe.MoreMachineRecipeType;
import com.jerry.mekmm.common.registries.MoreMachineBlocks;

import mekanism.client.jei.CatalystRegistryHelper;
import mekanism.client.jei.MekanismJEIRecipeType;
import mekanism.client.jei.RecipeRegistryHelper;
import mekanism.client.jei.machine.ItemStackToItemStackRecipeCategory;

import net.minecraft.resources.ResourceLocation;

import com.jerry.meklm.common.registries.LargeMachineBlocks;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import org.jetbrains.annotations.NotNull;

@JeiPlugin
public class MoreMachineJEI implements IModPlugin {

    @Override
    public @NotNull ResourceLocation getPluginUid() {
        return Mekmm.rl("jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();

        registration.addRecipeCategories(new RecyclerRecipeCategory(guiHelper, MoreMachineJEIRecipeType.RECYCLING));
        registration.addRecipeCategories(new PlantingRecipeCategory(guiHelper, MoreMachineJEIRecipeType.PLANTING));

        registration.addRecipeCategories(new StamperRecipeCategory(guiHelper, MoreMachineJEIRecipeType.CNC_STAMPING));
        registration.addRecipeCategories(new ItemStackToItemStackRecipeCategory(guiHelper, MoreMachineJEIRecipeType.CNC_LATHING, MoreMachineBlocks.CNC_LATHE));
        registration.addRecipeCategories(new ItemStackToItemStackRecipeCategory(guiHelper, MoreMachineJEIRecipeType.CNC_ROLLING_MILL, MoreMachineBlocks.CNC_ROLLING_MILL));
        registration.addRecipeCategories(new PresserRecipeCategory(guiHelper, MoreMachineJEIRecipeType.PRESSING));

        registration.addRecipeCategories(new ReplicatorRecipeCategory(guiHelper, MoreMachineJEIRecipeType.REPLICATOR));
        registration.addRecipeCategories(new FluidReplicatorRecipeCategory(guiHelper, MoreMachineJEIRecipeType.FLUID_REPLICATOR));
    }

    @Override
    public void registerRecipes(@NotNull IRecipeRegistration registry) {
        RecipeRegistryHelper.register(registry, MoreMachineJEIRecipeType.RECYCLING, MoreMachineRecipeType.RECYCLING);
        RecipeRegistryHelper.register(registry, MoreMachineJEIRecipeType.PLANTING, MoreMachineRecipeType.PLANTING);

        RecipeRegistryHelper.register(registry, MoreMachineJEIRecipeType.CNC_STAMPING, MoreMachineRecipeType.STAMPING);
        RecipeRegistryHelper.register(registry, MoreMachineJEIRecipeType.CNC_LATHING, MoreMachineRecipeType.LATHING);
        RecipeRegistryHelper.register(registry, MoreMachineJEIRecipeType.CNC_ROLLING_MILL, MoreMachineRecipeType.ROLLING_MILL);
        RecipeRegistryHelper.register(registry, MoreMachineJEIRecipeType.PRESSING, MoreMachineRecipeType.PRESSING);

        MoreMachineRecipeRegistryHelper.registerItemReplicator(registry);
        MoreMachineRecipeRegistryHelper.registerFluidReplicator(registry);

        // 这玩意写在这没用，我也不知道为什么，但使用mixin可以使这行代码生效。
        // registry.addIngredientInfo(MoreMachineGas.UNSTABLE_DIMENSIONAL_GAS.getStack(FluidType.BUCKET_VOLUME),
        // MekanismJEI.TYPE_GAS,
        // MoreMachineLang.JEI_INFO_UNSTABLE_DIMENSIONAL_GAS.translate(MoreMachineConfig.general.gasCollectAmount.get()));
    }

    @Override
    public void registerRecipeCatalysts(@NotNull IRecipeCatalystRegistration registry) {
        MoreMachineCatalystRegistryHelper.register(registry, MoreMachineBlocks.RECYCLER);
        MoreMachineCatalystRegistryHelper.register(registry, MoreMachineBlocks.PLANTING_STATION, MekanismJEIRecipeType.GAS_CONVERSION);

        MoreMachineCatalystRegistryHelper.register(registry, MoreMachineBlocks.CNC_STAMPER);
        MoreMachineCatalystRegistryHelper.register(registry, MoreMachineBlocks.CNC_LATHE);
        MoreMachineCatalystRegistryHelper.register(registry, MoreMachineBlocks.CNC_ROLLING_MILL);
        MoreMachineCatalystRegistryHelper.register(registry, MoreMachineBlocks.PRESSER);

        MoreMachineCatalystRegistryHelper.register(registry, MoreMachineBlocks.REPLICATOR, MekanismJEIRecipeType.GAS_CONVERSION);
        MoreMachineCatalystRegistryHelper.register(registry, MoreMachineBlocks.FLUID_REPLICATOR, MekanismJEIRecipeType.GAS_CONVERSION);

        AdvancedFactoryCatalystRegistryHelper.register(registry);

        CatalystRegistryHelper.register(registry, MekanismJEIRecipeType.CONDENSENTRATING, LargeMachineBlocks.LARGE_ROTARY_CONDENSENTRATOR);
        CatalystRegistryHelper.register(registry, MekanismJEIRecipeType.DECONDENSENTRATING, LargeMachineBlocks.LARGE_ROTARY_CONDENSENTRATOR);
        CatalystRegistryHelper.register(registry, MekanismJEIRecipeType.CHEMICAL_INFUSING, LargeMachineBlocks.LARGE_CHEMICAL_INFUSER);
        CatalystRegistryHelper.register(registry, MekanismJEIRecipeType.SEPARATING, LargeMachineBlocks.LARGE_ELECTROLYTIC_SEPARATOR);
        CatalystRegistryHelper.register(registry, MekanismJEIRecipeType.ACTIVATING, LargeMachineBlocks.LARGE_SOLAR_NEUTRON_ACTIVATOR);
        CatalystRegistryHelper.register(registry, MekanismJEIRecipeType.NUCLEOSYNTHESIZING, LargeMachineBlocks.LARGE_ANTIPROTONIC_NUCLEOSYNTHESIZER);
        CatalystRegistryHelper.register(registry, MekanismJEIRecipeType.PIGMENT_MIXING, LargeMachineBlocks.LARGE_PIGMENT_MIXER);
    }
}
