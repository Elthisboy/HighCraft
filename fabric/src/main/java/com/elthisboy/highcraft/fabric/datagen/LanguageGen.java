package com.elthisboy.highcraft.fabric.datagen;

import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.registry.ModBlocks;
import com.elthisboy.highcraft.registry.ModCreativeTab;
import com.elthisboy.highcraft.registry.ModItems;
import com.elthisboy.highcraft.registry.ModVillagers;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;

import java.util.Locale;
import java.util.concurrent.CompletableFuture;

/** Idioma base (en_us). Los demas idiomas se mantienen a mano. */
public class LanguageGen extends FabricLanguageProvider {

    public LanguageGen(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, "en_us", registries);
    }

    @Override
    public void generateTranslations(HolderLookup.Provider registries, TranslationBuilder builder) {
        builder.add(ModCreativeTab.TITLE_KEY, "HighCraft: Mental Journey");

        // ── Nombres de las calidades ─────────────────────────────────────────
        builder.add("highcraft.tier.normal", "Normal");
        builder.add("highcraft.tier.premium", "Premium");
        builder.add("highcraft.tier.primo", "Primo");
        builder.add("highcraft.tier.legendary", "Legendary");

        // ── Items por calidad ────────────────────────────────────────────────
        for (CannabisTier tier : CannabisTier.values()) {
            String prefix = displayPrefix(tier);
            builder.add(ModItems.leaves(tier), prefix + "Marijuana Leaves");
            builder.add(ModItems.dried(tier), prefix + "Dried Marijuana");
            builder.add(ModItems.joint(tier), tier == CannabisTier.NORMAL ? "Weed Joint" : prefix + "Joint");
            builder.add(ModItems.edible(tier), prefix + "Cannabis Brownie");
            builder.add(ModItems.butter(tier), prefix + "Cannabis Butter");
            builder.add(ModItems.cookie(tier), prefix + "Cannabis Cookie");
            builder.add(ModItems.tea(tier), prefix + "Cannabis Tea");
        }

        // ── Resto de items ───────────────────────────────────────────────────
        builder.add(ModItems.CANNABIS_SEED.get(), "Cannabis Seed");
        builder.add(ModItems.BLUNT.get(), "Blunt");
        builder.add(ModItems.WOOD_PIPE.get(), "Wood Pipe");
        builder.add(ModItems.FILTER_TIP.get(), "Filter Tip");

        // ── Bloques ──────────────────────────────────────────────────────────
        builder.add(ModBlocks.DRYING_RACK.get(), "Drying Rack");
        builder.add(ModBlocks.BONG.get(), "Bong");
        builder.add(ModBlocks.GROW_LAMP.get(), "Grow Lamp");
        builder.add(ModBlocks.CURING_BARREL.get(), "Curing Barrel");
        builder.add(ModBlocks.ROLLING_TABLE.get(), "Rolling Table");
        builder.add(ModBlocks.RICH_SOIL.get(), "Rich Soil");
        builder.add(ModBlocks.HYDROPONIC_TRAY.get(), "Hydroponic Tray");
        builder.add(ModBlocks.VAPORIZER.get(), "Vaporizer");
        builder.add("highcraft.jade.vaporizer.empty", "Empty: load a dried bud");
        builder.add("highcraft.jade.vaporizer.loaded", "%s, %s puffs left");
        builder.add("highcraft.strain", "Strain: %s");
        builder.add("highcraft.strain.indica", "Indica");
        builder.add("highcraft.strain.sativa", "Sativa");
        builder.add("highcraft.strain.hybrid", "Hybrid");
        builder.add("highcraft.strain.random", "random when planted");
        builder.add("highcraft.jade.tray.water", "Water: plants grow fastest here");
        builder.add("highcraft.jade.tray.dry", "No water: use a water bucket");
        builder.add("container.highcraft.drying_rack", "Drying Rack");

        // ── Genetica ─────────────────────────────────────────────────────────
        builder.add("highcraft.trait.vigor", "Vigor: %s");
        builder.add("highcraft.trait.yield", "Yield: %s");
        builder.add("highcraft.trait.potency", "Potency: %s");
        builder.add("highcraft.trait.level.0", "Low");
        builder.add("highcraft.trait.level.1", "Medium");
        builder.add("highcraft.trait.level.2", "High");
        builder.add("highcraft.sex.female", "Female");
        builder.add("highcraft.sex.pollinated", "Female (pollinated)");
        builder.add("highcraft.sex.male", "Male");
        builder.add("highcraft.jade.crop.sex", "Sex: %s");
        builder.add("highcraft.jade.crop.sex_unknown", "Sex: shows when it flowers");
        builder.add("highcraft.jade.crop.held", "Held in growth: switch the lamp to bloom with redstone");
        builder.add("highcraft.jade.lamp.growth", "Growth cycle: plants stay vegetative");
        builder.add("highcraft.jade.lamp.bloom", "Bloom cycle: plants flower");
        builder.add("highcraft.jade.lamp.hint", "A redstone signal switches it to bloom");
        builder.add("highcraft.tooltip.seed", "Plants keep this quality and these traits. The sex shows when they flower");

        // ── Efecto y aldeano ─────────────────────────────────────────────────
        builder.add("effect.highcraft.high", "High");

        // ── Subtitulos de los sonidos propios ────────────────────────────────
        builder.add("subtitles.highcraft.smoke_inhale", "Taking a drag");
        builder.add("subtitles.highcraft.pollinate", "Pollen drifts");
        builder.add("subtitles.highcraft.lamp_switch", "Grow lamp switches");
        builder.add("subtitles.highcraft.rack_hang", "Leaves hung to dry");
        builder.add("subtitles.highcraft.rack_done", "Leaves crackle dry");
        builder.add("subtitles.highcraft.lighter", "Lighter flicks");
        builder.add("subtitles.highcraft.high_onset", "The high kicks in");
        builder.add("subtitles.highcraft.comedown", "The high fades");
        builder.add("subtitles.highcraft.smoke_exhale", "Blowing out smoke");
        builder.add("subtitles.highcraft.bong_bubble", "Bong bubbling");
        builder.add("subtitles.highcraft.rolling", "Rolling a joint");
        builder.add("entity.minecraft.villager." + ModVillagers.TRADER_NAME, "Cannabis Trader");

        // ── Tooltips ─────────────────────────────────────────────────────────
        builder.add("highcraft.tooltip.quality", "Quality: %s");
        builder.add("highcraft.tooltip.duration", "High: ~%s s");
        builder.add("highcraft.tooltip.onset", "Kicks in after %s s");
        builder.add("highcraft.tooltip.leaves", "Dry it in a furnace or a drying rack");
        builder.add("highcraft.tooltip.dried", "Roll it, or load a bong or a pipe");
        builder.add("highcraft.tooltip.pipe", "Reusable: load it, smoke it, load it again");
        builder.add("highcraft.tooltip.butter", "Bake it into food, or cure it further");
        builder.add("highcraft.tooltip.filter", "Hold it in your off hand while smoking");

        // ── Bloques nuevos ───────────────────────────────────────────────────
        builder.add("block.highcraft.curing_barrel.empty", "Empty. Put dried marijuana in");
        builder.add("block.highcraft.curing_barrel.curing", "Curing... %s day(s) left (%s)");
        builder.add("block.highcraft.rolling_table.no_material", "Load some dried marijuana first");
        builder.add("block.highcraft.rolling_table.no_paper", "Needs %s more paper");
        builder.add("block.highcraft.rolling_table.rolled", "Rolled %s joints (%s)");

        // ── Mensajes de la barra de accion ───────────────────────────────────
        builder.add("highcraft.message.tolerance", "Tolerance: %s/%s");
        builder.add("highcraft.message.abuse", "Your head is not keeping up...");
        builder.add("highcraft.message.comedown", "The high wears off");
        builder.add("block.highcraft.drying_rack.drying", "Drying... (%s/%s)");
        builder.add("item.highcraft.wood_pipe.requires", "You need dried marijuana to load it");
        builder.add("item.highcraft.wood_pipe.empty", "Empty. Right-click to load it");
        builder.add("item.highcraft.wood_pipe.loaded", "Loaded: %s");

        // ── Avances ──────────────────────────────────────────────────────────
        builder.add("advancements.highcraft.root.title", "HighCraft: Mental Journey");
        builder.add("advancements.highcraft.root.description", "Get a cannabis seed");
        builder.add("advancements.highcraft.first_harvest.title", "First Harvest");
        builder.add("advancements.highcraft.first_harvest.description", "Harvest a mature cannabis plant");
        builder.add("advancements.highcraft.dried.title", "Patience");
        builder.add("advancements.highcraft.dried.description",
                "Dry your leaves in a furnace or a drying rack");
        builder.add("advancements.highcraft.first_joint.title", "Rolled Your Own");
        builder.add("advancements.highcraft.first_joint.description", "Get something you can smoke");
        builder.add("advancements.highcraft.bong.title", "Bubbles");
        builder.add("advancements.highcraft.bong.description", "Build a bong and share the moment");
        builder.add("advancements.highcraft.grow_lamp.title", "Indoor Season");
        builder.add("advancements.highcraft.grow_lamp.description",
                "Build a grow lamp and farm underground");
        builder.add("advancements.highcraft.legendary.title", "Legendary Strain");
        builder.add("advancements.highcraft.legendary.description",
                "Crossbreed your way up to legendary quality");
        builder.add("advancements.highcraft.trade.title", "Business Contact");
        builder.add("advancements.highcraft.trade.description", "Buy something from a cannabis trader");

        // ── Integracion con Jade (mod opcional) ──────────────────────────────
        // Jade exige una traduccion por cada proveedor para su pantalla de
        // ajustes, con la forma config.jade.plugin_<namespace>.<ruta>.
        // Libro de guia de Patchouli (solo se usa con Patchouli instalado).
        builder.add("highcraft.guide.name", "HighCraft Grower's Guide");
        builder.add("highcraft.guide.landing", "Everything about growing, processing and consuming in HighCraft. Pick a category to start.");
        builder.add("config.jade.plugin_highcraft.bong", "Bong");
        builder.add("config.jade.plugin_highcraft.drying_rack", "Drying Rack");
        builder.add("config.jade.plugin_highcraft.cannabis_crop", "Cannabis Crop");
        builder.add("config.jade.plugin_highcraft.curing_barrel", "Curing Barrel");
        builder.add("config.jade.plugin_highcraft.vaporizer", "Vaporizer");
        builder.add("config.jade.plugin_highcraft.hydroponic_tray", "Hydroponic Tray");
        builder.add("config.jade.plugin_highcraft.rolling_table", "Rolling Table");
        builder.add("config.jade.plugin_highcraft.grow_lamp", "Grow Lamp");

        builder.add("highcraft.jade.bong.water", "Filled with water");
        builder.add("highcraft.jade.bong.no_water", "No water");
        builder.add("highcraft.jade.bong.charge", "Loaded: %s");
        builder.add("highcraft.jade.bong.no_charge", "Not loaded");
        builder.add("highcraft.jade.rack.empty", "Empty");
        builder.add("highcraft.jade.rack.drying", "Drying %s/%s (%s)");
        builder.add("highcraft.jade.rack.ready", "Ready: %s");
        builder.add("highcraft.jade.crop.quality", "Quality: %s");
        builder.add("highcraft.jade.crop.crossbreedable", "Can still improve by crossbreeding");
        builder.add("highcraft.jade.crop.needs_greenhouse",
                "Needs a roof and a grow lamp nearby");
        builder.add("highcraft.jade.barrel.empty", "Empty");
        builder.add("highcraft.jade.barrel.contents", "%s x %s inside");
        builder.add("highcraft.jade.barrel.progress", "Curing: %s%%");
        builder.add("highcraft.jade.barrel.remaining", "%s day(s) left (about %s)");
        builder.add("highcraft.jade.barrel.ready_for", "Ready: will give %s");
        builder.add("highcraft.jade.table.empty", "Nothing loaded");
        builder.add("highcraft.jade.table.paper", "Paper: %s");
        builder.add("highcraft.jade.table.dried", "Dried marijuana: %s");
        builder.add("highcraft.jade.table.result", "Would roll %s joints (%s)");
        builder.add("highcraft.jade.table.missing_paper", "Needs %s more paper");

        // ── Explicaciones en JEI y EMI ───────────────────────────────────────
        // JEI toma el titulo de getTitle(); EMI lo saca de su propia clave.
        builder.add("highcraft.jei.process", "HighCraft: Processing");
        builder.add("emi.category.highcraft.process", "HighCraft: Processing");
        builder.add("highcraft.process.drying",
                "Right-click the rack with leaves. Slow but needs no fuel. In the sun it dries "
                        + "fast but may lose quality; in the shade it is slower and keeps it.");
        builder.add("highcraft.process.curing",
                "Right-click the barrel with dried marijuana and wait a couple of in-game days. "
                        + "Caps at Primo: legendary only comes from crossbreeding.");
        builder.add("highcraft.process.crossbreed",
                "A ripe plant next to another ripe plant of equal or better quality slowly "
                        + "improves on its own. Primo and Legendary need an indoor grow: "
                        + "no open sky above, and a grow lamp within range.");
        builder.add("highcraft.process.butter",
                "Right-click a water cauldron placed over fire with dried marijuana.");
        builder.add("highcraft.process.rolling",
                "Load paper and dried marijuana, then right-click empty-handed. Mixing qualities "
                        + "gives the average. Sneak + right-click takes everything back.");
        builder.add("highcraft.process.bong",
                "Place it, fill it with a water bucket, load it with dried marijuana of any "
                        + "quality, then right-click empty-handed. Everyone within a few blocks "
                        + "gets high at once.");
        builder.add("highcraft.process.filter",
                "Hold it in your off hand while smoking. It is consumed, the high is 25% shorter "
                        + "and the downsides are halved.");
        builder.add("highcraft.jade.rack.sunny", "In direct sun: fast, but risks quality");
        builder.add("highcraft.jade.rack.shaded", "In the shade: slow, keeps quality");
    }

    /** "", "Premium ", "Primo ", "Legendary ". */
    private static String displayPrefix(CannabisTier tier) {
        if (tier == CannabisTier.NORMAL) {
            return "";
        }
        String name = tier.name().toLowerCase(Locale.ROOT);
        return Character.toUpperCase(name.charAt(0)) + name.substring(1) + " ";
    }
}
