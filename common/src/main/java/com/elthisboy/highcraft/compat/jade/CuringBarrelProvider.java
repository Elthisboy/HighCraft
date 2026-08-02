package com.elthisboy.highcraft.compat.jade;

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
public enum CuringBarrelProvider implements IBlockComponentProvider, IServerDataProvider<BlockAccessor> {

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

    @Override
    public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
        BlockEntity blockEntity = accessor.getBlockEntity();
        if (!(blockEntity instanceof CuringBarrelBlockEntity barrel) || barrel.tier() == null) {
            return;
        }
        tag.putString(KEY_TIER, barrel.tier().name());
        tag.putInt(KEY_COUNT, barrel.count());
        tag.putLong(KEY_TICKS, barrel.remainingTicks());
        tag.putFloat(KEY_PROGRESS, barrel.progress());
    }

    // ── Cliente ──────────────────────────────────────────────────────────────

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (data == null || !data.contains(KEY_TIER)) {
            tooltip.add(Component.translatable("highcraft.jade.barrel.empty").withStyle(ChatFormatting.GRAY));
            return;
        }

        CannabisTier tier = tierOf(data.getString(KEY_TIER));
        int count = data.getInt(KEY_COUNT);
        long ticks = data.getLong(KEY_TICKS);
        int percent = Math.round(data.getFloat(KEY_PROGRESS) * 100.0F);

        tooltip.add(Component.translatable("highcraft.jade.barrel.contents", count, tier.displayName()));

        if (ticks <= 0L) {
            tooltip.add(Component.translatable("highcraft.jade.barrel.ready_for", tier.next().displayName())
                    .withStyle(ChatFormatting.GREEN));
            return;
        }

        tooltip.add(Component.translatable("highcraft.jade.barrel.progress", percent)
                .withStyle(percent >= 75 ? ChatFormatting.YELLOW : ChatFormatting.GRAY));
        tooltip.add(Component.translatable("highcraft.jade.barrel.remaining",
                formatDays(ticks), formatRealTime(ticks)).withStyle(ChatFormatting.DARK_GRAY));
    }

    /** "1,5" dias de juego. */
    private static String formatDays(long ticks) {
        return String.format(java.util.Locale.ROOT, "%.1f", ticks / (double) TICKS_PER_DAY);
    }

    /** El mismo tiempo en minutos de reloj, que es lo que de verdad esperas. */
    private static String formatRealTime(long ticks) {
        long seconds = ticks * REAL_SECONDS_PER_DAY / TICKS_PER_DAY;
        long minutes = seconds / 60L;
        return minutes > 0L ? minutes + "m " + (seconds % 60L) + "s" : seconds + "s";
    }

    private static CannabisTier tierOf(String name) {
        for (CannabisTier tier : CannabisTier.values()) {
            if (tier.name().equals(name)) {
                return tier;
            }
        }
        return CannabisTier.NORMAL;
    }
}
