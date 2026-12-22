package ru.morevisuals.chat;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import net.minecraft.network.message.ChatVisibility;
import net.minecraft.text.Text;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.MathHelper;
import org.jspecify.annotations.Nullable;
import ru.morevisuals.core.ClientRuntime;
import ru.morevisuals.core.FeatureDescriptor;
import ru.morevisuals.core.FeatureCategory;
import ru.morevisuals.core.Feature;
import ru.morevisuals.config.ConfigManager;
import ru.morevisuals.config.SettingTypes;
import ru.morevisuals.render.canvas.Canvas;
import ru.morevisuals.render.canvas.GlassStyle;
import ru.morevisuals.ui.layout.ThemeColors;
import ru.morevisuals.ui.layout.UiFeedback;
import ru.morevisuals.loader.MvHooks;
import ru.morevisuals.events.Subscriptions;
import ru.morevisuals.performance.RenderBudget;
import ru.morevisuals.performance.ProfilingStage;
import ru.morevisuals.island.IslandFeature;

public final class ChatFeature extends Feature implements MvHooks.Chat {
   public static final String cr = "ui.chat";
   private static final float lm = 0.15999998F;
   private static final float mn = 0.9F;
   private static final int fg = -14249;
   private static final int ke = -38022;
   private static final int sr = -7695453;
   private static final int kd = 9101301;
   private static final float td = 1.5F;
   private SettingTypes.EnumSetting bf;
   private SettingTypes.BooleanSetting b;
   private SettingTypes.BooleanSetting ab;
   private SettingTypes.BooleanSetting t;
   private SettingTypes.FloatSetting am;
   private @Nullable Visible a_recovered1;
   private boolean fp;
   private int la;
   private float ss;
   private float qa;
   private float sv;
   private float hh;
   private long cy;
   private long cv;
   private long cx;
   private String dj;
   private @Nullable Text a_recovered2;
   private boolean fd;
   private final Map<Object, Long> r = new IdentityHashMap();
   private final Map ac_recovered1;
   private boolean bd;
   private @Nullable List q;
   private boolean bj_recovered1;
   private int uw;
   private int g_recovered1;
   private boolean gn;
   private int mi;
   private ChatFeature.@Nullable Data a_recovered3;
   private float aa = Float.NaN;
   private String bj_recovered2;
   private @Nullable Pattern g_recovered2;
   public int ac_recovered2;
   private boolean ee;
   private float ue = Float.NaN;
   private long ao;
   private final Map i;
   public int ca;
   private int ot;

   public ChatFeature() {
      super(FeatureDescriptor.b("ui.chat").a(FeatureCategory.INTERFACE).a("chat").a(0, 0).c("chat", "чат", "сообщения", "упоминания").a(true).b("chatpatches").a());
      this.ac_recovered1 = new WeakHashMap();
      this.i = new WeakHashMap();
      this.dj = "";
      this.bj_recovered2 = "";
      this.uw = 1;
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.bf = (SettingTypes.EnumSetting)configManager.a_method105(new SettingTypes.EnumSetting(this.featureId() + ".style", ChatFeature.Mode.class, ChatFeature.Mode.GLASS));
      this.b = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".smooth", true));
      this.ab = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".mentions", true));
      this.t = (SettingTypes.BooleanSetting)configManager.a_method105(new SettingTypes.BooleanSetting(this.featureId() + ".collapse", true));
      this.am = (SettingTypes.FloatSetting)configManager.a_method105(
         new SettingTypes.FloatSetting(this.featureId() + ".history", 100.0F, 1000.0F, 500.0F, 100.0F).a(result -> Integer.toString(Math.round(result)))
      );
   }

   @Override
   protected void a(Subscriptions subscriptions) {
      this.a_recovered1 = null;
      this.fp = false;
      this.la = 0;
      this.ss = this.qa = this.sv = this.hh = 0.0F;
      this.r.clear();
      this.aa = this.ue = Float.NaN;
      this.gn = false;
      this.a_recovered2 = null;
      this.uw = 1;
      MvHooks.chat = this;
   }

   @Override
   protected void ah() {
      if (MvHooks.chat == this) {
         MvHooks.chat = null;
      }
   }

   public int bh() {
      return this.uw;
   }

   private static ChatFeature.Data a(MinecraftClient client2, DrawContext context) {
      float amount = (float)client2.options.getChatScale().getValue().doubleValue();
      int value = MathHelper.ceil(ChatHud.getWidth(client2.options.getChatWidth().getValue()) / Math.max(0.01F, amount));
      int value2 = MathHelper.floor((context.getScaledWindowHeight() - 40) / Math.max(0.01F, amount));
      int value3 = (int)(9.0 * (client2.options.getChatLineSpacing().getValue() + 1.0));
      return new ChatFeature.Data(amount, value, value2, value3, client2.inGameHud.getChatHud().getVisibleLineCount());
   }

   private static float a(int value4, Visible visible) {
      double amount2 = MathHelper.clamp((1.0 - (value4 - visible.addedTime()) / 200.0) * 10.0, 0.0, 1.0);
      return (float)(amount2 * amount2);
   }

   private static float a(float amount3, long time, long time2) {
      if (amount3 == 0.0F) {
         return 0.0F;
      }

      float amount4 = (float)(time2 - time) / 1.0E9F / 0.15999998F;
      if (amount4 >= 1.0F) {
         return 0.0F;
      }

      float amount5 = 1.0F - amount4;
      return amount3 * amount5 * amount5 * amount5;
   }

   @Override
   public void before(DrawContext context2, List items, int value5, int value6, boolean enabled) {
      this.gn = false;
      MinecraftClient instance = MinecraftClient.getInstance();
      long timestamp = System.nanoTime();
      float amount6 = this.cx == 0L ? 0.0F : Math.min(0.1F, (float)(timestamp - this.cx) / 1.0E9F);
      this.cx = timestamp;
      if (!items.isEmpty() && instance.options.getChatVisibility().getValue() != ChatVisibility.HIDDEN) {
         RenderBudget.a(RenderBudget.b("ui.chat"), ProfilingStage.GUI_EXTRACT);

         try {
            ChatFeature.Data data = a(instance, context2);
            if (data.scale < 0.01F) {
               return;
            }

            this.a(items, value5, enabled, data, timestamp);
            this.sv = a(this.ss, this.cy, timestamp);
            this.hh = a(this.qa, this.cv, timestamp);
            int value7 = Math.min(items.size() - value5, data.perPage);
            int value8 = 0;
            float amount7 = 0.0F;
            float amount8 = 0.0F;

            for (int index = 0; index < value7; index++) {
               float amount9 = enabled ? 1.0F : a(value6, (Visible)items.get(index + value5));
               if (amount9 <= 1.0E-5F) {
                  break;
               }

               if (index == 0) {
                  amount7 = amount9;
               }

               amount8 = amount9;
               value8 = index + 1;
            }

            if (value8 == 0) {
               this.aa = this.ue = Float.NaN;
               return;
            }

            float scale2 = data.scale;
            float line2 = data.line;
            float bottom2 = data.bottom;
            float amount10 = bottom2 + (instance.getMessageHandler().getUnprocessedMessageCount() > 0L ? 9.0F : 0.0F);
            float amount11 = 1.0F - (float)Math.exp(-amount6 * 22.0F);
            float amount12 = bottom2 - value8 * line2 + (1.0F - amount8) * line2 - 1.5F;
            this.aa = Float.isNaN(this.aa) ? amount12 : this.aa + (amount12 - this.aa) * amount11;
            int value9 = 0;

            for (int index2 = 0; index2 < value8; index2++) {
               value9 = Math.max(value9, this.a(instance, (Visible)items.get(index2 + value5)));
            }

            float amount13 = MathHelper.clamp(value9 + 7.0F, 90.0F, data.width + 8.0F);
            this.ue = Float.isNaN(this.ue) ? amount13 : this.ue + (amount13 - this.ue) * amount11;
            float amount14 = this.aa * scale2;
            float amount15 = amount10 * scale2;
            float amount16 = (4.0F + this.ue) * scale2;
            if (!(amount15 - amount14 < 0.5F)) {
               float amount17 = (float)Math.min(1.0, instance.options.getTextBackgroundOpacity().getValue() * 2.0);
               float amount18 = enabled ? 1.0F : amount7;
               Canvas canvas2 = new Canvas(context2);
               float amount19 = canvas2.d(1.0F);
               float amount20 = amount15 - amount14;
               ChatFeature.Mode mode = (ChatFeature.Mode)this.bf.a();
               if (mode != ChatFeature.Mode.NONE && amount18 * amount17 > 0.01F) {
                  canvas2.b(
                     0.0F, amount14, amount16, amount20, Math.min(amount20 / 2.0F, 12.0F * amount19), mode == ChatFeature.Mode.SMOKE ? GlassStyle.c : GlassStyle.b, amount18 * amount17, 144
                  );
               }

               a(canvas2, amount14, amount20, amount18);
               context2.enableScissor(0, (int)Math.floor(amount14), (int)Math.ceil(amount16) + 1, (int)Math.ceil(amount15));
               this.gn = true;
               this.q = items;
               this.a_recovered3 = data;
               this.mi = value5;
               this.ot = value6;
               this.ee = enabled;
               this.g_recovered1 = value7;
               this.a(canvas2, items, value5, value6, enabled, value8, data, timestamp, amount18, amount16);
               if (enabled) {
                  this.a(canvas2, items.size(), value7, value5, data, amount16);
               }

               this.ca++;
               return;
            }
         } finally {
            RenderBudget.ht();
         }
      } else {
         this.a_recovered1 = items.isEmpty() ? null : (Visible)items.getFirst();
         this.fp = true;
         this.la = value5;
         this.sv = this.hh = 0.0F;
         this.aa = this.ue = Float.NaN;
      }
   }

   private void a(List items2, int value10, boolean enabled2, ChatFeature.Data data2, long time3) {
      Visible visible2 = (Visible)items2.getFirst();
      int value11 = 0;
      if (this.fp && this.a_recovered1 == null) {
         value11 = Math.min(items2.size(), 64);
      } else if (this.a_recovered1 != null && visible2 != this.a_recovered1) {
         int value12 = 1;

         for (int index3 = Math.min(items2.size(), 64); value12 < index3; value12++) {
            if (items2.get(value12) == this.a_recovered1) {
               value11 = value12;
               break;
            }
         }
      }

      this.fp = true;
      this.a_recovered1 = visible2;
      int value13 = value10 - this.la;
      this.la = value10;
      if (value11 > 0) {
         for (int index4 = 0; index4 < value11; index4++) {
            this.r.put((Visible)items2.get(index4), time3);
         }

         boolean enabled3 = this.a_method266(items2, 0);
         if (enabled3 && (Boolean)this.ab.a()) {
            this.ac_recovered2++;
            if (ClientRuntime.a_method249().c("hud.island")) {
               IslandFeature.t(a_method265(items2, 0));
            } else {
               UiFeedback.a(UiFeedback.State.DROP);
            }
         }

         this.a(time3, enabled3);
         if (value10 > 0) {
            this.fd = true;
         }
      } else if (this.bj_recovered1) {
         this.a(time3, this.a_method266(items2, 0));
      }

      this.bj_recovered1 = false;
      if (value10 == 0) {
         this.fd = false;
      }

      if ((Boolean)this.b.a()) {
         float amount21 = (float)data2.perPage * data2.line;
         if (value11 > 0 && value10 == 0 && value13 == 0) {
            this.ss = Math.min(amount21, a(this.ss, this.cy, time3) + value11 * data2.line);
            this.cy = time3;
         }

         if (enabled2 && value13 != 0 && (value11 <= 0 || value13 != value11)) {
            this.qa = MathHelper.clamp(a(this.qa, this.cv, time3) - value13 * data2.line, -amount21, amount21);
            this.cv = time3;
         }
      } else {
         this.ss = this.qa = 0.0F;
      }

      if (!this.r.isEmpty()) {
         this.r.values().removeIf(result2 -> time3 - result2 > 1000000000L);
      }
   }

   private void a(long time4, boolean enabled4) {
      this.ao = time4;
      this.bd = enabled4 && (Boolean)this.ab.a();
   }

   private int a(MinecraftClient client3, Visible visible3) {
      Integer result3 = (Integer)this.ac_recovered1.get(visible3);
      if (result3 == null) {
         result3 = client3.textRenderer.getWidth(visible3.content())
            + (visible3.indicator() != null && visible3.indicator().icon() != null ? visible3.indicator().icon().width + 6 : 0);
         this.ac_recovered1.put(visible3, result3);
      }

      return result3;
   }

   private void a(Canvas canvas3, List items3, int value14, int value15, boolean enabled5, int value16, ChatFeature.Data data3, long time5, float amount22, float amount23) {
      float scale3 = data3.scale;
      float line3 = data3.line;
      float amount24 = this.sv + this.hh;
      float amount25 = canvas3.d(1.0F);
      float amount26 = 1.0F - (float)(time5 - this.ao) / 1.0E9F / 0.9F;
      boolean enabled6 = (Boolean)this.ab.a();
      int value17 = 0;

      while (value17 + 1 < items3.size() && !((Visible)items3.get(value17 + 1)).endOfEntry()) {
         value17++;
      }

      for (int index5 = 0; index5 < value16; index5++) {
         int value18 = index5 + value14;
         Visible visible4 = (Visible)items3.get(value18);
         float amount27 = this.alpha(visible4, enabled5 ? 1.0F : a(value15, visible4));
         if (!(amount27 <= 1.0E-5F)) {
            float amount28 = (data3.bottom - (index5 + 1) * line3 + amount24) * scale3;
            float amount29 = line3 * scale3;
            int value19 = 0;
            if (enabled6 && this.a_method266(items3, value18)) {
               value19 = -14249;
            } else if (visible4.indicator() != null && visible4.indicator().indicatorColor() == 16733525) {
               value19 = -38022;
            } else if (visible4.indicator() != null && visible4.indicator().indicatorColor() == 6316128) {
               value19 = -7695453;
            }

            if (value19 == -14249) {
               canvas3.a(0.0F, amount28, amount23 * 0.8F, amount29, Canvas.a(-14249, amount27 * amount22 * 0.3F), Canvas.a(-14249, 0.0F));
            }

            if (value19 != 0) {
               canvas3.a(
                  0.0F,
                  amount28 + 0.5F * amount25,
                  3.0F * amount25,
                  amount29 - 1.0F * amount25,
                  1.5F * amount25,
                  Canvas.a(value19, amount27 * amount22),
                  Canvas.a(value19, amount27 * amount22 * 0.8F),
                  0,
                  false
               );
            }

            if (amount26 > 0.0F && value18 <= value17) {
               int value20 = this.bd ? -14249 : ThemeColors.ws;
               float amount30 = amount26 * amount26;
               canvas3.a(0.0F, amount28, amount23 * 0.5F, amount29, Canvas.a(value20, amount30 * 0.2F), Canvas.a(value20, 0.0F));
               canvas3.a(
                  0.0F, amount28 + 0.5F * amount25, 3.0F * amount25, amount29 - 1.0F * amount25, 1.5F * amount25, Canvas.a(value20, amount30), Canvas.a(value20, amount30 * 0.85F), 0, false
               );
            }
         }
      }
   }

   @Override
   public int history() {
      return Math.round((Float)this.am.a());
   }

   private static String a_method265(List items4, int value21) {
      int value22 = value21;

      while (value22 > 0 && !((Visible)items4.get(value22)).endOfEntry()) {
         value22--;
      }

      int value23 = value22;

      while (value23 + 1 < items4.size() && !((Visible)items4.get(value23 + 1)).endOfEntry()) {
         value23++;
      }

      StringBuilder stringBuilder = new StringBuilder();

      for (int index6 = value23; index6 >= value22; index6--) {
         if (!stringBuilder.isEmpty()) {
            stringBuilder.append(' ');
         }

         ((Visible)items4.get(index6)).content().accept((value24, style2, value25) -> {
            stringBuilder.appendCodePoint(value25);
            return true;
         });
      }

      return stringBuilder.toString();
   }

   @Override
   public float alpha(Visible visible5, float amount31) {
      Long result4 = (Long)this.r.get(visible5);
      if (result4 != null && (Boolean)this.b.a()) {
         float amount32 = (float)(System.nanoTime() - result4) / 1.0E9F / 0.15999998F;
         return amount32 >= 1.0F ? amount31 : amount31 * amount32 * amount32 * (3.0F - 2.0F * amount32);
      } else {
         return amount31;
      }
   }

   private static void a(Canvas canvas4, float amount33, float amount34, float amount35) {
      float amount36 = canvas4.d(1.0F);
      if (!(amount34 < 10.0F * amount36)) {
         canvas4.a(
            -7.0F * amount36,
            amount33 + 5.0F * amount36,
            13.0F * amount36,
            amount34 - 10.0F * amount36,
            6.5F * amount36,
            Canvas.a(ThemeColors.nh, amount35 * 0.059999995F),
            Canvas.a(ThemeColors.nh, amount35 * 0.21999998F),
            0,
            false
         );
         canvas4.a(0.0F, amount33 + 4.0F * amount36, 2.0F * amount36, amount34 - 8.0F * amount36, 1.0F * amount36, Canvas.a(ThemeColors.nh, amount35 * 0.3F), Canvas.a(ThemeColors.ws, amount35), 0, false);
      }
   }

   static Pattern a(String text2) {
      return Pattern.compile("(?<![\\p{L}\\p{N}_])" + Pattern.quote(text2) + "(?![\\p{L}\\p{N}_])", 66);
   }

   @Override
   public int inputInset() {
      return 7;
   }

   static boolean a(Pattern pattern, String text3) {
      String text4 = text3.strip();
      Matcher matcher2 = pattern.matcher(text4);

      while (matcher2.find()) {
         if (matcher2.start() != 0 && !a(text4, matcher2.end())) {
            return true;
         }
      }

      return false;
   }

   private void b(DrawContext context3) {
      List items5 = this.q;
      ChatFeature.Data a_recovered32 = this.a_recovered3;
      float amount37 = this.sv + this.hh;
      if (items5 != null && a_recovered32 != null && !(Math.abs(amount37) < 0.25F)) {
         MinecraftClient instance2 = MinecraftClient.getInstance();
         int line4 = a_recovered32.line;
         int value26;
         int value27;
         if (amount37 > 0.0F) {
            value26 = this.g_recovered1;
            value27 = this.g_recovered1 + (int)Math.ceil(amount37 / line4);
         } else {
            value26 = -((int)Math.ceil(-amount37 / line4));
            value27 = 0;
         }

         double value28 = instance2.options.getChatLineSpacing().getValue();
         int value29 = (int)Math.round(8.0 * (value28 + 1.0) - 4.0 * value28);
         float amount38 = (float)(instance2.options.getChatOpacity().getValue() * 0.8999999999999999 + 0.10000000000000002);
         context3.getMatrices().pushMatrix();

         try {
            context3.getMatrices().scale(a_recovered32.scale, a_recovered32.scale);
            context3.getMatrices().translate(4.0F, amount37);

            for (int index7 = value26; index7 < value27; index7++) {
               int value30 = index7 + this.mi;
               if (value30 >= 0 && value30 < items5.size()) {
                  Visible visible6 = (Visible)items5.get(value30);
                  float amount39 = this.ee ? 1.0F : a(this.ot, visible6);
                  if (!(amount39 <= 1.0E-5F)) {
                     context3.drawText(instance2.textRenderer, visible6.content(), 0, a_recovered32.bottom - index7 * line4 - value29, ColorHelper.getWhite(amount39 * amount38), true);
                  }
               }
            }
         } finally {
            context3.getMatrices().popMatrix();
         }
      }
   }

   @Override
   public boolean input(DrawContext context4, int value31, int value32, int value33, int value34) {
      ChatFeature.Mode mode2 = (ChatFeature.Mode)this.bf.a();
      if (mode2 == ChatFeature.Mode.NONE) {
         return false;
      }

      Canvas canvas5 = new Canvas(context4);
      float amount40 = canvas5.d(1.0F);
      float amount41 = context4.getScaledWindowHeight() - value32 + 2.0F;
      canvas5.b(value31, value32, value33 - value31, amount41, Math.min(amount41 / 2.0F, 10.0F * amount40), mode2 == ChatFeature.Mode.SMOKE ? GlassStyle.c : GlassStyle.b, 1.0F, 192);
      float amount42 = context4.getScaledWindowHeight() - value32;
      canvas5.a(value31 + 1.0F * amount40, value32 + 2.0F * amount40, (value33 - value31) * 0.35F, amount42 - 4.0F * amount40, Canvas.a(ThemeColors.nh, 0.15999998F), Canvas.a(ThemeColors.nh, 0.0F));
      canvas5.a(value31 + 1.5F * amount40, value32 + 3.0F * amount40, 2.0F * amount40, amount42 - 6.0F * amount40, 1.0F * amount40, Canvas.a(ThemeColors.ws, 0.9F), Canvas.a(ThemeColors.nh, 0.6F), 0, false);
      return true;
   }

   @Override
   public void after(DrawContext context5) {
      if (this.gn) {
         try {
            this.b(context5);
         } finally {
            context5.disableScissor();
            this.gn = false;
            this.q = null;
         }
      }
   }

   private boolean a_method266(List items6, int value35) {
      Visible visible7 = (Visible)items6.get(value35);
      Pattern pattern2 = this.a();
      if (pattern2 == null) {
         return false;
      }

      Boolean result5 = (Boolean)this.i.get(visible7);
      if (result5 != null) {
         return result5;
      }

      int value36 = value35;

      while (value36 > 0 && !((Visible)items6.get(value36)).endOfEntry()) {
         value36--;
      }

      int value37 = value36;

      while (value37 + 1 < items6.size() && !((Visible)items6.get(value37 + 1)).endOfEntry()) {
         value37++;
      }

      StringBuilder stringBuilder2 = new StringBuilder();

      for (int index8 = value37; index8 >= value36; index8--) {
         ((Visible)items6.get(index8)).content().accept((value38, style3, value39) -> {
            stringBuilder2.appendCodePoint(value39);
            return true;
         });
         stringBuilder2.append(' ');
      }

      boolean enabled7 = a(pattern2, stringBuilder2.toString());

      for (int index9 = value36; index9 <= value37; index9++) {
         this.i.put((Visible)items6.get(index9), enabled7);
      }

      return enabled7;
   }

   @Override
   public boolean tag(DrawContext context6, int value40, int value41, int value42, int value43, int value44) {
      return true;
   }

   @Override
   public float offset() {
      return this.sv + this.hh;
   }

   private static boolean a(String text5, int value45) {
      int value46 = value45;

      while (value46 < text5.length() && (text5.charAt(value46) == ' ' || text5.charAt(value46) == ']' || text5.charAt(value46) == ')')) {
         value46++;
      }

      if (value46 >= text5.length()) {
         return false;
      }

      char result6 = text5.charAt(value46);
      return result6 == '>'
         || result6 == ':'
         || result6 == 187
         || result6 == 8250
         || result6 == 8594
         || result6 == '|'
         || result6 == 8658
         || result6 == '-' && value46 + 1 < text5.length() && text5.charAt(value46 + 1) == '>';
   }

   private @Nullable Pattern a() {
      String username = MinecraftClient.getInstance().getSession().getUsername();
      if (username != null && !username.isBlank()) {
         if (!username.equals(this.dj) || this.g_recovered2 == null) {
            this.dj = username;
            this.g_recovered2 = a(username);
            this.i.clear();
         }

         return this.g_recovered2;
      } else {
         return null;
      }
   }

   private void a(Canvas canvas6, int value47, int value48, int value49, ChatFeature.Data data4, float amount43) {
      if (value47 > value48 && value48 > 0) {
         float scale4 = data4.scale;
         float line5 = data4.line;
         float amount44 = canvas6.d(1.0F);
         float amount45 = MathHelper.clamp(value49 + this.hh / line5, 0.0F, value47 - value48);
         float amount46 = value47 * line5;
         float amount47 = value48 * line5;
         float amount48 = Math.max(6.0F, amount47 * amount47 / amount46);
         float amount49 = amount45 * amount47 / value47;
         float amount50 = (data4.bottom - amount49) * scale4;
         float amount51 = amount50 - amount48 * scale4;
         float amount52 = amount43 - 6.0F * amount44;
         int value50 = this.fd ? -14249 : ThemeColors.nh;
         canvas6.a(amount52, amount51, 3.0F * amount44, amount50 - amount51, 1.5F * amount44, Canvas.a(value50, 0.95F), Canvas.a(value50, 0.55F), 0, false);
      }
   }

   @Override
   public boolean fill(DrawContext context7, int value51, int value52, int value53, int value54, int value55) {
      return true;
   }

   @Override
   public Text incoming(Text text6, List items7, List items8) {
      if (!(Boolean)this.t.a()) {
         this.a_recovered2 = null;
         this.uw = 1;
         return text6;
      }

      String string = text6.getString();
      if (this.a_recovered2 != null
         && !items7.isEmpty()
         && ((ChatHudLine)items7.getFirst()).content() == this.a_recovered2
         && string.equals(this.bj_recovered2)
         && !items8.isEmpty()) {
         items7.removeFirst();
         items8.removeFirst();

         while (!items8.isEmpty() && !((Visible)items8.getFirst()).endOfEntry()) {
            items8.removeFirst();
         }

         this.uw++;
         this.bj_recovered1 = true;
      } else {
         this.uw = 1;
      }

      this.bj_recovered2 = string;
      Text text7 = this.uw > 1 ? text6.copy().append(Text.literal(" ×" + this.uw).withColor(9101301)) : text6;
      this.a_recovered2 = text7;
      return text7;
   }

   public enum Mode {
      GLASS,
      SMOKE,
      NONE;
   }

   private record Data(float scale, int width, int bottom, int line, int perPage) {
   }
}
