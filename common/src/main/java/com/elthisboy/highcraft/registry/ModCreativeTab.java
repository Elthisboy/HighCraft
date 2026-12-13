package com.elthisboy.highcraft.registry;

import com.elthisboy.highcraft.content.genetics.Genetics;
import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.item.CannabisSeedItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

/**
 * Contenido de la pestana del creativo.
 *
 * <p>La pestana en si la construye cada loader (Fabric y NeoForge tienen su propio
 * builder), pero el titulo, el icono y la lista de items salen de aqui para que no
 * se desincronicen.
 */
public final class ModCreativeTab {

    public static final String NAME = "main";
    public static final ResourceLocation ID = HighCraft.id(NAME);
    public static final String TITLE_KEY = "itemGroup." + HighCraft.MOD_ID + "." + NAME;

    private ModCreativeTab() {
    }

    public static Component title() {
        return Component.translatable(TITLE_KEY);
    }

    public static ItemStack icon() {
        return new ItemStack(ModItems.leaves(CannabisTier.NORMAL));
    }

    /** Todos los items del mod, en el orden en el que se declararon. */
    public static void appendItems(Consumer<ItemStack> output) {
        for (RegistryEntry<?> entry : ModRegistries.entriesFor(Registries.ITEM)) {
            output.accept(new ItemStack((Item) entry.get()));
        }

        // Las semillas de calidad son el mismo item con un componente encima, asi
        // que no salen solas del registro: hay que anhadirlas a mano.
        for (CannabisTier tier : CannabisTier.values()) {
            if (tier != CannabisTier.NORMAL) {
                output.accept(CannabisSeedItem.withTier(tier, 1));
            }
        }
        // Una linea de las buenas, para probar el cultivo en creativo.
        output.accept(CannabisSeedItem.of(CannabisTier.LEGENDARY,
                new Genetics(Genetics.MAX, Genetics.MAX, Genetics.MAX), 1));
    }
}
