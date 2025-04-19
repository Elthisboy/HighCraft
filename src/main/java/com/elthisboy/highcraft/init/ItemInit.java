package com.elthisboy.highcraft.init;

import com.elthisboy.highcraft.HighCraft;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.text.Text;

import java.util.Optional;

public class ItemInit {

    //mariguana------------------------------------------------------------------------
    public static final Item CANNABIS_SEED = register("cannabis_seed",
            new AliasedBlockItem(BlockInit.CANNABIS_CROP, new Item.Settings()));
    public static final Item MARIJAUNA_LEAVES = register("marijuana_leaves",new Item(new Item.Settings()));

    public static final Item DRIED_MARIJAUNA = register("dried_marijuana",new Item(new Item.Settings()));

    public static final Item JOINT = register("joint",new Item(new Item.Settings()));

    public static final Item WEED_JOINT = register("weed_joint",new Item(new Item.Settings()));



    public static <T extends Item> T register(String name, T item){
        return Registry.register(Registries.ITEM, HighCraft.id(name),item);
    }
    public static void load() {}
}
