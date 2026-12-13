package com.elthisboy.highcraft.compat.jade;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.compat.BlockInfo;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Carga y caladas del vaporizador. */
public enum VaporizerProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final Identifier UID = HighCraft.id("vaporizer");

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BlockInfo.vaporizer(tooltip::add, accessor.getBlockState());
    }
}
