package uwukozhurok.daamky.hud.widgets;

import java.util.ArrayList;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.Feature;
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

public final class ArmorFeature extends Feature implements HudRenderer {
   private SettingTypes.BooleanSetting ad;
   private static final float m = 18.0F;
   private SettingTypes.BooleanSetting co;
   private static final float sp = 2.4F;
   public static final String g = "hud.armor";
   private static final float st = 15.0F;
   private final SpringAnimation q;
   private static final float en = 5.0F;
   private static final EquipmentSlot[] b = new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
   private final SpringAnimation bh;
   private static final float ls = 36.0F;
   private static final float bq = 8.0F;
   private static final float bj = 44.0F;
   private SettingTypes.EnumSetting ba;
   private static final float hp = 10.0F;
   private final HudText.Entry f_recovered1 = new HudText.Entry();
   private VanillaHudLayout.Entry f_recovered2;
   private boolean cs;

   private void a(Canvas canvas2, ItemStack itemStack, float amount, float amount2, float amount3, float amount4, boolean enabled, float amount5, float amount6) {
      if (itemStack.isDamageableItem() && itemStack.getMaxDamage() > 0) {
         float amount7 = 1.0F - (float)itemStack.getDamageValue() / itemStack.getMaxDamage();
         float amount8 = amount7 < 0.1F ? amount4 * (0.55F + 0.45F * (float)Math.sin(this.f_recovered1.ec * 3.1415926535897936 * 3.0)) : amount4;
         canvas2.a(amount, amount2, 15.0F * amount3, 2.4F * amount3, 1.0F, Canvas.a(738197503, amount4));
         canvas2.a(amount, amount2, 15.0F * amount3, 2.4F * amount3, Math.max(0.02F, amount7), Canvas.a(HudText.g(amount7), amount8));
         if ((Boolean)this.ad.a()) {
            a(canvas2, Math.round(amount7 * 100.0F) + "%", amount2, amount3, amount4, enabled, amount5, amount6, HudText.g(amount7));
         }
      } else if (itemStack.getCount() > 1 && amount4 > 0.6F) {
         String text = Integer.toString(itemStack.getCount());
         float amount9 = canvas2.b(HudText.cd, text);
         canvas2.a(HudText.cd, text, amount + 15.0F * amount3 - amount9, amount2 + 15.0F * amount3 - 1.0F * amount3, Canvas.a(-657414, amount4));
      }

      if (amount4 > 0.6F) {
         float amount10 = canvas2.a(18.0F * amount3, 16);
         canvas2.a(itemStack, amount - amount10 / 2.0F, amount2 - amount10 / 2.0F, amount10);
      }
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.ba = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".side", ArmorFeature.Mode.class, ArmorFeature.Mode.LEFT));
      this.co = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".hands", true));
      this.ad = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".percent", false));
      this.f_recovered2 = VanillaHudLayout.a(
         configManager,
         this.featureId(),
         VanillaHudLayout.Mode.FREE,
         44.0F,
         154.0F,
         (amount11, amount12, amount13) -> new float[]{this.ba.a() == ArmorFeature.Mode.LEFT ? 0.0F : amount11 - 44.0F * amount13, (amount12 - 154.0F * amount13) / 2.0F}
      );
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.f_recovered1.br();
      this.bh.a_method1(0.0F);
      this.cs = false;
   }

   private static void a(Canvas canvas3, String text2, float amount14, float amount15, float amount16, boolean enabled2, float amount17, float amount18, int value) {
      float amount19 = canvas3.b(HudText.cd, text2);
      float amount20 = amount19 + 14.0F * amount15;
      float amount21 = 20.0F * amount15;
      float amount22 = enabled2 ? amount17 + amount18 + 6.0F * amount15 : amount17 - 6.0F * amount15 - amount20;
      canvas3.a(amount22, amount14 - amount21 / 2.0F, amount20, amount21, amount21 / 2.0F, GlassStyle.b, amount16);
      canvas3.a(HudText.cd, text2, amount22 + 7.0F * amount15, canvas3.a(HudText.cd, amount14), Canvas.a(value, amount16));
   }

   @Override
   public void a(Canvas canvas4, DeltaTracker tickCounter) {
      this.f_recovered1.bg();
      LocalPlayer player2 = Minecraft.getInstance().player;
      if (player2 != null) {
         ArrayList items = new ArrayList(6);

         for (EquipmentSlot equipmentSlot : b) {
            ItemStack equippedStack = player2.getItemBySlot(equipmentSlot);
            if (!equippedStack.isEmpty()) {
               items.add(equippedStack);
            }
         }

         int value2 = items.size();
         if ((Boolean)this.co.a()) {
            if (!player2.getMainHandItem().isEmpty()) {
               items.add(player2.getMainHandItem());
            }

            if (!player2.getOffhandItem().isEmpty()) {
               items.add(player2.getOffhandItem());
            }
         }

         this.bh.c(items.isEmpty() ? 0.0F : 1.0F);
         float amount23 = Math.max(0.0F, Math.min(1.0F, this.bh.eg));
         boolean enabled3 = value2 > 0 && value2 < items.size();
         float amount24 = 10.0F + Math.max(1, items.size()) * 36.0F + (enabled3 ? 8.0F : 0.0F);
         if (!this.cs) {
            this.cs = true;
            this.q.a_method1(amount24);
         }

         this.q.c(amount24);
         if (!(amount23 < 0.01F) && !items.isEmpty()) {
            float amount25 = canvas4.d(1.0F);
            float amount26 = 44.0F * amount25;
            float amount27 = this.q.eg * amount25;
            boolean enabled4 = this.ba.a() == ArmorFeature.Mode.LEFT;
            float baseX = enabled4 ? 0.0F : canvas4.r() - amount26;
            float amount28 = canvas4.b(VanillaHudLayout.o(baseX + this.f_recovered2.aj() * amount25, amount26, canvas4.r()));
            float amount29 = canvas4.b(VanillaHudLayout.o((canvas4.e() - amount27) / 2.0F + this.f_recovered2.bl() * amount25, amount27, canvas4.e()));
            VanillaHudLayout.a(this.featureId(), amount28, amount29, amount26, amount27);
            canvas4.b(amount28, amount29, amount26, amount27, amount26 / 2.0F, GlassStyle.b, amount23, enabled4 ? 144 : 96);
            float amount30 = enabled4 ? amount28 : amount28 + amount26 - 2.2F * amount25;
            canvas4.a(
               amount30,
               amount29 + 12.0F * amount25,
               2.2F * amount25,
               amount27 - 24.0F * amount25,
               1.1F * amount25,
               Canvas.a(ThemeColors.nh, amount23 * 0.9F),
               Canvas.a(ThemeColors.nh, amount23 * 0.25F),
               0,
               false
            );
            float amount31 = amount28 + amount26 / 2.0F;
            float amount32 = amount29 + 23.0F * amount25;

            for (int index = 0; index < items.size(); index++) {
               if (enabled3 && index == value2) {
                  canvas4.a(amount31, amount32 - 18.0F * amount25 + 4.0F * amount25, 1.5F * amount25, Canvas.a(1090519039, amount23), Canvas.a(1090519039, amount23), 0);
                  amount32 += 8.0F * amount25;
               }

               this.a(canvas4, (ItemStack)items.get(index), amount31, amount32, amount25, amount23, enabled4, amount28, amount26);
               amount32 += 36.0F * amount25;
            }
         }
      }
   }

   public ArmorFeature() {
      super(FeatureDescriptor.b("hud.armor").a(FeatureCategory.RENDER).a("shield").a(0, 0).c("armor hud", "armorhud", "броня", "прочность", "снаряжение").a(true).a());
      this.bh = this.f_recovered1.a(0.0F, SpringPreset.SOFT);
      this.q = this.f_recovered1.a(0.0F, SpringPreset.SNAPPY);
   }

   public enum Mode {
      LEFT,
      RIGHT;
   }
}
