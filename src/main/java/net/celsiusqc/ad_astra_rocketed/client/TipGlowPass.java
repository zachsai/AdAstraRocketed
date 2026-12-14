package net.celsiusqc.ad_astra_rocketed.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

import java.util.Arrays;

/**
 * Draws the glowing antenna tip as a second pass over the rocket, like the
 * glowing eyes of an Enderman.
 *
 * <p>While Ad Astra draws the rocket normally, every vertex it writes for the
 * rocket texture is also copied here, already moved into place by the same pose
 * stack (so launch shake and tilt are included). Afterwards the copy is drawn
 * again with {@link RenderType#eyes} using the glow sheet at full brightness.
 * The glow sheet is see-through everywhere except the centre tip, so only the
 * tip lights up.
 *
 * <p>The copy is replayed after the normal draw instead of being written to the
 * glow buffer at the same time, because asking the game for a second buffer in
 * the middle of a draw can close the first one.
 *
 * <p>One instance belongs to one renderer and is only used on the render thread.
 */
final class TipGlowPass {

    private static final int FLOATS_PER_VERTEX = 8; // x y z u v nx ny nz
    private static final int INTS_PER_VERTEX = 2;   // colour, overlay

    private final ResourceLocation glowTexture;
    private float[] floats = new float[FLOATS_PER_VERTEX * 1024];
    private int[] ints = new int[INTS_PER_VERTEX * 1024];
    private int count;

    TipGlowPass(ResourceLocation glowTexture) {
        this.glowTexture = glowTexture;
    }

    /** False when the glow sheet cannot be loaded, so the glow pass is skipped. */
    boolean isAvailable() {
        return Minecraft.getInstance().getTextureManager().getTexture(glowTexture)
                != MissingTextureAtlasSprite.getTexture();
    }

    /**
     * A buffer source that behaves exactly like {@code delegate}, except that
     * vertices written for {@code target} are also recorded here.
     */
    MultiBufferSource recording(MultiBufferSource delegate, RenderType target) {
        count = 0;
        return type -> {
            VertexConsumer buffer = delegate.getBuffer(type);
            return type.equals(target) ? new Tee(buffer) : buffer;
        };
    }

    /** Draws what was recorded with the glow sheet at full brightness, then forgets it. */
    void drawGlow(MultiBufferSource bufferSource) {
        if (count == 0) {
            return;
        }
        VertexConsumer glow = bufferSource.getBuffer(RenderType.eyes(glowTexture));
        for (int i = 0; i < count; i++) {
            int f = i * FLOATS_PER_VERTEX;
            int n = i * INTS_PER_VERTEX;
            glow.addVertex(floats[f], floats[f + 1], floats[f + 2], ints[n], floats[f + 3], floats[f + 4],
                    ints[n + 1], LightTexture.FULL_BRIGHT, floats[f + 5], floats[f + 6], floats[f + 7]);
        }
        count = 0;
    }

    /** Forgets anything recorded, for example after the normal draw failed. */
    void clear() {
        count = 0;
    }

    private void startVertex(float x, float y, float z) {
        if ((count + 1) * FLOATS_PER_VERTEX > floats.length) {
            floats = Arrays.copyOf(floats, floats.length * 2);
            ints = Arrays.copyOf(ints, ints.length * 2);
        }
        int f = count * FLOATS_PER_VERTEX;
        int n = count * INTS_PER_VERTEX;
        floats[f] = x;
        floats[f + 1] = y;
        floats[f + 2] = z;
        floats[f + 3] = 0.0F;
        floats[f + 4] = 0.0F;
        floats[f + 5] = 0.0F;
        floats[f + 6] = 1.0F;
        floats[f + 7] = 0.0F;
        ints[n] = -1;
        ints[n + 1] = OverlayTexture.NO_OVERLAY;
        count++;
    }

    private int lastFloat() {
        return (count - 1) * FLOATS_PER_VERTEX;
    }

    private int lastInt() {
        return (count - 1) * INTS_PER_VERTEX;
    }

    /** Passes every call on to the real buffer unchanged and keeps a copy of the vertex. */
    private final class Tee implements VertexConsumer {
        private final VertexConsumer out;

        Tee(VertexConsumer out) {
            this.out = out;
        }

        @Override
        public void addVertex(float x, float y, float z, int color, float u, float v, int overlay, int light,
                              float nx, float ny, float nz) {
            out.addVertex(x, y, z, color, u, v, overlay, light, nx, ny, nz);
            startVertex(x, y, z);
            int f = lastFloat();
            int n = lastInt();
            floats[f + 3] = u;
            floats[f + 4] = v;
            floats[f + 5] = nx;
            floats[f + 6] = ny;
            floats[f + 7] = nz;
            ints[n] = color;
            ints[n + 1] = overlay;
        }

        @Override
        public VertexConsumer addVertex(float x, float y, float z) {
            out.addVertex(x, y, z);
            startVertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer setColor(int r, int g, int b, int a) {
            out.setColor(r, g, b, a);
            if (count > 0) {
                ints[lastInt()] = ((a & 255) << 24) | ((r & 255) << 16) | ((g & 255) << 8) | (b & 255);
            }
            return this;
        }

        @Override
        public VertexConsumer setUv(float u, float v) {
            out.setUv(u, v);
            if (count > 0) {
                floats[lastFloat() + 3] = u;
                floats[lastFloat() + 4] = v;
            }
            return this;
        }

        @Override
        public VertexConsumer setUv1(int u, int v) {
            out.setUv1(u, v);
            if (count > 0) {
                ints[lastInt() + 1] = (u & 65535) | ((v & 65535) << 16);
            }
            return this;
        }

        @Override
        public VertexConsumer setUv2(int u, int v) {
            // Light is replaced by full brightness in the glow pass, so it is not kept.
            out.setUv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer setNormal(float x, float y, float z) {
            out.setNormal(x, y, z);
            if (count > 0) {
                floats[lastFloat() + 5] = x;
                floats[lastFloat() + 6] = y;
                floats[lastFloat() + 7] = z;
            }
            return this;
        }
    }
}
