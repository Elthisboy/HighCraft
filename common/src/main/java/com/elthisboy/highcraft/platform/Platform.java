package com.elthisboy.highcraft.platform;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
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

    /** Constructor de un menu en el cliente. */
    @FunctionalInterface
    public interface MenuFactory<T extends AbstractContainerMenu> {
        T create(int id, Inventory inventory);
    }

    /** Crear un {@link MenuType}: su constructor es privado en vanilla. */
    @FunctionalInterface
    public interface MenuTypeBuilder {
        <T extends AbstractContainerMenu> MenuType<T> build(MenuFactory<T> factory);
    }

    private static BlockEntityTypeBuilder blockEntityTypeBuilder;
    private static MenuTypeBuilder menuTypeBuilder;

    private Platform() {
    }

    public static void install(BlockEntityTypeBuilder builder) {
        blockEntityTypeBuilder = builder;
    }

    public static void installMenus(MenuTypeBuilder builder) {
        menuTypeBuilder = builder;
    }

    public static <T extends AbstractContainerMenu> MenuType<T> menuType(MenuFactory<T> factory) {
        if (menuTypeBuilder == null) {
            throw new IllegalStateException(
                    "El loader no ha llamado a Platform.installMenus() antes de HighCraft.bootstrap().");
        }
        return menuTypeBuilder.build(factory);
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
