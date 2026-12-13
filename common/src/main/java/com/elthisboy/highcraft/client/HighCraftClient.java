package com.elthisboy.highcraft.client;

import com.elthisboy.highcraft.registry.ModBlocks;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * Piezas de cliente compartidas por los dos loaders.
 *
 * <p>Desde 1.21.4 los modelos que cambian al usar el item (porros, pipa) se
 * declaran en {@code assets/highcraft/items/*.json}, sin codigo. Lo unico que
 * queda aqui es la capa de render de los bloques con transparencia: Fabric la
 * registra con {@code BlockRenderLayerMap}; NeoForge la lee del {@code render_type}
 * de cada modelo de bloque.
 */
public final class HighCraftClient {


    private HighCraftClient() {
    }

    /**
     * Bloques cuyas texturas tienen zonas transparentes y hay que dibujar en la
     * capa "cutout": el cultivo, y el secadero por los huecos entre canhas y por
     * las capas de hojas.
     */
    public static List<Block> cutoutBlocks() {
        return List.of(
                ModBlocks.CANNABIS_CROP.get(),
                ModBlocks.DRYING_RACK.get(),
                // Sin esto, los bordes transparentes de las capas de papel y
                // hierba se dibujan NEGROS sobre la mesa.
                ModBlocks.ROLLING_TABLE.get());
    }

    /**
     * Bloques con transparencia parcial.
     *
     * <p>El bong tiene que ser translucido de verdad, no "cutout": si no, el
     * cristal tapa el agua que lleva dentro y un bong lleno se ve igual que uno
     * vacio.
     */
    public static List<Block> translucentBlocks() {
        return List.of(ModBlocks.BONG.get(), ModBlocks.HYDROPONIC_TRAY.get(), ModBlocks.VAPORIZER.get());
    }


}
