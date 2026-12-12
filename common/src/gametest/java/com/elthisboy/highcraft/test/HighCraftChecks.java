package com.elthisboy.highcraft.test;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.compat.Mc;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.block.CannabisCropBlock;
import com.elthisboy.highcraft.content.blockentity.CuringBarrelBlockEntity;
import com.elthisboy.highcraft.content.blockentity.RollingTableBlockEntity;
import com.elthisboy.highcraft.content.effect.CannabisEffects;
import com.elthisboy.highcraft.content.item.CannabisSeedItem;
import com.elthisboy.highcraft.data.ToleranceData;
import com.elthisboy.highcraft.registry.ModBlocks;
import com.elthisboy.highcraft.registry.ModEffects;
import com.elthisboy.highcraft.registry.ModItems;
import com.elthisboy.highcraft.registry.ModVillagers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.ai.village.poi.PoiTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.UUID;

/**
 * Comprobaciones en el juego compartidas por el client gametest de Fabric y la
 * prueba de humo de NeoForge (solo desarrollo, nunca van en el jar publicado).
 *
 * <p>Todo corre en el hilo del servidor: coloca los bloques del mod en una fila
 * para las capturas y prueba lo que cambio al portar (claves de registro en
 * las Properties, guardado de entidades de bloque, soltar contenido al romper,
 * semillas con calidad, tolerancia guardada con codec).
 */
public final class HighCraftChecks {

    /** Recibe cada resultado: nombre, si paso y un detalle. */
    public interface Reporter {
        void check(String name, boolean ok, String detail);
    }

    /** Donde empieza la fila de bloques; el jugador mira desde z = -4. */
    public static final BlockPos ORIGIN = new BlockPos(0, 100, 0);

    private HighCraftChecks() {
    }

    /** Suelo, bloques del mod en fila y plantas en todas sus fases. */
    public static void buildScene(MinecraftServer server) {
        ServerLevel level = server.overworld();
        run(server, "fill -3 99 -3 16 99 8 minecraft:grass_block");
        run(server, "fill -3 100 -3 16 104 8 minecraft:air");
        List<Block> row = List.of(ModBlocks.DRYING_RACK.get(), ModBlocks.BONG.get(), ModBlocks.CURING_BARREL.get(),
                ModBlocks.ROLLING_TABLE.get(), ModBlocks.GROW_LAMP.get());
        for (int i = 0; i < row.size(); i++) {
            level.setBlock(ORIGIN.offset(i * 2, 0, 0), row.get(i).defaultBlockState(), 3);
        }
        // Cultivo: todas las edades, y las maduras en cada calidad.
        Block crop = ModBlocks.CANNABIS_CROP.get();
        for (int age = 0; age <= CropBlock.MAX_AGE; age++) {
            BlockPos pos = ORIGIN.offset(age, 0, 3);
            level.setBlock(pos.below(), Blocks.FARMLAND.defaultBlockState(), 3);
            level.setBlock(pos, crop.defaultBlockState().setValue(CropBlock.AGE, age), 3);
        }
        for (CannabisTier tier : CannabisTier.values()) {
            BlockPos pos = ORIGIN.offset(tier.ordinal() * 2, 0, 5);
            level.setBlock(pos.below(), Blocks.FARMLAND.defaultBlockState(), 3);
            level.setBlock(pos, crop.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE)
                    .setValue(CannabisCropBlock.QUALITY, tier.ordinal()), 3);
        }
        // Una lampara encima de una planta, como se usa de verdad.
        level.setBlock(ORIGIN.offset(10, 2, 3), ModBlocks.GROW_LAMP.get().defaultBlockState(), 3);
    }

    public static void run(MinecraftServer server, Reporter r) {
        ServerLevel level = server.overworld();
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();

        registryChecks(r);
        dataChecks(server, r);
        blockEntityChecks(level, player, r);
        seedCheck(level, player, r);
        toleranceCheck(server, r);
        effectCheck(player, r);
    }

    private static void registryChecks(Reporter r) {
        long blocks = BuiltInRegistries.BLOCK.keySet().stream().filter(HighCraftChecks::ours).count();
        long items = BuiltInRegistries.ITEM.keySet().stream().filter(HighCraftChecks::ours).count();
        r.check("blocks registered", blocks == 6, blocks + " blocks");
        r.check("items registered", items == 33, items + " items");
        // Las claves de traduccion no cambian: los idiomas existentes siguen valiendo.
        r.check("seed keeps its item name", ModItems.CANNABIS_SEED.get().getDescriptionId()
                .equals("item.highcraft.cannabis_seed"), ModItems.CANNABIS_SEED.get().getDescriptionId());
        r.check("block items use the block name", ModItems.DRYING_RACK.get().getDescriptionId()
                .equals("block.highcraft.drying_rack"), ModItems.DRYING_RACK.get().getDescriptionId());
        r.check("trader profession registered", BuiltInRegistries.VILLAGER_PROFESSION
                .containsKey(ModVillagers.CANNABIS_TRADER.id()), ModVillagers.CANNABIS_TRADER.id().toString());
        boolean poi = PoiTypes.forState(ModBlocks.DRYING_RACK.get().defaultBlockState())
                .map(h -> h.is(ModVillagers.TRADER_POI)).orElse(false);
        r.check("drying rack is the trader's workstation", poi, String.valueOf(poi));
    }

    private static void dataChecks(MinecraftServer server, Reporter r) {
        long recipes = server.getRecipeManager().getRecipes().stream()
                .filter(h -> h.id().identifier().getNamespace().equals(HighCraft.MOD_ID)).count();
        r.check("recipes loaded", recipes >= 25, recipes + " recipes");
        ResourceKey<LootTable> cropLoot = ResourceKey.create(Registries.LOOT_TABLE, HighCraft.id("blocks/cannabis_crop"));
        boolean loot = server.reloadableRegistries().getLootTable(cropLoot) != LootTable.EMPTY;
        r.check("crop loot table loaded", loot, cropLoot.identifier().toString());
        long advancements = server.getAdvancements().getAllAdvancements().stream()
                .filter(a -> a.id().getNamespace().equals(HighCraft.MOD_ID)
                        && !a.id().getPath().startsWith("recipes/")).count();
        r.check("advancements loaded", advancements == 8, advancements + " advancements");
        // Desde 26.1 los trueques son datos: un trade_set por nivel con sus trueques.
        var tradeSets = server.registryAccess().lookupOrThrow(Registries.TRADE_SET);
        long sets = tradeSets.listElementIds()
                .filter(k -> k.identifier().getNamespace().equals(HighCraft.MOD_ID)).count();
        long trades = server.registryAccess().lookupOrThrow(Registries.VILLAGER_TRADE).listElementIds()
                .filter(k -> k.identifier().getNamespace().equals(HighCraft.MOD_ID)).count();
        r.check("trader trades loaded", sets == ModVillagers.MAX_TRADE_LEVEL && trades == 13,
                sets + " trade sets, " + trades + " trades");
        boolean wild = server.registryAccess().lookupOrThrow(Registries.PLACED_FEATURE)
                .get(ResourceKey.create(Registries.PLACED_FEATURE, HighCraft.id("wild_cannabis"))).isPresent();
        r.check("wild cannabis feature loaded", wild, String.valueOf(wild));
        boolean compost = Mc.isCompostable(ModItems.leaves(CannabisTier.NORMAL))
                && Mc.isCompostable(ModItems.CANNABIS_SEED.get());
        r.check("leaves and seeds are compostable", compost, String.valueOf(compost));
    }

    private static void blockEntityChecks(ServerLevel level, ServerPlayer player, Reporter r) {
        BlockPos lamp = ORIGIN.offset(8, 0, 0);
        r.check("grow lamp has its block entity", level.getBlockEntity(lamp) != null, lamp.toShortString());

        // Mesa de liar: cargar papel y seca, guardar y volver a leer, y romperla.
        BlockPos tablePos = ORIGIN.offset(12, 0, 0);
        level.setBlock(tablePos, ModBlocks.ROLLING_TABLE.get().defaultBlockState(), 3);
        if (level.getBlockEntity(tablePos) instanceof RollingTableBlockEntity table) {
            table.insert(new ItemStack(Items.PAPER, 3), player);
            table.insert(new ItemStack(ModItems.dried(CannabisTier.PRIMO), 2), player);
            BlockEntity copy = reload(level, tablePos, table);
            boolean kept = copy instanceof RollingTableBlockEntity t && t.paper() == table.paper()
                    && t.driedOf(CannabisTier.PRIMO) == table.driedOf(CannabisTier.PRIMO) && t.paper() > 0;
            r.check("rolling table saves its contents", kept, "paper " + table.paper()
                    + ", primo " + table.driedOf(CannabisTier.PRIMO));
            int dropped = breakAndCount(level, tablePos);
            r.check("rolling table drops its contents", dropped >= 1 + table.paper(), dropped + " items");
        } else {
            r.check("rolling table has its block entity", false, "none");
        }

        // Barril de curado: lo mismo.
        BlockPos barrelPos = ORIGIN.offset(14, 0, 0);
        level.setBlock(barrelPos, ModBlocks.CURING_BARREL.get().defaultBlockState(), 3);
        if (level.getBlockEntity(barrelPos) instanceof CuringBarrelBlockEntity barrel) {
            ItemStack dried = new ItemStack(ModItems.dried(CannabisTier.PREMIUM), 4);
            boolean accepts = barrel.canAccept(dried);
            barrel.insert(dried, player);
            BlockEntity copy = reload(level, barrelPos, barrel);
            boolean kept = copy instanceof CuringBarrelBlockEntity b && b.count() == barrel.count()
                    && b.tier() == barrel.tier() && b.count() > 0;
            r.check("curing barrel saves its contents", accepts && kept,
                    "accepts " + accepts + ", " + barrel.count() + " " + barrel.tier());
            int dropped = breakAndCount(level, barrelPos);
            r.check("curing barrel drops its contents", dropped >= 1 + barrel.count(), dropped + " items");
        } else {
            r.check("curing barrel has its block entity", false, "none");
        }
    }

    /** Guarda la entidad de bloque como al cerrar el mundo y la vuelve a cargar. */
    private static BlockEntity reload(ServerLevel level, BlockPos pos, BlockEntity be) {
        var tag = be.saveWithFullMetadata(level.registryAccess());
        return BlockEntity.loadStatic(pos, level.getBlockState(pos), tag, level.registryAccess());
    }

    /** Rompe el bloque soltando su loot y cuenta los items que quedan en el suelo. */
    private static int breakAndCount(ServerLevel level, BlockPos pos) {
        AABB box = new AABB(pos).inflate(1.5);
        level.getEntitiesOfClass(ItemEntity.class, box).forEach(e -> e.discard());
        level.destroyBlock(pos, true);
        return level.getEntitiesOfClass(ItemEntity.class, box).stream()
                .mapToInt(e -> e.getItem().getCount()).sum();
    }

    private static void seedCheck(ServerLevel level, ServerPlayer player, Reporter r) {
        BlockPos farmland = ORIGIN.offset(12, -1, 5);
        level.setBlock(farmland, Blocks.FARMLAND.defaultBlockState(), 3);
        level.setBlock(farmland.above(), Blocks.AIR.defaultBlockState(), 3);
        ItemStack seed = CannabisSeedItem.withTier(CannabisTier.LEGENDARY, 1);
        ItemStack before = player.getMainHandItem();
        player.setItemInHand(InteractionHand.MAIN_HAND, seed);
        seed.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(farmland).add(0, 0.5, 0), Direction.UP, farmland, false)));
        player.setItemInHand(InteractionHand.MAIN_HAND, before);
        BlockState planted = level.getBlockState(farmland.above());
        boolean ok = planted.is(ModBlocks.CANNABIS_CROP.get())
                && planted.getValue(CannabisCropBlock.QUALITY) == CannabisTier.LEGENDARY.ordinal();
        r.check("seed plants a crop of its quality", ok, planted.toString());
    }

    private static void toleranceCheck(MinecraftServer server, Reporter r) {
        ToleranceData data = new ToleranceData();
        UUID id = UUID.randomUUID();
        data.setTolerance(id, 3, 100L);
        Tag saved = ToleranceData.CODEC.encodeStart(NbtOps.INSTANCE, data).getOrThrow();
        ToleranceData loaded = ToleranceData.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow();
        int value = loaded.getTolerance(id, 100L);
        r.check("tolerance survives a save", value == 3, value + " from " + saved);
        r.check("tolerance storage opens", ToleranceData.get(server.overworld()) != null, "overworld");
    }

    private static void effectCheck(ServerPlayer player, Reporter r) {
        CannabisEffects.applyHigh(player, CannabisTier.PREMIUM, 200, false);
        boolean high = player.hasEffect(ModEffects.HIGH.holder());
        r.check("smoking applies the high effect", high, player.getActiveEffects().size() + " effects");
    }

    private static boolean ours(net.minecraft.resources.Identifier id) {
        return id.getNamespace().equals(HighCraft.MOD_ID);
    }

    private static void run(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }
}
