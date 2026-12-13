package com.elthisboy.highcraft.neoforge.compat;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.compat.BlockInfo;
import java.util.function.Function;
import mcjty.theoneprobe.api.IProbeHitData;
import mcjty.theoneprobe.api.IProbeInfo;
import mcjty.theoneprobe.api.IProbeInfoProvider;
import mcjty.theoneprobe.api.ITheOneProbe;
import mcjty.theoneprobe.api.ProbeMode;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Integracion con The One Probe (solo NeoForge: en 1.21.11 no hay version para
 * Fabric). TOP pregunta en el servidor, asi que lee el block entity directamente.
 * Se engancha por InterModComms y esta clase solo se carga si TOP esta.
 */
public final class TheOneProbeCompat implements Function<ITheOneProbe, Void> {

    @Override
    public Void apply(ITheOneProbe probe) {
        com.elthisboy.highcraft.compat.Integrations.mark("top");
        probe.registerProvider(new IProbeInfoProvider() {
            @Override
            public ResourceLocation getID() {
                return HighCraft.id("probe");
            }

            @Override
            public void addProbeInfo(ProbeMode mode, IProbeInfo info, Player player, Level level,
                                     BlockState state, IProbeHitData hit) {
                if (!BlockInfo.handles(state.getBlock())) {
                    return;
                }
                CompoundTag data = new CompoundTag();
                BlockInfo.serverData(data, level.getBlockEntity(hit.getPos()));
                BlockInfo.lines(info::text, level, hit.getPos(), state, data);
            }
        });
        return null;
    }
}
