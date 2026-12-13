package com.elthisboy.highcraft.compat.jade;

import com.elthisboy.highcraft.compat.BlockInfo;
import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.blockentity.CuringBarrelBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Barril de curado en Jade: que hay dentro, cuanto lleva y cuanto falta.
 *
 * <p>El contenido y el reloj viven en el block entity, que el cliente no conoce,
 * asi que hace falta pedirle los datos al servidor. Por eso implementa tambien
 * {@link IServerDataProvider}: Jade manda el {@link CompoundTag} al cliente y el
 * tooltip lo lee de ahi.
 */
public enum CuringBarrelProvider implements IBlockComponentProvider {

    INSTANCE;

    private static final ResourceLocation UID = HighCraft.id("curing_barrel");

    private static final String KEY_TIER = "tier";
    private static final String KEY_COUNT = "count";
    private static final String KEY_TICKS = "ticks";
    private static final String KEY_PROGRESS = "progress";

    /** Ticks de un dia de juego. */
    private static final long TICKS_PER_DAY = 24000L;

    /** Un dia de juego dura 20 minutos reales. */
    private static final long REAL_SECONDS_PER_DAY = 1200L;

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    // ── Servidor ─────────────────────────────────────────────────────────────


    // ── Cliente ──────────────────────────────────────────────────────────────

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BlockInfo.curingBarrel(tooltip::add, accessor.getServerData());
    }




    /**
     * Datos de servidor. Desde Jade 21 (Minecraft 1.21.6+) no pueden ir en la
     * misma clase que el tooltip de cliente; comparten el uid.
     */
    public enum Data implements IServerDataProvider<BlockAccessor> {

        INSTANCE;

        @Override
        public ResourceLocation getUid() {
            return UID;
        }
        @Override
        public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
            BlockInfo.serverData(tag, accessor.getBlockEntity());
        }
    }
}
