package com.elthisboy.highcraft.compat;

import com.elthisboy.highcraft.config.HighCraftConfig;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.block.BongBlock;
import com.elthisboy.highcraft.content.block.CannabisCropBlock;
import com.elthisboy.highcraft.content.block.CuringBarrelBlock;
import com.elthisboy.highcraft.content.block.DryingRackBlock;
import com.elthisboy.highcraft.content.block.GrowLampBlock;
import com.elthisboy.highcraft.content.block.HydroponicTrayBlock;
import com.elthisboy.highcraft.content.block.RollingTableBlock;
import com.elthisboy.highcraft.content.blockentity.CuringBarrelBlockEntity;
import com.elthisboy.highcraft.content.blockentity.RollingTableBlockEntity;
import com.elthisboy.highcraft.content.item.CannabisTooltips;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Lo que ensenan del mod las ventanas de informacion (Jade, WTHIT, The One Probe).
 *
 * <p>Las tres piden lo mismo con APIs distintas, asi que las lineas salen de
 * aqui. El barril y la mesa de liar guardan su estado en el block entity, que el
 * cliente no tiene: esos datos se escriben en el servidor con {@link #serverData}
 * y llegan al cliente en un {@link CompoundTag}.
 */
public final class BlockInfo {

    private static final String KEY_TIER = "tier";
    private static final String KEY_COUNT = "count";
    private static final String KEY_TICKS = "ticks";
    private static final String KEY_PROGRESS = "progress";
    private static final String KEY_PAPER = "paper";
    private static final String KEY_DRIED = "dried";
    private static final String KEY_RESULT = "result";

    /** Ticks de un dia de juego. */
    private static final long TICKS_PER_DAY = 24000L;

    /** Un dia de juego dura 20 minutos reales. */
    private static final long REAL_SECONDS_PER_DAY = 1200L;

    private BlockInfo() {
    }

    /** Si el bloque es uno de los que tienen informacion propia. */
    public static boolean handles(Block block) {
        return block instanceof BongBlock || block instanceof DryingRackBlock
                || block instanceof CannabisCropBlock || block instanceof GrowLampBlock
                || block instanceof CuringBarrelBlock || block instanceof RollingTableBlock
                || block instanceof HydroponicTrayBlock
                || block instanceof com.elthisboy.highcraft.content.block.VaporizerBlock;
    }

    /** Servidor: los datos del block entity que necesita {@link #lines}. */
    public static void serverData(CompoundTag tag, @Nullable BlockEntity blockEntity) {
        if (blockEntity instanceof CuringBarrelBlockEntity barrel && barrel.tier() != null) {
            tag.putString(KEY_TIER, barrel.tier().name());
            tag.putInt(KEY_COUNT, barrel.count());
            tag.putLong(KEY_TICKS, barrel.remainingTicks());
            tag.putFloat(KEY_PROGRESS, barrel.progress());
        } else if (blockEntity instanceof RollingTableBlockEntity table) {
            tag.putInt(KEY_PAPER, table.paper());
            tag.putInt(KEY_DRIED, table.totalDried());
            tag.putString(KEY_RESULT, table.previewTier().name());
        }
    }

    /** Todas las lineas del bloque, sea cual sea. */
    public static void lines(Consumer<Component> out, Level level, BlockPos pos, BlockState state,
                             @Nullable CompoundTag data) {
        Block block = state.getBlock();
        if (block instanceof BongBlock) {
            bong(out, state);
        } else if (block instanceof DryingRackBlock) {
            dryingRack(out, level, pos, state);
        } else if (block instanceof CannabisCropBlock) {
            crop(out, level, pos, state);
        } else if (block instanceof GrowLampBlock) {
            growLamp(out, state);
        } else if (block instanceof CuringBarrelBlock) {
            curingBarrel(out, data);
        } else if (block instanceof RollingTableBlock) {
            rollingTable(out, data);
        } else if (block instanceof HydroponicTrayBlock) {
            hydroponicTray(out, state);
        } else if (block instanceof com.elthisboy.highcraft.content.block.VaporizerBlock) {
            vaporizer(out, state);
        }
    }

    public static void bong(Consumer<Component> out, BlockState state) {
        boolean filled = state.getValue(BongBlock.FILLED);
        out.accept(Component.translatable(filled
                        ? "highcraft.jade.bong.water"
                        : "highcraft.jade.bong.no_water")
                .withStyle(filled ? ChatFormatting.AQUA : ChatFormatting.GRAY));

        if (state.getValue(BongBlock.CHARGE) == 0) {
            out.accept(Component.translatable("highcraft.jade.bong.no_charge")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            out.accept(Component.translatable("highcraft.jade.bong.charge",
                    BongBlock.tierOf(state).displayName()));
        }
    }

    public static void dryingRack(Consumer<Component> out, Level level, BlockPos pos, BlockState state) {
        int stage = state.getValue(DryingRackBlock.DRYING_STAGE);

        if (stage == 0) {
            out.accept(Component.translatable("highcraft.jade.rack.empty").withStyle(ChatFormatting.GRAY));
            return;
        }

        Component quality = DryingRackBlock.tierOf(state).displayName();

        if (stage >= DryingRackBlock.READY_STAGE) {
            out.accept(Component.translatable("highcraft.jade.rack.ready", quality)
                    .withStyle(ChatFormatting.GREEN));
        } else {
            out.accept(Component.translatable("highcraft.jade.rack.drying",
                    stage, DryingRackBlock.READY_STAGE, quality));
        }

        // Donde este puesto cambia la velocidad y el riesgo, asi que se dice.
        boolean sunny = DryingRackBlock.isInSun(level, pos);
        out.accept(Component.translatable(sunny
                        ? "highcraft.jade.rack.sunny"
                        : "highcraft.jade.rack.shaded")
                .withStyle(sunny ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
    }

    public static void crop(Consumer<Component> out, Level level, BlockPos pos, BlockState state) {
        out.accept(Component.translatable("highcraft.jade.crop.quality",
                CannabisCropBlock.tierOf(state).displayName()));

        // El sexo no se sabe hasta que florece: asi hay que esperar para elegir machos.
        int age = state.getValue(CropBlock.AGE);
        out.accept(age >= CannabisCropBlock.FLOWER_AGE
                ? Component.translatable("highcraft.jade.crop.sex",
                        Component.translatable(CannabisCropBlock.sexOf(state).translationKey()))
                : Component.translatable("highcraft.jade.crop.sex_unknown"));
        CannabisTooltips.genetics(out, CannabisCropBlock.geneticsOf(state));
        if (CannabisCropBlock.isHeldInGrowth(level, pos, state)) {
            out.accept(Component.translatable("highcraft.jade.crop.held").withStyle(ChatFormatting.AQUA));
        }

        // Si ya esta madura y puede mejorar, avisar de que es candidata a cruce.
        boolean ripe = age >= CropBlock.MAX_AGE;
        if (!ripe || CannabisCropBlock.tierOf(state).isMax()) {
            return;
        }

        // Las calidades altas piden invernadero, y eso no hay forma de adivinarlo
        // mirando la planta: si le falta, decirlo aqui.
        int next = CannabisCropBlock.tierOf(state).ordinal() + 1;
        String key = CannabisCropBlock.isIndoorSetupOk(level, pos, next)
                ? "highcraft.jade.crop.crossbreedable"
                : "highcraft.jade.crop.needs_greenhouse";
        out.accept(Component.translatable(key).withStyle(ChatFormatting.DARK_GRAY));
    }

    public static void vaporizer(Consumer<Component> out, BlockState state) {
        int charge = state.getValue(com.elthisboy.highcraft.content.block.VaporizerBlock.CHARGE);
        if (charge == 0) {
            out.accept(Component.translatable("highcraft.jade.vaporizer.empty").withStyle(ChatFormatting.GRAY));
            return;
        }
        out.accept(Component.translatable("highcraft.jade.vaporizer.loaded",
                com.elthisboy.highcraft.content.CannabisTier.values()[charge - 1].displayName(),
                state.getValue(com.elthisboy.highcraft.content.block.VaporizerBlock.PUFFS_LEFT)));
    }

    public static void hydroponicTray(Consumer<Component> out, BlockState state) {
        boolean filled = state.getValue(HydroponicTrayBlock.FILLED);
        out.accept(Component.translatable(filled ? "highcraft.jade.tray.water" : "highcraft.jade.tray.dry")
                .withStyle(filled ? ChatFormatting.AQUA : ChatFormatting.GRAY));
    }

    public static void growLamp(Consumer<Component> out, BlockState state) {
        boolean bloom = state.getValue(GrowLampBlock.BLOOM);
        out.accept(Component.translatable(bloom ? "highcraft.jade.lamp.bloom" : "highcraft.jade.lamp.growth")
                .withStyle(bloom ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.AQUA));
        if (!bloom) {
            out.accept(Component.translatable("highcraft.jade.lamp.hint").withStyle(ChatFormatting.DARK_GRAY));
        }
    }

    public static void curingBarrel(Consumer<Component> out, @Nullable CompoundTag data) {
        if (data == null || !data.contains(KEY_TIER)) {
            out.accept(Component.translatable("highcraft.jade.barrel.empty").withStyle(ChatFormatting.GRAY));
            return;
        }

        CannabisTier tier = tierOf(data.getStringOr(KEY_TIER, ""));
        int count = data.getIntOr(KEY_COUNT, 0);
        long ticks = data.getLongOr(KEY_TICKS, 0L);
        int percent = Math.round(data.getFloatOr(KEY_PROGRESS, 0.0F) * 100.0F);

        out.accept(Component.translatable("highcraft.jade.barrel.contents", count, tier.displayName()));

        if (ticks <= 0L) {
            out.accept(Component.translatable("highcraft.jade.barrel.ready_for", tier.next().displayName())
                    .withStyle(ChatFormatting.GREEN));
            return;
        }

        out.accept(Component.translatable("highcraft.jade.barrel.progress", percent)
                .withStyle(percent >= 75 ? ChatFormatting.YELLOW : ChatFormatting.GRAY));
        out.accept(Component.translatable("highcraft.jade.barrel.remaining",
                formatDays(ticks), formatRealTime(ticks)).withStyle(ChatFormatting.DARK_GRAY));
    }

    public static void rollingTable(Consumer<Component> out, @Nullable CompoundTag data) {
        if (data == null || !data.contains(KEY_PAPER)) {
            return;
        }

        int paper = data.getIntOr(KEY_PAPER, 0);
        int dried = data.getIntOr(KEY_DRIED, 0);

        if (paper == 0 && dried == 0) {
            out.accept(Component.translatable("highcraft.jade.table.empty").withStyle(ChatFormatting.GRAY));
            return;
        }

        out.accept(Component.translatable("highcraft.jade.table.paper", paper));
        out.accept(Component.translatable("highcraft.jade.table.dried", dried));

        if (dried == 0) {
            return;
        }

        // Lo que saldria si liaras ahora mismo.
        CannabisTier result = tierOf(data.getStringOr(KEY_RESULT, ""));
        int joints = dried * HighCraftConfig.get().jointsPerDried;

        if (paper < dried) {
            out.accept(Component.translatable("highcraft.jade.table.missing_paper", dried - paper)
                    .withStyle(ChatFormatting.RED));
        } else {
            out.accept(Component.translatable("highcraft.jade.table.result", joints, result.displayName())
                    .withStyle(ChatFormatting.GREEN));
        }
    }

    /** "1,5" dias de juego. */
    private static String formatDays(long ticks) {
        return String.format(Locale.ROOT, "%.1f", ticks / (double) TICKS_PER_DAY);
    }

    /** El mismo tiempo en minutos de reloj, que es lo que de verdad esperas. */
    private static String formatRealTime(long ticks) {
        long seconds = ticks * REAL_SECONDS_PER_DAY / TICKS_PER_DAY;
        long minutes = seconds / 60L;
        return minutes > 0L ? minutes + "m " + (seconds % 60L) + "s" : seconds + "s";
    }

    private static CannabisTier tierOf(String name) {
        for (CannabisTier tier : CannabisTier.values()) {
            if (tier.name().equals(name)) {
                return tier;
            }
        }
        return CannabisTier.NORMAL;
    }
}
