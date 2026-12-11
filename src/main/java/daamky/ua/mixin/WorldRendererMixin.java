package daamky.ua.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.ResourceHandle;
import com.mojang.blaze3d.vertex.PoseStack;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import daamky.ua.IMinecraft;
import daamky.ua.api.events.impl.WorldRenderEvent;
import daamky.ua.api.module.impl.visual.Ambience;
import daamky.ua.api.module.impl.visual.Atmosphere;
import daamky.ua.utils.render.world.ambience.DimasikWeatherRenderer;
import daamky.ua.api.module.impl.visual.FogBlur;
import daamky.ua.api.module.impl.visual.JumpCircles;
import daamky.ua.api.module.impl.visual.KillEffect;
import daamky.ua.api.module.impl.visual.NoRender;
import daamky.ua.manager.Manager;
import daamky.ua.utils.render.Render3D;
import daamky.ua.utils.render.RenderCompatibility;
import daamky.ua.utils.render.post.fogblur.FogBlurRenderer;
import daamky.ua.utils.render.ui.blur.BlurFramebuffer;
import daamky.ua.utils.render.world.blockblur.BlockBlur3D;
import daamky.ua.utils.render.world.blockoverlay.BlockOverlayShader3D;
import daamky.ua.utils.render.world.starsparkle.StarSparkle3D;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.state.LevelRenderState;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

@Mixin({LevelRenderer.class})
public class WorldRendererMixin implements IMinecraft {
   @Shadow
   @Final
   private Minecraft minecraft;
   @Shadow
   @Final
   private RenderBuffers renderBuffers;
   @Shadow
   @Final
   private LevelTargetBundle targets;
   @Shadow
   private ClientLevel level;

   public WorldRendererMixin() {
   }

   @Inject(
      method = {"addSkyPass"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderSky(FrameGraphBuilder frameGraphBuilder, Camera camera, GpuBufferSlice fog, CallbackInfo ci) {
      Ambience ambience = Ambience.getInstance();
      if (ambience != null && ambience.replacesVanillaSky() && this.targets != null && this.targets.main != null) {
         FramePass pass = frameGraphBuilder.addPass("daamky_ambience_sky");
         ResourceHandle<RenderTarget> mainTarget = pass.readsAndWrites(this.targets.main);
         this.targets.main = mainTarget;
         pass.executes(
            () -> ambience.renderCustomSky(
                  (RenderTarget)mainTarget.get(),
                  Render3D.lastProjMat,
                  Render3D.lastModMat
               )
         );
         ci.cancel();
      } else {
         NoRender noRender = NoRender.getInstance();
         if (noRender != null && noRender.shouldHideSkyBackground() && this.level != null) {
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"addSkyPass"},
      at = {@At("RETURN")},
      require = 0
   )
   private void daamky$overlayAmbienceSky(FrameGraphBuilder frameGraphBuilder, Camera camera, GpuBufferSlice fog, CallbackInfo ci) {
      Ambience ambience = Ambience.getInstance();
      if (ambience != null && ambience.overlaysVanillaSky() && this.targets != null && this.targets.main != null) {
         FramePass pass = frameGraphBuilder.addPass("daamky_ambience_sky_overlay");
         ResourceHandle<RenderTarget> mainTarget = pass.readsAndWrites(this.targets.main);
         this.targets.main = mainTarget;
         pass.executes(() -> ambience.renderCustomSky((RenderTarget)mainTarget.get(), Render3D.lastProjMat, Render3D.lastModMat));
      }
   }

   @Inject(
      method = {"renderLevel"},
      at = {@At("HEAD")}
   )
   private void onRenderHead(
      GraphicsResourceAllocator allocator,
      DeltaTracker tickCounter,
      boolean renderBlockOutline,
      Camera camera,
      Matrix4f positionMatrix,
      Matrix4f projectionMatrix,
      Matrix4f frustumMatrix,
      GpuBufferSlice fog,
      Vector4f fogColor,
      boolean renderSky,
      CallbackInfo ci
   ) {
      PoseStack captureStack = new PoseStack();
      captureStack.mulPose(new Matrix4f(positionMatrix));
      Render3D.lastProjMat.set(projectionMatrix);
      Render3D.lastModMat.set(positionMatrix);
      Render3D.lastWorldSpaceMatrix.set(captureStack.last().pose());
      Render3D.setLastWorldSpaceEntry(captureStack.last());
      Render3D.setLastTickDelta(tickCounter.getGameTimeDeltaPartialTick(true));
      Render3D.setLastCameraPos(camera.position());
      Render3D.setLastCameraRotation(new Quaternionf(camera.rotation()));
      BlockBlur3D.setMatrices(projectionMatrix, positionMatrix);
      BlockOverlayShader3D.setMatrices(projectionMatrix, positionMatrix);
      StarSparkle3D.setMatrices(projectionMatrix, positionMatrix);
      if (fogColor != null) {
         float saturation = KillEffect.getWorldSaturationMultiplier();
         if (Float.isFinite(saturation) && Math.abs(saturation - 1.0F) > 5.0E-4F) {
            saturation = Math.clamp(saturation, 0.0F, 2.0F);
            float luminance = fogColor.x * 0.2126F + fogColor.y * 0.7152F + fogColor.z * 0.0722F;
            fogColor.set(
               luminance + (fogColor.x - luminance) * saturation,
               luminance + (fogColor.y - luminance) * saturation,
               luminance + (fogColor.z - luminance) * saturation,
               fogColor.w
            );
         }

         BlurFramebuffer.setSkyFallbackColor(fogColor.x, fogColor.y, fogColor.z);
         FogBlurRenderer.setFallbackColor(fogColor.x, fogColor.y, fogColor.z);
      }
   }

   @Inject(
      method = {"doesMobEffectBlockSky"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onHasBlindnessOrDarkness(Camera camera, CallbackInfoReturnable<Boolean> cir) {
      NoRender noRender = NoRender.getInstance();
      if (noRender != null && noRender.isEnabled()) {
         if (camera.entity() instanceof LivingEntity livingEntity) {
            boolean hasBlindness = livingEntity.hasEffect(MobEffects.BLINDNESS);
            boolean hasDarkness = livingEntity.hasEffect(MobEffects.DARKNESS);
            if (NoRender.isActive("Bad Effects") && hasBlindness && !hasDarkness) {
               cir.setReturnValue(false);
            }

            if (NoRender.isActive("Darkness") && hasDarkness && !hasBlindness) {
               cir.setReturnValue(false);
            }

            if (NoRender.isActive("Bad Effects") && NoRender.isActive("Darkness")) {
               cir.setReturnValue(false);
            }
         }
      }
   }

   @Inject(
      method = {"renderLevel"},
      at = {@At("RETURN")}
   )
   private void onRenderWorld(
      GraphicsResourceAllocator allocator,
      DeltaTracker tickCounter,
      boolean renderBlockOutline,
      Camera camera,
      Matrix4f positionMatrix,
      Matrix4f projectionMatrix,
      Matrix4f frustumMatrix,
      GpuBufferSlice fog,
      Vector4f fogColor,
      boolean renderSky,
      CallbackInfo ci
   ) {
      if (mc.level != null && mc.player != null) {
         RenderCompatibility.primeFromCurrentContext();
         PoseStack stack = new PoseStack();
         stack.mulPose(new Matrix4f(positionMatrix));
         boolean prevDepthTest = GL11.glIsEnabled(2929);
         boolean prevBlend = GL11.glIsEnabled(3042);
         boolean prevCull = GL11.glIsEnabled(2884);
         boolean prevScissor = GL11.glIsEnabled(3089);
         boolean prevDepthMask = GL11.glGetBoolean(2930);
         int prevDepthFunc = GL11.glGetInteger(2932);
         int prevBlendSrcRgb = GL11.glGetInteger(32969);
         int prevBlendDstRgb = GL11.glGetInteger(32968);
         int prevBlendSrcAlpha = GL11.glGetInteger(32971);
         int prevBlendDstAlpha = GL11.glGetInteger(32970);
         int[] prevScissorBox = new int[4];
         GL11.glGetIntegerv(3088, prevScissorBox);

         try {
            WorldRenderEvent event = new WorldRenderEvent(stack, tickCounter.getGameTimeDeltaPartialTick(true));
            Manager.postEvent(event);
            Render3D.onWorldRender(event);
            JumpCircles jumpCircles = JumpCircles.getInstance();
            if (jumpCircles != null && jumpCircles.isEnabled()) {
               jumpCircles.onAfterWorldRender(this.minecraft.getMainRenderTarget(), projectionMatrix, positionMatrix, camera.position());
            }
         } finally {
            this.restoreRenderState(
               prevDepthTest,
               prevBlend,
               prevCull,
               prevScissor,
               prevDepthMask,
               prevDepthFunc,
               prevBlendSrcRgb,
               prevBlendDstRgb,
               prevBlendSrcAlpha,
               prevBlendDstAlpha,
               prevScissorBox
            );
         }
      }
   }

   @Inject(
      method = {"method_62214"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;renderGroup(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayerGroup;Lcom/mojang/blaze3d/textures/GpuSampler;)V",
         ordinal = 1,
         shift = Shift.AFTER
      )},
      require = 0
   )
   private void daamky$fragEffectAfterTranslucent(
      GpuBufferSlice fog,
      LevelRenderState levelRenderState,
      ProfilerFiller profiler,
      Matrix4f positionMatrix,
      ResourceHandle<RenderTarget> mainTarget,
      ResourceHandle<RenderTarget> translucentTarget,
      boolean renderBlockOutline,
      ResourceHandle<RenderTarget> itemEntityTarget,
      ResourceHandle<RenderTarget> entityOutlineTarget,
      CallbackInfo ci
   ) {
      if (mc.level != null && mc.player != null) {
         RenderTarget target = mainTarget != null ? (RenderTarget)mainTarget.get() : this.minecraft.getMainRenderTarget();
         FogBlur fogBlur = FogBlur.getInstance();
         if (fogBlur != null && fogBlur.isEnabled()) {
            fogBlur.onAfterTranslucent(target);
         }

         Ambience ambience = Ambience.getInstance();
         if (ambience != null && ambience.isEnabled()) {
            float partialTick = this.minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            ambience.renderVolumetricClouds(target, Render3D.lastProjMat, positionMatrix, Render3D.lastCameraPos, partialTick);
            if (ambience.getDimasikWeatherType() != 0) {
               DimasikWeatherRenderer.render(this.minecraft, Render3D.lastProjMat, positionMatrix, fog, Render3D.lastCameraPos, this.minecraft.isPaused());
            }

            ambience.renderWorldColor(target);
         }

         Atmosphere atmosphere = Atmosphere.getInstance();
         if (atmosphere != null && atmosphere.isEnabled()) {
            atmosphere.render(target);
         }

         KillEffect killEffect = KillEffect.getInstanceIfReady();
         if (killEffect != null && killEffect.isEnabled()) {
            killEffect.onAfterTranslucent(target, Render3D.lastProjMat, positionMatrix, Render3D.lastCameraPos);
         }
      }
   }

   private void restoreRenderState(
      boolean depthTest,
      boolean blend,
      boolean cull,
      boolean scissor,
      boolean depthMask,
      int depthFunc,
      int blendSrcRgb,
      int blendDstRgb,
      int blendSrcAlpha,
      int blendDstAlpha,
      int[] scissorBox
   ) {
      if (depthTest) {
         GlStateManager._enableDepthTest();
      } else {
         GlStateManager._disableDepthTest();
      }

      GlStateManager._depthMask(depthMask);
      GlStateManager._depthFunc(depthFunc);
      GlStateManager._colorMask(true, true, true, true);
      if (blend) {
         GlStateManager._enableBlend();
         GlStateManager._blendFuncSeparate(blendSrcRgb, blendDstRgb, blendSrcAlpha, blendDstAlpha);
      } else {
         GlStateManager._disableBlend();
      }

      if (cull) {
         GlStateManager._enableCull();
      } else {
         GlStateManager._disableCull();
      }

      if (scissor) {
         GlStateManager._enableScissorTest();
         GlStateManager._scissorBox(scissorBox[0], scissorBox[1], scissorBox[2], scissorBox[3]);
      } else {
         GlStateManager._disableScissorTest();
      }
   }
}
