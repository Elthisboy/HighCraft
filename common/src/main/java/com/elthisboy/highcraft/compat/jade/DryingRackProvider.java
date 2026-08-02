package com.elthisboy.highcraft.compat.jade;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.content.block.DryingRackBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

/** Progreso del secado, sin tener que ir dando clics al bloque. */
public enum DryingRackProvider implements IBlockComponentProvider {

    INSTANCE;

    private static final ResourceLocation UID = HighCraft.id("drying_rack");

    @Override
    public ResourceLocation getUid() {
        return UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BlockState state = accessor.getBlockState();
        int stage = state.getValue(DryingRackBlock.DRYING_STAGE);

        if (stage == 0) {
            tooltip.add(Component.translatable("highcraft.jade.rack.empty").withStyle(ChatFormatting.GRAY));
            return;
        }

        Component quality = DryingRackBlock.tierOf(state).displayName();

        if (stage >= DryingRackBlock.READY_STAGE) {
            tooltip.add(Component.translatable("highcraft.jade.rack.ready", quality)
                    .withStyle(ChatFormatting.GREEN));
        } else {
            tooltip.add(Component.translatable("highcraft.jade.rack.drying",
                    stage, DryingRackBlock.READY_STAGE, quality));
        }

        // Donde este puesto cambia la velocidad y el riesgo, asi que se dice.
        boolean sunny = DryingRackBlock.isInSun(accessor.getLevel(), accessor.getPosition());
        tooltip.add(Component.translatable(sunny
                        ? "highcraft.jade.rack.sunny"
                        : "highcraft.jade.rack.shaded")
                .withStyle(sunny ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
    }
}
