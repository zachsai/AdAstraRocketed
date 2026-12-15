package net.celsiusqc.ad_astra_rocketed.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;

/**
 * Makes the centre antenna tip glow.
 *
 * While Ad Astra draws a rocket, the buffer for the rocket's own texture is
 * swapped for a pass-through that sends every corner point on to the real
 * buffer and also keeps a copy here. Those copies already include the
 * rocket's position, tilt and launch shake, so once Ad Astra is done they are
 * drawn again with the glow sheet in the "eyes" render type at full
 * brightness, landing exactly on top of the normal pass. The glow sheet is
 * see-through everywhere except the tip, so only the tip lights up.
 *
 * The second pass waits until the first one is finished because these two
 * render types share one draw buffer in Minecraft.
 */
final class GlowCapture {

    // Per corner point: x, y, z, u, v, normal x, normal y, normal z.
    private static final int FLOATS = 8;
    // Per corner point: packed colour (ARGB), packed overlay.
    private static final int INTS = 2;
    private static final int WHITE = 0xFFFFFFFF;

    private final RenderType watched;
    private float[] floatData = new float[FLOATS * 512];
    private int[] intData = new int[INTS * 512];
    private int points;

    GlowCapture(RenderType watched) {
        this.watched = watched;
    }

    /** Returns a buffer source that also records whatever is drawn with the watched render type. */
    MultiBufferSource wrap(MultiBufferSource real) {
        return type -> {
            VertexConsumer consumer = real.getBuffer(type);
            return type.equals(watched) ? new Copier(consumer) : consumer;
        };
    }

    /** Draws everything recorded once more with the glow sheet, fully lit. */
    void drawGlow(MultiBufferSource real, ResourceLocation glowSheet) {
        if (points == 0) {
            return;
        }
        VertexConsumer out = real.getBuffer(RenderType.eyes(glowSheet));
        for (int p = 0; p < points; p++) {
            int f = p * FLOATS;
            int c = intData[p * INTS];
            out.vertex(floatData[f], floatData[f + 1], floatData[f + 2],
                    (c >> 16 & 0xFF) / 255.0F, (c >> 8 & 0xFF) / 255.0F, (c & 0xFF) / 255.0F, (c >>> 24) / 255.0F,
                    floatData[f + 3], floatData[f + 4],
                    intData[p * INTS + 1], LightTexture.FULL_BRIGHT,
                    floatData[f + 5], floatData[f + 6], floatData[f + 7]);
        }
        points = 0;
    }

    /** True when the glow sheet is in the loaded resource packs. Without it there is no glow pass. */
    static boolean sheetExists(ResourceLocation sheet) {
        try {
            return Minecraft.getInstance().getResourceManager().getResource(sheet).isPresent();
        } catch (RuntimeException e) {
            return false;
        }
    }

    private int startPoint(float x, float y, float z, int colour) {
        if ((points + 1) * FLOATS > floatData.length) {
            floatData = Arrays.copyOf(floatData, floatData.length * 2);
            intData = Arrays.copyOf(intData, intData.length * 2);
        }
        int p = points++;
        int f = p * FLOATS;
        floatData[f] = x;
        floatData[f + 1] = y;
        floatData[f + 2] = z;
        floatData[f + 3] = 0.0F;
        floatData[f + 4] = 0.0F;
        floatData[f + 5] = 0.0F;
        floatData[f + 6] = 1.0F;
        floatData[f + 7] = 0.0F;
        intData[p * INTS] = colour;
        intData[p * INTS + 1] = 0;
        return p;
    }

    private static int pack(int red, int green, int blue, int alpha) {
        return (alpha & 0xFF) << 24 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | (blue & 0xFF);
    }

    private static int pack(float red, float green, float blue, float alpha) {
        return pack((int) (red * 255.0F), (int) (green * 255.0F), (int) (blue * 255.0F), (int) (alpha * 255.0F));
    }

    /** Passes every call on to the real buffer unchanged and keeps a copy of each corner point. */
    private final class Copier implements VertexConsumer {
        private final VertexConsumer real;
        private int open = -1;
        private int fixedColour = WHITE;
        private boolean hasFixedColour;

        Copier(VertexConsumer real) {
            this.real = real;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            real.vertex(x, y, z);
            open = startPoint((float) x, (float) y, (float) z, hasFixedColour ? fixedColour : WHITE);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            real.color(red, green, blue, alpha);
            if (open >= 0) {
                intData[open * INTS] = pack(red, green, blue, alpha);
            }
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            real.uv(u, v);
            if (open >= 0) {
                floatData[open * FLOATS + 3] = u;
                floatData[open * FLOATS + 4] = v;
            }
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            real.overlayCoords(u, v);
            if (open >= 0) {
                intData[open * INTS + 1] = (u & 0xFFFF) | (v & 0xFFFF) << 16;
            }
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            // World light stays on the normal pass; the glow pass is always fully lit.
            real.uv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            real.normal(x, y, z);
            if (open >= 0) {
                int f = open * FLOATS;
                floatData[f + 5] = x;
                floatData[f + 6] = y;
                floatData[f + 7] = z;
            }
            return this;
        }

        @Override
        public void endVertex() {
            real.endVertex();
            open = -1;
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {
            real.defaultColor(red, green, blue, alpha);
            fixedColour = pack(red, green, blue, alpha);
            hasFixedColour = true;
        }

        @Override
        public void unsetDefaultColor() {
            real.unsetDefaultColor();
            hasFixedColour = false;
        }

        @Override
        public void vertex(float x, float y, float z, float red, float green, float blue, float alpha,
                           float u, float v, int overlay, int light, float normalX, float normalY, float normalZ) {
            // Model parts draw through this one call, so keep the real buffer's fast path.
            real.vertex(x, y, z, red, green, blue, alpha, u, v, overlay, light, normalX, normalY, normalZ);
            int p = startPoint(x, y, z, hasFixedColour ? fixedColour : pack(red, green, blue, alpha));
            int f = p * FLOATS;
            floatData[f + 3] = u;
            floatData[f + 4] = v;
            floatData[f + 5] = normalX;
            floatData[f + 6] = normalY;
            floatData[f + 7] = normalZ;
            intData[p * INTS + 1] = overlay;
            open = -1;
        }
    }
}
