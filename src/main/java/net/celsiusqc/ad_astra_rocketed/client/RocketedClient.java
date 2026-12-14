package net.celsiusqc.ad_astra_rocketed.client;

import earth.terrarium.adastra.client.neoforge.AdAstraClientNeoForge;
import net.celsiusqc.ad_astra_rocketed.AdAstraRocketed;
import net.celsiusqc.ad_astra_rocketed.registry.RocketedRegistry;
import net.celsiusqc.ad_astra_rocketed.registry.RocketedRegistry.RocketTier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/**
 * Client-only setup. All three rockets are drawn with Ad Astra's own rocket
 * renderer, using our own models (Ad Astra's Tier 4 shape plus extra parts,
 * see {@link RocketedRocketModels}) and our own textures, with a glowing
 * centre antenna tip added on top (see {@link RocketedRocketRenderer}).
 */
@EventBusSubscriber(modid = AdAstraRocketed.MOD_ID, value = Dist.CLIENT)
public final class RocketedClient {

    private RocketedClient() {
    }

    @SubscribeEvent
    public static void onRegisterLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(RocketedRocketModels.TIER_5_LAYER, RocketedRocketModels::createTier5Layer);
        event.registerLayerDefinition(RocketedRocketModels.TIER_6_LAYER, RocketedRocketModels::createTier6Layer);
        event.registerLayerDefinition(RocketedRocketModels.TIER_7_LAYER, RocketedRocketModels::createTier7Layer);
    }

    private static ModelLayerLocation layerFor(RocketTier tier) {
        return switch (tier.tier) {
            case 5 -> RocketedRocketModels.TIER_5_LAYER;
            case 6 -> RocketedRocketModels.TIER_6_LAYER;
            case 7 -> RocketedRocketModels.TIER_7_LAYER;
            default -> throw new IllegalArgumentException("No rocket model for tier " + tier.tier);
        };
    }

    @SubscribeEvent
    public static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (RocketTier tier : RocketedRegistry.TIERS) {
            event.registerEntityRenderer(tier.entity.get(),
                    context -> new RocketedRocketRenderer(context, layerFor(tier), tier.texture(), tier.glowTexture()));
        }
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        // Ad Astra looks up rocket item renderers in this map; it fills its own
        // entries on the main thread too, so ours go in the same way.
        event.enqueueWork(() -> {
            for (RocketTier tier : RocketedRegistry.TIERS) {
                AdAstraClientNeoForge.ITEM_RENDERERS.put(tier.item.get(),
                        new RocketedRocketRenderer.GlowItemRenderer(layerFor(tier), tier.texture(), tier.glowTexture()));
            }
        });
    }
}
