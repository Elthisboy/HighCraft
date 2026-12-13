package com.elthisboy.highcraft.registry;

import com.elthisboy.highcraft.content.menu.DryingRackMenu;
import com.elthisboy.highcraft.platform.Platform;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;

/** Menus con pantalla propia. */
public final class ModMenus {

    public static final RegistryEntry<MenuType<?>> DRYING_RACK =
            ModRegistries.register(Registries.MENU, "drying_rack",
                    () -> Platform.menuType(DryingRackMenu::new));

    private ModMenus() {
    }

    @SuppressWarnings("unchecked")
    public static MenuType<DryingRackMenu> dryingRack() {
        return (MenuType<DryingRackMenu>) DRYING_RACK.get();
    }

    public static void init() {
    }
}
