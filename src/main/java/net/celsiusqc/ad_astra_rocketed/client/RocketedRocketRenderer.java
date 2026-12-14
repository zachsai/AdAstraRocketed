package net.celsiusqc.ad_astra_rocketed.client;

import com.mojang.blaze3d.vertex.PoseStack;
import earth.terrarium.adastra.client.renderers.entities.vehicles.RocketRenderer;
import earth.terrarium.adastra.common.entities.vehicles.Rocket;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Ad Astra's rocket renderer plus a glowing centre antenna tip. The rocket
 * itself is still drawn entirely by Ad Astra; see {@link TipGlowPass} for how
 * the glow is added on top.
 */
public class RocketedRocketRenderer extends RocketRenderer {

    private final TipGlowPass glow;

    public RocketedRocketRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer,
                                  ResourceLocation texture, ResourceLocation glowTexture) {
        super(context, layer, texture);
        this.glow = new TipGlowPass(glowTexture);
    }

    @Override
    public void render(Rocket rocket, float yaw, float partialTicks, PoseStack poseStack,
                       MultiBufferSource buffer, int light) {
        if (!glow.isAvailable()) {
            super.render(rocket, yaw, partialTicks, poseStack, buffer, light);
            return;
        }
        // The same render type Ad Astra asks for when it draws the rocket body.
        RenderType body = model.renderType(getTextureLocation(rocket));
        try {
            super.render(rocket, yaw, partialTicks, poseStack, glow.recording(buffer, body), light);
            glow.drawGlow(buffer);
        } finally {
            glow.clear();
        }
    }

    /** Ad Astra's rocket item renderer (held, dropped, inventory) plus the glowing tip. */
    public static class GlowItemRenderer extends RocketRenderer.ItemRenderer {

        private final RenderType body;
        private final TipGlowPass glow;

        public GlowItemRenderer(ModelLayerLocation layer, ResourceLocation texture, ResourceLocation glowTexture) {
            super(layer, texture);
            // The same render type Ad Astra's item renderer asks for.
            this.body = RenderType.entityCutoutNoCullZOffset(texture);
            this.glow = new TipGlowPass(glowTexture);
        }

        @Override
        public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                                 MultiBufferSource buffer, int light, int overlay) {
            if (!glow.isAvailable()) {
                super.renderByItem(stack, displayContext, poseStack, buffer, light, overlay);
                return;
            }
            try {
                super.renderByItem(stack, displayContext, poseStack, glow.recording(buffer, body), light, overlay);
                glow.drawGlow(buffer);
            } finally {
                glow.clear();
            }
        }
    }
}
