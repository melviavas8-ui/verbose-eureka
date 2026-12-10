package daamky.ua.api.module.impl.visual;

import daamky.ua.api.events.annotation.SubscribeEvent;
import daamky.ua.api.events.impl.WorldRenderEvent;
import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleCategory;
import daamky.ua.api.settings.impl.BooleanSetting;
import daamky.ua.api.settings.impl.ColorSetting;
import daamky.ua.api.settings.impl.ModeSetting;
import daamky.ua.api.settings.impl.NumberSetting;
import daamky.ua.utils.render.Render3D;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.util.Mth;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/**
 * Neon rain: glowing streaks, ripples on impact and soft reflective puddles.
 * Everything is drawn through the shared Render3D queues (one line per drop, flat gradient quads for puddles),
 * with hard caps on drops, ripples and puddles so the cost stays tiny.
 */
public class Rain extends Module {
   private final ColorSetting color = this.register(new ColorSetting("Color", "Rain colour.", new Color(120, 190, 255)));
   private final BooleanSetting rainbow = this.register(new BooleanSetting("Rainbow", "Slowly cycles the colour.", false));
   private final NumberSetting fallSpeed = this.register(new NumberSetting("Fall speed", "How fast the drops fall.", 1.0, 0.3, 3.0, 0.05));
   private final NumberSetting density = this.register(new NumberSetting("Density", "Number of drops around you.", 260.0, 40.0, 700.0, 10.0));
   private final NumberSetting length = this.register(new NumberSetting("Streak length", "Length of a drop.", 1.1, 0.3, 3.0, 0.1));
   private final NumberSetting radius = this.register(new NumberSetting("Radius", "How far from you rain falls.", 14.0, 6.0, 28.0, 1.0));
   private final NumberSetting wind = this.register(new NumberSetting("Wind", "Sideways drift.", 0.15, 0.0, 1.0, 0.05));
   private final BooleanSetting glow = this.register(new BooleanSetting("Glow", "Soft halo around each drop.", true));
   private final BooleanSetting ripples = this.register(new BooleanSetting("Ripples", "Rings where drops hit.", true));
   private final BooleanSetting floor = this.register(new BooleanSetting("Wet floor", "Covers the whole ground with reflective water.", true));
   private final ModeSetting quality = this.register(new ModeSetting("Quality", "Floor detail. Lower is cheaper.", "Medium", "Low", "Medium", "High"));
   private final NumberSetting floorRadius = this.register(new NumberSetting("Floor radius", "How far the wet floor reaches.", 14.0, 6.0, 24.0, 1.0));
   private final NumberSetting floorOpacity = this.register(new NumberSetting("Water opacity", "How strong the water looks.", 0.55, 0.1, 0.9, 0.05));
   private final NumberSetting reflection = this.register(new NumberSetting("Reflection", "Mirror-like sheen at a distance.", 0.7, 0.0, 1.0, 0.05));
   private final BooleanSetting puddles = this.register(new BooleanSetting("Puddles", "Reflective puddles on the ground.", true));
   private final NumberSetting puddleCount = this.register(new NumberSetting("Puddle count", "Puddles around you.", 28.0, 4.0, 60.0, 1.0));
   private final BooleanSetting indoorsOff = this.register(new BooleanSetting("Only outdoors", "No rain under a roof.", true));

   private static final int MAX_RIPPLES = 110;
   private final Random random = new Random();
   private final List<Drop> drops = new ArrayList<>();
   private final List<Ripple> ripplesList = new ArrayList<>();
   private final List<Puddle> puddleList = new ArrayList<>();
   private float wet;
   private double[] floorY = new double[0];
   private boolean[] floorOk = new boolean[0];
   private int floorN;
   private int floorCell = 2;
   private double floorX0, floorZ0;
   private long floorBuilt;
   private long last;

   public Rain() {
      super("Rain", "Neon rain with ripples and reflective puddles.", ModuleCategory.VISUAL);
   }

   private static final class Drop {
      double x, y, z, ground;
      float speed;
   }

   private static final class Ripple {
      final double x, y, z;
      float age;

      Ripple(double x, double y, double z) {
         this.x = x;
         this.y = y;
         this.z = z;
      }
   }

   private static final class Puddle {
      final double x, y, z;
      final float size;
      final float[] shape = new float[8];
      float alpha;

      Puddle(double x, double y, double z, float size, Random r) {
         this.x = x;
         this.y = y;
         this.z = z;
         this.size = size;
         for (int i = 0; i < 8; i++) {
            this.shape[i] = 0.62F + r.nextFloat() * 0.5F;
         }
      }
   }

   @Override
   protected void onDisable() {
      this.drops.clear();
      this.ripplesList.clear();
      this.puddleList.clear();
      this.wet = 0.0F;
      this.floorOk = new boolean[0];
      this.floorN = 0;
   }

   private int baseColor() {
      if (this.rainbow.getValue()) {
         return Color.HSBtoRGB((System.currentTimeMillis() % 12000L) / 12000.0F, 0.55F, 1.0F) & 0xFFFFFF;
      }

      return this.color.getValue().getRGB() & 0xFFFFFF;
   }

   private static int argb(int rgb, float alpha) {
      int a = Mth.clamp(Math.round(alpha * 255.0F), 0, 255);
      return a << 24 | rgb & 0xFFFFFF;
   }

   private static int lighten(int rgb, float t) {
      int r = (rgb >> 16 & 255) + Math.round((255 - (rgb >> 16 & 255)) * t);
      int g = (rgb >> 8 & 255) + Math.round((255 - (rgb >> 8 & 255)) * t);
      int b = (rgb & 255) + Math.round((255 - (rgb & 255)) * t);
      return r << 16 | g << 8 | b;
   }

   /** Surface height of a column or Double.NaN when the column is covered / unsuitable. */
   private double surface(Minecraft mc, int x, int z, double camY) {
      int h = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
      if (this.indoorsOff.getValue() && h > camY + 2.0) {
         return Double.NaN;
      }

      return h;
   }

   private void respawn(Minecraft mc, Drop d, Vec3 cam, boolean initial) {
      double r = this.radius.getValue();
      for (int tries = 0; tries < 6; tries++) {
         double a = this.random.nextDouble() * Math.PI * 2.0;
         double dist = Math.sqrt(this.random.nextDouble()) * r;
         double x = cam.x + Math.cos(a) * dist;
         double z = cam.z + Math.sin(a) * dist;
         double ground = this.surface(mc, Mth.floor(x), Mth.floor(z), cam.y);
         if (Double.isNaN(ground)) {
            continue;
         }

         d.x = x;
         d.z = z;
         d.ground = ground;
         double top = Math.max(cam.y + 14.0, ground + 4.0);
         d.y = initial ? ground + this.random.nextDouble() * (top - ground) : top + this.random.nextDouble() * 4.0;
         d.speed = 0.75F + this.random.nextFloat() * 0.5F;
         return;
      }

      d.ground = Double.NaN;
      d.y = -1000.0;
   }

   private void ensureDrops(Minecraft mc, Vec3 cam) {
      int want = (int)this.density.getValue().doubleValue();
      while (this.drops.size() < want) {
         Drop d = new Drop();
         this.respawn(mc, d, cam, true);
         this.drops.add(d);
      }

      while (this.drops.size() > want) {
         this.drops.remove(this.drops.size() - 1);
      }
   }

   private void spawnPuddle(Minecraft mc, Vec3 cam) {
      double r = this.radius.getValue();
      double a = this.random.nextDouble() * Math.PI * 2.0;
      double dist = 1.5 + Math.sqrt(this.random.nextDouble()) * r;
      int bx = Mth.floor(cam.x + Math.cos(a) * dist);
      int bz = Mth.floor(cam.z + Math.sin(a) * dist);
      double ground = this.surface(mc, bx, bz, cam.y);
      if (Double.isNaN(ground)) {
         return;
      }

      BlockPos below = new BlockPos(bx, (int)ground - 1, bz);
      if (!mc.level.getBlockState(below).isFaceSturdy(mc.level, below, Direction.UP) || !mc.level.getFluidState(below).isEmpty()) {
         return;
      }

      this.puddleList.add(new Puddle(bx + 0.5 + (this.random.nextDouble() - 0.5) * 0.5, ground + 0.012, bz + 0.5 + (this.random.nextDouble() - 0.5) * 0.5,
         0.55F + this.random.nextFloat() * 0.85F, this.random));
   }

   @SubscribeEvent
   private void onWorldRender(WorldRenderEvent event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player == null || mc.level == null) {
         return;
      }

      long now = System.nanoTime();
      float dt = this.last == 0L ? 0.016F : Math.min(0.05F, (now - this.last) / 1.0E9F);
      this.last = now;
      Vec3 cam = mc.gameRenderer.getMainCamera().position();
      int base = this.baseColor();
      float speedMul = this.fallSpeed.getFloat();
      float len = this.length.getFloat();
      double windX = this.wind.getValue() * 0.6;
      double maxDist = this.radius.getValue() + 2.0;

      this.wet = Math.min(1.0F, this.wet + dt * 0.35F);
      this.ensureDrops(mc, cam);

      // ---- drops ----
      for (Drop d : this.drops) {
         if (Double.isNaN(d.ground) || Math.abs(d.x - cam.x) > maxDist || Math.abs(d.z - cam.z) > maxDist) {
            this.respawn(mc, d, cam, false);
            continue;
         }

         d.y -= 22.0 * speedMul * d.speed * dt;
         d.x += windX * dt * 6.0;
         if (d.y <= d.ground) {
            if (this.ripples.getValue() && this.ripplesList.size() < MAX_RIPPLES && this.random.nextInt(this.floor.getValue() ? 2 : 4) == 0
               && Math.hypot(d.x - cam.x, d.z - cam.z) < 12.0) {
               this.ripplesList.add(new Ripple(d.x, d.ground + 0.015, d.z));
            }

            this.respawn(mc, d, cam, false);
            continue;
         }

         double tailY = Math.min(d.y + len, d.y + 3.0);
         double tailX = d.x - windX * 0.25;
         Vec3 head = new Vec3(d.x, d.y, d.z);
         Vec3 tail = new Vec3(tailX, tailY, d.z);
         float fade = 1.0F - (float)Mth.clamp(Math.hypot(d.x - cam.x, d.z - cam.z) / maxDist, 0.0, 1.0) * 0.7F;
         int bright = lighten(base, 0.55F);
         if (this.glow.getValue()) {
            Render3D.LINE_DEPTH.add(new Render3D.Line(null, head, tail, argb(base, 0.20F * fade), argb(base, 0.0F), 3.4F));
         }

         Render3D.LINE_DEPTH.add(new Render3D.Line(null, head, tail, argb(bright, 0.95F * fade), argb(base, 0.0F), 1.1F));
      }

      // ---- ripples ----
      for (int i = this.ripplesList.size() - 1; i >= 0; i--) {
         Ripple r = this.ripplesList.get(i);
         r.age += dt;
         float t = r.age / 0.7F;
         if (t >= 1.0F) {
            this.ripplesList.remove(i);
            continue;
         }

         float radius = 0.08F + t * 0.55F;
         float alpha = (1.0F - t) * (1.0F - t) * 0.85F;
         int ringColor = argb(lighten(base, 0.45F), alpha);
         int segs = 12;
         Vec3 prev = null;
         for (int s = 0; s <= segs; s++) {
            double ang = s * Math.PI * 2.0 / segs;
            Vec3 p = new Vec3(r.x + Math.cos(ang) * radius, r.y, r.z + Math.sin(ang) * radius);
            if (prev != null) {
               Render3D.LINE_DEPTH.add(new Render3D.Line(null, prev, p, ringColor, ringColor, 1.0F));
            }

            prev = p;
         }
      }

      // ---- wet floor ----
      if (this.floor.getValue()) {
         this.drawFloor(mc, cam, base);
      }

      // ---- puddles ----
      if (this.puddles.getValue()) {
         int want = (int)this.puddleCount.getValue().doubleValue();
         if (this.puddleList.size() < want && this.random.nextInt(6) == 0) {
            this.spawnPuddle(mc, cam);
         }

         for (int i = this.puddleList.size() - 1; i >= 0; i--) {
            Puddle p = this.puddleList.get(i);
            double dist = Math.hypot(p.x - cam.x, p.z - cam.z);
            boolean keep = dist <= maxDist + 4.0 && i < want + 4;
            p.alpha = Mth.clamp(p.alpha + (keep ? dt * 0.5F : -dt * 0.9F), 0.0F, 1.0F);
            if (!keep && p.alpha <= 0.0F) {
               this.puddleList.remove(i);
               continue;
            }

            float a = Math.min(p.alpha, this.wet) * (float)Mth.clamp(1.0 - dist / (maxDist + 4.0) * 0.5, 0.2, 1.0);
            if (a <= 0.01F) {
               continue;
            }

            this.drawPuddle(p, base, a);
         }
      }
   }

   private void rebuildFloor(Minecraft mc, Vec3 cam) {
      this.floorCell = this.quality.is("Low") ? 3 : (this.quality.is("High") ? 1 : 2);
      double r = this.floorRadius.getValue();
      int n = (int)(r * 2.0 / this.floorCell) + 1;
      if (this.floorOk.length != n * n) {
         this.floorOk = new boolean[n * n];
         this.floorY = new double[n * n];
      }

      this.floorN = n;
      this.floorX0 = Math.floor(cam.x / this.floorCell) * this.floorCell - (n / 2) * this.floorCell;
      this.floorZ0 = Math.floor(cam.z / this.floorCell) * this.floorCell - (n / 2) * this.floorCell;
      boolean indoorsOff = this.indoorsOff.getValue();
      for (int i = 0; i < n; i++) {
         for (int j = 0; j < n; j++) {
            int idx = i * n + j;
            this.floorOk[idx] = false;
            int bx = Mth.floor(this.floorX0 + i * this.floorCell + this.floorCell / 2.0);
            int bz = Mth.floor(this.floorZ0 + j * this.floorCell + this.floorCell / 2.0);
            int h = mc.level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz);
            if (indoorsOff && h > cam.y + 2.0) {
               continue;
            }

            for (int k = 0; k < 3; k++) {
               BlockPos pos = new BlockPos(bx, h - 1 - k, bz);
               if (!mc.level.getFluidState(pos).isEmpty()) {
                  break;
               }

               VoxelShape shape = mc.level.getBlockState(pos).getCollisionShape(mc.level, pos);
               if (!shape.isEmpty()) {
                  double y = pos.getY() + shape.max(Direction.Axis.Y);
                  if (y > cam.y - 12.0 && y < cam.y + 3.0) {
                     this.floorY[idx] = y;
                     this.floorOk[idx] = true;
                  }

                  break;
               }
            }
         }
      }

      this.floorBuilt = System.nanoTime();
   }

   private void drawFloor(Minecraft mc, Vec3 cam, int base) {
      long now = System.nanoTime();
      boolean moved = this.floorN == 0 || Math.abs(cam.x - (this.floorX0 + this.floorN * this.floorCell / 2.0)) > this.floorCell * 1.5
         || Math.abs(cam.z - (this.floorZ0 + this.floorN * this.floorCell / 2.0)) > this.floorCell * 1.5;
      if (moved || now - this.floorBuilt > 500_000_000L) {
         this.rebuildFloor(mc, cam);
      }

      float t = (now / 1_000_000L % 100000L) / 1000.0F;
      float opacity = this.floorOpacity.getFloat() * this.wet;
      float refl = this.reflection.getFloat();
      double r = this.floorRadius.getValue();
      int sky = lighten(base, 0.35F);
      int n = this.floorN;
      int cell = this.floorCell;
      for (int i = 0; i < n; i++) {
         for (int j = 0; j < n; j++) {
            int idx = i * n + j;
            if (!this.floorOk[idx]) {
               continue;
            }

            double x0 = this.floorX0 + i * cell, z0 = this.floorZ0 + j * cell;
            double y = this.floorY[idx];
            double[] cx = {x0, x0 + cell, x0 + cell, x0};
            double[] cz = {z0, z0, z0 + cell, z0 + cell};
            int[] wetCol = new int[4];
            int[] glossCol = new int[4];
            Vec3[] pa = new Vec3[4];
            Vec3[] pb = new Vec3[4];
            for (int c = 0; c < 4; c++) {
               double d = Math.hypot(cx[c] - cam.x, cz[c] - cam.z);
               float edge = 1.0F - Mth.clamp((float)((d - r * 0.65) / (r * 0.35)), 0.0F, 1.0F);
               edge = edge * edge * (3.0F - 2.0F * edge);
               double dy = Math.max(0.5, cam.y - y);
               float cosT = (float)(dy / Math.sqrt(d * d + dy * dy));
               float fres = (float)Math.pow(1.0F - cosT, 2.2);
               float n1 = 0.5F + 0.5F * Mth.sin((float)(cx[c] * 0.85 + t * 0.9)) * Mth.cos((float)(cz[c] * 0.7 - t * 0.8));
               float n2 = 0.5F + 0.5F * Mth.sin((float)(cx[c] * 2.3 - t * 1.7) + (float)(cz[c] * 1.9));
               float shimmer = 0.55F + 0.45F * (n1 * 0.7F + n2 * 0.3F);
               float gloss = opacity * edge * (0.12F + refl * 0.88F * fres) * shimmer;
               float dark = opacity * edge * (0.50F - 0.25F * fres);
               glossCol[c] = argb(sky, Math.min(0.85F, gloss));
               wetCol[c] = argb(0x050810, Math.min(0.80F, dark));
               pa[c] = new Vec3(cx[c], y + 0.008, cz[c]);
               pb[c] = new Vec3(cx[c], y + 0.014, cz[c]);
            }

            Render3D.GRADIENT_QUAD_DEPTH.add(new Render3D.GradientQuad(pa[0], pa[1], pa[2], pa[3], wetCol[0], wetCol[1], wetCol[2], wetCol[3]));
            Render3D.GRADIENT_QUAD_DEPTH.add(new Render3D.GradientQuad(pb[0], pb[1], pb[2], pb[3], glossCol[0], glossCol[1], glossCol[2], glossCol[3]));
         }
      }
   }

   private void drawPuddle(Puddle p, int base, float a) {
      Vec3 center = new Vec3(p.x, p.y, p.z);
      int core = argb(lighten(base, 0.25F), 0.30F * a);
      int mid = argb(base, 0.16F * a);
      int edge = argb(base, 0.0F);
      Vec3[] ring = new Vec3[8];
      for (int i = 0; i < 8; i++) {
         double ang = i * Math.PI / 4.0;
         double rad = p.size * p.shape[i];
         ring[i] = new Vec3(p.x + Math.cos(ang) * rad, p.y, p.z + Math.sin(ang) * rad);
      }

      // wet dark base + neon sheen, fading to transparent at the rim so the edge looks soft
      for (int i = 0; i < 8; i++) {
         Vec3 a0 = ring[i];
         Vec3 a1 = ring[(i + 1) % 8];
         Render3D.GRADIENT_QUAD_DEPTH.add(new Render3D.GradientQuad(center, a0, a1, a1, core, mid, mid, mid));
         Vec3 b0 = new Vec3(p.x + (a0.x - p.x) * 1.25, p.y, p.z + (a0.z - p.z) * 1.25);
         Vec3 b1 = new Vec3(p.x + (a1.x - p.x) * 1.25, p.y, p.z + (a1.z - p.z) * 1.25);
         Render3D.GRADIENT_QUAD_DEPTH.add(new Render3D.GradientQuad(a0, b0, b1, a1, mid, edge, edge, mid));
      }
   }
}
