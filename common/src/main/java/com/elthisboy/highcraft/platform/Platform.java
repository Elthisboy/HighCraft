package com.elthisboy.highcraft.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lo poquito que el modulo comun no puede hacer por si solo.
 *
 * <p>Ahora mismo solo una cosa: construir un {@link BlockEntityType}. El
 * constructor de vanilla pide un {@code BlockEntityType.BlockEntitySupplier}, que
 * tiene visibilidad de paquete; Fabric lo abre con un access widener y NeoForge
 * con un parche, pero desde Minecraft "pelado" no se puede tocar.
 *
 * <p>Cada loader instala su implementacion antes de {@code HighCraft.bootstrap()}.
 */
public final class Platform {

    /** Constructor de un block entity: la version accesible de vanilla. */
    @FunctionalInterface
    public interface BlockEntityFactory<T extends BlockEntity> {
        T create(BlockPos pos, BlockState state);
    }

    /** Lo que implementa cada loader. */
    @FunctionalInterface
    public interface BlockEntityTypeBuilder {
        <T extends BlockEntity> BlockEntityType<T> build(BlockEntityFactory<T> factory, Block... blocks);
    }

    private static BlockEntityTypeBuilder blockEntityTypeBuilder;

    private Platform() {
    }

    public static void install(BlockEntityTypeBuilder builder) {
        blockEntityTypeBuilder = builder;
    }

    public static <T extends BlockEntity> BlockEntityType<T> blockEntityType(BlockEntityFactory<T> factory,
                                                                            Block... blocks) {
        if (blockEntityTypeBuilder == null) {
            throw new IllegalStateException(
                    "El loader no ha llamado a Platform.install() antes de HighCraft.bootstrap().");
        }
        return blockEntityTypeBuilder.build(factory, blocks);
    }
}
