package com.elthisboy.highcraft.content.block;

import com.elthisboy.highcraft.compat.Mc;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.redstone.Orientation;
import com.elthisboy.highcraft.content.blockentity.GrowLampBlockEntity;
import com.elthisboy.highcraft.registry.ModBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;

/**
 * Lampara de cultivo: acelera el crecimiento de los cultivos que tiene cerca y
 * emite luz, asi que tambien sirve para cultivar bajo tierra.
 *
 * <p>Tiene dos ciclos de luz. Sin redstone es el de <b>crecimiento</b> (luz fria,
 * 18 horas): las plantas de debajo no florecen y pueden ganar rendimiento. Con
 * senhal de redstone pasa al de <b>floracion</b> (luz rosada, 12 horas) y las
 * plantas florecen. Con un temporizador de redstone se automatiza el cultivo.
 *
 * <p>Es el primer bloque del mod con {@code BlockEntity}. Se registra igual que
 * todo lo demas y funciona sin cambios en los dos loaders.
 */
public class GrowLampBlock extends BaseEntityBlock {

    public static final MapCodec<GrowLampBlock> CODEC = Mc.blockCodec(GrowLampBlock::new);

    /** Ciclo de floracion: lo enciende la redstone. */
    public static final BooleanProperty BLOOM = BooleanProperty.create("bloom");

    public GrowLampBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(BLOOM, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BLOOM);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(BLOOM,
                context.getLevel().hasNeighborSignal(context.getClickedPos()));
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block,
                                   @Nullable Orientation orientation, boolean movedByPiston) {
        if (level.isClientSide()) {
            return;
        }
        boolean powered = level.hasNeighborSignal(pos);
        if (powered != state.getValue(BLOOM)) {
            level.setBlock(pos, state.setValue(BLOOM, powered), Block.UPDATE_CLIENTS);
            level.playSound(null, pos, com.elthisboy.highcraft.registry.ModSounds.LAMP_SWITCH.get(),
                    net.minecraft.sounds.SoundSource.BLOCKS, 0.6F, powered ? 0.9F : 1.1F);
        }
    }

    // Sin @Override: 26.3 ya no tiene codec() en los bloques (ver compat.Mc)
    public MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    /**
     * El panel colgado, que ocupa la mitad de arriba del bloque. Tiene que cuadrar
     * con el modelo de {@code scripts/gen_models.py}: si alli cambia el chasis, aqui
     * tambien, o se choca con aire o se atraviesa el panel.
     */
    private static final VoxelShape SHAPE = Shapes.or(
            Block.box(1.0D, 6.5D, 1.0D, 15.0D, 12.0D, 15.0D),
            Block.box(7.0D, 12.0D, 7.0D, 9.0D, 16.0D, 9.0D));

    /** Neblina de floracion: el magenta que sale de mezclar los diodos rojos y azules. */
    private static final DustParticleOptions HAZE_BLOOM =
            new DustParticleOptions(0xD952F2, 1.5F);

    /** Neblina de crecimiento: luz fria, casi blanca. */
    private static final DustParticleOptions HAZE_GROWTH =
            new DustParticleOptions(0xA8C8FF, 1.5F);

    private static final int HAZE_PARTICLES = 2;

    /** Cuanto baja la neblina, en bloques. */
    private static final double HAZE_DROP = 3.0D;

    /** {@link BaseEntityBlock} devuelve INVISIBLE por defecto; queremos verla. */
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
                                  CollisionContext context) {
        return SHAPE;
    }

    /**
     * La neblina magenta de debajo del panel.
     *
     * <p>Minecraft no tiene luz de bloque de color: el nivel de luz es un numero
     * suelto, sin tono, asi que el resplandor de verdad siempre sera blanco. Esto es
     * lo mas cerca que se puede estar sin shaders.
     */
    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        for (int i = 0; i < HAZE_PARTICLES; i++) {
            level.addParticle(state.getValue(BLOOM) ? HAZE_BLOOM : HAZE_GROWTH,
                    pos.getX() + random.nextDouble(),
                    pos.getY() + 0.4D - random.nextDouble() * HAZE_DROP,
                    pos.getZ() + random.nextDouble(),
                    0.0D, -0.01D, 0.0D);
        }
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new GrowLampBlockEntity(pos, state);
    }

    @Override
    @Nullable
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide()) {
            return null;
        }
        return createTickerHelper(type, ModBlockEntities.growLamp(), GrowLampBlockEntity::serverTick);
    }
}
