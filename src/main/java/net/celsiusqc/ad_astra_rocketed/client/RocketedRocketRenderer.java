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
 * Ad Astra's rocket renderer plus a glowing centre antenna tip.
 *
 * Ad Astra draws the rocket exactly as before. Its vertices for the rocket
 * texture are also copied (see {@link GlowCapture}) and drawn once more with
 * the tier's glow sheet in RenderType.eyes at full brightness, the same way
 * vanilla Enderman eyes glow. No Ad Astra drawing code is copied or changed.
 */
public class RocketedRocketRenderer extends RocketRenderer {

    private final ResourceLocation texture;
    private final ResourceLocation glowTexture;
    private Boolean glowAvailable;

    public RocketedRocketRenderer(EntityRendererProvider.Context context, ModelLayerLocation layer,
                                  ResourceLocation texture, ResourceLocation glowTexture) {
        super(context, layer, texture);
        this.texture = texture;
        this.glowTexture = glowTexture;
    }

    @Override
    public void render(Rocket entity, float entityYaw, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight) {
        if (!glowAvailable()) {
            super.render(entity, entityYaw, partialTick, poseStack, buffer, packedLight);
            return;
        }
        // Ad Astra draws the body with model.renderType(texture); record exactly that buffer.
        GlowCapture capture = new GlowCapture(model.renderType(texture));
        super.render(entity, entityYaw, partialTick, poseStack, capture.wrap(buffer), packedLight);
        capture.drawGlow(buffer, glowTexture);
    }

    private boolean glowAvailable() {
        if (glowAvailable == null) {
            glowAvailable = GlowCapture.textureExists(glowTexture);
        }
        return glowAvailable;
    }

    /** Ad Astra's rocket item renderer (hand, inventory, GUI) plus the same glowing tip. */
    public static class ItemRenderer extends RocketRenderer.ItemRenderer {

        private final RenderType baseType;
        private final ResourceLocation glowTexture;
        private Boolean glowAvailable;

        public ItemRenderer(ModelLayerLocation layer, ResourceLocation texture, ResourceLocation glowTexture) {
            super(layer, texture);
            // Ad Astra's item renderer draws with entityCutoutNoCullZOffset(texture).
            this.baseType = RenderType.entityCutoutNoCullZOffset(texture);
            this.glowTexture = glowTexture;
        }

        @Override
        public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                                 MultiBufferSource buffer, int packedLight, int packedOverlay) {
            if (glowAvailable == null) {
                glowAvailable = GlowCapture.textureExists(glowTexture);
            }
            if (!glowAvailable) {
                super.renderByItem(stack, displayContext, poseStack, buffer, packedLight, packedOverlay);
                return;
            }
            GlowCapture capture = new GlowCapture(baseType);
            super.renderByItem(stack, displayContext, poseStack, capture.wrap(buffer), packedLight, packedOverlay);
            capture.drawGlow(buffer, glowTexture);
        }
    }
}
