package com.elthisboy.highcraft.content;

import com.elthisboy.highcraft.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * Mantequilla de cannabis: marihuana seca cocida en un caldero con agua puesto
 * <b>al fuego</b>.
 *
 * <p>Alarga la cadena de produccion —hoja, seca, mantequilla, comida— y da un uso
 * a los calderos. Se engancha al mapa de interacciones de vanilla, que es publico
 * y funciona igual en los dos loaders.
 */
public final class ModCauldronRecipes {

    /** Mantequilla que sale por cada unidad de marihuana seca. */
    private static final int BUTTER_PER_DRIED = 2;

    private ModCauldronRecipes() {
    }

    public static void register() {
        for (CannabisTier tier : CannabisTier.values()) {
            CauldronInteraction.WATER.map().put(ModItems.dried(tier), cook(tier));
        }
    }

    private static CauldronInteraction cook(CannabisTier tier) {
        return (state, level, pos, player, hand, stack) -> {
            if (!isHeated(level, pos)) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }

            if (!level.isClientSide) {
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }

                ItemStack butter = new ItemStack(ModItems.butter(tier), BUTTER_PER_DRIED);
                if (!player.addItem(butter)) {
                    player.drop(butter, false);
                }

                LayeredCauldronBlock.lowerFillLevel(state, level, pos);
                level.playSound(null, pos, SoundEvents.BREWING_STAND_BREW, SoundSource.BLOCKS, 0.8F, 1.0F);
            }
            return ItemInteractionResult.sidedSuccess(level.isClientSide);
        };
    }

    /** El caldero tiene que estar sobre algo que caliente. */
    private static boolean isHeated(Level level, BlockPos pos) {
        BlockState below = level.getBlockState(pos.below());
        if (below.is(Blocks.FIRE) || below.is(Blocks.SOUL_FIRE)
                || below.is(Blocks.LAVA) || below.is(Blocks.MAGMA_BLOCK)) {
            return true;
        }
        return below.getBlock() instanceof CampfireBlock
                && below.getValue(BlockStateProperties.LIT);
    }

    /** Para tooltips y mensajes. */
    public static int butterPerDried() {
        return BUTTER_PER_DRIED;
    }
}
