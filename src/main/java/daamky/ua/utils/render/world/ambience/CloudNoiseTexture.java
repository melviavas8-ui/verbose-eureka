package daamky.ua.utils.render.world.ambience;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import daamky.ua.utils.render.RenderSampler;

/** Exact tiled 64^3 noise atlas used by Dimasik's volumetric cloud shader. */
final class CloudNoiseTexture implements AutoCloseable {
    private static final int SIZE = 64;
    private GpuTexture texture;
    private GpuTextureView view;

    void ensureUploaded(CommandEncoder encoder) {
        if (texture != null && !texture.isClosed() && view != null && !view.isClosed()) return;
        close();
        try (NativeImage image = new NativeImage(NativeImage.Format.RGBA, 528, 528, false)) {
            for (int slice = 0; slice < SIZE; slice++) {
                int tileX = (slice & 7) * 66;
                int tileY = (slice >> 3) * 66;
                for (int y = 0; y < 66; y++) {
                    for (int x = 0; x < 66; x++) {
                        int current = noiseByte(x - 1, y - 1, slice);
                        int next = noiseByte(x - 1, y - 1, slice + 1);
                        image.setPixel(tileX + x, tileY + y, 0xFF000000 | (current << 16) | (next << 8));
                    }
                }
            }
            texture = RenderSystem.getDevice().createTexture(() -> "dimasik:volumetric_cloud_noise", 5, TextureFormat.RGBA8, 528, 528, 1, 1);
            view = RenderSystem.getDevice().createTextureView(texture);
            encoder.writeToTexture(texture, image);
        } catch (Throwable error) {
            close();
            throw error;
        }
    }

    void bind(RenderPass pass) {
        if (view != null) pass.bindTexture("CloudNoiseSampler", view, RenderSampler.linear());
    }

    private static int noiseByte(int x, int y, int z) {
        int hash = (x & 63) * -1918454973 ^ (y & 63) * -669632447 ^ (z & 63) * -887442657;
        hash ^= hash >>> 16;
        hash *= 2146121005;
        hash ^= hash >>> 15;
        hash *= -2073254261;
        return (hash ^ hash >>> 16) >>> 24;
    }

    @Override
    public void close() {
        if (view != null) view.close();
        if (texture != null) texture.close();
        view = null;
        texture = null;
    }
}
