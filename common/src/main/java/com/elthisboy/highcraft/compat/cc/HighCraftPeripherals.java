package com.elthisboy.highcraft.compat.cc;

import com.elthisboy.highcraft.content.block.DryingRackBlock;
import com.elthisboy.highcraft.content.block.GrowLampBlock;
import com.elthisboy.highcraft.content.blockentity.CuringBarrelBlockEntity;
import com.elthisboy.highcraft.content.blockentity.DryingRackBlockEntity;
import com.elthisboy.highcraft.content.blockentity.GrowLampBlockEntity;
import dan200.computercraft.api.ComputerCraftAPI;
import dan200.computercraft.api.lua.LuaFunction;
import dan200.computercraft.api.peripheral.GenericPeripheral;
import java.util.ArrayList;
import java.util.List;
import org.jetbrains.annotations.Nullable;

/**
 * Integracion con CC: Tweaked. Un ordenador al lado del secadero, el barril o la
 * lampara puede leer su estado y automatizar la granja. Opcional: solo se
 * registra si CC: Tweaked esta cargado.
 */
public final class HighCraftPeripherals implements GenericPeripheral {

    public static void register() {
        ComputerCraftAPI.registerGenericSource(new HighCraftPeripherals());
        com.elthisboy.highcraft.compat.Integrations.mark("cc");
    }

    @Override
    public String id() {
        return "highcraft:farm";
    }

    /** Fase de secado de cada barra (0 vacia, {@link #getReadyStage} lista). */
    @LuaFunction(mainThread = true)
    public List<Integer> getDryingStages(DryingRackBlockEntity rack) {
        List<Integer> stages = new ArrayList<>();
        for (int i = 0; i < DryingRackBlockEntity.RACKS; i++) {
            stages.add(rack.stage(i));
        }
        return stages;
    }

    @LuaFunction
    public int getReadyStage(DryingRackBlockEntity rack) {
        return DryingRackBlock.READY_STAGE;
    }

    @LuaFunction(mainThread = true)
    public boolean isInSun(DryingRackBlockEntity rack) {
        return rack.getLevel() != null && DryingRackBlock.isInSun(rack.getLevel(), rack.getBlockPos());
    }

    /** Calidad de lo que esta curandose, o nil si esta vacio. */
    @LuaFunction(mainThread = true)
    public @Nullable String getCuringTier(CuringBarrelBlockEntity barrel) {
        return barrel.tier() == null ? null : barrel.tier().name().toLowerCase(java.util.Locale.ROOT);
    }

    @LuaFunction(mainThread = true)
    public int getCuringCount(CuringBarrelBlockEntity barrel) {
        return barrel.count();
    }

    /** De 0 a 1. */
    @LuaFunction(mainThread = true)
    public double getCuringProgress(CuringBarrelBlockEntity barrel) {
        return barrel.progress();
    }

    @LuaFunction(mainThread = true)
    public boolean isCured(CuringBarrelBlockEntity barrel) {
        return barrel.isReady();
    }

    /** "growth" o "bloom": el ciclo de luz que da la lampara. */
    @LuaFunction(mainThread = true)
    public String getLightCycle(GrowLampBlockEntity lamp) {
        return lamp.getBlockState().getValue(GrowLampBlock.BLOOM) ? "bloom" : "growth";
    }
}
