package com.elthisboy.highcraft.compat;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

/**
 * Un paso de produccion del mod, descrito una sola vez para que lo pinten tanto
 * JEI como EMI.
 *
 * <p>Ninguno de estos pasos es una receta de vanilla: el secadero, el barril, el
 * caldero y la mesa de liar funcionan a base de clics sobre el bloque, asi que
 * sin esto el jugador no tiene forma de descubrirlos.
 *
 * @param workstation el bloque donde se hace
 * @param inputs      lo que hay que poner
 * @param output      lo que sale
 * @param hintKey     clave de traduccion con la explicacion en una linea
 */
public record CannabisProcess(ResourceLocation id, ItemStack workstation,
                              List<ItemStack> inputs, ItemStack output, String hintKey) {

    /**
     * Estos procesos no son recetas de verdad: no existe un {@code Recipe} en el
     * gestor de recetas detras de ellos. EMI llama a eso "sinteticas" y pide que
     * la ruta empiece por barra para no buscarlas en el gestor.
     */
    private static final String SYNTHETIC = "/";

    public Component hint() {
        return Component.translatable(this.hintKey);
    }

    /** Id de un proceso sintetico. */
    private static ResourceLocation syntheticId(String path) {
        return HighCraft.id(SYNTHETIC + path);
    }

    // ── Catalogo ─────────────────────────────────────────────────────────────

    /** Todos los pasos, en el orden en el que los descubre el jugador. */
    public static List<CannabisProcess> all() {
        List<CannabisProcess> processes = new ArrayList<>();
        processes.addAll(crossbreed());
        processes.addAll(drying());
        processes.addAll(curing());
        processes.addAll(butter());
        processes.addAll(rolling());
        return processes;
    }

    /**
     * Cruce: dos plantas maduras pegadas suben de calidad solas.
     *
     * <p>Es el unico paso del mod que pasa sin que el jugador toque nada, asi que
     * es tambien el mas facil de no descubrir nunca. Se pone la lampara de cultivo
     * como bloque del paso porque de primo en adelante hace falta de verdad.
     */
    public static List<CannabisProcess> crossbreed() {
        List<CannabisProcess> list = new ArrayList<>();
        for (CannabisTier tier : CannabisTier.values()) {
            CannabisTier next = tier.next();
            if (next == tier) {
                continue;
            }
            list.add(new CannabisProcess(
                    syntheticId("crossbreed/" + tier.id("marijuana_leaves")),
                    new ItemStack(ModItems.GROW_LAMP.get()),
                    List.of(new ItemStack(ModItems.leaves(tier)), new ItemStack(ModItems.leaves(tier))),
                    new ItemStack(ModItems.leaves(next)),
                    "highcraft.process.crossbreed"));
        }
        return list;
    }

    /** Secadero: hojas a marihuana seca, sin gastar combustible. */
    public static List<CannabisProcess> drying() {
        List<CannabisProcess> list = new ArrayList<>();
        for (CannabisTier tier : CannabisTier.values()) {
            list.add(new CannabisProcess(
                    syntheticId("drying/" + tier.id("marijuana_leaves")),
                    new ItemStack(ModItems.DRYING_RACK.get()),
                    List.of(new ItemStack(ModItems.leaves(tier))),
                    new ItemStack(ModItems.dried(tier)),
                    "highcraft.process.drying"));
        }
        return list;
    }

    /** Barril de curado: sube una calidad, con tope en primo. */
    public static List<CannabisProcess> curing() {
        List<CannabisProcess> list = new ArrayList<>();
        for (CannabisTier tier : CannabisTier.values()) {
            CannabisTier next = tier.next();
            if (next == tier || next.isMax()) {
                continue;
            }
            list.add(new CannabisProcess(
                    syntheticId("curing/" + tier.id("dried_marijuana")),
                    new ItemStack(ModItems.CURING_BARREL.get()),
                    List.of(new ItemStack(ModItems.dried(tier))),
                    new ItemStack(ModItems.dried(next)),
                    "highcraft.process.curing"));
        }
        return list;
    }

    /** Caldero con agua puesto al fuego: marihuana seca a mantequilla. */
    public static List<CannabisProcess> butter() {
        List<CannabisProcess> list = new ArrayList<>();
        for (CannabisTier tier : CannabisTier.values()) {
            list.add(new CannabisProcess(
                    syntheticId("butter/" + tier.id("cannabis_butter")),
                    new ItemStack(Items.CAULDRON),
                    List.of(new ItemStack(ModItems.dried(tier)), new ItemStack(Items.WATER_BUCKET)),
                    new ItemStack(ModItems.butter(tier), 2),
                    "highcraft.process.butter"));
        }
        return list;
    }

    /** Mesa de liar: mas porros por unidad que la mesa de crafteo. */
    public static List<CannabisProcess> rolling() {
        List<CannabisProcess> list = new ArrayList<>();
        for (CannabisTier tier : CannabisTier.values()) {
            list.add(new CannabisProcess(
                    syntheticId("rolling/" + tier.jointId()),
                    new ItemStack(ModItems.ROLLING_TABLE.get()),
                    List.of(new ItemStack(ModItems.dried(tier)), new ItemStack(Items.PAPER)),
                    new ItemStack(ModItems.joint(tier), 3),
                    "highcraft.process.rolling"));
        }
        return list;
    }

    // ── Paginas de informacion (cosas sin resultado en forma de item) ────────

    /** El bong no produce nada: se explica con texto. */
    public static ItemStack bongIcon() {
        return new ItemStack(ModItems.BONG.get());
    }

    public static List<Component> bongInfo() {
        return List.of(Component.translatable("highcraft.process.bong"));
    }

    public static ItemStack filterIcon() {
        return new ItemStack(ModItems.FILTER_TIP.get());
    }

    public static List<Component> filterInfo() {
        return List.of(Component.translatable("highcraft.process.filter"));
    }
}
