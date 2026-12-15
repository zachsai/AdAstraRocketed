package net.celsiusqc.ad_astra_rocketed.client;

import com.mojang.blaze3d.vertex.PoseStack;
import earth.terrarium.adastra.client.renderers.entities.vehicles.RocketRenderer;
import earth.terrarium.adastra.common.entities.vehicles.Rocket;
import net.celsiusqc.ad_astra_rocketed.registry.RocketTier;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/**
 * Draws our rockets with Ad Astra's own rocket renderer, then adds the glowing
 * centre antenna tip on top (see {@link GlowCapture}). Ad Astra's drawing is
 * used as it is; nothing of it is copied or changed.
 */
public class RocketedRocketRenderer extends RocketRenderer {

    private final ResourceLocation texture;
    private final ResourceLocation glowSheet;
    private Boolean glows;

    public RocketedRocketRenderer(EntityRendererProvider.Context context, RocketTier tier) {
        super(context, RocketedRocketModels.layerFor(tier), tier.texture());
        this.texture = tier.texture();
        this.glowSheet = tier.glowTexture();
    }

    @Override
    public void render(Rocket rocket, float yaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int light) {
        if (glows == null) {
            glows = GlowCapture.sheetExists(glowSheet);
        }
        if (!glows) {
            super.render(rocket, yaw, partialTick, poseStack, buffers, light);
            return;
        }
        // Ad Astra draws the rocket body with model.renderType(texture); that is the buffer to copy.
        GlowCapture capture = new GlowCapture(model.renderType(texture));
        super.render(rocket, yaw, partialTick, poseStack, capture.wrap(buffers), light);
        capture.drawGlow(buffers, glowSheet);
    }

    /** Ad Astra's rocket item renderer (in hand, in inventories) with the same glowing tip. */
    public static class ItemRenderer extends RocketRenderer.ItemRenderer {

        private final RenderType bodyType;
        private final ResourceLocation glowSheet;
        private Boolean glows;

        public ItemRenderer(RocketTier tier) {
            super(RocketedRocketModels.layerFor(tier), tier.texture());
            // Ad Astra's rocket item renderer draws with this render type.
            this.bodyType = RenderType.entityCutoutNoCullZOffset(tier.texture());
            this.glowSheet = tier.glowTexture();
        }

        @Override
        public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                                 MultiBufferSource buffers, int light, int overlay) {
            if (glows == null) {
                glows = GlowCapture.sheetExists(glowSheet);
            }
            if (!glows) {
                super.renderByItem(stack, context, poseStack, buffers, light, overlay);
                return;
            }
            GlowCapture capture = new GlowCapture(bodyType);
            super.renderByItem(stack, context, poseStack, capture.wrap(buffers), light, overlay);
            capture.drawGlow(buffers, glowSheet);
        }
    }
}
