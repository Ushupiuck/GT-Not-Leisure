// Adapted from GT5-Unofficial's Compact Cyclotron (LGPL-3.0), by its contributors.
// Source: https://github.com/GTNewHorizons/GT5-Unofficial/pull/8649
// Modified for GTNL and the current GregTech multiblock API.
package com.science.gtnl.compat.cyclotron;

import static gregtech.api.util.GTRecipeBuilder.HOURS;
import static gregtech.api.util.GTRecipeBuilder.INGOTS;
import static gregtech.api.util.GTRecipeBuilder.MINUTES;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.science.gtnl.ScienceNotLeisure;
import com.science.gtnl.config.MachineConfig;

import gregtech.api.GregTechAPI;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.Materials;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.enums.TierEU;
import gregtech.api.interfaces.metatileentity.IMetaTileEntity;
import gregtech.api.recipe.RecipeMap;
import gregtech.api.recipe.RecipeMapBuilder;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTOreDictUnificator;
import gtPlusPlus.core.item.chemistry.IonParticles;
import gtPlusPlus.core.material.MaterialsAlloy;
import gtPlusPlus.core.material.MaterialsElements;
import gtPlusPlus.core.material.MaterialsOres;
import gtPlusPlus.core.material.Particle;
import gtPlusPlus.core.util.minecraft.MaterialUtils;
import gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList;
import gtPlusPlus.xmod.thermalfoundation.fluid.TFFluids;

/** Transitional ownership of the removed COMET controller and its recipe map. */
public final class LegacyCyclotron {

    public static final int CONTROLLER_ID = 828;
    private static final String MACHINE_NAME = "cyclotron.tier.single";
    private static final String MAP_NAME = "gt.recipe.cyclotron";
    private static RecipeMap<?> recipeMap;
    private static ItemStack controller;
    private static boolean ownsController;

    private LegacyCyclotron() {}

    public static void register() {
        // GregTech is initialized before GTNL's post-init machine registration.
        IMetaTileEntity existing = GregTechAPI.METATILEENTITIES[CONTROLLER_ID];
        RecipeMap<?> existingMap = RecipeMap.ALL_RECIPE_MAPS.get(MAP_NAME);
        if (existing != null) {
            if (!MACHINE_NAME.equals(existing.getMetaName()) || existingMap == null) {
                throw new IllegalStateException("GTNL cannot restore COMET: conflicting controller ID 828 or missing recipe map");
            }
            recipeMap = existingMap;
            return;
        }
        if (existingMap != null) {
            throw new IllegalStateException("GTNL cannot restore COMET: recipe map already registered without controller ID 828");
        }
        recipeMap = RecipeMapBuilder.of(MAP_NAME)
            .maxIO(9, 9, 1, 1)
            .build();
        // Retain the legacy ID even in recycling-only mode, so existing worlds and items remain valid.
        controller = new MTECyclotron(CONTROLLER_ID, MACHINE_NAME, "COMET - Compact Cyclotron").getStackForm(1);
        ownsController = true;
        ScienceNotLeisure.LOG.info("GTNL: Registered legacy COMET controller ID 828 (processing enabled: {})",
            MachineConfig.enableLegacyCyclotron);
    }

    public static RecipeMap<?> getRecipeMap() {
        if (recipeMap == null) throw new IllegalStateException("COMET recipe map accessed before machine registration");
        return recipeMap;
    }

    /** Returns whether GTNL's own cyclotron recipe should also be loaded. */
    public static boolean loadRecipes() {
        if (!ownsController) return true; // Native machine: leave upstream recipes untouched.
        addRecyclingRecipe();
        if (!MachineConfig.enableLegacyCyclotron) return false;
        addControllerRecipe();
        cyclotronRecipes();
        return true;
    }

    private static void addControllerRecipe() {
        GTValues.RA.stdBuilder()
            .itemInputs(
                ItemList.Hull_IV.get(1),
                GregtechItemList.Casing_Cyclotron_Coil.get(2),
                MaterialsAlloy.INCOLOY_020.getPlate(8),
                MaterialsAlloy.TANTALLOY_61.getGear(2),
                MaterialsAlloy.INCOLOY_MA956.getScrew(16),
                GTOreDictUnificator.get(OrePrefixes.circuit, Materials.IV, 16))
            .itemOutputs(controller.copy())
            .fluidInputs(MaterialsAlloy.INCOLOY_020.getFluidStack(9 * INGOTS))
            .duration(5 * MINUTES)
            .eut(TierEU.RECIPE_IV)
            .addTo(RecipeMaps.assemblerRecipes);
    }

    private static void addRecyclingRecipe() {
        // Partial recovery from the original controller recipe; no circuit or molten alloy refund.
        GTValues.RA.stdBuilder()
            .itemInputs(controller.copy())
            .itemOutputs(
                ItemList.Hull_IV.get(1),
                GregtechItemList.Casing_Cyclotron_Coil.get(2),
                MaterialsAlloy.INCOLOY_020.getPlate(4),
                MaterialsAlloy.TANTALLOY_61.getGear(1),
                MaterialsAlloy.INCOLOY_MA956.getScrew(8))
            .duration(60 * SECONDS)
            .eut(TierEU.RECIPE_IV)
            .addTo(RecipeMaps.centrifugeRecipes);
    }

    private static void cyclotronRecipes() {
        // Polonium
        GTValues.RA.stdBuilder()
            .circuit(1)
            .itemOutputs(GregtechItemList.Pellet_RTG_PO210.get(1))
            .outputChances(100)
            .fluidInputs(Materials.Bismuth.getMolten(1))
            .duration(8 * HOURS + 20 * MINUTES)
            .eut(TierEU.RECIPE_IV)
            .addTo(getRecipeMap());

        // Americium
        GTValues.RA.stdBuilder()
            .circuit(1)
            .itemOutputs(GregtechItemList.Pellet_RTG_AM241.get(4))
            .outputChances(2500)
            .fluidInputs(Materials.Americium.getMolten(1))
            .duration(8 * HOURS + 20 * MINUTES)
            .eut(4080)
            .addTo(getRecipeMap());

        // Strontium u235
        GTValues.RA.stdBuilder()
            .circuit(1)
            .itemOutputs(GregtechItemList.Pellet_RTG_SR90.get(1))
            .outputChances(570)
            .fluidInputs(Materials.Uranium235.getMolten(10))
            .duration(8 * HOURS + 20 * MINUTES)
            .eut(4080)
            .addTo(getRecipeMap());

        // Strontium u233
        GTValues.RA.stdBuilder()
            .circuit(1)
            .itemOutputs(GregtechItemList.Pellet_RTG_SR90.get(1))
            .outputChances(660)
            .fluidInputs(MaterialsElements.getInstance().URANIUM233.getFluidStack(10))
            .duration(8 * HOURS + 20 * MINUTES)
            .eut(4080)
            .addTo(getRecipeMap());

        // Strontium pu239
        GTValues.RA.stdBuilder()
            .circuit(1)
            .itemOutputs(GregtechItemList.Pellet_RTG_SR90.get(1))
            .outputChances(220)
            .fluidInputs(Materials.Plutonium.getMolten(10))
            .duration(8 * HOURS + 20 * MINUTES)
            .eut(4080)
            .addTo(getRecipeMap());

        // Plutonium
        GTValues.RA.stdBuilder()
            .circuit(1)
            .itemOutputs(GregtechItemList.Pellet_RTG_PU238.get(2))
            .outputChances(780)
            .fluidInputs(MaterialsElements.getInstance().PLUTONIUM238.getFluidStack(1))
            .duration(8 * HOURS + 20 * MINUTES)
            .eut(4080)
            .addTo(getRecipeMap());

        // Neptunium
        GTValues.RA.stdBuilder()
            .itemInputs(MaterialsElements.getInstance().URANIUM238.getDust(1))
            .itemOutputs(GregtechItemList.Neptunium238Dust.get(1))
            .outputChances(500)
            .fluidInputs(Materials.Deuterium.getGas(400))
            .duration(5 * SECONDS)
            .eut(TierEU.RECIPE_EV)
            .addTo(getRecipeMap());

        /*
         * Particle Science
         */

        // Quark Smash
        GTValues.RA.stdBuilder()
            .circuit(3)
            .itemOutputs(
                Particle.getBaseParticle(Particle.UP),
                Particle.getBaseParticle(Particle.DOWN),
                Particle.getBaseParticle(Particle.CHARM),
                Particle.getBaseParticle(Particle.STRANGE),
                Particle.getBaseParticle(Particle.TOP),
                Particle.getBaseParticle(Particle.BOTTOM))
            .outputChances(100, 100, 100, 100, 100, 100)
            .fluidInputs(Materials.Hydrogen.getPlasma(100))
            .duration(2 * MINUTES)
            .eut(TierEU.RECIPE_ZPM)
            .addTo(getRecipeMap());
        // Lepton Smash
        GTValues.RA.stdBuilder()
            .circuit(6)
            .itemOutputs(
                Particle.getBaseParticle(Particle.ELECTRON),
                Particle.getBaseParticle(Particle.MUON),
                Particle.getBaseParticle(Particle.TAU),
                Particle.getBaseParticle(Particle.ELECTRON_NEUTRINO),
                Particle.getBaseParticle(Particle.MUON_NEUTRINO),
                Particle.getBaseParticle(Particle.TAU_NEUTRINO))
            .outputChances(600, 40, 20, 15, 10, 5)
            .fluidInputs(Materials.Helium.getPlasma(1_500))
            .duration(40 * MINUTES)
            .eut(TierEU.RECIPE_ZPM)
            .addTo(getRecipeMap());
        // Boson Smash
        GTValues.RA.stdBuilder()
            .circuit(9)
            .itemOutputs(
                Particle.getBaseParticle(Particle.GLUON),
                Particle.getBaseParticle(Particle.PHOTON),
                Particle.getBaseParticle(Particle.Z_BOSON),
                Particle.getBaseParticle(Particle.W_BOSON),
                Particle.getBaseParticle(Particle.HIGGS_BOSON))
            .outputChances(160, 260, 150, 150, 1)
            .fluidInputs(Materials.Helium.getPlasma(1_500))
            .duration(30 * MINUTES)
            .eut(TierEU.RECIPE_ZPM)
            .addTo(getRecipeMap());
        // Mixed Smash 1
        GTValues.RA.stdBuilder()
            .circuit(12)
            .itemOutputs(
                Particle.getBaseParticle(Particle.GRAVITON),
                Particle.getBaseParticle(Particle.ETA_MESON),
                Particle.getBaseParticle(Particle.PION),
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.NEUTRON),
                Particle.getBaseParticle(Particle.LAMBDA),
                Particle.getBaseParticle(Particle.OMEGA),
                Particle.getBaseParticle(Particle.HIGGS_BOSON))
            .outputChances(50, 50, 50, 40, 30, 20, 20, 10)
            .fluidInputs(Materials.Americium.getPlasma(2_500))
            .duration(16 * MINUTES + 40 * SECONDS)
            .eut(TierEU.RECIPE_UV)
            .addTo(getRecipeMap());
        // Mixed Smash 1
        GTValues.RA.stdBuilder()
            .circuit(12)
            .itemOutputs(
                Particle.getBaseParticle(Particle.GRAVITON),
                Particle.getBaseParticle(Particle.ETA_MESON),
                Particle.getBaseParticle(Particle.PION),
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.NEUTRON),
                Particle.getBaseParticle(Particle.LAMBDA),
                Particle.getBaseParticle(Particle.OMEGA),
                Particle.getBaseParticle(Particle.HIGGS_BOSON))
            .outputChances(5000, 200, 200, 100, 80, 60, 40, 30)
            .fluidInputs(new FluidStack(MaterialsElements.STANDALONE.CELESTIAL_TUNGSTEN.getPlasma(), 2_500))
            .duration(1 * MINUTES + 40 * SECONDS)
            .eut(TierEU.RECIPE_UV)
            .addTo(getRecipeMap());
        // Graviton Smash
        GTValues.RA.stdBuilder()
            .circuit(15)
            .itemOutputs(Particle.getBaseParticle(Particle.GRAVITON), Particle.getBaseParticle(Particle.UNKNOWN))
            .outputChances(1000, 100)
            .fluidInputs(Materials.Hydrogen.getPlasma(100))
            .duration(1 * MINUTES + 30 * SECONDS)
            .eut(TierEU.RECIPE_LuV)
            .addTo(getRecipeMap());

        // Quantum Anomaly
        GTValues.RA.stdBuilder()
            .itemInputs(Particle.getBaseParticle(Particle.UNKNOWN))
            .circuit(24)
            .itemOutputs(GregtechItemList.Laser_Lens_Special.get(1))
            .outputChances(100)
            .fluidInputs(Materials.Duranium.getMolten(40))
            .duration(25 * SECONDS)
            .eut(TierEU.RECIPE_UV)
            .addTo(getRecipeMap());

        /*
         * Ions
         */

        int IonCount = 2;
        int tenCountA = 2;
        int tenCountB = 0;
        for (String y : IonParticles.MetaToNameMap.values()) {
            if (y.toLowerCase()
                .contains("hydrogen")) {
                continue;
            }
            FluidStack plasmaFromName = FluidRegistry.getFluidStack("plasma." + y.toLowerCase(), 1_000);

            Materials particleMaterial = MaterialUtils.getMaterial(y);
            FluidStack recipePlasma = particleMaterial != null ? particleMaterial.getPlasma(1_000) : plasmaFromName;

            // Ionize Plasma
            if (recipePlasma != null && !recipePlasma.isFluidEqual(Materials._NULL.getPlasma(1))) {
                GTValues.RA.stdBuilder()
                    .circuit(1 + (tenCountA - 1))
                    .itemOutputs(
                        Particle.getIon(y, 1),
                        Particle.getIon(y, 2),
                        Particle.getIon(y, 3),
                        Particle.getIon(y, -1),
                        Particle.getIon(y, -2),
                        Particle.getIon(y, -3),
                        Particle.getIon(y, 1),
                        Particle.getIon(y, 2),
                        Particle.getIon(y, -1))
                    .outputChances(275, 250, 225, 275, 250, 225, 275, 250, 275)
                    .fluidInputs(recipePlasma)
                    .duration(20 * SECONDS * (IonCount++) * tenCountA)
                    .eut(TierEU.RECIPE_ZPM)
                    .addTo(getRecipeMap());
            }

            if (tenCountB == 12) {
                tenCountB = 0;
                tenCountA++;
            } else {
                tenCountB++;
            }
        }

        // Generate Hydrogen Ion Recipe
        GTValues.RA.stdBuilder()
            .circuit(24)
            .itemOutputs(
                Particle.getIon("Hydrogen", 1),
                Particle.getIon("Hydrogen", 2),
                Particle.getIon("Hydrogen", 3),
                Particle.getIon("Hydrogen", 1),
                Particle.getIon("Hydrogen", 2),
                Particle.getIon("Hydrogen", 3),
                Particle.getIon("Hydrogen", -1),
                Particle.getIon("Hydrogen", -2),
                Particle.getIon("Hydrogen", -3))
            .outputChances(500, 500, 500, 500, 500, 500, 500, 500, 500)
            .fluidInputs(Materials.Hydrogen.getGas(1_000))
            .duration(20 * SECONDS)
            .eut(TierEU.RECIPE_LuV)
            .addTo(getRecipeMap());

        // Generate Hydrogen Plasma Recipe
        GTValues.RA.stdBuilder()
            .itemInputs(Particle.getIon("Hydrogen", 0))
            .circuit(21)
            .itemOutputs(
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.NEUTRON),
                Particle.getBaseParticle(Particle.ELECTRON),
                Particle.getBaseParticle(Particle.UNKNOWN),
                Particle.getBaseParticle(Particle.UNKNOWN),
                Particle.getBaseParticle(Particle.UNKNOWN))
            .outputChances(1250, 1250, 1250, 750, 750, 750)
            .fluidInputs(Materials.Hydrogen.getGas(1_000))
            .fluidOutputs(Materials.Hydrogen.getPlasma(100))
            .duration(2 * MINUTES)
            .eut(TierEU.RECIPE_LuV)
            .addTo(getRecipeMap());

        // Generate Protons Easily
        GTValues.RA.stdBuilder()
            .itemInputs(Particle.getIon("Hydrogen", 0))
            .circuit(20)
            .itemOutputs(
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.PROTON))
            .outputChances(750, 750, 750, 750, 750, 750, 750, 750, 750)
            .fluidInputs(Materials.Hydrogen.getGas(100))
            .duration(20 * SECONDS)
            .eut(TierEU.RECIPE_LuV)
            .addTo(getRecipeMap());

        GTValues.RA.stdBuilder()
            .itemInputs(Particle.getBaseParticle(Particle.UNKNOWN))
            .circuit(22)
            .itemOutputs(
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.PROTON),
                Particle.getBaseParticle(Particle.PROTON))
            .outputChances(375, 375, 375, 375, 375, 375, 375, 375, 375)
            .fluidInputs(Materials.Hydrogen.getGas(100))
            .duration(20 * SECONDS)
            .eut(TierEU.RECIPE_LuV)
            .addTo(getRecipeMap());

        // Create Strange Dust
        GTValues.RA.stdBuilder()
            .itemInputs(
                MaterialsElements.getInstance().PLUTONIUM238.getDust(1),
                Particle.getBaseParticle(Particle.UNKNOWN),
                Particle.getBaseParticle(Particle.UNKNOWN),
                Particle.getBaseParticle(Particle.UNKNOWN),
                Particle.getBaseParticle(Particle.UNKNOWN),
                Particle.getBaseParticle(Particle.UNKNOWN),
                Particle.getBaseParticle(Particle.UNKNOWN),
                Particle.getBaseParticle(Particle.UNKNOWN),
                Particle.getBaseParticle(Particle.UNKNOWN))
            .itemOutputs(MaterialsOres.DEEP_EARTH_REACTOR_FUEL_DEPOSIT.getDust(1))
            .outputChances(2500)
            .fluidInputs(new FluidStack(TFFluids.fluidEnder, 1_000))
            .duration(15 * MINUTES)
            .eut(TierEU.RECIPE_ZPM)
            .addTo(getRecipeMap());
    }
}
