package com.elthisboy.highcraft.compat.jade;

import com.elthisboy.highcraft.compat.BlockInfo;
import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.content.block.CannabisCropBlock;
import com.elthisboy.highcraft.content.item.CannabisTooltips;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/**
 * Calidad de la planta.
 *
 * <p>Es la informacion mas util del mod: la calidad no se ve a simple vista y
 * decide lo que sueltas al cosechar. El porcentaje de crecimiento ya lo ensena el
 * propio Jade con su plugin de vanilla.
 */
public enum CannabisCropProvider implements IBlockComponentProvider {

    INSTANCE;

    private static final ResourceLocation UID = HighCraft.id("cannabis_crop");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BlockInfo.crop(tooltip::add, accessor.getLevel(), accessor.getPosition(), accessor.getBlockState());
    }
}
