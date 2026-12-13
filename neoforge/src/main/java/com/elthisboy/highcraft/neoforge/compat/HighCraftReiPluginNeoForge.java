package com.elthisboy.highcraft.neoforge.compat;

import com.elthisboy.highcraft.compat.rei.HighCraftReiPlugin;
import me.shedaniel.rei.forge.REIPluginClient;

/** REI en NeoForge busca sus plugins por esta anotacion, que solo existe en su jar de NeoForge. */
@REIPluginClient
public class HighCraftReiPluginNeoForge extends HighCraftReiPlugin {
}
