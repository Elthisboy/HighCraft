package com.elthisboy.highcraft.compat.wthit;

import com.elthisboy.highcraft.compat.BlockInfo;
import com.elthisboy.highcraft.content.blockentity.CuringBarrelBlockEntity;
import com.elthisboy.highcraft.content.blockentity.RollingTableBlockEntity;
import mcp.mobius.waila.api.ICommonRegistrar;
import mcp.mobius.waila.api.IDataProvider;
import mcp.mobius.waila.api.IWailaCommonPlugin;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * Parte de servidor de la integracion con WTHIT: manda al cliente lo que guardan
 * el barril y la mesa de liar. Opcional; se declara en {@code waila_plugins.json}.
 */
public class HighCraftWthitCommon implements IWailaCommonPlugin {

    private static final IDataProvider<BlockEntity> DATA =
            (data, accessor, config) -> BlockInfo.serverData(data.raw(), accessor.getTarget());

    @Override
    public void register(ICommonRegistrar registrar) {
        registrar.blockData(DATA, CuringBarrelBlockEntity.class);
        registrar.blockData(DATA, RollingTableBlockEntity.class);
    }
}
