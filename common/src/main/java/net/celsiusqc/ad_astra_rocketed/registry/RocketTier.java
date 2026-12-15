package net.celsiusqc.ad_astra_rocketed.registry;

import com.teamresourceful.resourcefullib.common.registry.RegistryEntry;
import earth.terrarium.adastra.common.entities.vehicles.Rocket;
import earth.terrarium.adastra.common.items.vehicles.RocketItem;
import earth.terrarium.adastra.common.registry.ModFluids;
import earth.terrarium.adastra.common.utils.FluidUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * One rocket tier: its ids, fuel tag, textures and how to build its item and
 * entity. The loader code registers what this class builds and then hands the
 * registered objects back through {@link #bind}.
 */
public final class RocketTier {

    /** Our mod id: items, the creative tab, textures and fuel tags live here. */
    public static final String MOD_ID = "ad_astra_rocketed";
    /** The rocket entities keep the "ad_astra" ids they had in earlier 1.20.1 releases. */
    public static final String ENTITY_NAMESPACE = "ad_astra";

    public static final RocketTier TIER_5 = new RocketTier(5);
    public static final RocketTier TIER_6 = new RocketTier(6);
    public static final RocketTier TIER_7 = new RocketTier(7);
    public static final List<RocketTier> ALL = List.of(TIER_5, TIER_6, TIER_7);

    /** Same seat height as Ad Astra's Tier 4 rocket. */
    private static final float SEAT_HEIGHT = 1.7F;
    private static final float WIDTH = 1.1F;
    private static final float HEIGHT = 7.0F;
    private static final int TRACKING_RANGE = 10;

    public final int tier;
    /** Path shared by the item id, the entity id and the texture names, e.g. "tier_5_rocket". */
    public final String path;
    public final TagKey<Fluid> fuelTag;

    private Supplier<EntityType<Rocket>> entity;
    private Supplier<Item> item;
    private Rocket.RocketProperties properties;

    private RocketTier(int tier) {
        this.tier = tier;
        this.path = "tier_" + tier + "_rocket";
        this.fuelTag = TagKey.create(Registries.FLUID, new ResourceLocation(MOD_ID, path + "_fuel"));
    }

    /** Item id: ad_astra_rocketed:tier_N_rocket. */
    public ResourceLocation itemId() {
        return new ResourceLocation(MOD_ID, path);
    }

    /** Entity id: ad_astra:tier_N_rocket, unchanged from earlier releases so saved rockets still load. */
    public ResourceLocation entityId() {
        return new ResourceLocation(ENTITY_NAMESPACE, path);
    }

    public EntityType<Rocket> createEntityType() {
        return EntityType.Builder.<Rocket>of((type, level) -> new Rocket(type, level, properties()), MobCategory.MISC)
                .sized(WIDTH, HEIGHT)
                .fireImmune()
                .clientTrackingRange(TRACKING_RANGE)
                .build(entityId().toString());
    }

    public Item createItem() {
        return new RocketItem(() -> entity(), new Item.Properties().stacksTo(1).fireResistant());
    }

    /** Called by the loader code once both objects are registered. */
    public void bind(Supplier<EntityType<Rocket>> entity, Supplier<Item> item) {
        this.entity = Objects.requireNonNull(entity);
        this.item = Objects.requireNonNull(item);
    }

    public EntityType<Rocket> entity() {
        return entity.get();
    }

    public Item item() {
        return item.get();
    }

    /** Ad Astra's settings for this rocket tier. Built on first use, after the item exists. */
    public Rocket.RocketProperties properties() {
        if (properties == null) {
            properties = new Rocket.RocketProperties(tier, item(), SEAT_HEIGHT, fuelTag);
        }
        return properties;
    }

    public ResourceLocation texture() {
        return new ResourceLocation(MOD_ID, "textures/entity/rocket/" + path + ".png");
    }

    /** Glow sheet: see-through except the centre antenna tip, drawn fully lit. */
    public ResourceLocation glowTexture() {
        return new ResourceLocation(MOD_ID, "textures/entity/rocket/" + path + "_glow.png");
    }

    /** The rocket item with a full tank of Ad Astra fuel, filled by Ad Astra's own helper. */
    public ItemStack fueledStack() {
        RegistryEntry<Item> entry = new RegistryEntry<>() {
            @Override
            public Item get() {
                return item();
            }

            @Override
            public ResourceLocation getId() {
                return itemId();
            }
        };
        ItemStack filled = FluidUtils.fluidFilledItem(entry, ModFluids.FUEL);
        return filled.isEmpty() ? new ItemStack(item()) : filled;
    }

    /** Fills the creative tab: every rocket, already fuelled. */
    public static void addToTab(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        for (RocketTier tier : ALL) {
            output.accept(tier.fueledStack());
        }
    }

    /** Id of the creative tab: ad_astra_rocketed:main. */
    public static ResourceLocation tabId() {
        return new ResourceLocation(MOD_ID, "main");
    }

    /** Translation key of the creative tab title. */
    public static String tabTitleKey() {
        return "itemGroup." + MOD_ID + ".main";
    }

    public static ItemStack tabIcon() {
        return new ItemStack(TIER_5.item());
    }
}
