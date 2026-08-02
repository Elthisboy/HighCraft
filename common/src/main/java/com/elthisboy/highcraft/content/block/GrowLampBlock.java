package com.elthisboy.highcraft.content.block;

import com.elthisboy.highcraft.content.blockentity.GrowLampBlockEntity;
import com.elthisboy.highcraft.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Lampara de cultivo: acelera el crecimiento de los cultivos que tiene cerca y
 * emite luz, asi que tambien sirve para cultivar bajo tierra.
 *
 * <p>Es el primer bloque del mod con {@code BlockEntity}. Se registra igual que
 * todo lo demas y funciona sin cambios en los dos loaders.
 */
public class GrowLampBlock extends BaseEntityBlock {

    public static final MapCodec<GrowLampBlock> CODEC = simpleCodec(GrowLampBlock::new);

    public GrowLampBlock(Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    /** {@link BaseEntityBlock} devuelve INVISIBLE por defecto; queremos verla. */
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GrowLampBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.growLamp(), GrowLampBlockEntity::serverTick);
    }
}
