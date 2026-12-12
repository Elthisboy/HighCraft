package com.elthisboy.highcraft.compat.jade;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.config.HighCraftConfig;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.blockentity.RollingTableBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.entity.BlockEntity;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Mesa de liar en Jade: cuanto papel y cuanta seca hay cargados, de que calidad
 * saldrian los porros y cuantos.
 */
public enum RollingTableProvider implements IBlockComponentProvider {

    INSTANCE;

    private static final Identifier UID = HighCraft.id("rolling_table");

    private static final String KEY_PAPER = "paper";
    private static final String KEY_DRIED = "dried";
    private static final String KEY_RESULT = "result";

    @Override
    public Identifier getUid() {
        return UID;
    }


    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (data == null || !data.contains(KEY_PAPER)) {
            return;
        }

        int paper = data.getIntOr(KEY_PAPER, 0);
        int dried = data.getIntOr(KEY_DRIED, 0);

        if (paper == 0 && dried == 0) {
            tooltip.add(Component.translatable("highcraft.jade.table.empty").withStyle(ChatFormatting.GRAY));
            return;
        }

        tooltip.add(Component.translatable("highcraft.jade.table.paper", paper));
        tooltip.add(Component.translatable("highcraft.jade.table.dried", dried));

        if (dried == 0) {
            return;
        }

        // Lo que saldria si liaras ahora mismo.
        CannabisTier result = tierOf(data.getStringOr(KEY_RESULT, ""));
        int joints = dried * HighCraftConfig.get().jointsPerDried;

        if (paper < dried) {
            tooltip.add(Component.translatable("highcraft.jade.table.missing_paper", dried - paper)
                    .withStyle(ChatFormatting.RED));
        } else {
            tooltip.add(Component.translatable("highcraft.jade.table.result", joints, result.displayName())
                    .withStyle(ChatFormatting.GREEN));
        }
    }

    private static CannabisTier tierOf(String name) {
        for (CannabisTier tier : CannabisTier.values()) {
            if (tier.name().equals(name)) {
                return tier;
            }
        }
        return CannabisTier.NORMAL;
    }

    /**
     * Datos de servidor. Desde Jade 21 (Minecraft 1.21.6+) no pueden ir en la
     * misma clase que el tooltip de cliente; comparten el uid.
     */
    public enum Data implements IServerDataProvider<BlockAccessor> {

        INSTANCE;

        @Override
        public Identifier getUid() {
            return UID;
        }
        @Override
        public void appendServerData(CompoundTag tag, BlockAccessor accessor) {
            BlockEntity blockEntity = accessor.getBlockEntity();
            if (!(blockEntity instanceof RollingTableBlockEntity table)) {
                return;
            }
            tag.putInt(KEY_PAPER, table.paper());
            tag.putInt(KEY_DRIED, table.totalDried());
            tag.putString(KEY_RESULT, table.previewTier().name());
        }
    }
}
