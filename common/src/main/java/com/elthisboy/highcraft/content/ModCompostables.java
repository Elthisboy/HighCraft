package com.elthisboy.highcraft.content;

import com.elthisboy.highcraft.compat.Mc;
import com.elthisboy.highcraft.registry.ModItems;
import net.minecraft.world.level.ItemLike;

/**
 * Lo que se puede echar a la compostera.
 *
 * <p>Es una tabla estatica de vanilla, asi que vale igual en los dos loaders. Lo
 * unico que cambia es <em>cuando</em> se rellena: tiene que ser despues de
 * registrar los items y en el hilo principal, porque el mapa no es concurrente.
 */
public final class ModCompostables {

    /** Probabilidad base de que suba un nivel el compost. */
    private static final float LEAVES_CHANCE = 0.30F;
    private static final float DRIED_CHANCE = 0.50F;
    private static final float SEED_CHANCE = 0.30F;

    /** Las calidades mejores compostan un poco mejor. */
    private static final float PER_TIER_BONUS = 0.05F;

    private ModCompostables() {
    }

    public static void register() {
        for (CannabisTier tier : CannabisTier.values()) {
            float bonus = tier.ordinal() * PER_TIER_BONUS;
            add(ModItems.leaves(tier), LEAVES_CHANCE + bonus);
            add(ModItems.dried(tier), DRIED_CHANCE + bonus);
        }
        add(ModItems.CANNABIS_SEED.get(), SEED_CHANCE);
    }

    private static void add(ItemLike item, float chance) {
        Mc.addCompostable(item.asItem(), Math.min(chance, 1.0F));
    }

    /** Probabilidad de las hojas de una calidad. */
    public static float leavesChance(CannabisTier tier) {
        return Math.min(LEAVES_CHANCE + tier.ordinal() * PER_TIER_BONUS, 1.0F);
    }

    /** Probabilidad de la marihuana seca de una calidad. */
    public static float driedChance(CannabisTier tier) {
        return Math.min(DRIED_CHANCE + tier.ordinal() * PER_TIER_BONUS, 1.0F);
    }

    /** Probabilidad de la semilla. */
    public static float seedChance() {
        return SEED_CHANCE;
    }
}
