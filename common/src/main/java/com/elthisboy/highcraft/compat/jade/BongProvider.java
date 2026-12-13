package com.elthisboy.highcraft.compat.jade;

import com.elthisboy.highcraft.compat.BlockInfo;
import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.content.block.BongBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Agua y carga del bong. */
public enum BongProvider implements IBlockComponentProvider {

    INSTANCE;

    private static final ResourceLocation UID = HighCraft.id("bong");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BlockInfo.bong(tooltip::add, accessor.getBlockState());
    }
}
