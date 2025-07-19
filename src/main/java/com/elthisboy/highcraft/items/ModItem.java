package com.elthisboy.highcraft.items;

import com.elthisboy.highcraft.blocks.ModBlock;
import com.elthisboy.highcraft.HighCraft;
import com.elthisboy.highcraft.items.customs.SmokeableJoint;

import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ModItem {

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, HighCraft.MODID);


    //seed tea
    public static final RegistryObject<Item> CANNABIS_SEED = ITEMS.register("cannabis_seed",
            ()-> new ItemNameBlockItem(ModBlock.CANNABIS_CROP.get(), new Item.Properties()));

    public static final RegistryObject<Item> MARIJAUNA_LEAVES = ITEMS.register("marijuana_leaves",
            ()-> new Item(new Item.Properties()));

    public static final RegistryObject<Item> DRIED_MARIJUANA = ITEMS.register("dried_marijuana",
            ()-> new Item(new Item.Properties()));

    public static final RegistryObject<Item> WEED_JOINT = ITEMS.register("weed_joint",
            () -> new SmokeableJoint(new Item.Properties()
                    .food(new FoodProperties.Builder()
                            .nutrition(0)
                            .alwaysEdible()  // ¡ESENCIAL para items usables!
                            .fast()       // Permite uso rápido
                            .build())
                    .stacksTo(16)     // Cantidad máxima por stack
                    .rarity(Rarity.UNCOMMON) // Opcional: cambia la rareza
            )
    );



        public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);

    }
}