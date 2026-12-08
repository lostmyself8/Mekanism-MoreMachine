package com.jerry.mekmm.mixin.recipe;

import com.jerry.mekmm.Mekmm;
import com.jerry.mekmm.api.recipes.PlantingRecipe;
import com.jerry.mekmm.api.recipes.StamperRecipe;
import com.jerry.mekmm.api.recipes.TripleItemToItemRecipe;
import com.jerry.mekmm.common.integration.ae2.InscriberRecipeBridgeImpl;
import com.jerry.mekmm.common.integration.immersiveengineering.MetalPressRecipeBridgeImpl;
import com.jerry.mekmm.common.integration.mysticalagriculture.CropRecipeBridgeImpl;
import com.jerry.mekmm.common.recipe.MoreMachineRecipeType;

import mekanism.common.recipe.MekanismRecipeType;

import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(value = MekanismRecipeType.class, remap = false)
public class MixinMekanismRecipeType {

    @Inject(method = "getRecipesUncached", at = @At("RETURN"), cancellable = true)
    private void mekmm$addPlantingRecipes(RecipeManager recipeManager, RegistryAccess registryAccess, CallbackInfoReturnable<List<RecipeHolder<PlantingRecipe>>> cir) {
        if ((Object) this == MoreMachineRecipeType.PLANTING_STATION.get() && Mekmm.hooks.mysticalAgriculture.isLoaded()) {
            cir.setReturnValue(CropRecipeBridgeImpl.INSTANCE.appendPlanting(cir.getReturnValue()));
        }
    }

    @Inject(method = "getRecipesUncached", at = @At("RETURN"), cancellable = true)
    private void mekmm$addStampingRecipes(RecipeManager recipeManager, RegistryAccess registryAccess, CallbackInfoReturnable<List<RecipeHolder<StamperRecipe>>> cir) {
        if ((Object) this == MoreMachineRecipeType.STAMPING.get()) {
            if (Mekmm.hooks.appliedEnergistics.isLoaded()) {
                cir.setReturnValue(InscriberRecipeBridgeImpl.STAMPING.appendStamping(recipeManager, cir.getReturnValue()));
            }
            if (Mekmm.hooks.immersiveEngineering.isLoaded()) {
                cir.setReturnValue(MetalPressRecipeBridgeImpl.INSTANCE.appendStamping(recipeManager, cir.getReturnValue()));
            }
        }
    }

    @Inject(method = "getRecipesUncached", at = @At("RETURN"), cancellable = true)
    private void mekmm$addInscriberPressing(RecipeManager recipeManager, RegistryAccess registryAccess,
                                            CallbackInfoReturnable<List<RecipeHolder<TripleItemToItemRecipe>>> cir) {
        if ((Object) this == MoreMachineRecipeType.PRESSING.get() && Mekmm.hooks.appliedEnergistics.isLoaded()) {
            cir.setReturnValue(InscriberRecipeBridgeImpl.PRESSING.appendPressing(recipeManager, cir.getReturnValue()));
        }
    }
}
