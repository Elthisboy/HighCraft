package com.elthisboy.highcraft.compat.wthit;

import com.elthisboy.highcraft.compat.BlockInfo;
import com.elthisboy.highcraft.content.block.BongBlock;
import com.elthisboy.highcraft.content.block.CannabisCropBlock;
import com.elthisboy.highcraft.content.block.CuringBarrelBlock;
import com.elthisboy.highcraft.content.block.DryingRackBlock;
import com.elthisboy.highcraft.content.block.GrowLampBlock;
import com.elthisboy.highcraft.content.block.RollingTableBlock;
import mcp.mobius.waila.api.IBlockAccessor;
import mcp.mobius.waila.api.IBlockComponentProvider;
import mcp.mobius.waila.api.IClientRegistrar;
import mcp.mobius.waila.api.IPluginConfig;
import mcp.mobius.waila.api.ITooltip;
import mcp.mobius.waila.api.IWailaClientPlugin;

/** Lineas de WTHIT: las mismas que en Jade, sacadas de {@link BlockInfo}. */
public class HighCraftWthitClient implements IWailaClientPlugin {

    private static final IBlockComponentProvider BODY = new IBlockComponentProvider() {
        @Override
        public void appendBody(ITooltip tooltip, IBlockAccessor accessor, IPluginConfig config) {
            BlockInfo.lines(tooltip::addLine, accessor.getWorld(), accessor.getPosition(),
                    accessor.getBlockState(), accessor.getData().raw());
        }
    };

    @Override
    public void register(IClientRegistrar registrar) {
        com.elthisboy.highcraft.compat.Integrations.mark("wthit");
        for (Class<?> block : new Class<?>[] {BongBlock.class, DryingRackBlock.class, CannabisCropBlock.class,
                GrowLampBlock.class, CuringBarrelBlock.class, RollingTableBlock.class,
                com.elthisboy.highcraft.content.block.HydroponicTrayBlock.class,
                com.elthisboy.highcraft.content.block.VaporizerBlock.class}) {
            registrar.body(BODY, block);
        }
    }
}
