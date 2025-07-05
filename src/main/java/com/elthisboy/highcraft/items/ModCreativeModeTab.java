package com.elthisboy.highcraft.items;

import com.elthisboy.highcraft.HighCraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeModeTab {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HighCraft.MODID);

    public static final RegistryObject<CreativeModeTab> HIGHCRAFT_ITEMS_TAB = CREATIVE_MODE_TABS.register("titlegroup",
            () -> CreativeModeTab.builder().icon(() -> new ItemStack(ModItem.MARIJAUNA_LEAVES.get()))
                    .title(Component.translatable("creativetab.elthisboy.titlegroup"))
                    .displayItems((itemDisplayParameters, output) -> {

                        output.accept(ModItem.DEBUG_JOINT.get()); // Ensure .get() is used

                        output.accept(ModItem.CANNABIS_SEED.get()); // Ensure .get() is used
                        output.accept(ModItem.MARIJAUNA_LEAVES.get()); // Ensure .get() is used
                        output.accept(ModItem.DRIED_MARIJUANA.get()); // Ensure .get() is used
                        output.accept(ModItem.WEED_JOINT.get()); // Ensure .get() is used

                    }).build());


    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }



}
