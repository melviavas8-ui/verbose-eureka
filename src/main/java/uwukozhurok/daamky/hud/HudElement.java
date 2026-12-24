package uwukozhurok.daamky.hud;

import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.scores.DisplaySlot;
import org.jspecify.annotations.Nullable;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.font.FontFace;
import uwukozhurok.daamky.font.FontStyle;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.ui.layout.ThemeColors;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.loader.QjangleHooks;

public final class HudElement {
   private float la;
   private static final float bg = 6.0F;
   private float rv;
   private final HudElement.Mode a;
   private final List<float[]> bb;
   private boolean cz;
   private float ns;
   private float[] aj = new float[4];
   private final Consumer<String> j_recovered1;
   private static final FontStyle bo = FontStyle.a(FontFace.GOLOS_500, 11.5F);
   private VanillaHudLayout.@Nullable Entry c;
   private VanillaHudLayout.@Nullable Entry i;
   private float ro;
   private Consumer<String> k;
   private boolean d;
   private boolean dr;
   private VanillaHudLayout.@Nullable Entry j_recovered2;

   private static int aj() {
      return Minecraft.getInstance().gui.getBossOverlay().events.size();
   }

   public boolean eb() {
      return this.i != null;
   }

   public static String a_method239(VanillaHudLayout.Entry entry) {
      return Translations.y(entry.dn ? "qjangle.hudpart." + entry.bf : "qjangle.feature." + entry.bf);
   }

   public static List<VanillaHudLayout.Entry> c() {
      ArrayList items = new ArrayList();

      for (VanillaHudLayout.Entry entry2 : VanillaHudLayout.a()) {
         // Editing must never enable a gameplay feature just to make its position editable.
         if (VanillaHudLayout.editing() || entry2.b() &&
             (ClientRuntime.a_method249().b(entry2.bf) == null || ClientRuntime.a_method249().c(entry2.bf)) &&
             (!entry2.dn || h(entry2.bf))) {
            items.add(entry2);
         }
      }

      return items;
   }

   public HudElement a(Consumer<String> consumer) {
      this.k = consumer;
      return this;
   }

   private static boolean h(String text2) {
      Minecraft instance = Minecraft.getInstance();

      return switch (text2) {
         case "game.scoreboard" -> instance.level != null && instance.level.getScoreboard().getDisplayObjective(DisplaySlot.SIDEBAR) != null;
         case "game.bossbar" -> aj() > 0;
         default -> instance.player != null;
      };
   }

   public boolean a(double amount, double amount2, int value) {
      if (this.i == null) {
         return false;
      }

      if (!this.d && Math.abs(amount - this.rv) < 3.0 && Math.abs(amount2 - this.ro) < 3.0) {
         return true;
      }

      this.d = true;
      this.a(this.i, (float)amount - this.rv, (float)amount2 - this.ro, (value & 4) == 0);
      return true;
   }

   private static boolean a_method240(VanillaHudLayout.Entry entry3) {
      return entry3.dn ? !h(entry3.bf) : !entry3.b() ||
         !ClientRuntime.a_method249().c(entry3.bf) || VanillaHudLayout.a(entry3.bf, 400000000L) == null;
   }

   public static float[] a_method241(VanillaHudLayout.Entry entry4) {
      Minecraft instance2 = Minecraft.getInstance();
      float scaledWidth = instance2.getWindow().getGuiScaledWidth();
      float scaledHeight = instance2.getWindow().getGuiScaledHeight();
      float amount3 = Canvas.j();
      float amount4 = entry4.l(amount3);
      float[] values = VanillaHudLayout.a(entry4.bf, 400000000L);
      if (values != null && !a_method240(entry4)) {
         return new float[]{values[0], values[1], values[2], values[3]};
      }

      float[] values2 = entry4.c(scaledWidth, scaledHeight, amount3);
      float amount5 = entry4.nu * amount4;
      float amount6 = entry4.od * amount4;
      if (entry4.bf.equals("game.bossbar")) {
         amount6 = Math.max(1, aj()) * 19.0F - 2.0F;
      }

      float amount7 = entry4.aj() * amount4;
      float amount8 = entry4.bl() * amount4;
      if (entry4.bf.equals("game.bossbar") && !entry4.dc()) {
         amount8 = QjangleHooks.bossOffset;
      }

      return new float[]{VanillaHudLayout.o(values2[0] + amount7, amount5, scaledWidth), VanillaHudLayout.o(values2[1] + amount8, amount6, scaledHeight), amount5, amount6};
   }

   /** Lay out only untouched, inactive placeholders around real or explicitly positioned HUDs.
    *  No config is written until the player actually drags an element. */
   private static Map<VanillaHudLayout.Entry, float[]> previewBounds(List<VanillaHudLayout.Entry> entries) {
      Map<VanillaHudLayout.Entry, float[]> result = new LinkedHashMap<>();
      List<float[]> occupied = new ArrayList<>();
      boolean edit = VanillaHudLayout.editing();
      for (VanillaHudLayout.Entry entry : entries) {
         float[] box = a_method241(entry);
         result.put(entry, box);
         if (!edit || !a_method240(entry) || entry.dc() || entry.a_recovered1 != VanillaHudLayout.Mode.FREE) occupied.add(box);
      }
      if (!edit) return result;
      Minecraft mc = Minecraft.getInstance();
      float w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
      float gap = Math.max(3F, 5F * Canvas.j());
      for (VanillaHudLayout.Entry entry : entries) {
         if (!a_method240(entry) || entry.dc() || entry.a_recovered1 != VanillaHudLayout.Mode.FREE) continue;
         float[] box = result.get(entry);
         if (overlaps(box, occupied, gap)) {
            float[] best = null;
            float bestDistance = Float.MAX_VALUE;
            // Bounded search among positions adjacent to already occupied rectangles.
            List<Float> xs = new ArrayList<>(), ys = new ArrayList<>();
            xs.add(box[0]); xs.add(0F); xs.add(Math.max(0F, w - box[2]));
            ys.add(box[1]); ys.add(0F); ys.add(Math.max(0F, h - box[3]));
            for (float[] other : occupied) {
               xs.add(VanillaHudLayout.o(other[0] - box[2] - gap, box[2], w));
               xs.add(VanillaHudLayout.o(other[0] + other[2] + gap, box[2], w));
               ys.add(VanillaHudLayout.o(other[1] - box[3] - gap, box[3], h));
               ys.add(VanillaHudLayout.o(other[1] + other[3] + gap, box[3], h));
            }
            float[] candidate = {0F, 0F, box[2], box[3]};
            for (float x : xs) for (float y : ys) {
               float dx = x - box[0], dy = y - box[1];
               float distance = dx * dx + dy * dy;
               if (distance >= bestDistance) continue;
               candidate[0] = x; candidate[1] = y;
               if (!overlaps(candidate, occupied, gap)) {
                  best = candidate.clone();
                  bestDistance = distance;
               }
            }
            if (best != null) { box = best; result.put(entry, box); }
         }
         occupied.add(box);
      }
      return result;
   }

   private static boolean overlaps(float[] box, List<float[]> occupied, float gap) {
      for (float[] other : occupied) {
         if (box[0] < other[0] + other[2] + gap && box[0] + box[2] + gap > other[0]
             && box[1] < other[1] + other[3] + gap && box[1] + box[3] + gap > other[1]) return true;
      }
      return false;
   }

   public void a(GuiGraphics context, int value2, int value3) {
      Canvas canvas2 = new Canvas(context);
      float amount9 = canvas2.d(1.0F);
      Map<VanillaHudLayout.Entry, float[]> preview = previewBounds(c());
      this.j_recovered2 = this.i != null ? this.i : pick(value2, value3, preview);

      for (Map.Entry<VanillaHudLayout.Entry, float[]> item : preview.entrySet()) {
         VanillaHudLayout.Entry entry5 = item.getKey();
         float[] values3 = item.getValue();
         boolean enabled2 = entry5 == this.j_recovered2;
         boolean placeholder = a_method240(entry5);
         boolean enabled3 = this.a == HudElement.Mode.EDITOR || placeholder || enabled2 || this.i != null;
         if (enabled3) {
            if (placeholder) {
               canvas2.a(values3[0], values3[1], values3[2], values3[3], Math.min(values3[3] / 2.0F, 10.0F * amount9), GlassStyle.b, 0.55F);
               String text3 = a_method239(entry5);
               canvas2.a(bo, text3, values3[0] + (values3[2] - canvas2.b(bo, text3)) / 2.0F, canvas2.a(bo, values3[1] + values3[3] / 2.0F), -1275857415);
            }

            int value4 = enabled2 ? ThemeColors.nh : (entry5 == this.c ? ThemeColors.w(179) : ThemeColors.w(this.a == HudElement.Mode.EDITOR ? 89 : 51));
            if (enabled2) {
               canvas2.a(
                  values3[0] - 3.0F * amount9, values3[1] - 3.0F * amount9, values3[2] + 6.0F * amount9, values3[3] + 6.0F * amount9, 8.0F * amount9, ThemeColors.w(20), ThemeColors.w(10), 0, false
               );
            }

            canvas2.a(values3[0] - 3.0F * amount9, values3[1] - 3.0F * amount9, values3[2] + 6.0F * amount9, values3[3] + 6.0F * amount9, 8.0F * amount9, (enabled2 ? 1.8F : 1.1F) * amount9, value4);
            if (enabled2 || entry5 == this.c && this.a == HudElement.Mode.EDITOR) {
               this.a(canvas2, entry5, values3, amount9);
            }
         }
      }

      for (float[] values4 : this.bb) {
         canvas2.a(
            values4[0],
            values4[1],
            Math.max(values4[2] - values4[0], canvas2.d(1.2F)),
            Math.max(values4[3] - values4[1], canvas2.d(1.2F)),
            0.0F,
            ThemeColors.w(217),
            ThemeColors.w(217),
            0,
            false
         );
      }
   }

   private void a(Canvas canvas3, VanillaHudLayout.Entry entry6, float[] values5, float amount10) {
      String text4 = a_method239(entry6) + (this.a == HudElement.Mode.CHAT && !entry6.dn ? "  ·  " + Translations.y("qjangle.hudedit.right_click") : "");
      float amount11 = canvas3.b(bo, text4);
      float amount12 = amount11 + 16.0F * amount10;
      float amount13 = 18.0F * amount10;
      float amount14 = Math.max(2.0F * amount10, Math.min(canvas3.r() - amount12 - 2.0F * amount10, values5[0] + values5[2] / 2.0F - amount12 / 2.0F));
      float amount15 = values5[1] > amount13 + 10.0F * amount10 ? values5[1] - amount13 - 8.0F * amount10 : values5[1] + values5[3] + 8.0F * amount10;
      canvas3.a(amount14, amount15, amount12, amount13, amount13 / 2.0F, ThemeColors.w(230), ThemeColors.c(230), 40, true);
      canvas3.a(bo, text4, amount14 + 8.0F * amount10, canvas3.a(bo, amount15 + amount13 / 2.0F), ThemeColors.uy);
   }

   public boolean a(double amount16, double amount17, int value5, int value6) {
      Map<VanillaHudLayout.Entry, float[]> preview = previewBounds(c());
      VanillaHudLayout.Entry entry7 = pick(amount16, amount17, preview);
      if (entry7 == null) {
         if (this.a == HudElement.Mode.EDITOR) {
            this.c = null;
         }

         return false;
      } else if (value5 == 1) {
         if (entry7.dn) {
            return false;
         }

         this.j_recovered1.accept(entry7.bf);
         return true;
      } else {
         if (value5 != 0) {
            return false;
         }

         this.i = this.c = entry7;
         float[] natural = a_method241(entry7);
         this.aj = preview.get(entry7);
         this.rv = (float)amount16;
         this.ro = (float)amount17;
         this.d = false;
         float scale = entry7.l(Canvas.j());
         this.ns = entry7.aj() + (this.aj[0] - natural[0]) / scale;
         this.la = (entry7.bf.equals("game.bossbar") && !entry7.dc() ? QjangleHooks.bossOffset / scale : entry7.bl())
            + (this.aj[1] - natural[1]) / scale;
         this.cz = this.dr = false;
         UiFeedback.a(UiFeedback.State.PRESS);
         return true;
      }
   }

   private static boolean c(float[] values6, double amount18, double amount19) {
      float amount20 = 2.0F;
      return amount18 >= values6[0] - amount20 && amount18 <= values6[0] + values6[2] + amount20 && amount19 >= values6[1] - amount20 && amount19 <= values6[1] + values6[3] + amount20;
   }

   public boolean da() {
      if (this.i == null) {
         return false;
      }

      VanillaHudLayout.Entry entry8 = this.i;
      this.i = null;
      if (!this.d && this.a == HudElement.Mode.CHAT) {
         this.k.accept(entry8.bf);
      }

      this.bb.clear();
      return true;
   }

   public void cancelDrag() {
      this.i = null;
      this.c = null;
      this.j_recovered2 = null;
      this.bb.clear();
      this.d = false;
   }

   private static float @Nullable [] a(float amount21, float amount22, List<float[]> items2, float amount23) {
      float amount24 = amount23;
      float amount25 = 0.0F;
      float amount26 = 0.0F;
      boolean enabled4 = false;

      for (float[] values7 : items2) {
         float amount27 = values7[0];
         int value7 = (int)values7[1];
         float[] values8 = value7 == 0
            ? new float[]{amount27}
            : (value7 == 2 ? new float[]{amount27 - amount22} : (value7 == 1 ? new float[]{amount27 - amount22 / 2.0F} : new float[]{amount27, amount27 - amount22, amount27 - amount22 / 2.0F}));

         for (float amount28 : values8) {
            float amount29 = Math.abs(amount28 - amount21);
            if (amount29 < amount24) {
               amount24 = amount29;
               amount25 = amount28;
               amount26 = amount27;
               enabled4 = true;
            }
         }
      }

      return enabled4 ? new float[]{amount25, amount26} : null;
   }

   public HudElement(HudElement.Mode mode, Consumer<String> consumer2) {
      this.bb = new ArrayList();
      this.k = text5 -> {};
      this.a = mode;
      this.j_recovered1 = consumer2;
   }

   private void a(VanillaHudLayout.Entry entry9, float amount30, float amount31, boolean enabled5) {
      Minecraft instance3 = Minecraft.getInstance();
      float scaledWidth2 = instance3.getWindow().getGuiScaledWidth();
      float scaledHeight2 = instance3.getWindow().getGuiScaledHeight();
      float amount32 = Canvas.j();
      float amount33 = entry9.l(amount32);
      float amount34 = this.aj[2];
      float amount35 = this.aj[3];
      float amount36 = VanillaHudLayout.o(this.aj[0] + (entry9.a_recovered1 == VanillaHudLayout.Mode.Y ? 0.0F : amount30), amount34, scaledWidth2);
      float amount37 = VanillaHudLayout.o(this.aj[1] + (entry9.a_recovered1 == VanillaHudLayout.Mode.X ? 0.0F : amount31), amount35, scaledHeight2);
      this.bb.clear();
      boolean enabled6 = false;
      boolean enabled7 = false;
      if (enabled5) {
         float amount38 = 6.0F * amount32;
         ArrayList items3 = new ArrayList();
         ArrayList items4 = new ArrayList();
         items3.add(new float[]{scaledWidth2 / 2.0F, 1.0F});
         items4.add(new float[]{scaledHeight2 / 2.0F, 1.0F});

         for (float amount39 : new float[]{8.0F * amount32, 16.0F * amount32}) {
            items3.add(new float[]{amount39, 0.0F});
            items3.add(new float[]{scaledWidth2 - amount39, 2.0F});
            items4.add(new float[]{amount39, 0.0F});
            items4.add(new float[]{scaledHeight2 - amount39, 2.0F});
         }

         for (Map.Entry<VanillaHudLayout.Entry, float[]> item : previewBounds(c()).entrySet()) {
            VanillaHudLayout.Entry entry10 = item.getKey();
            if (entry10 != entry9) {
               float[] values9 = item.getValue();
               items3.add(new float[]{values9[0], -1.0F});
               items3.add(new float[]{values9[0] + values9[2], -1.0F});
               items3.add(new float[]{values9[0] + values9[2] / 2.0F, -1.0F});
               items4.add(new float[]{values9[1], -1.0F});
               items4.add(new float[]{values9[1] + values9[3], -1.0F});
               items4.add(new float[]{values9[1] + values9[3] / 2.0F, -1.0F});
            }
         }

         if (entry9.a_recovered1 != VanillaHudLayout.Mode.Y) {
            float[] values10 = a(amount36, amount34, items3, amount38);
            if (values10 != null) {
               amount36 = values10[0];
               enabled6 = true;
               this.bb.add(new float[]{values10[1], 0.0F, values10[1], scaledHeight2});
            }
         }

         if (entry9.a_recovered1 != VanillaHudLayout.Mode.X) {
            float[] values11 = a(amount37, amount35, items4, amount38);
            if (values11 != null) {
               amount37 = values11[0];
               enabled7 = true;
               this.bb.add(new float[]{0.0F, values11[1], scaledWidth2, values11[1]});
            }
         }
      }

      if (enabled6 && !this.cz || enabled7 && !this.dr) {
         UiFeedback.a(UiFeedback.State.SNAP);
      }

      this.cz = enabled6;
      this.dr = enabled7;
      float amount40 = this.la;
      entry9.a(this.ns + (amount36 - this.aj[0]) / amount33, amount40 + (amount37 - this.aj[1]) / amount33);
   }

   public VanillaHudLayout.@Nullable Entry b() {
      return this.c;
   }

   private static VanillaHudLayout.@Nullable Entry pick(double x, double y, Map<VanillaHudLayout.Entry, float[]> preview) {
      VanillaHudLayout.Entry found = null;
      for (Map.Entry<VanillaHudLayout.Entry, float[]> item : preview.entrySet()) {
         if (c(item.getValue(), x, y)) found = item.getKey();
      }
      return found;
   }

   public enum Mode {
      EDITOR,
      CHAT;
   }
}
