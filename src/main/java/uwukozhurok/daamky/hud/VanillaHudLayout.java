package uwukozhurok.daamky.hud;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BooleanSupplier;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;

public final class VanillaHudLayout {
   private static final Map<String, VanillaHudLayout.Entry> v = new LinkedHashMap();
   public static volatile boolean au;
   private static final Map ae = new HashMap();
   private static final Map ah = new HashMap();

   public static void b(ConfigManager configManager) {
      a(configManager, "game.status", VanillaHudLayout.Mode.FREE, 182.0F, 20.0F, (amount, amount2, amount3) -> new float[]{amount / 2.0F - 91.0F, amount2 - 49.0F}).a();
      a(configManager, "game.xp", VanillaHudLayout.Mode.FREE, 182.0F, 12.0F, (amount4, amount5, amount6) -> new float[]{amount4 / 2.0F - 91.0F, amount5 - 36.0F}).a();
      a(configManager, "game.bossbar", VanillaHudLayout.Mode.FREE, 182.0F, 17.0F, (amount7, amount8, amount9) -> new float[]{amount7 / 2.0F - 91.0F, 3.0F}).a();
      a(configManager, "game.scoreboard", VanillaHudLayout.Mode.FREE, 110.0F, 100.0F, (amount10, amount11, amount12) -> new float[]{amount10 - 113.0F, amount11 / 2.0F - 50.0F}).a();
   }

   public static float o(float amount13, float amount14, float amount15) {
      return Math.max(0.0F, Math.min(amount15 - amount14, amount13));
   }

   public static float @Nullable [] a_method231(String text) {
      VanillaHudLayout.Entry entry = (VanillaHudLayout.Entry)v.get(text);
      return entry != null && entry.dc() ? new float[]{entry.aj(), entry.bl()} : null;
   }

   /** True only while the player is positioning HUD elements. */
   public static boolean editing() {
      return au || net.minecraft.client.Minecraft.getInstance().screen instanceof net.minecraft.client.gui.screens.ChatScreen;
   }

   public static void clearBounds(String id) {
      ah.remove(id);
   }

   private VanillaHudLayout() {
   }

   public static VanillaHudLayout.Entry a(ConfigManager configManager2, String text2, VanillaHudLayout.Mode mode, float amount16, float amount17, VanillaHudLayout.Handler handler) {
      SettingTypes.FloatSetting floatSetting = (SettingTypes.FloatSetting)configManager2.a_method105(new SettingTypes.FloatSetting("layout." + text2 + ".dx", -4000.0F, 4000.0F, 0.0F, 0.0F));
      SettingTypes.FloatSetting floatSetting2 = (SettingTypes.FloatSetting)configManager2.a_method105(new SettingTypes.FloatSetting("layout." + text2 + ".dy", -4000.0F, 4000.0F, 0.0F, 0.0F));
      VanillaHudLayout.Entry entry2 = new VanillaHudLayout.Entry(text2, mode, amount16, amount17, handler, floatSetting, floatSetting2);
      v.put(text2, entry2);
      return entry2;
   }

   public static void a(String text3, float amount18, float amount19, float amount20, float amount21) {
      float[] bounds = (float[])ae.computeIfAbsent(text3, id -> new float[4]);
      bounds[0] = amount18;
      bounds[1] = amount19;
      bounds[2] = amount20;
      bounds[3] = amount21;
      ah.put(text3, System.nanoTime());
   }

   public static Collection<VanillaHudLayout.Entry> a() {
      return Collections.unmodifiableCollection(v.values());
   }

   public static float @Nullable [] a(String text4, long time) {
      Long result = (Long)ah.get(text4);
      return result != null && System.nanoTime() - result <= time ? (float[])ae.get(text4) : null;
   }

   public static VanillaHudLayout.Entry a_method232(String text5) {
      return (VanillaHudLayout.Entry)v.get(text5);
   }

   public enum Mode {
      FREE,
      X,
      Y;
   }

   public static final class Entry {
      public final VanillaHudLayout.Mode a_recovered1;
      private BooleanSupplier d = () -> true;
      final SettingTypes.FloatSetting f;
      public final float nu;
      public final float od;
      private final VanillaHudLayout.Handler a_recovered2;
      final SettingTypes.FloatSetting bk;
      public final String bf;
      public boolean dn;

      public float[] c(float amount22, float amount23, float amount24) {
         return this.a_recovered2.s(amount22, amount23, amount24);
      }

      public boolean dc() {
         return this.aj() != 0.0F || this.bl() != 0.0F;
      }

      public boolean b() {
         return this.d.getAsBoolean();
      }

      public void gp() {
         this.bk.a_method80(0.0F);
         this.f.a_method80(0.0F);
      }

      public VanillaHudLayout.Entry a(BooleanSupplier booleanSupplier) {
         this.d = booleanSupplier;
         return this;
      }

      public float bl() {
         return this.a_recovered1 == VanillaHudLayout.Mode.X ? 0.0F : (Float)this.f.a();
      }

      public void a(float amount25, float amount26) {
         if (this.a_recovered1 != VanillaHudLayout.Mode.Y) {
            this.bk.a_method80(amount25);
         }

         if (this.a_recovered1 != VanillaHudLayout.Mode.X) {
            this.f.a_method80(amount26);
         }
      }

      public float l(float amount27) {
         return this.dn ? 1.0F : amount27;
      }

      public VanillaHudLayout.Entry a() {
         this.dn = true;
         return this;
      }

      public float aj() {
         return this.a_recovered1 == VanillaHudLayout.Mode.Y ? 0.0F : (Float)this.bk.a();
      }

      Entry(String text6, VanillaHudLayout.Mode mode2, float amount28, float amount29, VanillaHudLayout.Handler handler2, SettingTypes.FloatSetting floatSetting3, SettingTypes.FloatSetting floatSetting4) {
         this.bf = text6;
         this.a_recovered1 = mode2;
         this.nu = amount28;
         this.od = amount29;
         this.a_recovered2 = handler2;
         this.bk = floatSetting3;
         this.f = floatSetting4;
      }
   }

   @FunctionalInterface
   public interface Handler {
      float[] s(float amount30, float amount31, float amount32);
   }
}
