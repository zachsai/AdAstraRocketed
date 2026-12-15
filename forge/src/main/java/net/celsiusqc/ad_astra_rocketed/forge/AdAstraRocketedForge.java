package net.celsiusqc.ad_astra_rocketed.forge;

import earth.terrarium.adastra.common.entities.vehicles.Rocket;
import net.celsiusqc.ad_astra_rocketed.registry.RocketTier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/** Forge entry point: registers the rockets, their entities and the creative tab. */
@Mod(RocketTier.MOD_ID)
public final class AdAstraRocketedForge {

    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, RocketTier.MOD_ID);
    // Entities are registered under "ad_astra" so worlds from earlier releases keep their rockets.
    private static final DeferredRegister<EntityType<?>> ENTITIES =
            DeferredRegister.create(Registries.ENTITY_TYPE, RocketTier.ENTITY_NAMESPACE);
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RocketTier.MOD_ID);

    static {
        for (RocketTier tier : RocketTier.ALL) {
            RegistryObject<EntityType<Rocket>> entity = ENTITIES.register(tier.path, tier::createEntityType);
            RegistryObject<Item> item = ITEMS.register(tier.path, tier::createItem);
            tier.bind(entity, item);
        }
        TABS.register("main", () -> CreativeModeTab.builder()
                .title(Component.translatable(RocketTier.tabTitleKey()))
                .icon(RocketTier::tabIcon)
                .displayItems(RocketTier::addToTab)
                .build());
    }

    public AdAstraRocketedForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modBus);
        ENTITIES.register(modBus);
        TABS.register(modBus);
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> RocketedForgeClient.init(modBus));
    }
}
