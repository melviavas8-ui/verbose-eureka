package uwukozhurok.daamky.hud.widgets;

import net.minecraft.world.item.ItemStack;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.hud.HudRenderer;
import uwukozhurok.daamky.hud.VanillaHudLayout;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.ui.layout.ThemeColors;

public final class InventoryFeature extends Feature implements HudRenderer {
   private VanillaHudLayout.Entry place;

   public InventoryFeature() {
      super(FeatureDescriptor.b("hud.inventory").a(FeatureCategory.RENDER).a("grid").a(0, 0).c("inventory", "инвентарь").a(false).a());
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.place = VanillaHudLayout.a(configManager, this.featureId(), VanillaHudLayout.Mode.FREE, 206F, 74F,
         (screenW, screenH, scale) -> new float[]{screenW - 214F * scale, screenH * 0.7F});
   }

   @Override
   public void a(Canvas canvas, DeltaTracker tickCounter) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player == null || mc.level == null) {
         return;
      }

      float s = canvas.d(1.0F);
      float cell = 22.0F * s;
      float w = 9.0F * cell + 8.0F * s;
      float h = 3.0F * cell + 8.0F * s;
      float x = canvas.b(VanillaHudLayout.o(canvas.r() - w - 8.0F * s + this.place.aj() * s, w, canvas.r()));
      float y = canvas.b(VanillaHudLayout.o(canvas.e() * 0.7F + this.place.bl() * s, h, canvas.e()));
      VanillaHudLayout.a(this.featureId(), x, y, w, h);
      canvas.a(x, y, w, h, 10.0F * s, GlassStyle.b, 1.0F);
      float size = canvas.a(16.0F * s, 16);
      for (int i = 9; i < 36; i++) {
         ItemStack stack = player.getInventory().getItem(i);
         if (stack.isEmpty()) {
            continue;
         }

         float ix = x + 4.0F * s + (i % 9) * cell + (cell - size) / 2.0F;
         float iy = y + 4.0F * s + (i / 9 - 1) * cell + (cell - size) / 2.0F;
         canvas.a(stack, ix, iy, size);
         if (stack.getCount() > 1) {
            String text = Integer.toString(stack.getCount());
            canvas.a(HudText.cd, text, ix + size - canvas.b(HudText.cd, text), iy + size, -1);
         }
      }
   }
}
