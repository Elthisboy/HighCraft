package com.elthisboy.highcraft.init;

import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.items.SmokableJoint;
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

    public static final Item DRIED_MARIJUANA = register("dried_marijuana",new Item(new Item.Settings()));

    public static final Item WEED_JOINT = register("weed_joint",new SmokableJoint(new Item.Settings()));


    //coca
    public static final Item COCA_SEED = register("coca_seed",
            new AliasedBlockItem(BlockInit.COCA_CROP, new Item.Settings()));
    public static final Item COCA_LEAVES = register("coca_leaves",new Item(new Item.Settings()));

    public static final Item COCA_PASTE = register("coca_paste",new Item(new Item.Settings()));

    public static final Item UNREFINED_COCA = register("unrefined_coca",new Item(new Item.Settings()));

    public static final Item COCA = register("coca",new Item(new Item.Settings()));




    public static <T extends Item> T register(String name, T item){
        return Registry.register(Registries.ITEM, HighCraft.id(name),item);
    }
    public static void load() {}
}
