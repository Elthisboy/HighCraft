package com.elthisboy.highcraft.fabric.compat;

import com.elthisboy.highcraft.client.HighCraftConfigScreen;
import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;

/** Boton de ajustes en Mod Menu. Opcional: sin Mod Menu este entrypoint no se usa. */
public class HighCraftModMenu implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        com.elthisboy.highcraft.compat.Integrations.mark("modmenu");
        return HighCraftConfigScreen::new;
    }
}
