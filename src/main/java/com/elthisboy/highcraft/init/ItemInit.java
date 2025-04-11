package com.elthisboy.highcraft.init;

import com.elthisboy.highcraft.HighCraft;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

import java.util.Optional;

public class ItemInit {

    public static final Item EXAMPLE = register("example", new Item(new Item.Settings().maxCount(1)));



    public static <T extends Item> T register(String name, T item){
        return Registry.register(Registries.ITEM, HighCraft.id(name),item);
    }
    public static void load() {}
}
