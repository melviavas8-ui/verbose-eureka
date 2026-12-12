package daamky.ua.api.module.impl.visual;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import daamky.ua.api.events.impl.WorldRenderEvent;
import daamky.ua.utils.render.WorldVertex;
import daamky.ua.utils.render.pipeline.ClientPipelines;
import daamky.ua.utils.sounds.SoundManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Kill effect scene: a guy flies in next to the victim, burns it with lasers from his eyes and flies away.
 * Everything is drawn as real world geometry (billboard sprite, beam ribbons, glows), not as a screen overlay.
 */
final class EyeLaserKillEffect {
   private static final Identifier GUY = Identifier.fromNamespaceAndPath("daamky", "textures/features/killeffect/laser_guy.png");
   private static final Identifier BEAM = Identifier.fromNamespaceAndPath("daamky", "textures/features/killeffect/laser_beam.png");
   private static final Identifier GLOW = Identifier.fromNamespaceAndPath("daamky", "textures/particles/glow.png");

   private static final float ASPECT = 337.0F / 1024.0F;
   // Eye positions on the sprite, as fractions of the image (measured on the cutout).
   private static final float EYE_LEFT_U = 0.46F;
   private static final float EYE_RIGHT_U = 0.584F;
   private static final float EYE_V = 0.063F;

   private static final float FLY_IN = 0.85F;
   private static final float LASER_END = 2.55F;
   private static final float TOTAL = 3.4F;
   private static final int MAX_SCENES = 3;
   private static final int SPARKS = 14;

   private final Map<Integer, Hit> hits = new HashMap<>();
   private final List<Scene> scenes = new ArrayList<>();
   private final Random random = new Random();

   void clear() {
      this.hits.clear();
      this.scenes.clear();
   }

   static boolean matches(Minecraft mc, Entity entity, boolean players, boolean mobs, boolean animals) {
      if (entity == null || entity == mc.player) {
         return false;
      } else if (entity instanceof Player) {
         return players;
      } else if (entity instanceof Animal) {
         return animals;
      } else {
         return entity instanceof Mob && mobs;
      }
   }

   void onAttack(LivingEntity target) {
      if (target != null && target.isAlive() && target.getHealth() > 0.0F) {
         this.hits.put(target.getId(), new Hit(System.currentTimeMillis(), target.position(), target.getBbHeight()));
      }
   }

   void tick(Minecraft mc, boolean sounds, float volume) {
      if (mc.level == null || mc.player == null) {
         this.clear();
         return;
      }

      long now = System.currentTimeMillis();
      Iterator<Map.Entry<Integer, Hit>> iterator = this.hits.entrySet().iterator();
      while (iterator.hasNext()) {
         Map.Entry<Integer, Hit> entry = iterator.next();
         Hit hit = entry.getValue();
         if (now - hit.time > 8000L) {
            iterator.remove();
            continue;
         }

         Entity entity = mc.level.getEntity(entry.getKey());
         if (!(entity instanceof LivingEntity living)) {
            iterator.remove();
            continue;
         }

         if (living.isAlive() && living.getHealth() > 0.0F) {
            hit.position = living.position();
            hit.height = living.getBbHeight();
            continue;
         }

         this.spawn(mc, living.position(), living.getBbHeight());
         if (sounds) {
            SoundManager.playSoundDirect(SoundManager.KILL_V1, Mth.clamp(volume, 0.0F, 1.0F), 1.0F);
         }

         iterator.remove();
      }
   }

   private void spawn(Minecraft mc, Vec3 victimBase, float victimHeight) {
      if (this.scenes.size() >= MAX_SCENES) {
         this.scenes.remove(0);
      }

      Vec3 toPlayer = mc.player.position().subtract(victimBase);
      double yaw = Math.atan2(toPlayer.z, toPlayer.x) + (this.random.nextBoolean() ? 1.0 : -1.0) * Math.toRadians(25.0 + this.random.nextDouble() * 25.0);
      Vec3 horizontal = new Vec3(Math.cos(yaw), 0.0, Math.sin(yaw));
      Vec3 hoverBase = victimBase.add(horizontal.scale(3.6)).add(0.0, 0.9, 0.0);
      this.scenes.add(new Scene(System.nanoTime(), victimBase, Math.max(victimHeight, 0.6F), hoverBase, horizontal, this.random.nextBoolean() ? 1.0F : -1.0F));
   }

   void render(Minecraft mc, WorldRenderEvent event, int laserRgb, float guyHeight, boolean sparks) {
      if (this.scenes.isEmpty() || mc.level == null || mc.gameRenderer == null) {
         return;
      }

      Camera camera = mc.gameRenderer.getMainCamera();
      Vec3 cam = camera.position();
      Quaternionf camRot = camera.rotation();
      PoseStack stack = event.getStack();
      BufferSource provider = mc.renderBuffers().bufferSource();
      RenderType guyType = RenderTypes.entityTranslucent(GUY);
      RenderType beamType = ClientPipelines.WORLD_PARTICLES_GLOW.apply(BEAM);
      RenderType glowType = ClientPipelines.WORLD_PARTICLES_GLOW.apply(GLOW);
      long now = System.nanoTime();

      Iterator<Scene> iterator = this.scenes.iterator();
      while (iterator.hasNext()) {
         Scene scene = iterator.next();
         float t = (float)((now - scene.start) / 1.0E9);
         if (t > TOTAL || !Double.isFinite(scene.victimBase.x)) {
            iterator.remove();
            continue;
         }

         this.drawScene(stack, provider, guyType, beamType, glowType, scene, t, cam, camRot, laserRgb, guyHeight, sparks);
      }
   }

   private void drawScene(PoseStack stack, BufferSource provider, RenderType guyType, RenderType beamType, RenderType glowType,
                          Scene scene, float t, Vec3 cam, Quaternionf camRot, int laserRgb, float height, boolean sparks) {
      float width = height * ASPECT;
      float alpha = 1.0F;
      float roll;
      Vec3 center;
      Vec3 hover = scene.hover;
      if (t < FLY_IN) {
         float p = t / FLY_IN;
         float eased = 1.0F - (1.0F - p) * (1.0F - p) * (1.0F - p);
         Vec3 start = hover.add(scene.away.scale(13.0)).add(0.0, 13.0, 0.0);
         center = start.add(hover.subtract(start).scale(eased));
         alpha = Math.min(1.0F, p * 4.0F);
         roll = (1.0F - eased) * scene.rollSign * 0.55F;
      } else if (t < LASER_END) {
         float k = t - FLY_IN;
         center = hover.add(Math.sin(k * 2.3) * 0.05, Math.sin(k * 5.0) * 0.07, Math.cos(k * 2.1) * 0.05);
         roll = (float)Math.sin(k * 3.0) * 0.03F;
      } else {
         float p = Mth.clamp((t - LASER_END) / (TOTAL - LASER_END), 0.0F, 1.0F);
         float eased = p * p * p;
         center = hover.add(scene.away.scale(eased * 12.0)).add(0.0, eased * 16.0, 0.0);
         alpha = Mth.clamp(1.0F - p * 1.25F, 0.0F, 1.0F);
         roll = -eased * 0.45F * scene.rollSign;
      }

      float envelope = smooth(FLY_IN - 0.1F, FLY_IN + 0.25F, t) * (1.0F - smooth(LASER_END - 0.25F, LASER_END, t));
      float flicker = 0.88F + 0.12F * (float)Math.sin(t * 47.0);
      int rgb = laserRgb & 0xFFFFFF;

      // --- the guy ---
      VertexConsumer guy = provider.getBuffer(guyType);
      stack.pushPose();
      stack.translate(center.x - cam.x, center.y - cam.y, center.z - cam.z);
      stack.mulPose(camRot);
      stack.mulPose(Axis.ZP.rotation(roll));
      Pose pose = stack.last();
      float hw = width / 2.0F;
      float hh = height / 2.0F;
      int guyColor = ((int)(alpha * 255.0F) << 24) | 0xFFFFFF;
      WorldVertex.textured(guy, pose, -hw, -hh, 0.0F, 0.0F, 1.0F, guyColor);
      WorldVertex.textured(guy, pose, hw, -hh, 0.0F, 1.0F, 1.0F, guyColor);
      WorldVertex.textured(guy, pose, hw, hh, 0.0F, 1.0F, 0.0F, guyColor);
      WorldVertex.textured(guy, pose, -hw, hh, 0.0F, 0.0F, 0.0F, guyColor);
      stack.popPose();
      provider.endBatch(guyType);

      if (envelope <= 0.01F) {
         return;
      }

      // --- lasers ---
      float progress = Mth.clamp((t - FLY_IN) / (LASER_END - FLY_IN), 0.0F, 1.0F);
      Vec3 impact = scene.victimBase.add(
         Math.sin(t * 31.0) * 0.12,
         scene.victimHeight * (0.85F - 0.6F * progress) + Math.sin(t * 23.0 + 1.0) * 0.08,
         Math.cos(t * 27.0) * 0.12
      );
      Vec3 eyeLeft = eyePosition(center, camRot, roll, width, height, EYE_LEFT_U, cam);
      Vec3 eyeRight = eyePosition(center, camRot, roll, width, height, EYE_RIGHT_U, cam);

      VertexConsumer beam = provider.getBuffer(beamType);
      for (Vec3 eye : new Vec3[]{eyeLeft, eyeRight}) {
         ribbon(beam, stack.last(), eye, impact, cam, 0.30F * envelope * flicker, argb(0.30F * envelope, rgb));
         ribbon(beam, stack.last(), eye, impact, cam, 0.15F * envelope * flicker, argb(0.70F * envelope, rgb));
         ribbon(beam, stack.last(), eye, impact, cam, 0.06F * envelope * flicker, argb(1.00F * envelope, 0xFFFFFF));
      }

      provider.endBatch(beamType);

      // --- glows: eyes, impact, sparks ---
      VertexConsumer glow = provider.getBuffer(glowType);
      for (Vec3 eye : new Vec3[]{eyeLeft, eyeRight}) {
         glowQuad(glow, stack, eye, cam, camRot, 0.42F * envelope, argb(0.9F * envelope, rgb));
         glowQuad(glow, stack, eye, cam, camRot, 0.16F * envelope, argb(1.0F * envelope, 0xFFFFFF));
      }

      float pulse = 0.9F + 0.1F * (float)Math.sin(t * 38.0);
      glowQuad(glow, stack, impact, cam, camRot, 1.5F * envelope * pulse, argb(0.75F * envelope, rgb));
      glowQuad(glow, stack, impact, cam, camRot, 0.7F * envelope * pulse, argb(1.0F * envelope, 0xFFFFFF));

      if (sparks) {
         for (int i = 0; i < SPARKS; i++) {
            float phase = (t * 1.7F + i * 0.173F) % 1.0F;
            double angle = i * 2.399963;
            double lift = 0.35 + ((i * 37) % 10) / 10.0 * 0.9;
            Vec3 position = impact.add(
               Math.cos(angle) * phase * 1.2,
               lift * phase - phase * phase * 0.9,
               Math.sin(angle) * phase * 1.2
            );
            float size = 0.16F * (1.0F - phase) * envelope;
            glowQuad(glow, stack, position, cam, camRot, size, argb((1.0F - phase) * envelope, i % 2 == 0 ? rgb : 0xFFFFFF));
         }
      }

      provider.endBatch(glowType);
   }

   private static Vec3 eyePosition(Vec3 center, Quaternionf camRot, float roll, float width, float height, float u, Vec3 cam) {
      float lx = (u - 0.5F) * width;
      float ly = (0.5F - EYE_V) * height;
      float cos = (float)Math.cos(roll);
      float sin = (float)Math.sin(roll);
      Vector3f local = new Vector3f(lx * cos - ly * sin, lx * sin + ly * cos, 0.03F);
      camRot.transform(local);
      return center.add(local.x, local.y, local.z);
   }

   private static void ribbon(VertexConsumer consumer, Pose pose, Vec3 a, Vec3 b, Vec3 cam, float width, int color) {
      if (width <= 0.001F) {
         return;
      }

      Vector3f p0 = new Vector3f((float)(a.x - cam.x), (float)(a.y - cam.y), (float)(a.z - cam.z));
      Vector3f p1 = new Vector3f((float)(b.x - cam.x), (float)(b.y - cam.y), (float)(b.z - cam.z));
      Vector3f direction = new Vector3f(p1).sub(p0);
      Vector3f toCamera = new Vector3f(p0).add(p1).mul(-0.5F);
      Vector3f side = direction.cross(toCamera, new Vector3f());
      if (side.lengthSquared() < 1.0E-8F) {
         return;
      }

      side.normalize(width * 0.5F);
      WorldVertex.textured(consumer, pose, p0.x - side.x, p0.y - side.y, p0.z - side.z, 0.0F, 0.0F, color);
      WorldVertex.textured(consumer, pose, p0.x + side.x, p0.y + side.y, p0.z + side.z, 0.0F, 1.0F, color);
      WorldVertex.textured(consumer, pose, p1.x + side.x, p1.y + side.y, p1.z + side.z, 1.0F, 1.0F, color);
      WorldVertex.textured(consumer, pose, p1.x - side.x, p1.y - side.y, p1.z - side.z, 1.0F, 0.0F, color);
   }

   private static void glowQuad(VertexConsumer consumer, PoseStack stack, Vec3 position, Vec3 cam, Quaternionf camRot, float size, int color) {
      if (size <= 0.002F || (color >>> 24) == 0) {
         return;
      }

      stack.pushPose();
      stack.translate(position.x - cam.x, position.y - cam.y, position.z - cam.z);
      stack.mulPose(camRot);
      Pose pose = stack.last();
      float half = size / 2.0F;
      WorldVertex.textured(consumer, pose, -half, -half, 0.0F, 0.0F, 0.0F, color);
      WorldVertex.textured(consumer, pose, half, -half, 0.0F, 1.0F, 0.0F, color);
      WorldVertex.textured(consumer, pose, half, half, 0.0F, 1.0F, 1.0F, color);
      WorldVertex.textured(consumer, pose, -half, half, 0.0F, 0.0F, 1.0F, color);
      stack.popPose();
   }

   private static float smooth(float from, float to, float value) {
      float x = Mth.clamp((value - from) / (to - from), 0.0F, 1.0F);
      return x * x * (3.0F - 2.0F * x);
   }

   private static int argb(float alpha, int rgb) {
      return ((int)(Mth.clamp(alpha, 0.0F, 1.0F) * 255.0F) << 24) | (rgb & 0xFFFFFF);
   }

   private static final class Hit {
      final long time;
      Vec3 position;
      float height;

      Hit(long time, Vec3 position, float height) {
         this.time = time;
         this.position = position;
         this.height = height;
      }
   }

   private static final class Scene {
      final long start;
      final Vec3 victimBase;
      final float victimHeight;
      final Vec3 hover;
      final Vec3 away;
      final float rollSign;

      Scene(long start, Vec3 victimBase, float victimHeight, Vec3 hover, Vec3 away, float rollSign) {
         this.start = start;
         this.victimBase = victimBase;
         this.victimHeight = victimHeight;
         this.hover = hover;
         this.away = away;
         this.rollSign = rollSign;
      }
   }
}
