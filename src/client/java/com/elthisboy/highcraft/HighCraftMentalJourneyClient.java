package com.elthisboy.highcraft;

import com.elthisboy.highcraft.init.BlockInit;
import com.elthisboy.highcraft.init.ItemInit;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.util.Identifier;

public class HighCraftMentalJourneyClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		BlockRenderLayerMap.INSTANCE.putBlocks(RenderLayer.getCutout(), BlockInit.CANNABIS_CROP);


		// Predicate para cambiar el modelo mientras se usa
		ModelPredicateProviderRegistry.register(
				ItemInit.WEED_JOINT,
                Identifier.of(HighCraft.MOD_ID, "in_use"),
		(stack, world, entity, seed) -> {
					return entity != null && entity.isUsingItem() && entity.getActiveItem() == stack ? 1.0F : 0.0F;
				}
		);
	}
}