package net.celsiusqc.ad_astra_rocketed.fabric;

import net.celsiusqc.ad_astra_rocketed.client.RocketedRocketModels;
import net.celsiusqc.ad_astra_rocketed.client.RocketedRocketRenderer;
import net.celsiusqc.ad_astra_rocketed.registry.RocketTier;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BuiltinItemRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

/** Fabric client setup: rocket shapes, rocket renderers and rocket item renderers. */
public final class AdAstraRocketedFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        EntityModelLayerRegistry.registerModelLayer(RocketedRocketModels.TIER_5_LAYER, RocketedRocketModels::tier5);
        EntityModelLayerRegistry.registerModelLayer(RocketedRocketModels.TIER_6_LAYER, RocketedRocketModels::tier6);
        EntityModelLayerRegistry.registerModelLayer(RocketedRocketModels.TIER_7_LAYER, RocketedRocketModels::tier7);

        for (RocketTier tier : RocketTier.ALL) {
            EntityRendererRegistry.register(tier.entity(), context -> new RocketedRocketRenderer(context, tier));
            RocketedRocketRenderer.ItemRenderer itemRenderer = new RocketedRocketRenderer.ItemRenderer(tier);
            BuiltinItemRendererRegistry.INSTANCE.register(tier.item(), itemRenderer::renderByItem);
        }
    }
}
