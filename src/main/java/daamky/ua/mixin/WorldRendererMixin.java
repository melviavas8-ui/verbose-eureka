package daamky.ua.mixin;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.opengl.GlStateManager;
import daamky.ua.IMinecraft;
import daamky.ua.api.events.impl.WorldRenderEvent;
import daamky.ua.api.module.impl.visual.Ambience;
import daamky.ua.api.module.impl.visual.FogBlur;
import daamky.ua.api.module.impl.visual.JumpCircles;
import daamky.ua.api.module.impl.visual.KillEffect;
import daamky.ua.api.module.impl.visual.NoRender;
import daamky.ua.manager.Manager;
import daamky.ua.utils.render.Render3D;
import daamky.ua.utils.render.RenderCompatibility;
import daamky.ua.utils.render.post.customfog.CustomFogRenderer;
import daamky.ua.utils.render.post.fogblur.FogBlurRenderer;
import daamky.ua.utils.render.post.heavenlywrath.HeavenlyWrathWorldRenderer;
import daamky.ua.utils.render.post.weather.WeatherOverlayRenderer;
import daamky.ua.utils.render.sky.CustomSkyRenderer;
import daamky.ua.utils.render.ui.blur.BlurFramebuffer;
import daamky.ua.utils.render.world.blockblur.BlockBlur3D;
import daamky.ua.utils.render.world.blockoverlay.BlockOverlayShader3D;
import daamky.ua.utils.render.world.starsparkle.StarSparkle3D;
import net.minecraft.client.renderer.state.LevelRenderState;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.client.Camera;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.DeltaTracker;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.framegraph.FramePass;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.ResourceHandle;
import net.minecraft.client.renderer.LevelTargetBundle;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value={LevelRenderer.class})
public class WorldRendererMixin
implements IMinecraft {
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

    @Inject(method={"addSkyPass"}, at={@At(value="HEAD")}, cancellable=true)
    private void onRenderSky(FrameGraphBuilder frameGraphBuilder, Camera camera, GpuBufferSlice fog, CallbackInfo ci) {
        Ambience ambience = Ambience.getInstance();
        if (ambience != null && ambience.shouldHideVanillaSky()) {
            ci.cancel();
        } else if (ambience != null && (ambience.hasCustomSky() || ambience.hasWeatherSkyOverlay() && !ambience.isPlayerSheltered()) && this.targets != null && this.targets.main != null) {
            ResourceHandle mainTarget;
            FramePass pass = frameGraphBuilder.addPass("daamky_ambience_sky");
            this.targets.main = mainTarget = pass.readsAndWrites(this.targets.main);
            pass.executes(() -> {
                boolean weather = ambience.hasWeatherSkyOverlay() && !ambience.isPlayerSheltered();
                CustomSkyRenderer.renderCustomSky((RenderTarget)mainTarget.get(), ambience.getCustomSkyColor(),
                        ambience.getCustomSkySpeed(), ambience.getCustomSkyIntensity(), ambience.getCustomSkyModeId(),
                        weather ? (float)ambience.getSkyWeatherType() : 0.0f,
                        weather ? ambience.getWeatherVisualIntensity() : 0.0f,
                        weather ? ambience.getLightningFlash() : 0.0f,
                        weather ? ambience.getLightningSeed() : 0.0f);
            });
            ci.cancel();
        } else {
            NoRender noRender = NoRender.getInstance();
            if (noRender != null && noRender.shouldHideSkyBackground() && this.level != null) {
                ci.cancel();
            }
        }
    }

    @Inject(method={"renderLevel"}, at={@At(value="HEAD")})
    private void onRenderHead(GraphicsResourceAllocator allocator, DeltaTracker tickCounter, boolean renderBlockOutline, Camera camera, Matrix4f positionMatrix, Matrix4f projectionMatrix, Matrix4f frustumMatrix, GpuBufferSlice fog, Vector4f fogColor, boolean renderSky, CallbackInfo ci) {
        Ambience ambience = Ambience.getInstance();
        PoseStack captureStack = new PoseStack();
        captureStack.mulPose((Matrix4fc)new Matrix4f((Matrix4fc)positionMatrix));
        Render3D.lastProjMat.set((Matrix4fc)projectionMatrix);
        Render3D.lastModMat.set((Matrix4fc)positionMatrix);
        Render3D.lastWorldSpaceMatrix.set((Matrix4fc)captureStack.last().pose());
        Render3D.setLastWorldSpaceEntry(captureStack.last());
        Render3D.setLastTickDelta(tickCounter.getGameTimeDeltaPartialTick(true));
        Render3D.setLastCameraPos(camera.position());
        Render3D.setLastCameraRotation(new Quaternionf((Quaternionfc)camera.rotation()));
        CustomSkyRenderer.setMatrices(projectionMatrix, positionMatrix);
        BlockBlur3D.setMatrices(projectionMatrix, positionMatrix);
        BlockOverlayShader3D.setMatrices(projectionMatrix, positionMatrix);
        StarSparkle3D.setMatrices(projectionMatrix, positionMatrix);
        if (fogColor != null) {
            float saturation = KillEffect.getWorldSaturationMultiplier();
            if (ambience != null && ambience.isEnabled()) {
                saturation *= ambience.getSaturationFactor();
            }
            if (Float.isFinite(saturation) && Math.abs(saturation - 1.0f) > 5.0E-4f) {
                saturation = Math.clamp(saturation, 0.0f, 2.0f);
                float luminance = fogColor.x * 0.2126f + fogColor.y * 0.7152f + fogColor.z * 0.0722f;
                fogColor.set(luminance + (fogColor.x - luminance) * saturation, luminance + (fogColor.y - luminance) * saturation, luminance + (fogColor.z - luminance) * saturation, fogColor.w);
            }
            BlurFramebuffer.setSkyFallbackColor(fogColor.x, fogColor.y, fogColor.z);
            FogBlurRenderer.setFallbackColor(fogColor.x, fogColor.y, fogColor.z);
        }
    }

    @Inject(method={"doesMobEffectBlockSky"}, at={@At(value="HEAD")}, cancellable=true)
    private void onHasBlindnessOrDarkness(Camera camera, CallbackInfoReturnable<Boolean> cir) {
        Entity class_12972;
        NoRender noRender = NoRender.getInstance();
        if (noRender != null && noRender.isEnabled() && (class_12972 = camera.entity()) instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)class_12972;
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

    /*
     * WARNING - Removed try catching itself - possible behaviour change.
     */
    @Inject(method={"renderLevel"}, at={@At(value="RETURN")})
    private void onRenderWorld(GraphicsResourceAllocator allocator, DeltaTracker tickCounter, boolean renderBlockOutline, Camera camera, Matrix4f positionMatrix, Matrix4f projectionMatrix, Matrix4f frustumMatrix, GpuBufferSlice fog, Vector4f fogColor, boolean renderSky, CallbackInfo ci) {
        if (WorldRendererMixin.mc.level != null && WorldRendererMixin.mc.player != null) {
            RenderCompatibility.primeFromCurrentContext();
            PoseStack stack = new PoseStack();
            stack.mulPose((Matrix4fc)new Matrix4f((Matrix4fc)positionMatrix));
            boolean prevDepthTest = GL11.glIsEnabled((int)2929);
            boolean prevBlend = GL11.glIsEnabled((int)3042);
            boolean prevCull = GL11.glIsEnabled((int)2884);
            boolean prevScissor = GL11.glIsEnabled((int)3089);
            boolean prevDepthMask = GL11.glGetBoolean((int)2930);
            int prevDepthFunc = GL11.glGetInteger((int)2932);
            int prevBlendSrcRgb = GL11.glGetInteger((int)32969);
            int prevBlendDstRgb = GL11.glGetInteger((int)32968);
            int prevBlendSrcAlpha = GL11.glGetInteger((int)32971);
            int prevBlendDstAlpha = GL11.glGetInteger((int)32970);
            int[] prevScissorBox = new int[4];
            GL11.glGetIntegerv((int)3088, (int[])prevScissorBox);
            try {
                WorldRenderEvent event = new WorldRenderEvent(stack, tickCounter.getGameTimeDeltaPartialTick(true));
                Manager.postEvent(event);
                Render3D.onWorldRender(event);
                JumpCircles jumpCircles = JumpCircles.getInstance();
                if (jumpCircles != null && jumpCircles.isEnabled()) {
                    jumpCircles.onAfterWorldRender(this.minecraft.getMainRenderTarget(), (Matrix4fc)projectionMatrix, (Matrix4fc)positionMatrix, camera.position());
                }
            }
            finally {
                this.restoreRenderState(prevDepthTest, prevBlend, prevCull, prevScissor, prevDepthMask, prevDepthFunc, prevBlendSrcRgb, prevBlendDstRgb, prevBlendSrcAlpha, prevBlendDstAlpha, prevScissorBox);
            }
        }
    }

    @Inject(method={"method_62214"}, at={@At(value="INVOKE", target="Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;renderGroup(Lnet/minecraft/client/renderer/chunk/ChunkSectionLayerGroup;Lcom/mojang/blaze3d/textures/GpuSampler;)V", ordinal=1, shift=At.Shift.AFTER)}, require=0)
    private void daamky$fragEffectAfterTranslucent(GpuBufferSlice fog, LevelRenderState levelRenderState, ProfilerFiller profiler, Matrix4f positionMatrix, ResourceHandle<RenderTarget> mainTarget, ResourceHandle<RenderTarget> translucentTarget, boolean renderBlockOutline, ResourceHandle<RenderTarget> itemEntityTarget, ResourceHandle<RenderTarget> entityOutlineTarget, CallbackInfo ci) {
        if (WorldRendererMixin.mc.level != null && WorldRendererMixin.mc.player != null) {
            KillEffect killEffect;
            Ambience ambience;
            RenderTarget target = mainTarget != null ? (RenderTarget)mainTarget.get() : this.minecraft.getMainRenderTarget();
            FogBlur fogBlur = FogBlur.getInstance();
            if (fogBlur != null && fogBlur.isEnabled()) {
                fogBlur.onAfterTranslucent(target);
            }
            if ((ambience = Ambience.getInstance()) != null && ambience.hasCustomFog()) {
                CustomFogRenderer.apply(target, ambience.getCustomFogColor(), ambience.getCustomFogDensity(), 0.12f, 3.0f, 0.25f, 0.12f, ambience.getWeatherModeName());
            }
            if (ambience != null && ambience.hasHeavenlyWrathWorldEffects()) {
                HeavenlyWrathWorldRenderer.apply(target, (Matrix4fc)Render3D.lastProjMat, (Matrix4fc)positionMatrix, Render3D.lastCameraPos, ambience.getCustomSkyColor(), ambience.getCustomSkySpeed(), ambience.getCustomSkyIntensity(), ambience.getHeavenlyShadowStrength());
            }
            if (ambience != null && ambience.hasBlackHoleSky()) {
                ambience.renderBlackHole(target, (Matrix4fc)Render3D.lastProjMat, (Matrix4fc)positionMatrix);
            }
            if ((killEffect = KillEffect.getInstanceIfReady()) != null && killEffect.isEnabled()) {
                killEffect.onAfterTranslucent(target, Render3D.lastProjMat, positionMatrix, Render3D.lastCameraPos);
            }
            if (ambience != null && ambience.hasWeatherSkyOverlay() && !ambience.isPlayerSheltered()) {
                WeatherOverlayRenderer.apply(target,
                        (float)ambience.getSkyWeatherType(),
                        ambience.getWeatherVisualIntensity(),
                        ambience.getLightningFlash(),
                        ambience.getLightningSeed(),
                        ambience.getSnowAmount(),
                        ambience.getWeatherWindSlant(),
                        ambience.getLensWetness(),
                        ambience.getWipeProgress(),
                        ambience.getWipeStartX(),
                        ambience.getWipeStartY(),
                        ambience.getWipeDirX(),
                        ambience.getWipeDirY(),
                        ambience.getWipeStrength(),
                        ambience.getRainSliderFactor());
            }
        }
    }

    private void restoreRenderState(boolean depthTest, boolean blend, boolean cull, boolean scissor, boolean depthMask, int depthFunc, int blendSrcRgb, int blendDstRgb, int blendSrcAlpha, int blendDstAlpha, int[] scissorBox) {
        if (depthTest) {
            GlStateManager._enableDepthTest();
        } else {
            GlStateManager._disableDepthTest();
        }
        GlStateManager._depthMask((boolean)depthMask);
        GlStateManager._depthFunc((int)depthFunc);
        GlStateManager._colorMask((boolean)true, (boolean)true, (boolean)true, (boolean)true);
        if (blend) {
            GlStateManager._enableBlend();
            GlStateManager._blendFuncSeparate((int)blendSrcRgb, (int)blendDstRgb, (int)blendSrcAlpha, (int)blendDstAlpha);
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
            GlStateManager._scissorBox((int)scissorBox[0], (int)scissorBox[1], (int)scissorBox[2], (int)scissorBox[3]);
        } else {
            GlStateManager._disableScissorTest();
        }
    }
}

