package com.elthisboy.highcraft.compat.jade;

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
        BlockState state = accessor.getBlockState();

        boolean filled = state.getValue(BongBlock.FILLED);
        tooltip.add(Component.translatable(filled
                        ? "highcraft.jade.bong.water"
                        : "highcraft.jade.bong.no_water")
                .withStyle(filled ? ChatFormatting.AQUA : ChatFormatting.GRAY));

        if (state.getValue(BongBlock.CHARGE) == 0) {
            tooltip.add(Component.translatable("highcraft.jade.bong.no_charge")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(Component.translatable("highcraft.jade.bong.charge",
                    BongBlock.tierOf(state).displayName()));
        }
    }
}
