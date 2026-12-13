package net.celsiusqc.ad_astra_rocketed.client;

import earth.terrarium.adastra.client.models.entities.vehicles.RocketModel;
import net.celsiusqc.ad_astra_rocketed.AdAstraRocketed;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;

/**
 * Client-only rocket models for Tiers 5-7. Each one starts from Ad Astra's own
 * Tier 4 rocket model and only adds the extra parts on top: lower fins, wider
 * booster nozzles, the 5-prong antenna (Tiers 6 and 7) and taller side boosters
 * (Tier 7). All added parts are named "rocketed_*" so nothing of Ad Astra's is
 * replaced. Textures are 128x128.
 */
public final class RocketedRocketModels {

    public static final ModelLayerLocation TIER_5_LAYER = layer(5);
    public static final ModelLayerLocation TIER_6_LAYER = layer(6);
    public static final ModelLayerLocation TIER_7_LAYER = layer(7);

    private static final float QUARTER_TURN = 1.5708F;
    private static final float PRONG_TILT = 0.6109F;

    private RocketedRocketModels() {
    }

    private static ModelLayerLocation layer(int tier) {
        return new ModelLayerLocation(
                ResourceLocation.fromNamespaceAndPath(AdAstraRocketed.MOD_ID, "tier_" + tier + "_rocket"), "main");
    }

    public static LayerDefinition createTier5Layer() {
        MeshDefinition mesh = baseMesh();
        addCommonParts(mesh);
        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createTier6Layer() {
        MeshDefinition mesh = baseMesh();
        addCommonParts(mesh);
        PartDefinition tip = tip(mesh);

        tip.addOrReplaceChild("rocketed_prong_1", CubeListBuilder.create()
                        .texOffs(104, 0).addBox(-2.0F, -45.5F, 31.25F, 4.0F, 2.0F, 4.0F, CubeDeformation.NONE)
                        .texOffs(0, 120).addBox(-2.0F, -57.5F, 31.25F, 4.0F, 4.0F, 4.0F, CubeDeformation.NONE)
                        .texOffs(104, 0).addBox(-2.0F, -42.5F, 31.25F, 4.0F, 2.0F, 4.0F, CubeDeformation.NONE)
                        .texOffs(120, 0).addBox(-1.0F, -53.5F, 32.25F, 2.0F, 11.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(0.0F, -61.4166F, -4.6254F, PRONG_TILT, 0.0F, 0.0F));
        tip.addOrReplaceChild("rocketed_prong_2", prong(),
                PartPose.offsetAndRotation(4.6254F, -119.2916F, 0.0F, PRONG_TILT, -QUARTER_TURN, 0.0F));
        tip.addOrReplaceChild("rocketed_prong_3", prong(),
                PartPose.offsetAndRotation(-4.6721F, -119.2424F, 0.3746F, PRONG_TILT, QUARTER_TURN, 0.0F));
        tip.addOrReplaceChild("rocketed_prong_4", prong(),
                PartPose.offsetAndRotation(0.0F, -119.3916F, 4.5746F, -PRONG_TILT, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    public static LayerDefinition createTier7Layer() {
        MeshDefinition mesh = baseMesh();
        addCommonParts(mesh);
        PartDefinition rocket = rocket(mesh);
        PartDefinition tip = tip(mesh);

        tip.addOrReplaceChild("rocketed_prong_1", prong(),
                PartPose.offsetAndRotation(0.0F, -119.2916F, -4.6254F, PRONG_TILT, 0.0F, 0.0F));
        tip.addOrReplaceChild("rocketed_prong_2", prong()
                        .texOffs(120, 0).addBox(-1.0F, 51.6242F, -20.7F, 2.0F, 11.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(4.6254F, -119.2916F, 0.0F, PRONG_TILT, -QUARTER_TURN, 0.0F));
        tip.addOrReplaceChild("rocketed_prong_3", prong()
                        .texOffs(120, 0).addBox(-1.0F, 51.675F, -20.4F, 2.0F, 11.0F, 2.0F, CubeDeformation.NONE),
                PartPose.offsetAndRotation(-4.6721F, -119.2424F, 0.3746F, PRONG_TILT, QUARTER_TURN, 0.0F));
        tip.addOrReplaceChild("rocketed_prong_4", prong(),
                PartPose.offsetAndRotation(0.0F, -119.3916F, 4.5746F, -PRONG_TILT, 0.0F, 0.0F));

        rocket.getChild("side_booster_left").addOrReplaceChild("rocketed_tall_boosters", CubeListBuilder.create()
                        .texOffs(96, 28).mirror().addBox(-28.0F, -82.0F, -4.0F, 8.0F, 32.0F, 8.0F, CubeDeformation.NONE).mirror(false)
                        .texOffs(96, 28).addBox(10.0F, -82.0F, -4.0F, 8.0F, 32.0F, 8.0F, CubeDeformation.NONE)
                        .texOffs(104, 16).addBox(11.0F, -88.0F, -3.0F, 6.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        rocket.getChild("side_booster_right").addOrReplaceChild("rocketed_tall_cap", CubeListBuilder.create()
                        .texOffs(104, 16).addBox(-18.0F, -88.0F, -3.0F, 6.0F, 6.0F, 6.0F, CubeDeformation.NONE),
                PartPose.offset(0.0F, 0.0F, 0.0F));

        return LayerDefinition.create(mesh, 128, 128);
    }

    /** Ad Astra's Tier 4 mesh, read through the access-transformed LayerDefinition.mesh field. */
    private static MeshDefinition baseMesh() {
        LayerDefinition base = RocketModel.createTier4Layer();
        return base.mesh;
    }

    private static PartDefinition rocket(MeshDefinition mesh) {
        return mesh.getRoot().getChild("main");
    }

    private static PartDefinition tip(MeshDefinition mesh) {
        return rocket(mesh).getChild("main").getChild("tip");
    }

    /** Lower fins and wider booster nozzles, shared by all three tiers. */
    private static void addCommonParts(MeshDefinition mesh) {
        PartDefinition rocket = rocket(mesh);

        rocket.addOrReplaceChild("rocketed_fin_a", fin(),
                PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 0.0F, -QUARTER_TURN, 0.0F));
        rocket.addOrReplaceChild("rocketed_fin_b", fin(),
                PartPose.offsetAndRotation(0.0F, -24.0F, 0.0F, 0.0F, QUARTER_TURN, 0.0F));

        rocket.getChild("side_booster_right").addOrReplaceChild("rocketed_big_nozzle", nozzle(),
                PartPose.offset(0.0F, 0.0F, 0.0F));
        rocket.getChild("side_booster_left").addOrReplaceChild("rocketed_big_nozzle", nozzle(),
                PartPose.offset(29.0F, 0.0F, 0.0F));
    }

    private static CubeListBuilder fin() {
        return CubeListBuilder.create()
                .texOffs(40, 101).addBox(-15.0F, -7.0F, -4.0F, 6.0F, 14.0F, 8.0F, CubeDeformation.NONE);
    }

    private static CubeListBuilder nozzle() {
        return CubeListBuilder.create()
                .texOffs(16, 115).addBox(-19.0F, -10.5F, -4.0F, 8.0F, 5.0F, 8.0F, new CubeDeformation(1.0F, 0.5F, 1.0F));
    }

    /** One antenna prong: rod, base collar, top knob and upper collar. */
    private static CubeListBuilder prong() {
        return CubeListBuilder.create()
                .texOffs(120, 0).addBox(-1.0F, -6.125F, -1.0F, 2.0F, 11.0F, 2.0F, CubeDeformation.NONE)
                .texOffs(104, 0).addBox(-2.0F, 4.875F, -2.0F, 4.0F, 2.0F, 4.0F, CubeDeformation.NONE)
                .texOffs(0, 120).addBox(-2.0F, -10.125F, -2.0F, 4.0F, 4.0F, 4.0F, CubeDeformation.NONE)
                .texOffs(104, 0).addBox(-2.0F, 1.875F, -2.0F, 4.0F, 2.0F, 4.0F, CubeDeformation.NONE);
    }
}
