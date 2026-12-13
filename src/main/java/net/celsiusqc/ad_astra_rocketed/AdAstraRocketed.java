package net.celsiusqc.ad_astra_rocketed;

import net.celsiusqc.ad_astra_rocketed.registry.RocketedRegistry;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

/**
 * Entry point for Ad Astra: Rocketed. Adds Tier 5, 6 and 7 rockets that run on
 * Ad Astra's own rocket entity, item and renderer.
 */
@Mod(AdAstraRocketed.MOD_ID)
public final class AdAstraRocketed {

    public static final String MOD_ID = "ad_astra_rocketed";

    public AdAstraRocketed(IEventBus modEventBus, ModContainer modContainer) {
        RocketedRegistry.register(modEventBus);
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
