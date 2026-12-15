package net.celsiusqc.ad_astra_rocketed.forge;

import earth.terrarium.adastra.client.forge.AdAstraClientForge;
import net.celsiusqc.ad_astra_rocketed.client.RocketedRocketModels;
import net.celsiusqc.ad_astra_rocketed.client.RocketedRocketRenderer;
import net.celsiusqc.ad_astra_rocketed.registry.RocketTier;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** Forge client setup: rocket shapes, rocket renderers and rocket item renderers. */
final class RocketedForgeClient {

    private RocketedForgeClient() {
    }

    static void init(IEventBus modBus) {
        modBus.addListener(RocketedForgeClient::onRegisterLayers);
        modBus.addListener(RocketedForgeClient::onRegisterRenderers);
        modBus.addListener(RocketedForgeClient::onClientSetup);
    }

    private static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(RocketedRocketModels.TIER_5_LAYER, RocketedRocketModels::tier5);
        event.registerLayerDefinition(RocketedRocketModels.TIER_6_LAYER, RocketedRocketModels::tier6);
        event.registerLayerDefinition(RocketedRocketModels.TIER_7_LAYER, RocketedRocketModels::tier7);
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (RocketTier tier : RocketTier.ALL) {
            event.registerEntityRenderer(tier.entity(), context -> new RocketedRocketRenderer(context, tier));
        }
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        // Ad Astra's Forge rocket items ask this map for their renderer; Ad Astra fills
        // its own entries during client setup on the main thread, so ours go in the same way.
        event.enqueueWork(() -> {
            for (RocketTier tier : RocketTier.ALL) {
                AdAstraClientForge.ITEM_RENDERERS.put(tier.item(), new RocketedRocketRenderer.ItemRenderer(tier));
            }
        });
    }
}
