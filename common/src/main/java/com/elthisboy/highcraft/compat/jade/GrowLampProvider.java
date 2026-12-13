package com.elthisboy.highcraft.compat.jade;

import com.elthisboy.highcraft.compat.BlockInfo;
import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.content.block.GrowLampBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Ciclo de luz de la lampara: es lo que decide si las plantas de debajo florecen. */
public enum GrowLampProvider implements IBlockComponentProvider {

    INSTANCE;

    private static final ResourceLocation UID = HighCraft.id("grow_lamp");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BlockInfo.growLamp(tooltip::add, accessor.getBlockState());
    }
}
