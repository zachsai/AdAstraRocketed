package net.celsiusqc.ad_astra_rocketed.fabric;

import earth.terrarium.adastra.common.entities.vehicles.Rocket;
import net.celsiusqc.ad_astra_rocketed.registry.RocketTier;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

/** Fabric entry point: registers the rockets, their entities and the creative tab. */
public final class AdAstraRocketedFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        for (RocketTier tier : RocketTier.ALL) {
            // Entities are registered under "ad_astra" so worlds from earlier releases keep their rockets.
            EntityType<Rocket> entity = Registry.register(BuiltInRegistries.ENTITY_TYPE, tier.entityId(), tier.createEntityType());
            Item item = Registry.register(BuiltInRegistries.ITEM, tier.itemId(), tier.createItem());
            tier.bind(() -> entity, () -> item);
        }
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, RocketTier.tabId(), FabricItemGroup.builder()
                .title(Component.translatable(RocketTier.tabTitleKey()))
                .icon(RocketTier::tabIcon)
                .displayItems(RocketTier::addToTab)
                .build());
    }
}
