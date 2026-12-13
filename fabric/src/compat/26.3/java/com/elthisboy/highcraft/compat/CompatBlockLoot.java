package com.elthisboy.highcraft.compat;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootSubProvider;
import net.minecraft.advancements.predicates.StatePropertiesPredicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchBlock;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

/** Loot de bloques con los helpers que cambian en la version 26.3. */
public abstract class CompatBlockLoot extends FabricBlockLootSubProvider {

    protected CompatBlockLoot(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    /** Requisitos de estado del bloque (el paquete de la clase cambia entre versiones). */
    protected interface Props extends Consumer<StatePropertiesPredicate.Builder> {
    }

    /** Condicion: el bloque roto es este y sus propiedades cumplen {@code properties}. */
    protected LootItemCondition.Builder blockState(Block block, Consumer<StatePropertiesPredicate.Builder> properties) {
        StatePropertiesPredicate.Builder predicate = StatePropertiesPredicate.Builder.properties();
        properties.accept(predicate);
        return MatchBlock.blockMatches(this.blocks, block, predicate);
    }

    /** Cantidad al azar entre min y max (ambos incluidos). */
    protected static LootItemFunction.Builder countBetween(int min, int max) {
        return SetItemCountFunction.setCount(ContextIntProviders.between(min, max));
    }
}
