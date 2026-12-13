package com.elthisboy.highcraft.compat.jade;

import com.elthisboy.highcraft.compat.BlockInfo;
import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.config.HighCraftConfig;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.blockentity.RollingTableBlockEntity;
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
 * Mesa de liar en Jade: cuanto papel y cuanta seca hay cargados, de que calidad
 * saldrian los porros y cuantos.
 */
public enum RollingTableProvider implements IBlockComponentProvider {

    INSTANCE;

    private static final ResourceLocation UID = HighCraft.id("rolling_table");

    private static final String KEY_PAPER = "paper";
    private static final String KEY_DRIED = "dried";
    private static final String KEY_RESULT = "result";

    @Override
    public ResourceLocation getUid() {
        return UID;
    }


    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BlockInfo.rollingTable(tooltip::add, accessor.getServerData());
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
