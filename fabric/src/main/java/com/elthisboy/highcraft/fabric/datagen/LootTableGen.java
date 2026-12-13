package com.elthisboy.highcraft.fabric.datagen;

import com.elthisboy.highcraft.compat.CompatBlockLoot;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.genetics.Genetics;
import com.elthisboy.highcraft.content.genetics.PlantSex;
import com.elthisboy.highcraft.content.block.CannabisCropBlock;
import com.elthisboy.highcraft.registry.ModBlocks;
import com.elthisboy.highcraft.registry.ModComponents;
import com.elthisboy.highcraft.registry.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;

import java.util.concurrent.CompletableFuture;

/**
 * Loot del cultivo y de los bloques.
 *
 * <p>Lo que sueltas depende de la calidad <em>de la planta</em>, no del azar puro
 * como antes: una planta cruzada hasta primo suelta hojas primo. Se deja una
 * probabilidad pequenha de mutacion hacia arriba para que siga habiendo sorpresas.
 */
public class LootTableGen extends CompatBlockLoot {

    /** Probabilidad de que una planta suelte ademas hojas de la calidad siguiente. */
    private static final float MUTATION_CHANCE = 0.08F;

    public LootTableGen(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generate() {
        Block crop = ModBlocks.CANNABIS_CROP.get();
        LootTable.Builder cropDrops = LootTable.lootTable();

        // Solo hojas: las semillas (con su genetica cruzada) las pone CannabisCropBlock.getDrops.
        for (CannabisTier tier : CannabisTier.values()) {
            for (int yield = Genetics.MIN; yield <= Genetics.MAX; yield++) {
                // Hembra sin polen: la cosecha buena. Polinizada: menos hojas. Macho: casi nada.
                // Rendimiento medio = lo de antes de la genetica (1-3) mas uno, que es el
                // premio por separar los machos; el alto da dos mas.
                leaves(cropDrops, crop, tier, PlantSex.FEMALE, yield, 1 + yield, 3 + yield);
                leaves(cropDrops, crop, tier, PlantSex.POLLINATED, yield, Math.max(1, yield), 2 + yield);
            }
            leaves(cropDrops, crop, tier, PlantSex.MALE, -1, 0, 1);
            if (!tier.isMax()) {
                for (int potency = Genetics.MIN; potency <= Genetics.MAX; potency++) {
                    int p = potency;
                    cropDrops.withPool(LootPool.lootPool()
                            .when(ripeWith(crop, tier, s -> s.hasProperty(CannabisCropBlock.POTENCY, p)))
                            .when(InvertedLootItemCondition.invert(ripeWith(crop, tier,
                                    s -> s.hasProperty(CannabisCropBlock.SEX, PlantSex.MALE))))
                            .when(LootItemRandomChanceCondition.randomChance(Genetics.mutationLeafChance(potency)))
                            .add(LootItem.lootTableItem(ModItems.leaves(tier.next()))));
                }
            }
        }

        add(crop, cropDrops);

        dropSelf(ModBlocks.DRYING_RACK.get());
        dropSelf(ModBlocks.BONG.get());
        dropSelf(ModBlocks.GROW_LAMP.get());
        dropSelf(ModBlocks.CURING_BARREL.get());
        dropSelf(ModBlocks.ROLLING_TABLE.get());
        dropSelf(ModBlocks.RICH_SOIL.get());
        dropSelf(ModBlocks.HYDROPONIC_TRAY.get());
        dropSelf(ModBlocks.VAPORIZER.get());
    }

    /** Una tanda de hojas para una calidad, un sexo y un rendimiento (-1: cualquiera). */
    private void leaves(LootTable.Builder table, Block crop, CannabisTier tier, PlantSex sex, int yield,
                        int min, int max) {
        table.withPool(LootPool.lootPool()
                .when(ripeWith(crop, tier, s -> {
                    s.hasProperty(CannabisCropBlock.SEX, sex);
                    if (yield >= 0) {
                        s.hasProperty(CannabisCropBlock.YIELD, yield);
                    }
                }))
                .add(LootItem.lootTableItem(ModItems.leaves(tier))
                        .apply(countBetween(min, max))));
    }

    /** Planta madura de una calidad, mas lo que pida {@code extra}. */
    private LootItemCondition.Builder ripeWith(Block crop, CannabisTier tier, Props extra) {
        return blockState(crop, props -> {
            props.hasProperty(CropBlock.AGE, CropBlock.MAX_AGE)
                    .hasProperty(CannabisCropBlock.QUALITY, tier.ordinal());
            extra.accept(props);
        });
    }

    /** Planta madura, de cualquier calidad. */
    private LootItemCondition.Builder ripe(Block crop) {
        return blockState(crop, p -> p.hasProperty(CropBlock.AGE, CropBlock.MAX_AGE));
    }

    /** Planta madura y de una calidad concreta. */
    private LootItemCondition.Builder ripeWithQuality(Block crop, CannabisTier tier) {
        return blockState(crop, p -> p
                .hasProperty(CropBlock.AGE, CropBlock.MAX_AGE)
                .hasProperty(CannabisCropBlock.QUALITY, tier.ordinal()));
    }

}
