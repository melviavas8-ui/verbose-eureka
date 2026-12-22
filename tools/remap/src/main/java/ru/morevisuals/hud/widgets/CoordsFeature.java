package ru.morevisuals.hud.widgets;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Text;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import org.joml.Matrix3x2fStack;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.icons.Icon;
import ru.morevisuals.text.Translations;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.render.canvas.Canvas;
import ru.morevisuals.render.canvas.GlassStyle;
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.hud.HudRenderer;
import ru.morevisuals.hud.VanillaHudLayout;
import ru.morevisuals.system.StreamerFeature;

public final class CoordsFeature extends Feature implements HudRenderer {
   private String fs;
   private long es;
   public int ml;
   private String av;
   private SettingTypes.BooleanSetting at;
   private String cl;
   public String ez;
   private VanillaHudLayout.Entry g;
   private String s;
   private String ek;
   private String h;
   private String ci;
   private String br;
   private String bo = "";
   private SettingTypes.BooleanSetting l;
   private float px;
   private SettingTypes.BooleanSetting p;
   private SettingTypes.EnumSetting bd;
   private SettingTypes.BooleanSetting cc;
   public static final String dk = "hud.coords";

   @Override
   protected void a(ConfigManager configManager) {
      this.bd = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".look", CoordsFeature.Mode.class, CoordsFeature.Mode.LINE));
      this.at = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".biome", true));
      this.l = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".other", true));
      this.cc = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".chunk", false));
      this.p = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".light", false));
      this.g = VanillaHudLayout.a(configManager, this.featureId(), VanillaHudLayout.Mode.FREE, 260.0F, 30.0F, (amount, amount2, amount3) -> new float[]{14.0F * amount3, 14.0F * amount3});
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.es = 0L;
   }

   private void a(Canvas canvas2, List<String> items, float amount4, boolean enabled) {
      float amount5 = 7.0F * amount4;
      float amount6 = 12.0F * amount4;
      float amount7 = 30.0F * amount4;
      float amount8 = 12.0F * amount4;
      float amount9 = amount6;
      String[][] values = new String[][]{{"X", this.bo}, {"Y", this.cl}, {"Z", this.av}};

      for (String[] values2 : values) {
         amount9 += canvas2.b(HudText.w, values2[0]) + 4.0F * amount4 + canvas2.b(HudText.d, values2[1]) + amount5;
      }

      amount9 += amount8 + 5.0F * amount4 + canvas2.b(HudText.ai, this.ci + " " + this.s);

      for (String text2 : items) {
         amount9 += 14.0F * amount4 + canvas2.b(HudText.w, text2);
      }

      amount9 += amount6;
      float[] values3 = this.g.c(canvas2.r(), canvas2.e(), amount4);
      float amount10 = VanillaHudLayout.o(values3[0] + this.g.aj() * amount4, amount9, canvas2.r());
      float amount11 = VanillaHudLayout.o(values3[1] + this.g.bl() * amount4, amount7, canvas2.e());
      VanillaHudLayout.a(this.featureId(), amount10, amount11, amount9, amount7);
      if (enabled) {
         canvas2.a(amount10, amount11, amount9, amount7, amount7 / 2.0F, GlassStyle.b, 1.0F);
         canvas2.a(amount10 + amount7 / 2.0F, amount11 + amount7 - 2.0F * amount4, amount9 - amount7, 1.6F * amount4, 0.8F * amount4, ThemeColors.w(179), ThemeColors.w(51), 0, false);
      }

      float amount12 = amount11 + amount7 / 2.0F;
      float amount13 = amount10 + amount6;

      for (String[] values4 : values) {
         amount13 = canvas2.a(HudText.w, values4[0], amount13, canvas2.a(HudText.w, amount12), ThemeColors.a(ThemeColors.nh, -1, 0.2F)) + 4.0F * amount4;
         amount13 = canvas2.a(HudText.d, values4[1], amount13, canvas2.a(HudText.d, amount12), -657414) + amount5;
      }

      this.d(canvas2, amount13 + amount8 / 2.0F, amount12, amount8);
      amount13 += amount8 + 5.0F * amount4;
      amount13 = canvas2.a(HudText.ai, this.ci + " " + this.s, amount13, canvas2.a(HudText.ai, amount12), -521934609);

      for (String text3 : items) {
         canvas2.a(amount13 + 7.0F * amount4, amount12, 1.5F * amount4, 1728053247, 1728053247, 0);
         amount13 = canvas2.a(HudText.w, text3, amount13 + 14.0F * amount4, canvas2.a(HudText.w, amount12), -1714037788);
      }
   }

   @Override
   public void a(Canvas canvas3, RenderTickCounter tickCounter) {
      MinecraftClient instance = MinecraftClient.getInstance();
      ClientPlayerEntity player2 = instance.player;
      if (player2 != null && instance.world != null) {
         this.a(instance, player2);
         this.ez = this.bo;
         float amount14 = canvas3.d(1.0F);
         CoordsFeature.Mode mode = (CoordsFeature.Mode)this.bd.a();
         ArrayList items2 = new ArrayList();
         if ((Boolean)this.at.a() && !this.br.isEmpty()) {
            items2.add(this.br);
         }

         if (!this.fs.isEmpty()) {
            items2.add(this.fs);
         }

         if (!this.h.isEmpty()) {
            items2.add(this.h);
         }

         if (!this.ek.isEmpty()) {
            items2.add(this.ek);
         }

         if (mode == CoordsFeature.Mode.BLOCK) {
            this.a(canvas3, items2, amount14);
         } else {
            this.a(canvas3, items2, amount14, mode == CoordsFeature.Mode.LINE);
         }

         this.ml++;
      }
   }

   public CoordsFeature() {
      super(FeatureDescriptor.b("hud.coords").a(FeatureCategory.HUD).a("grid").a(0, 0).c("coords", "coordinates", "xyz", "координаты", "корды", "направление", "биом").a());
      this.cl = "";
      this.av = "";
      this.ci = "";
      this.s = "";
      this.br = "";
      this.fs = "";
      this.h = "";
      this.ek = "";
      this.ez = "";
   }

   private void a(Canvas canvas4, List<String> items3, float amount15) {
      float amount16 = 12.0F * amount15;
      float amount17 = 19.0F * amount15;
      float amount18 = 0.0F;
      float amount19 = 0.0F;
      String[][] values5 = new String[][]{{"X", this.bo}, {"Y", this.cl}, {"Z", this.av}};

      for (String[] values6 : values5) {
         amount18 = Math.max(amount18, canvas4.b(HudText.d, values6[1]));
      }

      ArrayList<String> items4 = new ArrayList();
      items4.add(this.ci + " " + this.s);
      items4.addAll(items3);

      for (String text4 : items4) {
         amount19 = Math.max(amount19, canvas4.b(HudText.w, text4));
      }

      float amount20 = amount16 + 14.0F * amount15 + amount18 + 18.0F * amount15 + 16.0F * amount15 + amount19 + amount16;
      float amount21 = amount16 + Math.max(3, items4.size()) * amount17 + amount16 * 0.6F;
      float[] values7 = this.g.c(canvas4.r(), canvas4.e(), amount15);
      float amount22 = VanillaHudLayout.o(values7[0] + this.g.aj() * amount15, amount20, canvas4.r());
      float amount23 = VanillaHudLayout.o(values7[1] + this.g.bl() * amount15, amount21, canvas4.e());
      VanillaHudLayout.a(this.featureId(), amount22, amount23, amount20, amount21);
      canvas4.a(amount22, amount23, amount20, amount21, 14.0F * amount15, GlassStyle.b, 1.0F);
      canvas4.a(amount22 + amount16, amount23 + amount16 * 0.6F, 2.2F * amount15, amount21 - amount16 * 1.2F, 1.1F * amount15, ThemeColors.w(230), ThemeColors.w(64), 0, false);
      float amount24 = amount23 + amount16 + amount17 / 2.0F;

      for (String[] values8 : values5) {
         canvas4.a(HudText.w, values8[0], amount22 + amount16 + 7.0F * amount15, canvas4.a(HudText.w, amount24), ThemeColors.a(ThemeColors.nh, -1, 0.2F));
         float amount25 = canvas4.b(HudText.d, values8[1]);
         canvas4.a(HudText.d, values8[1], amount22 + amount16 + 14.0F * amount15 + amount18 - amount25 + 6.0F * amount15, canvas4.a(HudText.d, amount24), -657414);
         amount24 += amount17;
      }

      float amount26 = amount22 + amount16 + 14.0F * amount15 + amount18 + 18.0F * amount15;
      amount24 = amount23 + amount16 + amount17 / 2.0F;
      this.d(canvas4, amount26 + 6.0F * amount15, amount24, 12.0F * amount15);

      for (int index = 0; index < items4.size(); index++) {
         float amount27 = index == 0 ? amount26 + 16.0F * amount15 : amount26;
         canvas4.a(HudText.w, (String)items4.get(index), amount27, canvas4.a(HudText.w, amount24), index == 0 ? -521934609 : -1714037788);
         amount24 += amount17;
      }
   }

   private void a(MinecraftClient client2, ClientPlayerEntity player3) {
      long timestamp = System.nanoTime();
      if (timestamp - this.es >= 100000000L) {
         this.es = timestamp;
         boolean enabled2 = StreamerFeature.ab();
         BlockPos blockPos = player3.getBlockPos();
         this.bo = enabled2 ? "•••" : Integer.toString(blockPos.getX());
         this.cl = enabled2 ? "•••" : Integer.toString(blockPos.getY());
         this.av = enabled2 ? "•••" : Integer.toString(blockPos.getZ());
         this.px = (player3.getYaw() % 360.0F + 360.0F) % 360.0F;
         int value = Math.round((this.px + 180.0F) % 360.0F);
         String[] values9 = new String[]{"n", "ne", "e", "se", "s", "sw", "w", "nw"};
         this.ci = Translations.y("morevisuals.coords." + values9[Math.round(value / 45.0F) % 8]);
         this.s = value + "°";
         RegistryKey registryKey = player3.getEntityWorld().getRegistryKey();
         if ((Boolean)this.at.a()) {
            RegistryEntry<net.minecraft.world.biome.Biome> biome2 = player3.getEntityWorld().getBiome(blockPos);
            this.br = biome2.getKey().map(registryKey2 -> Text.translatable(Util.createTranslationKey("biome", registryKey2.getValue())).getString()).orElse("");
         }

         if ((Boolean)this.l.a() && (registryKey == World.OVERWORLD || registryKey == World.NETHER)) {
            boolean enabled3 = registryKey == World.NETHER;
            int value2 = enabled3 ? blockPos.getX() * 8 : Math.floorDiv(blockPos.getX(), 8);
            int value3 = enabled3 ? blockPos.getZ() * 8 : Math.floorDiv(blockPos.getZ(), 8);
            this.fs = Translations.y(enabled3 ? "morevisuals.coords.overworld" : "morevisuals.coords.nether") + " " + (enabled2 ? "•••" : value2 + " " + value3);
         } else {
            this.fs = "";
         }

         this.h = this.cc.a() ? Translations.y("morevisuals.coords.chunk") + " " + (enabled2 ? "•••" : (blockPos.getX() >> 4) + " " + (blockPos.getZ() >> 4)) : "";
         this.ek = this.p.a()
            ? Translations.y("morevisuals.coords.light")
               + player3.getEntityWorld().getLightLevel(LightType.BLOCK, blockPos)
               + player3.getEntityWorld().getLightLevel(LightType.SKY, blockPos)
            : "";
      }
   }

   private void d(Canvas canvas5, float amount28, float amount29, float amount30) {
      Matrix3x2fStack matrices = canvas5.a_method108().getMatrices();
      matrices.pushMatrix();

      try {
         matrices.translate(amount28, amount29);
         matrices.rotate((float)Math.toRadians(this.px - 270.0F));
         float amount31 = amount30 * 0.9F;
         canvas5.a(Icon.ARROW_RIGHT, -amount31 / 2.0F, -amount31 / 2.0F, amount31, ThemeColors.nh);
      } finally {
         matrices.popMatrix();
      }
   }

   public enum Mode {
      LINE,
      BLOCK,
      MINIMAL;
   }
}
