package uwukozhurok.daamky.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.debug.DebugScreenEntries;
import net.minecraft.client.gui.contextualbar.ContextualBarRenderer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.scores.Objective;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import uwukozhurok.daamky.loader.QjangleHooks;

@Mixin(Gui.class)
public abstract class GuiMixin {
   @WrapOperation(
      method = "renderCameraOverlays",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/Gui;renderTextureOverlay(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/resources/Identifier;F)V",
         ordinal = 0
      )
   )
   private void qjangle$wornOverlay(Gui gui, GuiGraphics graphics, Identifier texture, float alpha, Operation<Void> original) {
      QjangleHooks.NoRender n = QjangleHooks.noRender;
      if (n == null || !n.worn()) {
         original.call(new Object[]{gui, graphics, texture, alpha});
      }
   }

   @WrapOperation(
      method = "renderCameraOverlays",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/player/LocalPlayer;getEffectBlendFactor(Lnet/minecraft/core/Holder;F)F"
      )
   )
   private float qjangle$nauseaSwirl(LocalPlayer player, Holder<MobEffect> effect, float partial, Operation<Float> original) {
      float blend = (Float)original.call(new Object[]{player, effect, partial});
      QjangleHooks.NoRender n = QjangleHooks.noRender;
      return blend > 0.0F && n != null && n.dropBlend(effect) ? 0.0F : blend;
   }

   @Inject(method = "renderEffects", at = @At("HEAD"), cancellable = true)
   private void qjangle$effects(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
      if (QjangleHooks.hideVanillaEffects) {
         ci.cancel();
      }
   }

   @Inject(method = "renderItemHotbar", at = @At("HEAD"), cancellable = true)
   private void qjangle$hotbar(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
      QjangleHooks.GuiPart h = QjangleHooks.hotbar;
      if (h != null && h.render(graphics, delta)) {
         ci.cancel();
      }
   }

   @Inject(method = "renderSelectedItemName", at = @At("HEAD"), cancellable = true)
   private void qjangle$itemName(GuiGraphics graphics, CallbackInfo ci) {
      QjangleHooks.GuiPart h = QjangleHooks.itemName;
      if (h != null && h.render(graphics, null)) {
         ci.cancel();
      }
   }

   @Inject(method = "renderPlayerHealth", at = @At("HEAD"))
   private void qjangle$statusIn(GuiGraphics graphics, CallbackInfo ci) {
      QjangleHooks.a(graphics, "game.status");
   }

   @Inject(method = "renderPlayerHealth", at = @At("RETURN"))
   private void qjangle$statusOut(GuiGraphics graphics, CallbackInfo ci) {
      graphics.pose().popMatrix();
   }

   @Inject(method = "renderTabList", at = @At("HEAD"), cancellable = true)
   private void qjangle$tab(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
      QjangleHooks.Tab t = QjangleHooks.tab;
      if (t != null && t.render(graphics)) {
         ci.cancel();
      }
   }

   @Inject(
      method = "displayScoreboardSidebar(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/scores/Objective;)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void qjangle$boardIn(GuiGraphics graphics, Objective objective, CallbackInfo ci) {
      QjangleHooks.Board b = QjangleHooks.scoreboard;
      if (b != null && b.render(graphics, objective)) {
         ci.cancel();
      } else {
         QjangleHooks.a(graphics, "game.scoreboard");
      }
   }

   @Inject(method = "displayScoreboardSidebar(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/scores/Objective;)V", at = @At("RETURN"))
   private void qjangle$boardOut(GuiGraphics graphics, Objective objective, CallbackInfo ci) {
      graphics.pose().popMatrix();
   }

   @WrapOperation(
      method = "renderHotbarAndDecorations",
      require = 0,
      at = {
            @At(
               value = "INVOKE",
               target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;renderBackground(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"
            ),
            @At(
               value = "INVOKE",
               target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"
            )
      }
   )
   private void qjangle$xpBar(ContextualBarRenderer bar, GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
      QjangleHooks.a(graphics, "game.xp");

      try {
         original.call(new Object[]{bar, graphics, delta});
      } finally {
         graphics.pose().popMatrix();
      }
   }

   @WrapOperation(
      method = "renderHotbarAndDecorations",
      require = 0,
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;renderExperienceLevel(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/gui/Font;I)V"
      )
   )
   private void qjangle$xpLevel(GuiGraphics graphics, Font font, int level, Operation<Void> original) {
      QjangleHooks.a(graphics, "game.xp");

      try {
         original.call(new Object[]{graphics, font, level});
      } finally {
         graphics.pose().popMatrix();
      }
   }

   @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
   private void qjangle$crosshair(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
      boolean debug = Minecraft.getInstance().debugEntries.isCurrentlyEnabled(DebugScreenEntries.THREE_DIMENSIONAL_CROSSHAIR);
      QjangleHooks.debugCrosshair = debug;
      if (QjangleHooks.hideVanillaCrosshair && !debug) {
         ci.cancel();
      }
   }
}
