package com.elthisboy.highcraft.compat.jade;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.content.block.BongBlock;
import com.elthisboy.highcraft.content.block.CannabisCropBlock;
import com.elthisboy.highcraft.content.block.CuringBarrelBlock;
import com.elthisboy.highcraft.content.block.DryingRackBlock;
import com.elthisboy.highcraft.content.block.GrowLampBlock;
import com.elthisboy.highcraft.content.block.RollingTableBlock;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

/**
 * Integracion con <a href="https://modrinth.com/mod/jade">Jade</a>: ensena el
 * estado de los bloques del mod al mirarlos.
 *
 * <p>Jade es <b>opcional</b>. Esta clase solo la carga el propio Jade —por la
 * anotacion en NeoForge y por el entrypoint {@code jade} de {@code fabric.mod.json}
 * en Fabric—, asi que si no esta instalado nunca se toca.
 *
 * <p>El bong, el secadero y el cultivo se leen del blockstate. El barril y la
 * mesa guardan lo suyo en el block entity, que el cliente no conoce, asi que
 * ademas registran un proveedor de datos de servidor.
 */
@WailaPlugin(HighCraft.MOD_ID)
public class HighCraftJadePlugin implements IWailaPlugin {

    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(CuringBarrelProvider.Data.INSTANCE, CuringBarrelBlock.class);
        registration.registerBlockDataProvider(RollingTableProvider.Data.INSTANCE, RollingTableBlock.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        com.elthisboy.highcraft.compat.Integrations.mark("jade");
        // Nada de addConfig: registerBlockComponent ya da de alta el uid como
        // clave de configuracion, y hacerlo dos veces revienta con
        // "Duplicate config key".
        registration.registerBlockComponent(BongProvider.INSTANCE, BongBlock.class);
        registration.registerBlockComponent(DryingRackProvider.INSTANCE, DryingRackBlock.class);
        registration.registerBlockComponent(CannabisCropProvider.INSTANCE, CannabisCropBlock.class);
        registration.registerBlockComponent(CuringBarrelProvider.INSTANCE, CuringBarrelBlock.class);
        registration.registerBlockComponent(RollingTableProvider.INSTANCE, RollingTableBlock.class);
        registration.registerBlockComponent(GrowLampProvider.INSTANCE, GrowLampBlock.class);
        registration.registerBlockComponent(VaporizerProvider.INSTANCE,
                com.elthisboy.highcraft.content.block.VaporizerBlock.class);
        registration.registerBlockComponent(HydroponicTrayProvider.INSTANCE,
                com.elthisboy.highcraft.content.block.HydroponicTrayBlock.class);
    }
}
