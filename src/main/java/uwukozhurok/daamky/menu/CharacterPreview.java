package uwukozhurok.daamky.menu;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.PlayerSkin;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.ClientSettings;
import uwukozhurok.daamky.render.canvas.Canvas;

public final class CharacterPreview {
   private static float tt;
   private static long fa;
   private static float jw;
   private static float at = -0.29999998F;
   private static float kp;
   private static @Nullable CharacterModel b;

   public static boolean a(
      GuiGraphics context, @Nullable PlayerSkin skinTextures, float amount, float amount2, float amount3, float amount4, float amount5, float amount6, float amount7, int value
   ) {
      PlayerSkin skinTextures2 = skinTextures;
      if (skinTextures2 == null) skinTextures2 = net.minecraft.client.resources.DefaultPlayerSkin.get(new java.util.UUID(0, 0));

      if (b == null) {
         b = new CharacterModel();
      }

      long timestamp = System.nanoTime();
      float amount8 = fa == 0L ? 0.0F : Math.min(0.05F, (float)(timestamp - fa) / 1.0E9F);
      fa = timestamp;
      kp += amount8;
      float amount9 = Math.max(-1.0F, Math.min(1.0F, (amount - amount4) / (amount6 * 0.36000004F))) * 0.62F;
      float amount10 = -0.29999998F;
      if (ClientSettings.bc) {
         amount9 = amount10;
         amount5 = amount2 - amount3 * 0.9F;
      }

      at = at + (amount10 + (amount9 - amount10) * 0.21999998F - at) * Math.min(1.0F, amount8 * 4.0F);
      tt = tt + (Math.max(-0.61999995F, Math.min(0.62F, amount9 - at)) - tt) * Math.min(1.0F, amount8 * 6.0F);
      float amount11 = Math.max(-1.0F, Math.min(1.0F, (amount5 - (amount2 - amount3 * 0.9F)) / (amount7 * 0.5F))) * 0.35F;
      jw = jw + (amount11 - jw) * Math.min(1.0F, amount8 * 6.0F);
      CharacterModel characterModel = b;
      characterModel.de = at;
      characterModel.ry = tt;
      characterModel.kd = jw;
      characterModel.gt = 0.0F;
      characterModel.a_recovered1 = -1.0F;
      characterModel.md = 0.0F;
      characterModel.ih = 0.0F;
      characterModel.dk = kp;
      characterModel.jx = value == 0 ? 65793 : value;
      characterModel.a(context, skinTextures2, amount, amount2, amount3, Canvas.sa);
      return true;
   }

   static final net.minecraft.resources.Identifier MENU_SKIN =
      net.minecraft.resources.Identifier.fromNamespaceAndPath("daamky", "textures/gui/menu_skin.png");

   /** Local menu preview, never changes the player's actual network skin. */
   public static void menuSkin(GuiGraphics context, float x, float y, float size,
                               float mouseX, float mouseY, float time, float rotation) {
      if (b == null) b = new CharacterModel();
      b.de = -0.3F + (float)Math.toRadians(rotation);
      b.ry = Math.max(-0.45F, Math.min(0.45F, (x - mouseX) / Math.max(1F, size)));
      b.kd = Math.max(-0.3F, Math.min(0.3F, (mouseY - y + size * 0.8F) / Math.max(1F, size)));
      b.gt = b.md = b.ih = 0F;
      b.a_recovered1 = -1F;
      b.dk = time;
      b.jx = 0;
      b.a(context, MENU_SKIN, true, x, y, size, 1F);
   }

   private CharacterPreview() {
   }
}
