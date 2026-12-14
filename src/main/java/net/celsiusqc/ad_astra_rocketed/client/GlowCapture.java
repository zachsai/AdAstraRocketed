package net.celsiusqc.ad_astra_rocketed.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;

/**
 * Helper for the glowing antenna tip.
 *
 * While Ad Astra draws the rocket, the buffer for the rocket texture is
 * wrapped so every vertex goes to the normal buffer as usual and is also
 * copied here. The copies already have the full pose applied (position,
 * tilt, launch shake), so afterwards they can be drawn a second time with
 * the glow texture in RenderType.eyes at full brightness, exactly on top of
 * the first pass. The glow sheet is transparent everywhere except the centre
 * tip, so only the tip shows up lit.
 *
 * The copies are drawn after the first pass has finished instead of at the
 * same time, because Minecraft's shared draw buffer can only hold one of
 * these render types at once.
 */
final class GlowCapture {

    private static final int FLOATS_PER_VERTEX = 8; // x, y, z, u, v, nx, ny, nz
    private static final int INTS_PER_VERTEX = 2;   // colour, overlay

    private final RenderType baseType;
    private float[] floats = new float[FLOATS_PER_VERTEX * 256];
    private int[] ints = new int[INTS_PER_VERTEX * 256];
    private int count;

    GlowCapture(RenderType baseType) {
        this.baseType = baseType;
    }

    /**
     * Wraps {@code source} so that the buffer for the rocket texture also records
     * into this capture. Every other render type passes straight through.
     */
    MultiBufferSource wrap(MultiBufferSource source) {
        return type -> {
            VertexConsumer normal = source.getBuffer(type);
            return type.equals(baseType) ? new Recorder(normal) : normal;
        };
    }

    /** Draws the recorded vertices again with the glow texture, fully lit. */
    void drawGlow(MultiBufferSource source, ResourceLocation glowTexture) {
        if (count == 0) {
            return;
        }
        VertexConsumer glow = source.getBuffer(RenderType.eyes(glowTexture));
        for (int i = 0; i < count; i++) {
            int f = i * FLOATS_PER_VERTEX;
            int n = i * INTS_PER_VERTEX;
            glow.addVertex(floats[f], floats[f + 1], floats[f + 2], ints[n],
                    floats[f + 3], floats[f + 4], ints[n + 1], LightTexture.FULL_BRIGHT,
                    floats[f + 5], floats[f + 6], floats[f + 7]);
        }
        count = 0;
    }

    /** True if the glow texture exists in the loaded resources. Missing means: skip the glow pass. */
    static boolean textureExists(ResourceLocation texture) {
        try {
            return Minecraft.getInstance().getResourceManager().getResource(texture).isPresent();
        } catch (RuntimeException e) {
            return false;
        }
    }

    private int newVertex(float x, float y, float z) {
        if ((count + 1) * FLOATS_PER_VERTEX > floats.length) {
            floats = Arrays.copyOf(floats, floats.length * 2);
            ints = Arrays.copyOf(ints, ints.length * 2);
        }
        int i = count++;
        int f = i * FLOATS_PER_VERTEX;
        floats[f] = x;
        floats[f + 1] = y;
        floats[f + 2] = z;
        // Sensible defaults in case a caller skips an element.
        floats[f + 3] = 0.0F;
        floats[f + 4] = 0.0F;
        floats[f + 5] = 0.0F;
        floats[f + 6] = 1.0F;
        floats[f + 7] = 0.0F;
        ints[i * INTS_PER_VERTEX] = 0xFFFFFFFF;
        ints[i * INTS_PER_VERTEX + 1] = 0;
        return i;
    }

    /** Forwards everything to the normal buffer unchanged and keeps a copy. */
    private final class Recorder implements VertexConsumer {
        private final VertexConsumer normal;
        private int current = -1;

        Recorder(VertexConsumer normal) {
            this.normal = normal;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            normal.addVertex(x, y, z);
            current = newVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int red, int green, int blue, int alpha) {
            normal.setColor(red, green, blue, alpha);
            if (current >= 0) {
                ints[current * INTS_PER_VERTEX] = (alpha & 0xFF) << 24 | (red & 0xFF) << 16 | (green & 0xFF) << 8 | (blue & 0xFF);
            }
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            normal.setUv(u, v);
            if (current >= 0) {
                floats[current * FLOATS_PER_VERTEX + 3] = u;
                floats[current * FLOATS_PER_VERTEX + 4] = v;
            }
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            normal.setUv1(u, v);
            if (current >= 0) {
                ints[current * INTS_PER_VERTEX + 1] = (u & 0xFFFF) | (v & 0xFFFF) << 16;
            }
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            // Light: the normal pass keeps the world light; the glow pass uses full brightness.
            normal.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            normal.setNormal(x, y, z);
            if (current >= 0) {
                int f = current * FLOATS_PER_VERTEX;
                floats[f + 5] = x;
                floats[f + 6] = y;
                floats[f + 7] = z;
            }
            return this;
        }

        @Override
        public void addVertex(float x, float y, float z, int color, float u, float v,
                              int packedOverlay, int packedLight, float normalX, float normalY, float normalZ) {
            normal.addVertex(x, y, z, color, u, v, packedOverlay, packedLight, normalX, normalY, normalZ);
            int i = newVertex(x, y, z);
            int f = i * FLOATS_PER_VERTEX;
            floats[f + 3] = u;
            floats[f + 4] = v;
            floats[f + 5] = normalX;
            floats[f + 6] = normalY;
            floats[f + 7] = normalZ;
            ints[i * INTS_PER_VERTEX] = color;
            ints[i * INTS_PER_VERTEX + 1] = packedOverlay;
            current = -1;
        }
    }
}
