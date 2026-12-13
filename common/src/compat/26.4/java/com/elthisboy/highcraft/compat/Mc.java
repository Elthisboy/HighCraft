package com.elthisboy.highcraft.compat;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.util.Prediction;
import net.minecraft.world.level.block.BonemealSource;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.function.Function;

/** Lo que cambia entre versiones de Minecraft 26.x. Esta copia: 26.4. */
public final class Mc {

    private Mc() {
    }

    /** Pantalla abierta, o null. */
    public static Screen screen(Minecraft mc) {
        return mc.gui.screen();
    }

    /** Imagen final del juego (capturas de los tests). */
    public static RenderTarget mainRenderTarget(Minecraft mc) {
        return mc.gameRenderer.mainRenderTarget();
    }

    /** HUD oculto con F1. */
    public static boolean hudHidden(Minecraft mc) {
        return mc.gui.hud.isHidden();
    }

    /**
     * Interaccion de un item con el caldero de agua. Desde 26.1 el registro
     * ({@code Dispatcher.put}) es privado del paquete; 26.x sale sin ofuscar, asi
     * que el nombre del campo es estable dentro de cada version.
     */
    @SuppressWarnings("unchecked")
    public static void addWaterCauldronInteraction(Item item, CauldronInteraction interaction) {
        try {
            Field items = CauldronInteraction.Dispatcher.class.getDeclaredField("items");
            items.setAccessible(true);
            ((Map<Item, CauldronInteraction>) items.get(CauldronInteractions.WATER)).put(item, interaction);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("No se pudo registrar la interaccion del caldero", e);
        }
    }

    /** Codec de bloque (desde 26.3 los bloques no tienen codec: queda sin uso). */
    public static <B extends Block> MapCodec<B> blockCodec(Function<BlockBehaviour.Properties, B> factory) {
        return MapCodec.unit(() -> null);
    }

    /** Da un item al jugador; si no cabe, lo tira a sus pies. Solo en el servidor. */
    public static void giveOrDrop(Player player, ItemStack stack) {
        if (!player.addItem(stack)) {
            player.drop(stack, false, Prediction.SERVER_ONLY);
        }
    }

    /** Bonemeal aplicado por un bloque (lampara de cultivo), como si fuera harina de hueso. */
    public static boolean tryBonemeal(BonemealableBlock growable, ServerLevel level, RandomSource random,
                                      BlockPos pos, BlockState state) {
        if (!growable.isValidBonemealTarget(level, pos, state, BonemealSource.INTERACTION)
                || !growable.isBonemealSuccess(level, random, pos, state, BonemealSource.INTERACTION)) {
            return false;
        }
        growable.performBonemeal(level, random, pos, state, BonemealSource.INTERACTION);
        return true;
    }

    /** Bloques que se rompen al empujarlos con un piston. */
    public static final PushReaction PUSH_BREAKS = PushReaction.POPPED;

    /** Probabilidad de compost de un item (antes de 26.3: tabla de ComposterBlock). */
    public static void addCompostable(Item item, float chance) {
        // Desde 26.3 va en el item (compostable).
    }

    /** Si el item sirve para el compostador. */
    public static boolean isCompostable(Item item) {
        return item.components().has(net.minecraft.core.component.DataComponents.COMPOSTABLE);
    }

    /** Desde 26.3 el compost es un componente del item: se pone al crearlo. */
    public static Item.Properties compostable(Item.Properties properties, float chance) {
        // Los niveles de vanilla: low 30 %, low_medium 50 %, medium 65 %, medium_high 85 %.
        var level = chance >= 0.75F ? ContextIntProviders.COMPOSTABLE_MEDIUM_HIGH
                : chance >= 0.6F ? ContextIntProviders.COMPOSTABLE_MEDIUM
                : chance >= 0.4F ? ContextIntProviders.COMPOSTABLE_LOW_MEDIUM
                : ContextIntProviders.COMPOSTABLE_LOW;
        return properties.compostable(level);
    }

    /** Sonido de colocar hierba (secadero, bong, pipa). */
    public static SoundEvent grassPlace() {
        return SoundEvents.GRASS.placeSound().orElseThrow().value();
    }

    /** Sonido de romper hierba. */
    public static SoundEvent grassBreak() {
        return SoundEvents.GRASS.breakSound().orElseThrow().value();
    }

    /** Sonidos de bloque: en 26.4 son claves de datos (BlockSoundSets), antes SoundType. */
    public static final class Sounds {
        public static final ResourceKey<BlockSoundSet> CROP = BlockSoundSets.CROP;
        public static final ResourceKey<BlockSoundSet> BAMBOO = BlockSoundSets.BAMBOO;
        public static final ResourceKey<BlockSoundSet> GLASS = BlockSoundSets.GLASS;
        public static final ResourceKey<BlockSoundSet> LANTERN = BlockSoundSets.LANTERN;
        public static final ResourceKey<BlockSoundSet> WOOD = BlockSoundSets.WOOD;
        public static final ResourceKey<BlockSoundSet> ROOTED_DIRT = BlockSoundSets.ROOTED_DIRT;
        public static final ResourceKey<BlockSoundSet> METAL = BlockSoundSets.METAL;
        public static final ResourceKey<BlockSoundSet> COPPER = BlockSoundSets.COPPER;

        private Sounds() {
        }
    }

    /** Tipo de entidad del aldeano (desde 26.2 las constantes estan a EntityTypes). */
    public static net.minecraft.world.entity.EntityType<net.minecraft.world.entity.npc.villager.Villager> villagerType() {
        return net.minecraft.world.entity.EntityTypes.VILLAGER;
    }

    /** Oculta o muestra la interfaz (F1). Desde 26.2 el HUD solo tiene toggle(). */
    public static void setHudHidden(Minecraft mc, boolean hidden) {
        if (mc.gui.hud.isHidden() != hidden) {
            mc.gui.hud.toggle();
        }
    }

    /** Slot que solo acepta lo que diga {@code mayPlace} (en 26.4 el slot lleva su seccion). */
    public static net.minecraft.world.inventory.Slot slot(net.minecraft.world.Container container, int index, int x, int y,
                                                          boolean result, java.util.function.Predicate<ItemStack> mayPlace) {
        return new net.minecraft.world.inventory.Slot(container, index, x, y, result ? net.minecraft.world.inventory.Slot.Section.RESULT : net.minecraft.world.inventory.Slot.Section.INPUT) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return mayPlace.test(stack);
            }
        };
    }
}
