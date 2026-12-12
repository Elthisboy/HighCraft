package com.elthisboy.highcraft.content.villager;

import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.registry.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.villager.VillagerTrades;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.ItemLike;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Trueques del aldeano traficante.
 *
 * <p>La lista se construye aqui, en comun. Lo unico que cambia entre loaders es
 * como se le entrega al juego: Fabric tiene {@code TradeOfferHelper} y NeoForge
 * un evento.
 *
 * <p>Las clases de trueque de vanilla ({@code VillagerTrades.ItemsForEmeralds} y
 * companhia) tienen visibilidad de paquete, asi que aqui van dos
 * implementaciones propias de {@link VillagerTrades.ItemListing}.
 */
public final class ModTrades {

    public static final int MAX_LEVEL = 5;

    private ModTrades() {
    }

    /** Trueques por nivel de profesion (1..5). */
    public static Map<Integer, List<VillagerTrades.ItemListing>> byLevel() {
        return Map.of(
                1, List.of(
                        buy(ModItems.leaves(CannabisTier.NORMAL), 12, 1, 16, 2),
                        sell(Items.EMERALD, 1, ModItems.CANNABIS_SEED.get(), 3, 12, 2)),
                2, List.of(
                        buy(ModItems.dried(CannabisTier.NORMAL), 8, 1, 16, 5),
                        sell(Items.EMERALD, 4, ModItems.DRYING_RACK.get(), 1, 6, 5)),
                3, List.of(
                        buy(ModItems.leaves(CannabisTier.PREMIUM), 6, 1, 12, 10),
                        sell(Items.EMERALD, 12, ModItems.BONG.get(), 1, 4, 10),
                        sell(Items.EMERALD, 3, ModItems.joint(CannabisTier.NORMAL), 2, 8, 10)),
                4, List.of(
                        buy(ModItems.leaves(CannabisTier.PRIMO), 4, 2, 8, 15),
                        sell(Items.EMERALD, 16, ModItems.GROW_LAMP.get(), 1, 3, 15),
                        sell(Items.EMERALD, 6, ModItems.joint(CannabisTier.PREMIUM), 1, 6, 15)),
                5, List.of(
                        buy(ModItems.leaves(CannabisTier.LEGENDARY), 2, 8, 4, 30),
                        sell(Items.EMERALD, 24, ModItems.joint(CannabisTier.PRIMO), 1, 3, 30),
                        sell(Items.EMERALD, 40, ModItems.edible(CannabisTier.LEGENDARY), 1, 2, 30))
        );
    }

    /** Todos los trueques en una sola lista (para depurar). */
    public static List<VillagerTrades.ItemListing> all() {
        List<VillagerTrades.ItemListing> all = new ArrayList<>();
        byLevel().values().forEach(all::addAll);
        return all;
    }

    /** El aldeano compra {@code count} unidades de algo a cambio de esmeraldas. */
    private static VillagerTrades.ItemListing buy(ItemLike offered, int count, int emeralds, int maxUses, int xp) {
        return new SimpleTrade(new ItemCost(offered, count), new ItemStack(Items.EMERALD, emeralds), maxUses, xp);
    }

    /** El aldeano vende algo a cambio de esmeraldas. */
    private static VillagerTrades.ItemListing sell(ItemLike currency, int price, ItemLike sold, int count,
                                                   int maxUses, int xp) {
        return new SimpleTrade(new ItemCost(currency, price), new ItemStack(sold, count), maxUses, xp);
    }

    /** Un trueque fijo: se paga {@code cost} y se recibe {@code result}. */
    private record SimpleTrade(ItemCost cost, ItemStack result, int maxUses, int xp)
            implements VillagerTrades.ItemListing {

        private static final float PRICE_MULTIPLIER = 0.05F;

        @Override
        @Nullable
        public MerchantOffer getOffer(ServerLevel level, Entity trader, RandomSource random) {
            return new MerchantOffer(this.cost, this.result.copy(), this.maxUses, this.xp, PRICE_MULTIPLIER);
        }
    }
}
