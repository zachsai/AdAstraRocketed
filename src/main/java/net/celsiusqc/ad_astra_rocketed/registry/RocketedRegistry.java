package net.celsiusqc.ad_astra_rocketed.registry;

import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import earth.terrarium.adastra.common.entities.vehicles.Rocket;
import earth.terrarium.adastra.common.items.vehicles.RocketItem;
import earth.terrarium.adastra.common.registry.ModFluids;
import earth.terrarium.adastra.common.utils.FluidUtils;
import net.celsiusqc.ad_astra_rocketed.AdAstraRocketed;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.List;

/**
 * Registers the three rocket tiers (item, entity and fuel tag), plus the creative tab.
 */
public final class RocketedRegistry {

    /**
     * Rocket entities keep the ids they had on 1.20.1 (ad_astra:tier_N_rocket),
     * so existing saves and commands still refer to the same entity id.
     */
    public static final String ENTITY_NAMESPACE = "ad_astra";

    private static final float RIDING_OFFSET = 1.7f;

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AdAstraRocketed.MOD_ID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, ENTITY_NAMESPACE);
    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, AdAstraRocketed.MOD_ID);

    public static final RocketTier TIER_5 = new RocketTier(5);
    public static final RocketTier TIER_6 = new RocketTier(6);
    public static final RocketTier TIER_7 = new RocketTier(7);
    public static final List<RocketTier> TIERS = List.of(TIER_5, TIER_6, TIER_7);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN_TAB = CREATIVE_TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.ad_astra_rocketed.main"))
                    .icon(() -> new ItemStack(TIER_5.item.get()))
                    .displayItems((parameters, output) -> {
                        for (RocketTier tier : TIERS) {
                            output.accept(tier.fueledStack());
                        }
                    })
                    .build());

    private RocketedRegistry() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        ENTITY_TYPES.register(modEventBus);
        CREATIVE_TABS.register(modEventBus);
    }

    /** Everything that belongs to one rocket tier. */
    public static final class RocketTier {
        public final int tier;
        public final String name;
        public final TagKey<Fluid> fuelTag;
        public final DeferredHolder<EntityType<?>, EntityType<Rocket>> entity;
        public final DeferredItem<RocketItem> item;
        private Rocket.RocketProperties properties;

        RocketTier(int tier) {
            this.tier = tier;
            this.name = "tier_" + tier + "_rocket";
            this.fuelTag = TagKey.create(Registries.FLUID, AdAstraRocketed.id(name + "_fuel"));
            this.entity = ENTITY_TYPES.register(name, () -> EntityType.Builder
                    .<Rocket>of((type, level) -> new Rocket(type, level, properties()), MobCategory.MISC)
                    .sized(1.1f, 7.0f)
                    .fireImmune()
                    .clientTrackingRange(10)
                    .build(name));
            this.item = ITEMS.register(name, () -> new RocketItem(entity::get,
                    new Item.Properties().stacksTo(1).fireResistant()));
        }

        /** Ad Astra's rocket settings for this tier, created once the item exists. */
        public Rocket.RocketProperties properties() {
            if (properties == null) {
                properties = new Rocket.RocketProperties(tier, item.get(), RIDING_OFFSET, fuelTag);
            }
            return properties;
        }

        public ResourceLocation texture() {
            return AdAstraRocketed.id("textures/entity/rocket/" + name + ".png");
        }

        /** Glow sheet for the centre antenna tip: transparent except the tip, drawn fully lit. */
        public ResourceLocation glowTexture() {
            return AdAstraRocketed.id("textures/entity/rocket/" + name + "_glow.png");
        }

        /** A rocket item with a full tank of Ad Astra fuel, made with Ad Astra's own helper. */
        public ItemStack fueledStack() {
            ItemStack stack = FluidUtils.fluidFilledItem(itemEntry(), ModFluids.FUEL);
            return stack.isEmpty() ? new ItemStack(item.get()) : stack;
        }

        private RegistryEntry<Item> itemEntry() {
            return new RegistryEntry<>() {
                @Override
                public Item get() {
                    return item.get();
                }

                @Override
                public ResourceLocation getId() {
                    return item.getId();
                }
            };
        }
    }
}
