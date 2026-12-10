package daamky.ua.utils.render.world.ambience;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.textures.TextureFormat;
import java.util.Arrays;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.system.MemoryStack;
import daamky.ua.utils.render.RenderSampler;

/** Dimasik's 128x128 roof height field, adapted to the 1.21.11 GPU texture API. */
public final class RainRoofHeightmap implements AutoCloseable {
    private static final int SIZE = 128;
    private static final int PIXEL_COUNT = SIZE * SIZE;
    private static final long REFRESH_NS = 100_000_000L;
    private static final float INV_SIZE = 1.0F / SIZE;
    private final int[] cachedX = new int[PIXEL_COUNT];
    private final int[] cachedZ = new int[PIXEL_COUNT];
    private final BlockPos.MutableBlockPos samplePos = new BlockPos.MutableBlockPos();
    private NativeImage image;
    private GpuTexture texture;
    private GpuTextureView view;
    private GpuBuffer uniform;
    private ClientLevel level;
    private int originX;
    private int originZ;
    private int refreshStripe;
    private long nextRefresh;
    private boolean initialized;

    public void update(ClientLevel currentLevel, Vec3 camera, CommandEncoder encoder) {
        if (currentLevel == null || camera == null || encoder == null) return;
        if (level != currentLevel) {
            close();
            level = currentLevel;
        }
        ensureAllocated();
        int nextX = (int)Math.floor(camera.x) - SIZE / 2;
        int nextZ = (int)Math.floor(camera.z) - SIZE / 2;
        long now = System.nanoTime();
        boolean refreshDue = now >= nextRefresh;
        if (!initialized || nextX != originX || nextZ != originZ || refreshDue) {
            originX = nextX;
            originZ = nextZ;
            int minChunkX = originX >> 4;
            int maxChunkX = (originX + SIZE - 1) >> 4;
            int minChunkZ = originZ >> 4;
            int maxChunkZ = (originZ + SIZE - 1) >> 4;
            for (int chunkZ = minChunkZ; chunkZ <= maxChunkZ; chunkZ++) {
                int rowStart = Math.max(originZ, chunkZ << 4);
                int rowEnd = Math.min(originZ + SIZE, (chunkZ + 1) << 4);
                for (int chunkX = minChunkX; chunkX <= maxChunkX; chunkX++) {
                    int colStart = Math.max(originX, chunkX << 4);
                    int colEnd = Math.min(originX + SIZE, (chunkX + 1) << 4);
                    boolean loaded = currentLevel.hasChunkAt(samplePos.set(chunkX << 4, 0, chunkZ << 4));
                    for (int worldZ = rowStart; worldZ < rowEnd; worldZ++) {
                        int py = worldZ & (SIZE - 1);
                        boolean refreshRow = refreshDue && py / 32 == refreshStripe;
                        for (int worldX = colStart; worldX < colEnd; worldX++) {
                            int px = worldX & (SIZE - 1);
                            int index = py * SIZE + px;
                            if (initialized && !refreshRow && cachedX[index] == worldX && cachedZ[index] == worldZ) continue;
                            int encoded = loaded
                                ? Math.clamp(currentLevel.getHeight(Heightmap.Types.MOTION_BLOCKING, worldX, worldZ) + 32768, 0, 65535)
                                : 65535;
                            image.setPixel(px, py, 0xFF000000 | (encoded & 0xFF) << 16 | (encoded >>> 8) << 8);
                            cachedX[index] = worldX;
                            cachedZ[index] = worldZ;
                        }
                    }
                }
            }
            encoder.writeToTexture(texture, image);
            initialized = true;
            if (refreshDue) {
                refreshStripe = (refreshStripe + 1) & 3;
                nextRefresh = now + REFRESH_NS;
            }
        }
        try (MemoryStack stack = MemoryStack.stackPush()) {
            encoder.writeToBuffer(uniform.slice(0L, 16L), Std140Builder.onStack(stack, 16)
                .putVec4(wrap(camera.x), wrap(camera.z), (float)camera.y, INV_SIZE).get());
        }
    }

    public void bind(RenderPass pass) {
        if (uniform == null || view == null) return;
        pass.setUniform("RainRoof", uniform);
        pass.bindTexture("RoofSampler", view, RenderSampler.nearest());
    }

    private static float wrap(double value) {
        return (float)(value - Math.floor(value / SIZE) * SIZE);
    }

    private void ensureAllocated() {
        if (image != null) return;
        Arrays.fill(cachedX, Integer.MIN_VALUE);
        Arrays.fill(cachedZ, Integer.MIN_VALUE);
        image = new NativeImage(NativeImage.Format.RGBA, SIZE, SIZE, false);
        texture = RenderSystem.getDevice().createTexture(() -> "dimasik:rain_roof_heightmap", 5, TextureFormat.RGBA8, SIZE, SIZE, 1, 1);
        view = RenderSystem.getDevice().createTextureView(texture);
        uniform = RenderSystem.getDevice().createBuffer(() -> "dimasik:rain_roof_uniform", 136, 16L);
    }

    @Override
    public void close() {
        if (view != null) view.close();
        if (texture != null) texture.close();
        if (image != null) image.close();
        if (uniform != null && !uniform.isClosed()) uniform.close();
        view = null;
        texture = null;
        image = null;
        uniform = null;
        level = null;
        initialized = false;
        nextRefresh = 0L;
        refreshStripe = 0;
    }
}
