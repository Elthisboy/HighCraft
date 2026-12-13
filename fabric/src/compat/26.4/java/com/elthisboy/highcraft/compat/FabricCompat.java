package com.elthisboy.highcraft.compat;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import com.google.common.collect.ImmutableSet;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.ai.village.poi.PoiType;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;

import java.lang.reflect.Field;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

/** Lo que cambia en Fabric API entre versiones de 26.x. Esta copia: 26.4. */
public final class FabricCompat {

    private FabricCompat() {
    }

    /** Capa del HUD al final de la lista. */
    public static void addHud(Identifier id, Consumer<GuiGraphicsExtractor> draw) {
        HudElementRegistry.addLast(id, gfx -> draw.accept(gfx));
    }

    /**
     * Punto de interes (puesto de trabajo de aldeano). Hay que registrar el tipo y
     * ademas rellenar el mapa privado de vanilla de estado de bloque a tipo.
     */
    public static void registerPoi(Identifier id, int maxTickets, int validRange, Block block) {
        // Fabric API 26.4 ya no trae PoiHelper: se hace lo mismo que PoiTypes.register.
        Set<BlockState> states = ImmutableSet.copyOf(block.getStateDefinition().getPossibleStates());
        Holder<PoiType> holder = Registry.registerForHolder(BuiltInRegistries.POINT_OF_INTEREST_TYPE,
                ResourceKey.create(Registries.POINT_OF_INTEREST_TYPE, id), new PoiType(states, maxTickets, validRange));
        try {
            Field field = PoiTypes.class.getDeclaredField("TYPE_BY_STATE");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            Map<BlockState, Holder<PoiType>> byState = (Map<BlockState, Holder<PoiType>>) field.get(null);
            states.forEach(state -> byState.put(state, holder));
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("No se pudo registrar el punto de interes " + id, e);
        }
    }

    /** Pantalla del secadero. En 26.4 las pantallas de menu son un registro de cliente. */
    public static void registerDryingRackScreen() {
        Registry.register(net.minecraft.client.core.registries.BuiltInClientRegistries.MENU_SCREEN,
                com.elthisboy.highcraft.HighCraft.id("drying_rack"),
                (net.minecraft.client.gui.screens.MenuScreens.ScreenConstructor<com.elthisboy.highcraft.content.menu.DryingRackMenu,
                        com.elthisboy.highcraft.client.DryingRackScreen>) com.elthisboy.highcraft.client.DryingRackScreen::new);
    }
}
