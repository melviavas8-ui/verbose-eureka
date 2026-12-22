package ru.morevisuals.loader.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.gui.hud.bar.Bar;
import net.minecraft.client.gui.hud.debug.DebugHudEntries;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.morevisuals.loader.MvHooks;

@Mixin(InGameHud.class)
public abstract class GuiMixin {
   @WrapOperation(
      method = "renderMiscOverlays",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/InGameHud;renderOverlay(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/util/Identifier;F)V",
         ordinal = 0
      )
   )
   private void morevisuals$wornOverlay(InGameHud gui, DrawContext graphics, Identifier texture, float alpha, Operation<Void> original) {
      MvHooks.NoRender n = MvHooks.noRender;
      if (n == null || !n.worn()) {
         original.call(new Object[]{gui, graphics, texture, alpha});
      }
   }

   @WrapOperation(
      method = "renderMiscOverlays",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/ClientPlayerEntity;getEffectFadeFactor(Lnet/minecraft/registry/entry/RegistryEntry;F)F"
      )
   )
   private float morevisuals$nauseaSwirl(ClientPlayerEntity player, RegistryEntry<StatusEffect> effect, float partial, Operation<Float> original) {
      float blend = (Float)original.call(new Object[]{player, effect, partial});
      MvHooks.NoRender n = MvHooks.noRender;
      return blend > 0.0F && n != null && n.dropBlend(effect) ? 0.0F : blend;
   }

   @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
   private void morevisuals$effects(DrawContext graphics, RenderTickCounter delta, CallbackInfo ci) {
      if (MvHooks.hideVanillaEffects) {
         ci.cancel();
      }
   }

   @Inject(method = "renderHotbar", at = @At("HEAD"), cancellable = true)
   private void morevisuals$hotbar(DrawContext graphics, RenderTickCounter delta, CallbackInfo ci) {
      MvHooks.GuiPart h = MvHooks.hotbar;
      if (h != null && h.render(graphics, delta)) {
         ci.cancel();
      }
   }

   @Inject(method = "renderHeldItemTooltip", at = @At("HEAD"), cancellable = true)
   private void morevisuals$itemName(DrawContext graphics, CallbackInfo ci) {
      MvHooks.GuiPart h = MvHooks.itemName;
      if (h != null && h.render(graphics, null)) {
         ci.cancel();
      }
   }

   @Inject(method = "renderStatusBars", at = @At("HEAD"))
   private void morevisuals$statusIn(DrawContext graphics, CallbackInfo ci) {
      MvHooks.a(graphics, "game.status");
   }

   @Inject(method = "renderStatusBars", at = @At("RETURN"))
   private void morevisuals$statusOut(DrawContext graphics, CallbackInfo ci) {
      graphics.getMatrices().popMatrix();
   }

   @Inject(method = "renderPlayerList", at = @At("HEAD"), cancellable = true)
   private void morevisuals$tab(DrawContext graphics, RenderTickCounter delta, CallbackInfo ci) {
      MvHooks.Tab t = MvHooks.tab;
      if (t != null && t.render(graphics)) {
         ci.cancel();
      }
   }

   @Inject(
      method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void morevisuals$boardIn(DrawContext graphics, ScoreboardObjective objective, CallbackInfo ci) {
      MvHooks.Board b = MvHooks.scoreboard;
      if (b != null && b.render(graphics, objective)) {
         ci.cancel();
      } else {
         MvHooks.a(graphics, "game.scoreboard");
      }
   }

   @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/scoreboard/ScoreboardObjective;)V", at = @At("RETURN"))
   private void morevisuals$boardOut(DrawContext graphics, ScoreboardObjective objective, CallbackInfo ci) {
      graphics.getMatrices().popMatrix();
   }

   @WrapOperation(
      method = "renderMainHud",
      require = 0,
      at = {
            @At(
               value = "INVOKE",
               target = "Lnet/minecraft/client/gui/hud/bar/Bar;renderBar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"
            ),
            @At(
               value = "INVOKE",
               target = "Lnet/minecraft/client/gui/hud/bar/Bar;renderAddons(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V"
            )
      }
   )
   private void morevisuals$xpBar(Bar bar, DrawContext graphics, RenderTickCounter delta, Operation<Void> original) {
      MvHooks.a(graphics, "game.xp");

      try {
         original.call(new Object[]{bar, graphics, delta});
      } finally {
         graphics.getMatrices().popMatrix();
      }
   }

   @WrapOperation(
      method = "renderMainHud",
      require = 0,
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/hud/bar/Bar;drawExperienceLevel(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/font/TextRenderer;I)V"
      )
   )
   private void morevisuals$xpLevel(DrawContext graphics, TextRenderer font, int level, Operation<Void> original) {
      MvHooks.a(graphics, "game.xp");

      try {
         original.call(new Object[]{graphics, font, level});
      } finally {
         graphics.getMatrices().popMatrix();
      }
   }

   @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
   private void morevisuals$crosshair(DrawContext graphics, RenderTickCounter delta, CallbackInfo ci) {
      boolean debug = MinecraftClient.getInstance().debugHudEntryList.isEntryVisible(DebugHudEntries.THREE_DIMENSIONAL_CROSSHAIR);
      MvHooks.debugCrosshair = debug;
      if (MvHooks.hideVanillaCrosshair && !debug) {
         ci.cancel();
      }
   }
}
