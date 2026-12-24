package uwukozhurok.daamky.hud.widgets;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

public final class TotemsFeature extends Feature implements HudRenderer {
   private VanillaHudLayout.Entry place;

   public TotemsFeature() {
      super(FeatureDescriptor.b("hud.totems").a(FeatureCategory.RENDER).a("shield").a(0, 0).c("totems", "тотемы").a(false).a());
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.place = VanillaHudLayout.a(configManager, this.featureId(), VanillaHudLayout.Mode.FREE, 64F, 28F,
         (screenW, screenH, scale) -> new float[]{screenW * 0.55F, screenH * 0.82F});
   }

   @Override
   public void a(Canvas canvas, DeltaTracker tickCounter) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player == null || mc.level == null) {
         return;
      }

      float s = canvas.d(1.0F);
      int count = 0;
      for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
         ItemStack stack = player.getInventory().getItem(i);
         if (stack.is(Items.TOTEM_OF_UNDYING)) {
            count += stack.getCount();
         }
      }

      float w = 64.0F * s;
      float h = 28.0F * s;
      float x = canvas.b(VanillaHudLayout.o(canvas.r() * 0.55F + this.place.aj() * s, w, canvas.r()));
      float y = canvas.b(VanillaHudLayout.o(canvas.e() * 0.82F + this.place.bl() * s, h, canvas.e()));
      VanillaHudLayout.a(this.featureId(), x, y, w, h);
      canvas.a(x, y, w, h, h / 2.0F, GlassStyle.b, 1.0F);
      float size = canvas.a(18.0F * s, 16);
      canvas.a(new ItemStack(Items.TOTEM_OF_UNDYING), x + 7.0F * s, y + (h - size) / 2.0F, size);
      canvas.a(HudText.ai, Integer.toString(count), x + 34.0F * s, canvas.a(HudText.ai, y + h / 2.0F), ThemeColors.nh);
   }
}
