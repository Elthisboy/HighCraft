package com.elthisboy.highcraft.compat.jade;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.content.block.CannabisCropBlock;
import com.elthisboy.highcraft.content.item.CannabisTooltips;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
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

    private static final Identifier UID = HighCraft.id("cannabis_crop");

    @Override
    public Identifier getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BlockState state = accessor.getBlockState();

        tooltip.add(Component.translatable("highcraft.jade.crop.quality",
                CannabisCropBlock.tierOf(state).displayName()));

        // El sexo no se sabe hasta que florece: asi hay que esperar para elegir machos.
        int age = state.getValue(CropBlock.AGE);
        tooltip.add(age >= CannabisCropBlock.FLOWER_AGE
                ? Component.translatable("highcraft.jade.crop.sex",
                        Component.translatable(CannabisCropBlock.sexOf(state).translationKey()))
                : Component.translatable("highcraft.jade.crop.sex_unknown"));
        CannabisTooltips.genetics(tooltip::add, CannabisCropBlock.geneticsOf(state));
        if (CannabisCropBlock.isHeldInGrowth(accessor.getLevel(), accessor.getPosition(), state)) {
            tooltip.add(Component.translatable("highcraft.jade.crop.held")
                    .withStyle(net.minecraft.ChatFormatting.AQUA));
        }

        // Si ya esta madura y puede mejorar, avisar de que es candidata a cruce.
        boolean ripe = state.getValue(CropBlock.AGE) >= CropBlock.MAX_AGE;
        if (!ripe || CannabisCropBlock.tierOf(state).isMax()) {
            return;
        }

        // Las calidades altas piden invernadero, y eso no hay forma de adivinarlo
        // mirando la planta: si le falta, decirlo aqui.
        int next = CannabisCropBlock.tierOf(state).ordinal() + 1;
        String key = CannabisCropBlock.isIndoorSetupOk(accessor.getLevel(), accessor.getPosition(), next)
                ? "highcraft.jade.crop.crossbreedable"
                : "highcraft.jade.crop.needs_greenhouse";
        tooltip.add(Component.translatable(key).withStyle(net.minecraft.ChatFormatting.DARK_GRAY));
    }
}
