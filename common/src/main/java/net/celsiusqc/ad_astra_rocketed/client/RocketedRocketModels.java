package net.celsiusqc.ad_astra_rocketed.client;

import earth.terrarium.adastra.client.models.entities.vehicles.RocketModel;
import net.celsiusqc.ad_astra_rocketed.registry.RocketTier;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Rocket shapes for Tiers 5, 6 and 7 (client only).
 *
 * Every tier begins with Ad Astra's own Tier 4 rocket mesh, unchanged, and
 * then gets extra parts hung on it: a second pair of fins, bigger booster
 * nozzles, a five-prong antenna on Tiers 6 and 7, and taller side boosters on
 * Tier 7. The extra parts are all named "rocketed_..." so none of Ad Astra's
 * parts are replaced. Texture sheets are 128 by 128.
 */
public final class RocketedRocketModels {

    public static final ModelLayerLocation TIER_5_LAYER = layerLocation(5);
    public static final ModelLayerLocation TIER_6_LAYER = layerLocation(6);
    public static final ModelLayerLocation TIER_7_LAYER = layerLocation(7);

    private static final int SHEET_SIZE = 128;
    private static final float RIGHT_ANGLE = 1.5708F;
    private static final float ANTENNA_LEAN = 0.6109F;

    private RocketedRocketModels() {
    }

    private static ModelLayerLocation layerLocation(int tier) {
        return new ModelLayerLocation(new ResourceLocation(RocketTier.MOD_ID, "tier_" + tier + "_rocket"), "main");
    }

    public static ModelLayerLocation layerFor(RocketTier tier) {
        switch (tier.tier) {
            case 5:
                return TIER_5_LAYER;
            case 6:
                return TIER_6_LAYER;
            case 7:
                return TIER_7_LAYER;
            default:
                throw new IllegalArgumentException("There is no rocket shape for tier " + tier.tier);
        }
    }

    public static LayerDefinition tier5() {
        MeshDefinition mesh = adAstraTier4();
        addFinsAndNozzles(mesh);
        return LayerDefinition.create(mesh, SHEET_SIZE, SHEET_SIZE);
    }

    public static LayerDefinition tier6() {
        MeshDefinition mesh = adAstraTier4();
        addFinsAndNozzles(mesh);
        PartDefinition tip = tipOf(mesh);

        // Front prong of the Tier 6 antenna is a single built-in piece.
        tip.addOrReplaceChild("rocketed_prong_1", CubeListBuilder.create()
                        .texOffs(104, 0).addBox(-2.0F, -45.5F, 31.25F, 4.0F, 2.0F, 4.0F, CubeDeformation.NONE)
                        .texOffs(96, 72).addBox(-2.0F, -57.5F, 31.25F, 4.0F, 4.0F, 4.0F, CubeDeformation.NONE)
                        .texOffs(104, 0).addBox(-2.0F, -42.5F, 31.25F, 4.0F, 2.0F, 4.0F, CubeDeformation.NONE)
                        .texOffs(120, 0).addBox(-1.0F, -53.5F, 32.25F, 2.0F, 11.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -61.4166F, -4.6254F, ANTENNA_LEAN, 0.0F, 0.0F));
        tip.addOrReplaceChild("rocketed_prong_2", antennaProng(),
                PartPose.offsetAndRotation(4.6254F, -119.2916F, 0.0F, ANTENNA_LEAN, -RIGHT_ANGLE, 0.0F));
        tip.addOrReplaceChild("rocketed_prong_3", antennaProng(),
                PartPose.offsetAndRotation(-4.6721F, -119.2424F, 0.3746F, ANTENNA_LEAN, RIGHT_ANGLE, 0.0F));
        tip.addOrReplaceChild("rocketed_prong_4", antennaProng(),
                PartPose.offsetAndRotation(0.0F, -119.3916F, 4.5746F, -ANTENNA_LEAN, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, SHEET_SIZE, SHEET_SIZE);
    }

    public static LayerDefinition tier7() {
        MeshDefinition mesh = adAstraTier4();
        addFinsAndNozzles(mesh);
        PartDefinition body = bodyOf(mesh);
        PartDefinition tip = tipOf(mesh);

        tip.addOrReplaceChild("rocketed_prong_1", antennaProng(),
                PartPose.offsetAndRotation(0.0F, -119.2916F, -4.6254F, ANTENNA_LEAN, 0.0F, 0.0F));
        tip.addOrReplaceChild("rocketed_prong_2", antennaProng()
                        .texOffs(120, 0).addBox(-1.0F, 51.6242F, -20.7F, 2.0F, 11.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(4.6254F, -119.2916F, 0.0F, ANTENNA_LEAN, -RIGHT_ANGLE, 0.0F));
        tip.addOrReplaceChild("rocketed_prong_3", antennaProng()
                        .texOffs(120, 0).addBox(-1.0F, 51.675F, -20.4F, 2.0F, 11.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-4.6721F, -119.2424F, 0.3746F, ANTENNA_LEAN, RIGHT_ANGLE, 0.0F));
        tip.addOrReplaceChild("rocketed_prong_4", antennaProng(),
                PartPose.offsetAndRotation(0.0F, -119.3916F, 4.5746F, -ANTENNA_LEAN, 0.0F, 0.0F));

        body.getChild("side_booster_left").addOrReplaceChild("rocketed_tall_boosters", CubeListBuilder.create()
                        .texOffs(96, 28).mirror().addBox(-28.0F, -82.0F, -4.0F, 8.0F, 32.0F, 8.0F, CubeDeformation.NONE).mirror(false)
                        .texOffs(96, 28).addBox(10.0F, -82.0F, -4.0F, 8.0F, 32.0F, 8.0F, CubeDeformation.NONE)
                        .texOffs(104, 16).addBox(11.0F, -88.0F, -3.0F, 6.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                PartPose.ZERO);
        body.getChild("side_booster_right").addOrReplaceChild("rocketed_tall_cap", CubeListBuilder.create()
                        .texOffs(104, 16).addBox(-18.0F, -88.0F, -3.0F, 6.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                PartPose.ZERO);

        return LayerDefinition.create(mesh, SHEET_SIZE, SHEET_SIZE);
    }

    /** A fresh copy of Ad Astra's Tier 4 rocket mesh (the field is opened by our access widener). */
    private static MeshDefinition adAstraTier4() {
        return RocketModel.createTier4Layer().mesh;
    }

    private static PartDefinition bodyOf(MeshDefinition mesh) {
        return mesh.getRoot().getChild("main");
    }

    private static PartDefinition tipOf(MeshDefinition mesh) {
        return bodyOf(mesh).getChild("main").getChild("tip");
    }

    /** Extra lower fins and wider booster nozzles, on every tier. */
    private static void addFinsAndNozzles(MeshDefinition mesh) {
        PartDefinition body = bodyOf(mesh);

        body.addOrReplaceChild("rocketed_fin_a", lowerFin(),
                PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 0.0F, -RIGHT_ANGLE, 0.0F));
        body.addOrReplaceChild("rocketed_fin_b", lowerFin(),
                PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 0.0F, RIGHT_ANGLE, 0.0F));

        body.getChild("side_booster_right").addOrReplaceChild("rocketed_big_nozzle", wideNozzle(), PartPose.ZERO);
        body.getChild("side_booster_left").addOrReplaceChild("rocketed_big_nozzle", wideNozzle(),
                PartPose.offset(29.0F, 0.0F, 0.0F));
    }

    private static CubeListBuilder lowerFin() {
        return CubeListBuilder.create()
                .texOffs(40, 101).addBox(-15.0F, -7.0F, -4.0F, 6.0F, 14.0F, 8.0F, CubeDeformation.NONE);
    }

    private static CubeListBuilder wideNozzle() {
        return CubeListBuilder.create()
                .texOffs(16, 115).addBox(-19.0F, -10.5F, -4.0F, 8.0F, 5.0F, 8.0F, new CubeDeformation(1.0F, 0.5F, 1.0F));
    }

    /** One antenna prong: the rod, a collar at the base, a knob on top and a second collar. */
    private static CubeListBuilder antennaProng() {
        return CubeListBuilder.create()
                .texOffs(120, 0).addBox(-1.0F, -6.125F, -1.0F, 2.0F, 11.0F, 2.0F, CubeDeformation.NONE)
                .texOffs(104, 0).addBox(-2.0F, 4.875F, -2.0F, 4.0F, 2.0F, 4.0F, CubeDeformation.NONE)
                .texOffs(96, 72).addBox(-2.0F, -10.125F, -2.0F, 4.0F, 4.0F, 4.0F, CubeDeformation.NONE)
                .texOffs(104, 0).addBox(-2.0F, 1.875F, -2.0F, 4.0F, 2.0F, 4.0F, CubeDeformation.NONE);
    }
}
