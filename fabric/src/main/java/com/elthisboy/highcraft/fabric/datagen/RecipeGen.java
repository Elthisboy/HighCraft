package com.elthisboy.highcraft.fabric.datagen;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.content.CannabisTier;
import com.elthisboy.highcraft.registry.ModItems;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.concurrent.CompletableFuture;

/** Todas las recetas del mod. Las variantes por calidad salen de un bucle. */
public class RecipeGen extends FabricRecipeProvider {

    private static final int SMELT_TIME = 200;

    public RecipeGen(FabricDataOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void buildRecipes(RecipeOutput output) {
        new Recipes(output).buildRecipes();
    }

    @Override
    public String getName() {
        return "HighCraft recipes";
    }

    /** Misma forma que el proveedor de 1.21.11, para compartir el cuerpo de las recetas. */
    private static final class Recipes {

        private final RecipeOutput output;

        private Recipes(RecipeOutput output) {
            this.output = output;
        }

        private static ShapedRecipeBuilder shaped(RecipeCategory category, ItemLike result) {
            return ShapedRecipeBuilder.shaped(category, result);
        }

        private static ShapedRecipeBuilder shaped(RecipeCategory category, ItemLike result, int count) {
            return ShapedRecipeBuilder.shaped(category, result, count);
        }

        private static ShapelessRecipeBuilder shapeless(RecipeCategory category, ItemLike result) {
            return ShapelessRecipeBuilder.shapeless(category, result);
        }

        private static ShapelessRecipeBuilder shapeless(RecipeCategory category, ItemLike result, int count) {
            return ShapelessRecipeBuilder.shapeless(category, result, count);
        }

        private static Ingredient tag(TagKey<Item> tag) {
            return Ingredient.of(tag);
        }

        void buildRecipes() {
            generalRecipes();

            for (CannabisTier tier : CannabisTier.values()) {
                tierRecipes(tier);
            }
        }

        // ── Lo que no depende de la calidad ──────────────────────────────────────

        private void generalRecipes() {
            // Semilla de cannabis: semillas de trigo rodeadas de harina de hueso.
            shaped(RecipeCategory.MISC, ModItems.CANNABIS_SEED.get())
                    .define('S', Items.WHEAT_SEEDS)
                    .define('B', Items.BONE_MEAL)
                    .pattern(" B ")
                    .pattern("BSB")
                    .pattern(" B ")
                    .unlockedBy(getHasName(Items.WHEAT_SEEDS), has(Items.WHEAT_SEEDS))
                    .save(output);

            // Blunt: liado con hoja de bambu en vez de papel.
            shaped(RecipeCategory.MISC, ModItems.BLUNT.get(), 2)
                    .define('B', Items.BAMBOO)
                    .define('W', ModItems.dried(CannabisTier.NORMAL))
                    .pattern("BBB")
                    .pattern("WWW")
                    .pattern("BBB")
                    .unlockedBy(getHasName(ModItems.dried(CannabisTier.NORMAL)),
                            has(ModItems.dried(CannabisTier.NORMAL)))
                    .save(output);

            shaped(RecipeCategory.MISC, ModItems.WOOD_PIPE.get())
                    .define('B', Items.BOWL)
                    .define('S', Items.STICK)
                    .pattern("  S")
                    .pattern(" S ")
                    .pattern("B  ")
                    .unlockedBy(getHasName(Items.BOWL), has(Items.BOWL))
                    .save(output);

            shaped(RecipeCategory.MISC, ModItems.DRYING_RACK.get())
                    .define('S', Items.STICK)
                    .define('B', Items.BAMBOO)
                    .pattern("SSS")
                    .pattern("B B")
                    .pattern("S S")
                    .unlockedBy(getHasName(Items.BAMBOO), has(Items.BAMBOO))
                    .save(output);

            shaped(RecipeCategory.MISC, ModItems.BONG.get())
                    .define('G', Items.GLASS)
                    .define('B', Items.BAMBOO)
                    .pattern(" G ")
                    .pattern("GBG")
                    .pattern("GGG")
                    .unlockedBy(getHasName(Items.GLASS), has(Items.GLASS))
                    .save(output);

            // Lampara de cultivo: hierro, cristal y piedra luminosa.
            shaped(RecipeCategory.MISC, ModItems.GROW_LAMP.get())
                    .define('I', Items.IRON_INGOT)
                    .define('G', Items.GLASS)
                    .define('L', Items.GLOWSTONE)
                    .pattern("III")
                    .pattern("GLG")
                    .pattern("III")
                    .unlockedBy(getHasName(Items.GLOWSTONE), has(Items.GLOWSTONE))
                    .save(output);

            // Barril de curado: duelas de madera con aros de hierro.
            shaped(RecipeCategory.MISC, ModItems.CURING_BARREL.get())
                    .define('P', tag(ItemTags.PLANKS))
                    .define('I', Items.IRON_INGOT)
                    .pattern("PIP")
                    .pattern("P P")
                    .pattern("PIP")
                    .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                    .save(output);

            // Mesa de liar: tablero con fieltro sobre patas.
            shaped(RecipeCategory.MISC, ModItems.ROLLING_TABLE.get())
                    .define('W', Items.GREEN_WOOL)
                    .define('C', Items.CRAFTING_TABLE)
                    .define('P', Items.PAPER)
                    .define('S', Items.STICK)
                    .pattern(" W ")
                    .pattern("PCP")
                    .pattern("S S")
                    .unlockedBy(getHasName(Items.CRAFTING_TABLE), has(Items.CRAFTING_TABLE))
                    .save(output);

            // Filtros: papel y un poco de cuerda.
            shapeless(RecipeCategory.MISC, ModItems.FILTER_TIP.get(), 4)
                    .requires(Items.PAPER)
                    .requires(Items.PAPER)
                    .requires(Items.STRING)
                    .unlockedBy(getHasName(Items.PAPER), has(Items.PAPER))
                    .save(output);

            // Sustrato abonado: tierra con harina de hueso y hojas compostadas.
            shapeless(RecipeCategory.BUILDING_BLOCKS, ModItems.RICH_SOIL.get(), 4)
                    .requires(Items.DIRT, 4)
                    .requires(Items.BONE_MEAL, 2)
                    .requires(ModItems.leaves(CannabisTier.NORMAL))
                    .unlockedBy(getHasName(Items.BONE_MEAL), has(Items.BONE_MEAL))
                    .save(output);

            // Vaporizador: camara de cristal sobre una base de cobre con resistencia.
            shaped(RecipeCategory.MISC, ModItems.VAPORIZER.get())
                    .pattern(" G ")
                    .pattern("CRC")
                    .pattern("CCC")
                    .define('G', Items.GLASS)
                    .define('C', Items.COPPER_INGOT)
                    .define('R', Items.REDSTONE)
                    .unlockedBy(getHasName(Items.COPPER_INGOT), has(Items.COPPER_INGOT))
                    .save(output);

            // Bandeja hidroponica: una cubeta de hierro sobre piedra lisa.
            shaped(RecipeCategory.BUILDING_BLOCKS, ModItems.HYDROPONIC_TRAY.get())
                    .pattern("I I")
                    .pattern("SSS")
                    .define('I', Items.IRON_INGOT)
                    .define('S', Items.SMOOTH_STONE_SLAB)
                    .unlockedBy(getHasName(Items.IRON_INGOT), has(Items.IRON_INGOT))
                    .save(output);
        }

        // ── Una tanda por cada calidad ───────────────────────────────────────────

        private void tierRecipes(CannabisTier tier) {
            // Secar hojas en el horno (la alternativa lenta es el secadero).
            SimpleCookingRecipeBuilder.smelting(
                            Ingredient.of(ModItems.leaves(tier)),
                            RecipeCategory.MISC,
                            ModItems.dried(tier),
                            tier.smeltExperience(),
                            SMELT_TIME)
                    .unlockedBy(getHasName(ModItems.leaves(tier)), has(ModItems.leaves(tier)))
                    .save(output, HighCraft.id(tier.id("dried_marijuana") + "_from_smelting").toString());

            shaped(RecipeCategory.MISC, ModItems.joint(tier), 2)
                    .define('P', Items.PAPER)
                    .define('W', ModItems.dried(tier))
                    .pattern("PPP")
                    .pattern("WWW")
                    .pattern("PPP")
                    .unlockedBy(getHasName(ModItems.dried(tier)), has(ModItems.dried(tier)))
                    .save(output);

            // La comida ya no sale de la seca directamente: pasa por la mantequilla,
            // que se cocina en un caldero al fuego. Cadena mas larga y con un paso
            // que no es de mesa de crafteo.
            shapeless(RecipeCategory.FOOD, ModItems.edible(tier))
                    .requires(Items.COOKIE)
                    .requires(ModItems.butter(tier))
                    .unlockedBy(getHasName(ModItems.butter(tier)), has(ModItems.butter(tier)))
                    .save(output);

            // Te: cogollo seco en agua; el cubo vuelve vacio.
            shapeless(RecipeCategory.FOOD, ModItems.tea(tier), 3)
                    .requires(Items.GLASS_BOTTLE, 3)
                    .requires(Items.WATER_BUCKET)
                    .requires(ModItems.dried(tier))
                    .unlockedBy(getHasName(ModItems.dried(tier)), has(ModItems.dried(tier)))
                    .save(output);

            shapeless(RecipeCategory.FOOD, ModItems.cookie(tier), 4)
                    .requires(Items.WHEAT)
                    .requires(Items.WHEAT)
                    .requires(ModItems.butter(tier))
                    .unlockedBy(getHasName(ModItems.butter(tier)), has(ModItems.butter(tier)))
                    .save(output);
        }
    }
}
