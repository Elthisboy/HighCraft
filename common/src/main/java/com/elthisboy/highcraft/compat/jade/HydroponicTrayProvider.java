package com.elthisboy.highcraft.compat.jade;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.compat.BlockInfo;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Si la bandeja hidroponica tiene agua. */
public enum HydroponicTrayProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final ResourceLocation UID = HighCraft.id("hydroponic_tray");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BlockInfo.hydroponicTray(tooltip::add, accessor.getBlockState());
    }
}
