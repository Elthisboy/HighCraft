package com.elthisboy.highcraft.fabric.datagen;

import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.block.CannabisCropBlock;
import com.elthisboy.highcraft.registry.ModBlocks;
import com.elthisboy.highcraft.registry.ModComponents;
import com.elthisboy.highcraft.registry.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.entries.LootPoolSingletonContainer;
import net.minecraft.world.level.storage.loot.functions.SetComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

import java.util.concurrent.CompletableFuture;

/**
 * Loot del cultivo y de los bloques.
 *
 * <p>Lo que sueltas depende de la calidad <em>de la planta</em>, no del azar puro
 * como antes: una planta cruzada hasta primo suelta hojas primo. Se deja una
 * probabilidad pequenha de mutacion hacia arriba para que siga habiendo sorpresas.
 */
public class LootTableGen extends FabricBlockLootTableProvider {

    /** Probabilidad de que una planta suelte ademas hojas de la calidad siguiente. */
    private static final float MUTATION_CHANCE = 0.08F;

    public LootTableGen(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void generate() {
        Block crop = ModBlocks.CANNABIS_CROP.get();
        LootTable.Builder cropDrops = LootTable.lootTable();

        // Si la rompes antes de tiempo recuperas una semilla corriente: pierdes la
        // linea genetica, que es el castigo por cosechar en verde.
        cropDrops.withPool(LootPool.lootPool()
                .setRolls(ConstantValue.exactly(1))
                .when(InvertedLootItemCondition.invert(ripe(crop)))
                .add(LootItem.lootTableItem(ModItems.CANNABIS_SEED.get())));

        for (CannabisTier tier : CannabisTier.values()) {
            LootItemCondition.Builder ripe = ripeWithQuality(crop, tier);

            cropDrops.withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .when(ripe)
                    .add(LootItem.lootTableItem(ModItems.leaves(tier))
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))));

            // Las semillas heredan la calidad de la planta: es lo que hace que
            // cruzar plantas sirva de algo mas alla de la cosecha actual.
            cropDrops.withPool(LootPool.lootPool()
                    .setRolls(ConstantValue.exactly(1))
                    .when(ripe)
                    .add(seedOfQuality(tier)
                            .apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F)))));

            if (!tier.isMax()) {
                cropDrops.withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1))
                        .when(ripe)
                        .when(LootItemRandomChanceCondition.randomChance(MUTATION_CHANCE))
                        .add(LootItem.lootTableItem(ModItems.leaves(tier.next()))));
            }
        }

        add(crop, cropDrops);

        dropSelf(ModBlocks.DRYING_RACK.get());
        dropSelf(ModBlocks.BONG.get());
        dropSelf(ModBlocks.GROW_LAMP.get());
        dropSelf(ModBlocks.CURING_BARREL.get());
        dropSelf(ModBlocks.ROLLING_TABLE.get());
    }

    /** Planta madura, de cualquier calidad. */
    private static LootItemCondition.Builder ripe(Block crop) {
        return LootItemBlockStatePropertyCondition.hasBlockStateProperties(crop)
                .setProperties(StatePropertiesPredicate.Builder.properties()
                        .hasProperty(CropBlock.AGE, CropBlock.MAX_AGE));
    }

    /** Planta madura y de una calidad concreta. */
    private static LootItemCondition.Builder ripeWithQuality(Block crop, CannabisTier tier) {
        return LootItemBlockStatePropertyCondition.hasBlockStateProperties(crop)
                .setProperties(StatePropertiesPredicate.Builder.properties()
                        .hasProperty(CropBlock.AGE, CropBlock.MAX_AGE)
                        .hasProperty(CannabisCropBlock.QUALITY, tier.ordinal()));
    }

    /**
     * Semilla con la calidad marcada encima. La calidad normal no lleva
     * componente, para que sea la misma semilla que da la receta de crafteo.
     */
    private static LootPoolSingletonContainer.Builder<?> seedOfQuality(CannabisTier tier) {
        LootPoolSingletonContainer.Builder<?> seed = LootItem.lootTableItem(ModItems.CANNABIS_SEED.get());
        if (tier == CannabisTier.NORMAL) {
            return seed;
        }
        return seed.apply(SetComponentsFunction.setComponent(ModComponents.seedTier(), tier.ordinal()));
    }
}
