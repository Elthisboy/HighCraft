package com.elthisboy.highcraft.content.market;

import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.item.CannabisSeedItem;
import com.elthisboy.highcraft.data.MarketData;
import com.elthisboy.highcraft.registry.ModItems;
import com.elthisboy.highcraft.registry.ModVillagers;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import org.jetbrains.annotations.Nullable;

/**
 * Precios de mercado del comerciante de cannabis.
 *
 * <p>Cada dia de juego la presion de cada calidad ({@link MarketIndex}) cambia, y
 * los tratos del comerciante con productos de esa calidad se encarecen en esa
 * medida: si vendes, te pide mas producto por esmeralda; si compras semillas, mas
 * esmeraldas. Se aplica con la demanda de vanilla, que es lo que ya mueve los
 * precios de los aldeanos, asi que el trato se ve normal en la ventana.
 *
 * <p>Solo encarece, nunca abarata por debajo del precio base: es lo que permite
 * la demanda vanilla, y asi el equilibrio de siempre es el mejor dia posible.
 */
public final class Market {

    /** Cada cuanto se revisan los comerciantes cargados, en ticks. */
    private static final int INTERVAL = 200;
    /** Mas de esto sin jugar no se simula dia a dia. */
    private static final int MAX_CATCH_UP_DAYS = 8;
    private static final long DAY_TICKS = 24000L;

    private static int ticker;

    private Market() {
    }

    public static void tick(MinecraftServer server) {
        if (++ticker < INTERVAL) {
            return;
        }
        ticker = 0;
        ServerLevel overworld = server.overworld();
        MarketData data = MarketData.get(overworld);
        // 26.x quito la hora del dia del nivel (ahora hay relojes): se cuentan dias de juego.
        advanceTo(data, overworld.getGameTime() / DAY_TICKS, overworld);
        for (ServerLevel level : server.getAllLevels()) {
            for (Villager villager : level.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(Villager.class), Market::isTrader)) {
                reprice(villager, data);
            }
        }
    }

    /** Pone el mercado al dia. */
    public static void advanceTo(MarketData data, long today, ServerLevel level) {
        if (data.day() == today) {
            return;
        }
        long days = data.day() < 0 ? 1 : Math.min(MAX_CATCH_UP_DAYS, Math.max(1, today - data.day()));
        for (long d = 0; d < days; d++) {
            for (CannabisTier tier : CannabisTier.values()) {
                data.setPressure(tier, MarketIndex.step(data.pressure(tier), level.getRandom()));
            }
        }
        data.setDay(today);
    }

    public static boolean isTrader(Villager villager) {
        return villager.getVillagerData().profession().is(ModVillagers.CANNABIS_TRADER.id());
    }

    /**
     * Ajusta las ofertas de un comerciante al mercado de hoy. No toca a uno que
     * este comerciando: cambiarle la oferta a mitad le quitaria los descuentos.
     *
     * @return cuantas ofertas ha cambiado
     */
    public static int reprice(Villager villager, MarketData data) {
        if (villager.isTrading()) {
            return 0;
        }
        MerchantOffers offers = villager.getOffers();
        int changed = 0;
        for (int i = 0; i < offers.size(); i++) {
            MerchantOffer offer = offers.get(i);
            CannabisTier tier = tierOf(offer);
            if (tier == null) {
                continue;
            }
            int demand = MarketIndex.demandFor(data.pressure(tier), offer.getPriceMultiplier());
            if (offer.getDemand() == demand) {
                continue;
            }
            offers.set(i, new MerchantOffer(offer.getItemCostA(), offer.getItemCostB(), offer.getResult(),
                    offer.getUses(), offer.getMaxUses(), offer.getXp(), offer.getPriceMultiplier(), demand));
            changed++;
        }
        return changed;
    }

    /** La calidad que mueve el precio de un trato: la de lo que se vende o se compra. */
    @Nullable
    public static CannabisTier tierOf(MerchantOffer offer) {
        CannabisTier tier = tierOf(offer.getResult());
        return tier != null ? tier : tierOf(offer.getItemCostA().itemStack());
    }

    @Nullable
    public static CannabisTier tierOf(ItemStack stack) {
        if (stack.is(ModItems.CANNABIS_SEED.get())) {
            return CannabisSeedItem.tierOf(stack);
        }
        Item item = stack.getItem();
        for (CannabisTier tier : CannabisTier.values()) {
            if (item == ModItems.leaves(tier) || item == ModItems.dried(tier) || item == ModItems.joint(tier)
                    || item == ModItems.edible(tier) || item == ModItems.butter(tier)
                    || item == ModItems.cookie(tier)) {
                return tier;
            }
        }
        return null;
    }
}
