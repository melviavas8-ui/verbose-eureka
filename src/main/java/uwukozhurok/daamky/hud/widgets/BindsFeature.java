package uwukozhurok.daamky.hud.widgets;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.DeltaTracker;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureRegistry;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.KeyNames;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.animation.SpringPreset;
import uwukozhurok.daamky.animation.SpringAnimation;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.events.Subscriptions;
import uwukozhurok.daamky.hud.HudRenderer;
import uwukozhurok.daamky.hud.VanillaHudLayout;

public final class BindsFeature extends Feature implements HudRenderer {
   private SettingTypes.EnumSetting r;
   private static final float ta = 8.0F;
   private final HudText.Entry c = new HudText.Entry();
   private static final float rt = 18.0F;
   public static final String gi = "hud.binds";
   private static final float ca = 3.5F;
   private static final float nj = 10.0F;
   private static final Set i = EnumSet.of(FeatureCategory.RENDER, FeatureCategory.RENDER, FeatureCategory.COMBAT, FeatureCategory.PLAYER, FeatureCategory.COSMETICS);
   private static final float ku = 5.0F;
   private static final float fh = 8.0F;
   private static final float fm = 26.0F;
   private static final float tr = 13.0F;
   private static final float ri = 10.0F;
   private final Map<Object, BindsFeature.Entry> aj = new HashMap();
   private VanillaHudLayout.Entry k;

   private List o() {
      FeatureRegistry featureRegistry = ClientRuntime.a_method249();
      ArrayList items = new ArrayList();

      for (Feature feature2 : featureRegistry.b()) {
         String text2 = feature2.featureId();
         SettingTypes.KeybindSetting keybindSetting = featureRegistry.a_method253(text2);
         boolean enabled = keybindSetting != null && (Integer)keybindSetting.a() != -1;
         if (this.r.a() == BindsFeature.Mode.BINDS) {
            if (enabled) {
               items.add(new BindsFeature.Data(text2, Translations.y("qjangle.feature." + text2), KeyNames.f((Integer)keybindSetting.a()), featureRegistry.l(text2), false));
            }
         } else if (i.contains(feature2.descriptor().c) && featureRegistry.c(text2)) {
            items.add(new BindsFeature.Data(text2, Translations.y("qjangle.feature." + text2), enabled ? KeyNames.f((Integer)keybindSetting.a()) : "", true, false));
         }
      }

      if (items.isEmpty() && this.r.a() == BindsFeature.Mode.BINDS) {
         items.add(new BindsFeature.Data("#hint", Translations.y("qjangle.hud.binds.empty"), "", false, true));
      }

      return items;
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.r = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".mode", BindsFeature.Mode.class, BindsFeature.Mode.BINDS));
      this.k = VanillaHudLayout.a(configManager, this.featureId(), VanillaHudLayout.Mode.FREE, 140.0F, 57.0F, (amount, amount2, amount3) -> new float[]{amount - 140.0F * amount3, amount2 * 0.7F - 28.5F * amount3});
   }

   @Override
   public void a(Canvas canvas2, DeltaTracker tickCounter) {
      float amount4 = this.c.bg();
      float amount5 = canvas2.d(1.0F);
      List<BindsFeature.Data> items2 = this.o();
      ArrayList<float[]> items3 = new ArrayList();

      for (BindsFeature.Data data : items2) {
         items3.add(new float[]{a(canvas2, data, amount5)});
      }

      Integer[] values2 = new Integer[items2.size()];

      for (int index = 0; index < values2.length; index++) {
         values2[index] = index;
      }

      Arrays.sort(values2, (result, result2) -> Float.compare(((float[])items3.get(result2))[0], ((float[])items3.get(result))[0]));

      for (BindsFeature.Entry entry : this.aj.values()) {
         entry.bg = false;
      }

      float amount6 = items2.size() * 26.0F + Math.max(0, items2.size() - 1) * 5.0F;
      float amount7 = canvas2.e() / amount5 * 0.7F - amount6 / 2.0F + this.k.bl();
      if (!items2.isEmpty()) {
         float amount8 = 0.0F;

         for (float[] values3 : items3) {
            amount8 = Math.max(amount8, values3[0]);
         }

         VanillaHudLayout.a(this.featureId(), canvas2.r() - amount8 * amount5 + this.k.aj() * amount5, amount7 * amount5, amount8 * amount5, amount6 * amount5);
      }

      for (int index2 = 0; index2 < values2.length; index2++) {
         BindsFeature.Data data2 = (BindsFeature.Data)items2.get(values2[index2]);
         BindsFeature.Entry entry2 = (BindsFeature.Entry)this.aj.get(data2.id());
         boolean enabled2 = entry2 == null;
         if (enabled2) {
            entry2 = new BindsFeature.Entry();
            this.aj.put(data2.id(), entry2);
         }

         entry2.bg = true;
         entry2.be = data2.name();
         entry2.fk = data2.key();
         entry2.ai = data2.hint();
         float amount9 = amount7 + index2 * 31.0F;
         float amount10 = ((float[])items3.get(values2[index2]))[0];
         if (enabled2) {
            entry2.bi.a_method1(amount9);
            entry2.aj.a_method1(amount10);
            entry2.ad.a_method1(data2.on() ? 1.0F : 0.0F);
         }

         entry2.bi.c(amount9);
         entry2.aj.c(amount10);
         entry2.ad.c(data2.on() ? 1.0F : 0.0F);
         entry2.av.c(1.0F);
      }

      daamkyX = this.k.aj();
      Iterator iterator2 = this.aj.values().iterator();

      while (iterator2.hasNext()) {
         BindsFeature.Entry entry3 = (BindsFeature.Entry)iterator2.next();
         if (!entry3.bg) {
            entry3.av.c(0.0F);
            if (entry3.av.eg < 0.01F) {
               iterator2.remove();
               continue;
            }
         }

         for (SpringAnimation springAnimation : new SpringAnimation[]{entry3.av, entry3.bi, entry3.aj, entry3.ad}) {
            HudText.a(springAnimation, amount4);
         }

         a(canvas2, entry3, amount5);
      }
   }

   /** Daamky: horizontal drag offset from the HUD editor. */
   private static float daamkyX;

   private static float a(Canvas canvas3, String text3, float amount11) {
      return Math.max(18.0F, canvas3.b(HudText.am, text3) / amount11 + 10.0F);
   }

   private static void a(Canvas canvas4, BindsFeature.Entry entry4, float amount12) {
      float amount13 = Math.max(0.0F, Math.min(1.0F, entry4.av.eg));
      if (!(amount13 < 0.01F)) {
         float amount14 = Math.max(0.0F, Math.min(1.0F, entry4.ad.eg));
         float amount15 = entry4.aj.eg * amount12;
         float amount16 = 26.0F * amount12;
         float amount17 = canvas4.b(canvas4.r() - amount15 + (1.0F - amount13) * 16.0F * amount12 + daamkyX * amount12);
         float amount18 = canvas4.b(entry4.bi.eg * amount12);
         float amount19 = amount18 + amount16 / 2.0F;
         canvas4.b(amount17, amount18, amount15, amount16, 13.0F * amount12, GlassStyle.b, amount13, 96);
         canvas4.a(
            amount17 + amount15 - 2.2F * amount12,
            amount18 + 5.0F * amount12,
            2.2F * amount12,
            amount16 - 10.0F * amount12,
            1.1F * amount12,
            Canvas.a(ThemeColors.nh, amount13 * (0.35F + 0.6F * amount14)),
            Canvas.a(ThemeColors.nh, amount13 * 0.2F),
            0,
            false
         );
         float amount20 = amount17 + 8.0F * amount12;
         if (!entry4.fk.isEmpty()) {
            float amount21 = a(canvas4, entry4.fk, amount12) * amount12;
            float amount22 = 18.0F * amount12;
            float amount23 = amount19 - amount22 / 2.0F;
            canvas4.a(amount20, amount23 + 1.5F * amount12, amount21, amount22, 5.0F * amount12, Canvas.a(855638016, amount13), Canvas.a(855638016, amount13), 0, false);
            canvas4.a(amount20, amount23, amount21, amount22, 5.0F * amount12, Canvas.a(1040187391, amount13), Canvas.a(536870911, amount13), Math.round(40.0F * amount13), false);
            float amount24 = canvas4.b(HudText.am, entry4.fk);
            canvas4.a(HudText.am, entry4.fk, amount20 + (amount21 - amount24) / 2.0F, canvas4.a(HudText.am, amount19), Canvas.a(-657414, amount13));
            amount20 += amount21 + 8.0F * amount12;
         }

         if (entry4.ai) {
            canvas4.a(HudText.w, entry4.be, amount20, canvas4.a(HudText.w, amount19), Canvas.a(-1714037788, amount13));
         } else {
            int value = ThemeColors.a(-1714037788, -657414, amount14);
            canvas4.a(HudText.ai, entry4.be, amount20, canvas4.a(HudText.ai, amount19), Canvas.a(value, amount13));
            float amount25 = amount17 + amount15 - 11.5F * amount12;
            int value2 = ThemeColors.a(956301311, ThemeColors.nh, amount14);
            if (amount14 > 0.02F) {
               canvas4.a(amount25, amount19, 6.5F * amount12, Canvas.a(ThemeColors.w(48), amount13 * amount14), Canvas.a(ThemeColors.w(0), amount13 * amount14), 0);
            }

            canvas4.a(amount25, amount19, 3.5F * amount12, Canvas.a(value2, amount13), Canvas.a(value2, amount13), 0);
         }
      }
   }

   private static float a(Canvas canvas5, BindsFeature.Data data3, float amount26) {
      float amount27 = 8.0F + canvas5.b(data3.hint() ? HudText.w : HudText.ai, data3.name()) / amount26 + 8.0F;
      if (!data3.key().isEmpty()) {
         amount27 += a(canvas5, data3.key(), amount26) + 8.0F;
      }

      if (!data3.hint()) {
         amount27 += 17.0F;
      }

      return amount27 + 4.0F;
   }

   public BindsFeature() {
      super(
         FeatureDescriptor.b("hud.binds")
            .a(FeatureCategory.RENDER)
            .a("keyboard")
            .a(0, 0)
            .c("keybinds", "hotkeys", "arraylist", "array list", "бинды", "клавиши", "список функций")
            .a()
      );
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.c.br();
      this.aj.clear();
   }

   private static final class Entry {
      final SpringAnimation av = SpringAnimation.b(0.0F, SpringPreset.SOFT);
      String fk;
      boolean bg;
      final SpringAnimation bi = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
      final SpringAnimation ad;
      final SpringAnimation aj = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
      String be;
      boolean ai;

      private Entry() {
         this.ad = SpringAnimation.b(0.0F, SpringPreset.SNAPPY);
         this.be = "";
         this.fk = "";
      }
   }

   private record Data(String id, String name, String key, boolean on, boolean hint) {
   }

   public enum Mode {
      BINDS,
      ACTIVE;
   }
}
