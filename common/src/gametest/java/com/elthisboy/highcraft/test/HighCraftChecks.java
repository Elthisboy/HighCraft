package com.elthisboy.highcraft.test;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.compat.Mc;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.content.block.CannabisCropBlock;
import com.elthisboy.highcraft.content.block.DryingRackBlock;
import com.elthisboy.highcraft.content.blockentity.DryingRackBlockEntity;
import com.elthisboy.highcraft.content.market.Market;
import com.elthisboy.highcraft.content.market.MarketIndex;
import com.elthisboy.highcraft.content.menu.DryingRackMenu;
import com.elthisboy.highcraft.data.MarketData;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.villager.Villager;
import com.elthisboy.highcraft.content.block.GrowLampBlock;
import com.elthisboy.highcraft.content.genetics.Genetics;
import com.elthisboy.highcraft.content.genetics.PlantSex;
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
        // Cuarto de cultivo para el fotoperiodo: lampara bajo un techo. Se monta aqui y
        // no en la comprobacion porque la luz del cielo tarda unos ticks en recalcularse.
        level.setBlock(PHOTO_LAMP.above(), Blocks.STONE.defaultBlockState(), 3);
        level.setBlock(PHOTO_LAMP, ModBlocks.GROW_LAMP.get().defaultBlockState(), 3);
    }

    /** Lampara del fotoperiodo, dos bloques encima de su planta. */
    private static final BlockPos PHOTO_LAMP = ORIGIN.offset(-2, 2, 7);

    /** Fila z = 12: vaporizador (carga, tres caladas, colocon) y te (devuelve la botella). */
    private static void vaporizerAndTeaChecks(ServerLevel level, ServerPlayer player, Reporter r) {
        BlockPos pos = ORIGIN.offset(2, 0, 12);
        level.setBlock(pos, ModBlocks.VAPORIZER.get().defaultBlockState(), 3);
        ItemStack bud = new ItemStack(com.elthisboy.highcraft.registry.ModItems.dried(CannabisTier.PREMIUM));
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        level.getBlockState(pos).useItemOn(bud, level, player, InteractionHand.MAIN_HAND, hit);
        BlockState loaded = level.getBlockState(pos);
        r.check("vaporizer loads a dried bud",
                loaded.getValue(com.elthisboy.highcraft.content.block.VaporizerBlock.CHARGE) == 2
                        && loaded.getValue(com.elthisboy.highcraft.content.block.VaporizerBlock.PUFFS_LEFT) == 3,
                loaded.toString());
        player.removeAllEffects();
        for (int i = 0; i < 3; i++) {
            com.elthisboy.highcraft.content.block.VaporizerBlock.puff(level, pos, level.getBlockState(pos), player);
        }
        r.check("three vaporizer puffs get you high and empty it",
                player.hasEffect(com.elthisboy.highcraft.registry.ModEffects.HIGH.holder())
                        && level.getBlockState(pos).getValue(
                                com.elthisboy.highcraft.content.block.VaporizerBlock.CHARGE) == 0,
                level.getBlockState(pos).toString());
        player.removeAllEffects();

        ItemStack tea = new ItemStack(com.elthisboy.highcraft.registry.ModItems.tea(CannabisTier.NORMAL));
        ItemStack left = tea.finishUsingItem(level, player);
        r.check("drinking tea gives the bottle back", left.is(net.minecraft.world.item.Items.GLASS_BOTTLE)
                || player.getAbilities().instabuild, left.toString());
    }

    /** Fila z = 10: bandeja hidroponica, semilla corriente con cepa al azar y hojas extra de la sativa. */
    private static void hydroponicsChecks(ServerLevel level, ServerPlayer player, Reporter r) {
        Block crop = ModBlocks.CANNABIS_CROP.get();
        BlockPos tray = ORIGIN.offset(2, -1, 10);
        level.setBlock(tray, ModBlocks.HYDROPONIC_TRAY.get().defaultBlockState(), 3);
        level.setBlock(tray.above(), Blocks.AIR.defaultBlockState(), 3);
        com.elthisboy.highcraft.content.block.HydroponicTrayBlock.fill(level, tray, level.getBlockState(tray));
        r.check("water bucket fills the hydroponic tray",
                level.getBlockState(tray).getValue(com.elthisboy.highcraft.content.block.HydroponicTrayBlock.FILLED), "");

        ItemStack seed = CannabisSeedItem.withTier(CannabisTier.NORMAL, 1);
        ItemStack before = player.getMainHandItem();
        player.setItemInHand(InteractionHand.MAIN_HAND, seed);
        seed.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(tray).add(0, 0.5, 0), Direction.UP, tray, false)));
        player.setItemInHand(InteractionHand.MAIN_HAND, before);
        BlockState planted = level.getBlockState(tray.above());
        r.check("seed grows in the hydroponic tray", planted.is(crop), planted.toString());

        // Muchas semillas corrientes: deben salir las tres cepas.
        java.util.Set<com.elthisboy.highcraft.content.genetics.Strain> seen = new java.util.HashSet<>();
        for (int i = 0; i < 60 && planted.is(crop); i++) {
            level.setBlock(tray.above(), Blocks.AIR.defaultBlockState(), 3);
            ItemStack plain = CannabisSeedItem.withTier(CannabisTier.NORMAL, 1);
            player.setItemInHand(InteractionHand.MAIN_HAND, plain);
            plain.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                    new BlockHitResult(Vec3.atCenterOf(tray).add(0, 0.5, 0), Direction.UP, tray, false)));
            BlockState state = level.getBlockState(tray.above());
            if (state.is(crop)) {
                seen.add(state.getValue(CannabisCropBlock.STRAIN));
            }
        }
        player.setItemInHand(InteractionHand.MAIN_HAND, before);
        r.check("plain seeds roll every strain", seen.size() == 3, seen.toString());

        // Sativa madura con rendimiento alto: al menos 4 hojas (la hibrida puede dar 3).
        BlockState sativa = CannabisCropBlock.withGenetics(crop.defaultBlockState()
                        .setValue(CropBlock.AGE, CropBlock.MAX_AGE).setValue(CannabisCropBlock.SEX,
                                com.elthisboy.highcraft.content.genetics.PlantSex.FEMALE),
                new Genetics(1, 2, 1, com.elthisboy.highcraft.content.genetics.Strain.SATIVA));
        level.setBlock(tray.above(), sativa, 3);
        int least = Integer.MAX_VALUE;
        for (int i = 0; i < 8; i++) {
            int leaves = Block.getDrops(sativa, level, tray.above(), null, null, ItemStack.EMPTY).stream()
                    .filter(s -> s.is(com.elthisboy.highcraft.registry.ModItems.leaves(CannabisTier.NORMAL)))
                    .mapToInt(ItemStack::getCount).sum();
            least = Math.min(least, leaves);
        }
        r.check("mature sativa drops an extra leaf", least >= 4, "least " + least);
        level.setBlock(tray.above(), Blocks.AIR.defaultBlockState(), 3);
    }

    /** Tags comunes (c:) que leen otros mods: semillas, cosechas y comida. */
    private static void commonTagChecks(Reporter r) {
        for (String[] pair : new String[][] {{"seeds", "cannabis_seed"}, {"crops", "premium_marijuana_leaves"},
                {"foods", "legendary_cannabis_cookie"}, {"foods", "cannabis_brownie"}}) {
            var tag = net.minecraft.tags.TagKey.create(Registries.ITEM,
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("c", pair[0]));
            boolean in = BuiltInRegistries.ITEM.getValue(com.elthisboy.highcraft.HighCraft.id(pair[1]))
                    .builtInRegistryHolder().is(tag);
            r.check("highcraft:" + pair[1] + " is in #c:" + pair[0], in, "");
        }
    }

    public static void run(MinecraftServer server, Reporter r) {
        ServerLevel level = server.overworld();
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();

        registryChecks(r);
        dataChecks(server, r);
        blockEntityChecks(level, player, r);
        seedCheck(level, player, r);
        geneticsChecks(level, player, r);
        dryingRackChecks(level, player, r);
        marketChecks(level, r);
        commonTagChecks(r);
        hydroponicsChecks(level, player, r);
        vaporizerAndTeaChecks(level, player, r);
        toleranceCheck(server, r);
        effectCheck(player, r);
    }

    private static void registryChecks(Reporter r) {
        long blocks = BuiltInRegistries.BLOCK.keySet().stream().filter(HighCraftChecks::ours).count();
        long items = BuiltInRegistries.ITEM.keySet().stream().filter(HighCraftChecks::ours).count();
        r.check("blocks registered", blocks == 9, blocks + " blocks");
        r.check("items registered", items == 40, items + " items");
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

    /** Fila z = 7: semilla con rasgos en sustrato, polen, semillas cruzadas y fotoperiodo. */
    private static void geneticsChecks(ServerLevel level, ServerPlayer player, Reporter r) {
        Block crop = ModBlocks.CANNABIS_CROP.get();

        // Semilla con rasgos sobre el sustrato abonado.
        BlockPos soil = ORIGIN.offset(8, -1, 7);
        level.setBlock(soil, ModBlocks.RICH_SOIL.get().defaultBlockState(), 3);
        level.setBlock(soil.above(), Blocks.AIR.defaultBlockState(), 3);
        Genetics traits = new Genetics(2, 0, 1);
        ItemStack seed = CannabisSeedItem.of(CannabisTier.PRIMO, traits, 1);
        ItemStack before = player.getMainHandItem();
        player.setItemInHand(InteractionHand.MAIN_HAND, seed);
        seed.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND,
                new BlockHitResult(Vec3.atCenterOf(soil).add(0, 0.5, 0), Direction.UP, soil, false)));
        player.setItemInHand(InteractionHand.MAIN_HAND, before);
        BlockState planted = level.getBlockState(soil.above());
        r.check("seed grows on rich soil", planted.is(crop), planted.toString());
        r.check("seed passes its traits to the plant", planted.is(crop)
                && CannabisCropBlock.geneticsOf(planted).equals(traits)
                && planted.getValue(CannabisCropBlock.QUALITY) == CannabisTier.PRIMO.ordinal(), planted.toString());

        // Polen: un macho en flor poliniza a la hembra de al lado.
        BlockPos female = ORIGIN.offset(3, 0, 7);
        BlockPos male = ORIGIN.offset(5, 0, 7);
        BlockState ripe = crop.defaultBlockState().setValue(CropBlock.AGE, CropBlock.MAX_AGE);
        level.setBlock(female.below(), Blocks.FARMLAND.defaultBlockState(), 3);
        level.setBlock(male.below(), Blocks.FARMLAND.defaultBlockState(), 3);
        level.setBlock(female, CannabisCropBlock.withGenetics(ripe, new Genetics(0, 0, 0)), 3);
        BlockState maleState = CannabisCropBlock.withGenetics(ripe.setValue(CannabisCropBlock.SEX, PlantSex.MALE),
                new Genetics(2, 2, 2));
        level.setBlock(male, maleState, 3);
        CannabisCropBlock.pollinate(maleState, level, male);
        BlockState pollinated = level.getBlockState(female);
        r.check("male pollinates the female next to it",
                pollinated.getValue(CannabisCropBlock.SEX) == PlantSex.POLLINATED, pollinated.toString());
        List<ItemStack> seeds = CannabisCropBlock.seedsFor(pollinated, level, female, level.getRandom());
        boolean allSeeds = seeds.size() >= 2 && seeds.stream().allMatch(s -> s.is(ModItems.CANNABIS_SEED.get()));
        r.check("pollinated female gives crossed seeds", allSeeds, seeds.size() + " seeds");
        int leaves = breakAndCount(level, female);
        r.check("pollinated female still drops leaves", leaves >= 1 + seeds.size() - 4, leaves + " items");

        // Fotoperiodo: bajo techo, con la lampara sin redstone no florece; con redstone si.
        BlockPos lamp = PHOTO_LAMP;
        BlockPos plant = lamp.below(2);
        level.setBlock(plant.below(), Blocks.FARMLAND.defaultBlockState(), 3);
        level.setBlock(plant, crop.defaultBlockState().setValue(CropBlock.AGE, CannabisCropBlock.FLOWER_AGE - 1), 3);
        CannabisCropBlock cropBlock = (CannabisCropBlock) crop;
        cropBlock.growCrops(level, plant, level.getBlockState(plant));
        int heldAge = level.getBlockState(plant).getValue(CropBlock.AGE);
        r.check("growth lamp keeps the plant vegetative", heldAge == CannabisCropBlock.FLOWER_AGE - 1,
                "age " + heldAge + ", sky " + level.getBrightness(net.minecraft.world.level.LightLayer.SKY, plant)
                        + ", lamps " + CannabisCropBlock.lampCycle(level, plant));
        level.setBlock(lamp.east(), Blocks.REDSTONE_BLOCK.defaultBlockState(), 3);
        boolean bloom = level.getBlockState(lamp).getValue(GrowLampBlock.BLOOM);
        r.check("redstone switches the lamp to bloom", bloom, level.getBlockState(lamp).toString());
        cropBlock.growCrops(level, plant, level.getBlockState(plant));
        int bloomAge = level.getBlockState(plant).getValue(CropBlock.AGE);
        r.check("bloom lamp lets the plant flower", bloomAge >= CannabisCropBlock.FLOWER_AGE, "age " + bloomAge);
    }

    /** El secadero con ventana: tendederos, producto, tolvas y mundos viejos. */
    private static void dryingRackChecks(ServerLevel level, ServerPlayer player, Reporter r) {
        BlockPos pos = ORIGIN.offset(14, 0, 0);
        level.setBlock(pos, ModBlocks.DRYING_RACK.get().defaultBlockState(), 3);
        DryingRackBlockEntity rack = DryingRackBlockEntity.get(level, pos);
        r.check("drying rack has its block entity", rack != null, pos.toShortString());
        if (rack == null) {
            return;
        }
        int moved = rack.insert(new ItemStack(ModItems.leaves(CannabisTier.NORMAL), 5));
        BlockState loaded = level.getBlockState(pos);
        r.check("drying rack takes a stack of leaves", moved == 5
                && loaded.getValue(DryingRackBlock.DRYING_STAGE) == 1, moved + " / " + loaded);
        for (int i = 0; i < 400 && rack.getItem(DryingRackBlockEntity.RACKS).isEmpty(); i++) {
            rack.dryTick(level, level.getRandom());
        }
        ItemStack dried = rack.getItem(DryingRackBlockEntity.RACKS);
        r.check("dried leaves move to the output row", dried.is(ModItems.dried(CannabisTier.NORMAL))
                && dried.getCount() == 5 && rack.getItem(0).isEmpty(), dried.toString());
        boolean hopperRules = java.util.Arrays.equals(rack.getSlotsForFace(Direction.DOWN), new int[] {4, 5, 6, 7})
                && rack.canTakeItemThroughFace(4, dried, Direction.DOWN)
                && !rack.canPlaceItemThroughFace(0, new ItemStack(Items.DIRT), Direction.UP)
                && rack.canPlaceItemThroughFace(0, new ItemStack(ModItems.leaves(CannabisTier.NORMAL)), Direction.UP);
        r.check("hoppers load leaves on top and take product below", hopperRules, "faces");

        player.openMenu(rack);
        boolean opened = player.containerMenu instanceof DryingRackMenu;
        player.closeContainer();
        r.check("drying rack opens its window", opened, String.valueOf(player.containerMenu));

        // Un secadero de antes de esta version: lo que llevaba esta solo en el estado.
        BlockPos old = pos.offset(0, 0, 2);
        level.setBlock(old, ModBlocks.DRYING_RACK.get().defaultBlockState()
                .setValue(DryingRackBlock.DRYING_STAGE, 2).setValue(DryingRackBlock.LEAF_TYPE, 2), 3);
        level.removeBlockEntity(old);
        DryingRackBlockEntity migrated = DryingRackBlockEntity.get(level, old);
        boolean kept = migrated != null && migrated.getItem(0).is(ModItems.leaves(CannabisTier.PREMIUM))
                && migrated.stage(0) == 2;
        r.check("old drying racks keep their leaves", kept, migrated == null ? "none" : migrated.getItem(0).toString());
    }

    /** Mods instalados cuya integracion no se ha activado (vacio = todas bien). */
    public static List<String> missingIntegrations(java.util.function.Predicate<String> modLoaded) {
        List<String> missing = new java.util.ArrayList<>();
        com.elthisboy.highcraft.compat.Integrations.BY_MOD.forEach((mod, integration) -> {
            if (modLoaded.test(mod) && !com.elthisboy.highcraft.compat.Integrations.isActive(integration)) {
                missing.add(mod);
            }
        });
        return missing;
    }

    /**
     * Las recetas de la olla de Farmer's Delight cargan si el mod esta y no estan
     * si no esta (sus condiciones de carga funcionan en los dos sentidos).
     */
    public static boolean farmersDelightRecipesMatch(net.minecraft.server.MinecraftServer server, boolean loaded) {
        var key = net.minecraft.resources.ResourceKey.create(Registries.RECIPE,
                com.elthisboy.highcraft.HighCraft.id("compat/farmersdelight/cannabis_butter"));
        return server.getRecipeManager().byKey(key).isPresent() == loaded;
    }

    /**
     * La receta de compatibilidad existe con el serializador esperado, o no existe
     * si {@code serializer} es null (el mod no esta y su condicion de carga la quita).
     */
    public static boolean compatRecipeIs(net.minecraft.server.MinecraftServer server, String path,
            @org.jetbrains.annotations.Nullable String serializer) {
        var key = net.minecraft.resources.ResourceKey.create(Registries.RECIPE, com.elthisboy.highcraft.HighCraft.id(path));
        var recipe = server.getRecipeManager().byKey(key);
        if (serializer == null) {
            return recipe.isEmpty();
        }
        return recipe.isPresent() && serializer.equals(String.valueOf(
                net.minecraft.core.registries.BuiltInRegistries.RECIPE_SERIALIZER.getKey(recipe.get().value().getSerializer())));
    }

    /**
     * Libro de Patchouli, leido por reflexion para no compilar contra Patchouli.
     * Devuelve el problema o null si estan las 4 categorias y las 13 entradas
     * (en 1.21.2+ no hay entrada de Create).
     */
    public static @org.jetbrains.annotations.Nullable String guideBookProblem() {
        try {
            Object registry = Class.forName("vazkii.patchouli.common.book.BookRegistry").getField("INSTANCE").get(null);
            Object book = ((java.util.Map<?, ?>) registry.getClass().getField("books").get(registry))
                    .get(com.elthisboy.highcraft.HighCraft.id("guide"));
            if (book == null) {
                return "book not registered";
            }
            Object contents = book.getClass().getMethod("getContents").invoke(book);
            boolean errored = (boolean) contents.getClass().getMethod("isErrored").invoke(contents);
            int categories = ((java.util.Map<?, ?>) contents.getClass().getField("categories").get(contents)).size();
            int entries = ((java.util.Map<?, ?>) contents.getClass().getField("entries").get(contents)).size();
            return !errored && categories == 4 && entries == 13 ? null
                    : "errored=" + errored + " categories=" + categories + " entries=" + entries;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return e.toString();
        }
    }

    /** Abre y cierra la pantalla de ajustes; devuelve el problema o null. */
    public static @org.jetbrains.annotations.Nullable String configScreenProblem(net.minecraft.client.Minecraft mc) {
        mc.setScreenAndShow(new com.elthisboy.highcraft.client.HighCraftConfigScreen(null));
        net.minecraft.client.gui.screens.Screen open = com.elthisboy.highcraft.compat.Mc.screen(mc);
        String problem = open instanceof com.elthisboy.highcraft.client.HighCraftConfigScreen screen
                && !screen.children().isEmpty() ? null : String.valueOf(open);
        mc.setScreenAndShow(null);
        return problem;
    }

    /** Sonidos del mod que el cliente no encuentra en sounds.json (vacio = todos bien). */
    public static List<String> missingSounds(net.minecraft.client.Minecraft mc) {
        List<String> missing = new java.util.ArrayList<>();
        for (var entry : com.elthisboy.highcraft.registry.ModRegistries.entriesFor(Registries.SOUND_EVENT)) {
            if (mc.getSoundManager().getSoundEvent(entry.id()) == null) {
                missing.add(entry.id().toString());
            }
        }
        return missing;
    }

    /** Abre el secadero de las pruebas con algo dentro, para la captura. */
    public static void openDryingRack(MinecraftServer server) {
        ServerLevel level = server.overworld();
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        DryingRackBlockEntity rack = DryingRackBlockEntity.get(level, ORIGIN.offset(14, 0, 0));
        if (rack == null) {
            return;
        }
        rack.insert(new ItemStack(ModItems.leaves(CannabisTier.PREMIUM), 12));
        rack.insert(new ItemStack(ModItems.leaves(CannabisTier.LEGENDARY), 4));
        rack.dryTick(level, level.getRandom());
        player.openMenu(rack);
    }

    /** El mercado encarece los tratos del comerciante segun el dia. */
    private static void marketChecks(ServerLevel level, Reporter r) {
        Villager villager = com.elthisboy.highcraft.compat.Mc.villagerType().create(level, EntitySpawnReason.COMMAND);
        if (villager == null) {
            r.check("market reprices the trader", false, "no villager");
            return;
        }
        villager.setPos(Vec3.atCenterOf(ORIGIN.offset(16, 0, 7)));
        var profession = BuiltInRegistries.VILLAGER_PROFESSION.get(ModVillagers.CANNABIS_TRADER.id()).orElseThrow();
        villager.setVillagerData(villager.getVillagerData().withProfession(profession).withLevel(5));
        level.addFreshEntity(villager);
        int offers = villager.getOffers().size();
        MarketData data = MarketData.get(level);
        double[] before = new double[CannabisTier.values().length];
        for (CannabisTier tier : CannabisTier.values()) {
            before[tier.ordinal()] = data.pressure(tier);
            data.setPressure(tier, MarketIndex.MAX);
        }
        int changed = Market.reprice(villager, data);
        boolean dearer = villager.getOffers().stream().anyMatch(o -> o.getCostA().getCount() > o.getItemCostA().count());
        r.check("market reprices the trader", offers > 0 && changed > 0 && dearer,
                offers + " offers, " + changed + " changed");
        for (CannabisTier tier : CannabisTier.values()) {
            data.setPressure(tier, before[tier.ordinal()]);
        }
        villager.discard();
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
        r.check("smoking no longer poisons", !player.hasEffect(net.minecraft.world.effect.MobEffects.POISON),
                player.getActiveEffects().size() + " effects");

        // Bong: suma dos puntos, y el colocon dura lo que dice highDuration.
        ToleranceData.get(player.level()).setTolerance(player.getUUID(), 4, player.level().getGameTime());
        player.removeAllEffects();
        CannabisEffects.applyHigh(player, CannabisTier.NORMAL, CannabisTier.NORMAL.bongDuration(), false,
                com.elthisboy.highcraft.config.HighCraftConfig.get().bongToleranceGain);
        int tolerance = ToleranceData.get(player.level()).getTolerance(player.getUUID(), player.level().getGameTime());
        var effect = player.getEffect(ModEffects.HIGH.holder());
        int expected = CannabisEffects.highDuration(CannabisTier.NORMAL.bongDuration(), 4, false,
                com.elthisboy.highcraft.config.HighCraftConfig.get());
        r.check("bong adds two tolerance points", tolerance == 6, "tolerance " + tolerance);
        r.check("tolerance shortens the high by a percentage", effect != null
                && Math.abs(effect.getDuration() - expected) <= 2, (effect == null ? "none" : effect.getDuration())
                + " vs " + expected);
        ToleranceData.get(player.level()).setTolerance(player.getUUID(), 0, player.level().getGameTime());
    }

    private static boolean ours(net.minecraft.resources.Identifier id) {
        return id.getNamespace().equals(HighCraft.MOD_ID);
    }

    private static void run(MinecraftServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }
}
