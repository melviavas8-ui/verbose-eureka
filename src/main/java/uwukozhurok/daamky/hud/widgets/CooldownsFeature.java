package uwukozhurok.daamky.hud.widgets;

import java.util.ArrayList;
import java.util.Locale;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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

public final class CooldownsFeature extends Feature implements HudRenderer {
   public int fx;
   private final SpringAnimation j;
   private VanillaHudLayout.Entry l;
   private boolean gb;
   private static final float iq = 20.0F;
   public int ug;
   private static final float sd = 2.4F;
   private final HudText.Entry g;
   public static final String ei = "hud.cooldowns";
   private static final float ch = 14.0F;
   private SettingTypes.BooleanSetting ar;
   private static final float gg = 40.0F;
   private final SettingTypes.BooleanSetting[] b = new SettingTypes.BooleanSetting[CooldownsFeature.Mode.values().length];
   private final SpringAnimation az;
   private static final float ck = 6.0F;

   @Override
   protected void a(Subscriptions subscriptions) {
      this.g.br();
      this.gb = false;
      this.az.a_method1(0.0F);
   }

   @Override
   public void a(Canvas canvas2, DeltaTracker tickCounter) {
      this.g.bg();
      LocalPlayer player2 = Minecraft.getInstance().player;
      if (player2 != null) {
         float tickProgress = tickCounter.getGameTimeDeltaPartialTick(false);
         Inventory inventory = player2.getInventory();
         ArrayList<CooldownsFeature.Data> items = new ArrayList();

         for (CooldownsFeature.Mode mode : CooldownsFeature.Mode.values()) {
            if ((Boolean)this.b[mode.ordinal()].a()) {
               int value = 0;

               for (int index = 0; index < inventory.getContainerSize(); index++) {
                  ItemStack stack = inventory.getItem(index);

                  for (Item item2 : mode.a_recovered2) {
                     if (stack.is(item2)) {
                        value += stack.getCount();
                     }
                  }
               }

               ItemStack itemStack = new ItemStack(mode.a_recovered2[0]);
               float cooldownProgress = player2.getCooldowns().getCooldownPercent(itemStack, tickProgress);
               if (value > 0 || !(cooldownProgress <= 0.0F)) {
                  items.add(new CooldownsFeature.Data(itemStack, value, cooldownProgress, mode == CooldownsFeature.Mode.TOTEMS && (Boolean)this.ar.a() && value <= 1));
               }
            }
         }

         this.fx = items.size();
         this.az.c(items.isEmpty() ? 0.0F : 1.0F);
         float amount = 12.0F + Math.max(1, items.size()) * 40.0F;
         if (!this.gb) {
            this.gb = true;
            this.j.a_method1(amount);
         }

         this.j.c(amount);
         float amount2 = Math.max(0.0F, Math.min(1.0F, this.az.eg));
         if (!(amount2 < 0.01F) && !items.isEmpty()) {
            float amount3 = canvas2.d(1.0F);
            float amount4 = this.j.eg * amount3;
            float amount5 = 52.0F * amount3;
            float[] values2 = this.l.c(canvas2.r(), canvas2.e(), amount3);
            float amount6 = values2[0] + 172.0F * amount3 + this.l.aj() * amount3;
            float amount7 = VanillaHudLayout.o(amount6 - amount4, amount4, canvas2.r());
            float amount8 = VanillaHudLayout.o(values2[1] + this.l.bl() * amount3 + (1.0F - amount2) * 10.0F * amount3, amount5, canvas2.e());
            boolean enabled = amount7 + amount4 >= canvas2.r() - 0.5F;
            VanillaHudLayout.a(this.featureId(), amount7, amount8, amount4, amount5);
            canvas2.b(amount7, amount8, amount4, amount5, amount5 / 2.0F, GlassStyle.b, amount2, enabled ? 96 : 0);
            canvas2.a(
               amount7 + 12.0F * amount3,
               amount8 + amount5 - 2.2F * amount3,
               amount4 - 24.0F * amount3,
               2.2F * amount3,
               1.1F * amount3,
               Canvas.a(ThemeColors.nh, amount2 * 0.8F),
               Canvas.a(ThemeColors.nh, amount2 * 0.2F),
               0,
               false
            );
            float amount9 = amount7 + 26.0F * amount3;
            float amount10 = amount8 + amount5 / 2.0F;

            for (CooldownsFeature.Data data : items) {
               this.a(canvas2, data, amount9, amount10, amount3, amount2);
               amount9 += 40.0F * amount3;
            }

            this.ug++;
         }
      }
   }

   public CooldownsFeature() {
      super(
         FeatureDescriptor.b("hud.cooldowns")
            .a(FeatureCategory.RENDER)
            .a("grid")
            .a(0, 0)
            .c("cooldowns", "cooldown", "перезарядка", "кулдаун", "тотемы", "жемчуг", "pearl", "totem counter")
            .a()
      );
      this.g = new HudText.Entry();
      this.j = this.g.a(0.0F, SpringPreset.SNAPPY);
      this.az = this.g.a(0.0F, SpringPreset.SOFT);
   }

   @Override
   protected void a(ConfigManager configManager) {
      for (CooldownsFeature.Mode mode2 : CooldownsFeature.Mode.values()) {
         this.b[mode2.ordinal()] = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + "." + mode2.name().toLowerCase(Locale.ROOT), true));
      }

      this.ar = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".alarm", true));
      this.l = VanillaHudLayout.a(configManager, this.featureId(), VanillaHudLayout.Mode.FREE, 172.0F, 52.0F, (amount11, amount12, amount13) -> new float[]{amount11 - 172.0F * amount13, amount12 - 64.0F * amount13});
   }

   private void a(Canvas canvas3, CooldownsFeature.Data data2, float amount14, float amount15, float amount16, float amount17) {
      float amount18 = data2.alarm() ? 0.55F + 0.45F * (float)Math.sin(this.g.ec * 3.1415926535897936 * 3.0) : 1.0F;
      int value2 = data2.alarm() ? HudText.ba() : ThemeColors.nh;
      canvas3.a(amount14, amount15, 14.0F * amount16, 2.4F * amount16, 1.0F, Canvas.a(738197503, amount17));
      if (data2.cooldown() > 0.0F) {
         canvas3.a(amount14, amount15, 11.599999F * amount16, Canvas.a(1711276032, amount17), Canvas.a(1711276032, amount17), 0);
         canvas3.a(amount14, amount15, 14.0F * amount16, 2.4F * amount16, Math.max(0.02F, data2.cooldown()), Canvas.a(ThemeColors.ws, amount17));
      } else if (data2.alarm()) {
         canvas3.b(amount14 - 14.0F * amount16, amount15 - 14.0F * amount16, 28.0F * amount16, 28.0F * amount16, 14.0F * amount16, Canvas.a(-2130744454, amount17 * amount18), 8.0F);
         canvas3.a(amount14, amount15, 14.0F * amount16, 2.4F * amount16, 1.0F, Canvas.a(value2, amount17 * amount18));
      }

      if (amount17 > 0.6F) {
         float amount19 = canvas3.a(20.0F * amount16, 16);
         canvas3.a(data2.shown(), amount14 - amount19 / 2.0F, amount15 - amount19 / 2.0F, amount19);
      }

      if (data2.count() > 0) {
         String text = Integer.toString(data2.count());
         float amount20 = canvas3.b(HudText.cd, text);
         int value3 = data2.alarm() ? HudText.ba() : -657414;
         canvas3.a(HudText.cd, text, amount14 + 14.0F * amount16 - amount20 + 2.0F * amount16, amount15 + 14.0F * amount16 + 1.0F * amount16, Canvas.a(value3, amount17));
      }
   }

   private enum Mode {
      TOTEMS(Items.TOTEM_OF_UNDYING),
      PEARLS(Items.ENDER_PEARL),
      APPLES(Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE),
      BOTTLES(Items.EXPERIENCE_BOTTLE),
      ROCKETS(Items.FIREWORK_ROCKET),
      ARROWS(Items.ARROW, Items.SPECTRAL_ARROW, Items.TIPPED_ARROW),
      CHARGES(Items.WIND_CHARGE);

      final Item[] a_recovered2;

      Mode(Item... values3) {
         this.a_recovered2 = values3;
      }
   }

   private record Data(ItemStack shown, int count, float cooldown, boolean alarm) {
   }
}
