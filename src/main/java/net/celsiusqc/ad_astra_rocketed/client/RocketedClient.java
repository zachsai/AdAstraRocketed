package net.celsiusqc.ad_astra_rocketed.client;

import earth.terrarium.adastra.client.models.entities.vehicles.RocketModel;
import earth.terrarium.adastra.client.neoforge.AdAstraClientNeoForge;
import earth.terrarium.adastra.client.renderers.entities.vehicles.RocketRenderer;
import net.celsiusqc.ad_astra_rocketed.AdAstraRocketed;
import net.celsiusqc.ad_astra_rocketed.registry.RocketedRegistry;
import net.celsiusqc.ad_astra_rocketed.registry.RocketedRegistry.RocketTier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client-only setup. All three rockets are drawn with Ad Astra's own rocket
 * renderer and its Tier 4 rocket model, using our own textures.
 */
@EventBusSubscriber(modid = AdAstraRocketed.MOD_ID, value = Dist.CLIENT)
public final class RocketedClient {

    private RocketedClient() {
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (RocketTier tier : RocketedRegistry.TIERS) {
            event.registerEntityRenderer(tier.entity.get(),
                    context -> new RocketRenderer(context, RocketModel.TIER_4_LAYER, tier.texture()));
        }
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // Ad Astra looks up rocket item renderers in this map; it fills its own
        // entries on the main thread too, so ours go in the same way.
        event.enqueueWork(() -> {
            for (RocketTier tier : RocketedRegistry.TIERS) {
                AdAstraClientNeoForge.ITEM_RENDERERS.put(tier.item.get(),
                        new RocketRenderer.ItemRenderer(RocketModel.TIER_4_LAYER, tier.texture()));
            }
        });
    }
}
