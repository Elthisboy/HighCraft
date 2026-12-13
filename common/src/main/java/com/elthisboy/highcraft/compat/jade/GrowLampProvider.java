package com.elthisboy.highcraft.compat.jade;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.content.block.GrowLampBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Ciclo de luz de la lampara: es lo que decide si las plantas de debajo florecen. */
public enum GrowLampProvider implements IBlockComponentProvider {

    INSTANCE;

    private static final Identifier UID = HighCraft.id("grow_lamp");

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        boolean bloom = accessor.getBlockState().getValue(GrowLampBlock.BLOOM);
        tooltip.add(Component.translatable(bloom ? "highcraft.jade.lamp.bloom" : "highcraft.jade.lamp.growth")
                .withStyle(bloom ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.AQUA));
        if (!bloom) {
            tooltip.add(Component.translatable("highcraft.jade.lamp.hint").withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
