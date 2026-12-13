package com.elthisboy.highcraft.content.item;

import net.minecraft.world.item.component.TooltipDisplay;
import java.util.function.Consumer;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.effect.CannabisEffects;
import com.elthisboy.highcraft.registry.ModItems;
import com.elthisboy.highcraft.registry.ModSounds;
import net.minecraft.world.InteractionResult;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;


/**
 * Base de todo lo que se fuma (porros, blunt, pipa).
 *
 * <p>Antes habia una clase por calidad ({@code SmokableJoint}, {@code PremiumJoint},
 * {@code PrimoJoint}, {@code Blunt}) que solo cambiaban dos numeros. Ahora la
 * calidad y la duracion son parametros del constructor, asi que anadir una calidad
 * nueva no obliga a crear clases nuevas.
 */
public class SmokeableItem extends Item {

    private final CannabisTier tier;
    private final int useTicks;

    public SmokeableItem(Properties properties, CannabisTier tier, int useTicks) {
        super(properties);
        this.tier = tier;
        this.useTicks = useTicks;
    }

    public CannabisTier tier() {
        return this.tier;
    }

    /** {@code false} para objetos reutilizables como la pipa. */
    protected boolean consumesItself() {
        return true;
    }

    /**
     * Gasta lo que haga falta para esta calada y devuelve la calidad fumada, o
     * {@code null} si no habia material. Solo se llama en el servidor.
     */
    @Nullable
    protected CannabisTier consumeMaterial(Player player, ItemStack stack) {
        return this.tier;
    }

    /** Gancho para desgaste u otros efectos tras una calada valida (solo servidor). */
    protected void afterSmoke(Player player, ItemStack stack) {
    }

    /** Que pasa cuando se intenta fumar sin material (solo servidor). */
    protected void onMissingMaterial(Player player, ItemStack stack) {
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
                                Consumer<Component> tooltip, TooltipFlag flag) {
        CannabisTooltips.quality(tooltip, this.tier);
        CannabisTooltips.duration(tooltip, this.tier.smokeDuration());
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        // La calada suena una sola vez al empezar. Antes habia un crepitar cada
        // segundo; con una grabacion real de 3 s eso se solaparia consigo mismo.
        if (!level.isClientSide()) {
            level.playSound(null, player.blockPosition(), ModSounds.LIGHTER.get(),
                    SoundSource.PLAYERS, 0.5F, 0.95F + level.getRandom().nextFloat() * 0.1F);
            level.playSound(null, player.blockPosition(), ModSounds.SMOKE_INHALE.get(),
                    SoundSource.PLAYERS, 0.7F, 0.95F + level.getRandom().nextFloat() * 0.1F);
        }
        player.startUsingItem(hand);
        return InteractionResult.CONSUME;
    }

    @Override
    public ItemUseAnimation getUseAnimation(ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return this.useTicks;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingUseDuration) {
        if (level.isClientSide()) {
            spawnSmoke(level, entity);
        }
    }

    /**
     * Gasta un filtro de la mano secundaria, si lo llevas.
     *
     * <p>Va en la otra mano a proposito: asi no hace falta una version filtrada de
     * cada porro de cada calidad, y decides en el momento si lo usas o no.
     */
    private static boolean consumeFilter(Player player) {
        ItemStack offhand = player.getOffhandItem();
        if (!offhand.is(ModItems.FILTER_TIP.get())) {
            return false;
        }
        if (!player.getAbilities().instabuild) {
            offhand.shrink(1);
        }
        return true;
    }

    private static void spawnSmoke(Level level, LivingEntity entity) {
        if (level.getRandom().nextFloat() >= 0.3F) {
            return;
        }
        Vec3 look = entity.getViewVector(1.0F);
        level.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE,
                entity.getX() + look.x * 0.5D,
                entity.getEyeY() - 0.2D,
                entity.getZ() + look.z * 0.5D,
                look.x * 0.05D, 0.01D, look.z * 0.05D);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        // El servidor manda: en el cliente no se toca ni el inventario ni los efectos.
        if (level.isClientSide() || !(entity instanceof Player player)) {
            return stack;
        }

        CannabisTier smoked = consumeMaterial(player, stack);
        if (smoked == null) {
            onMissingMaterial(player, stack);
            return stack;
        }

        boolean filtered = consumeFilter(player);
        CannabisEffects.applyHigh(player, smoked, smoked.smokeDuration(), filtered);
        level.playSound(null, player.blockPosition(), ModSounds.SMOKE_EXHALE.get(),
                SoundSource.PLAYERS, 0.6F, 0.95F + level.getRandom().nextFloat() * 0.1F);

        afterSmoke(player, stack);

        if (consumesItself() && !player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return stack;
    }
}
