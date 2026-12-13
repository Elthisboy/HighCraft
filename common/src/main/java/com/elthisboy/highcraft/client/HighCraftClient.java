package com.elthisboy.highcraft.client;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.registry.ModBlocks;
import com.elthisboy.highcraft.registry.ModItems;
import net.minecraft.client.renderer.item.ClampedItemPropertyFunction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

/**
 * Piezas de cliente compartidas por los dos loaders.
 *
 * <p>Aqui vive el <em>que</em>; el <em>como</em> lo pone cada loader, porque las
 * dos cosas que hacen falta en el cliente ({@code ItemProperties.register} y la
 * capa de renderizado del cultivo) son privadas en vanilla y cada loader las abre
 * a su manera: Fabric API con un access widener y NeoForge con un parche.
 */
public final class HighCraftClient {

    /** Propiedad de modelo: 1.0 mientras el jugador esta dando la calada. */
    public static final ResourceLocation IN_USE = HighCraft.id("in_use");

    /** Implementacion de {@link #IN_USE}. La registra cada loader por su cuenta. */
    public static final ClampedItemPropertyFunction IN_USE_PROPERTY = (stack, level, entity, seed) ->
            entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F;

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

    /** Propiedad de modelo de la pipa: 0 vacia, 1..n la calidad cargada. */
    public static final ResourceLocation PIPE_LOAD = HighCraft.id("pipe_load");

    /** Implementacion de {@link #PIPE_LOAD}. */
    public static final ClampedItemPropertyFunction PIPE_LOAD_PROPERTY = (stack, level, entity, seed) -> {
        CannabisTier tier = com.elthisboy.highcraft.content.item.PipeItem.loadedTier(stack);
        return tier == null ? 0.0F : tier.ordinal() + 1;
    };

    /** Items que cambian de modelo mientras se usan. */
    public static List<Item> itemsWithUseModel() {
        List<Item> items = new ArrayList<>();
        for (CannabisTier tier : CannabisTier.values()) {
            items.add(ModItems.joint(tier));
        }
        items.add(ModItems.BLUNT.get());
        items.add(ModItems.WOOD_PIPE.get());
        return items;
    }
}
