package com.elthisboy.highcraft.init;

import com.elthisboy.highcraft.HighCraft;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.BlockItem;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

import java.util.Optional;

public class ItemGroupInit {
    public static final Text HICRAFT_TEXT = Text.translatable("itemGroup."+ HighCraft.MOD_ID+ ".titleGroup");
    public static final ItemGroup HICRAFT_GROUP = register("hicraft_group", FabricItemGroup.builder()
            .displayName(HICRAFT_TEXT)
            .icon(ItemInit.MARIJAUNA_LEAVES::getDefaultStack)
            .entries((displayContext, entries) -> Registries.ITEM.getIds()
                    .stream()
                    .filter(key -> key.getNamespace().equals(HighCraft.MOD_ID))
                    .map(Registries.ITEM::getOrEmpty)
                    .map(Optional::orElseThrow)
                    //.sorted((item1, item2) -> {
                    //    boolean item1IsModernLight = item1 instanceof BlockItem && ((BlockItem) item1).getBlock().getRegistryEntry().isIn(NightLightsBlockTagProvider.MODERN_LIGHT);
                    //    boolean item2IsModernLight = item2 instanceof BlockItem && ((BlockItem) item2).getBlock().getRegistryEntry().isIn(NightLightsBlockTagProvider.MODERN_LIGHT);
                    //    boolean item1IsModernLightDark = item1 instanceof BlockItem && ((BlockItem) item1).getBlock().getRegistryEntry().isIn(NightLightsBlockTagProvider.MODERN_LIGHT_DARK);
                    //    boolean item2IsModernLightDark = item2 instanceof BlockItem && ((BlockItem) item2).getBlock().getRegistryEntry().isIn(NightLightsBlockTagProvider.MODERN_LIGHT_DARK);
                    //    boolean item1IsModernLightMedieval = item1 instanceof BlockItem && ((BlockItem) item1).getBlock().getRegistryEntry().isIn(NightLightsBlockTagProvider.MEDIEVAL_LIGHT);
                    //    boolean item2IsModernLightMedieval = item2 instanceof BlockItem && ((BlockItem) item2).getBlock().getRegistryEntry().isIn(NightLightsBlockTagProvider.MEDIEVAL_LIGH T);

                    //    boolean item1IsFood = item1.getRegistryEntry().isIn(BrewingTeaTalesItemTagProvider.FOOD_ITEMS);
                    //    boolean item2IsFood = item2.getRegistryEntry().isIn(BrewingTeaTalesItemTagProvider.FOOD_ITEMS);
                    //    boolean item1IsIngredients = item1.getRegistryEntry().isIn(BrewingTeaTalesItemTagProvider.INGREDIENTS_ITEMS);
                    //    boolean item2IsIngredients = item2.getRegistryEntry().isIn(BrewingTeaTalesItemTagProvider.INGREDIENT S_ITEMS);

                    //    Priorizar por tags
                    //    if (item1IsModernLight && !item2IsModernLight) return -1;
                    //    if (!item1IsModernLight && item2IsModernLight) return 1;
                    //    if (item1IsModernLightDark && !item2IsModernLightDark) return -1;
                    //    if (!item1IsModernLightDark && item2IsModernLightDark) return 1;
                    //    if (item1IsModernLightMedieval && !item2IsModernLightMedieval) return -1;
                    //    if (!item1IsModernLightMedieval && item2IsModernLightMedieval) return 1;
                    //
                    //        if (item1IsFood && !item2IsFood) return -1;
                    //        if (!item1IsFood && item2IsFood) return 1;
                    //        if (item1IsIngredients && !item2IsIngredients) return -1;
                    //        if (!item1IsIngredients && item2IsIngredients) return 1;
                    //    // Ordenar alfabéticamente como fallback
                    //    return Registries.ITEM.getId(item1).getPath().compareTo(Registries.ITEM.getId(item2).getPath());
                    //})
                    .forEach(entries::add))
            .build());

    public static <T extends ItemGroup> T register(String name, T itemGroup){
        return Registry.register(Registries.ITEM_GROUP, HighCraft.id(name), itemGroup);
    }

    public static void load() {}
}
