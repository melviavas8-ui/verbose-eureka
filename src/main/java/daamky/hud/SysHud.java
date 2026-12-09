package daamky.hud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import daamky.gui.Modules;
import daamky.gui.Modules.Mod;
import daamky.render.FontAtlas;
import daamky.render.Fonts;
import daamky.render.Gfx;
import daamky.render.MsdfText;
import daamky.render.SdfRect;
import daamky.ua.api.config.ConfigManager;
import daamky.ua.api.module.impl.combat.AuraModule;
import daamky.ua.api.module.impl.movement.Timer;
import daamky.ua.api.module.impl.visual.Hud;
import daamky.ua.manager.Manager;
import daamky.ua.utils.network.Network;
import java.awt.Color;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.scores.PlayerTeam;
import org.joml.Matrix3x2f;
import org.lwjgl.glfw.GLFW;

/**
 * Darklayer HUD (System style): graphite panels, thin borders, one accent colour from the current theme.
 * Port of the 26.3 Sys* elements: Watermark, Coords, Keybinds, Potions, Staff, Timer, Target, Armor, Inventory, Totems.
 * Elements are dragged while the chat is open; positions are stored in system/syshud.daamky.
 */
public final class SysHud {
   private SysHud() {
   }

   private static final int PANEL = rgb(14, 14, 15), BORDER = rgb(34, 34, 38), CHIP = rgb(24, 24, 27), TEXT = rgb(238, 238, 241),
      MUTED = rgb(142, 142, 150), DIM = rgb(96, 96, 104), GOOD = rgb(116, 204, 146), BAD = rgb(226, 104, 104), GOLD = rgb(240, 196, 84);
   private static final float RADIUS = 5.0F;
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final String FILE = "syshud.daamky";

   private static Minecraft mc;
   private static GuiGraphics g;
   private static Matrix3x2f m;
   private static float dt, sw, sh;
   private static long lastNs;
   private static boolean loaded;

   private static int rgb(int r, int gr, int b) {
      return 0xFF000000 | r << 16 | gr << 8 | b;
   }

   private static int fade(int c, float a) {
      int al = Math.round((c >>> 24) * Mth.clamp(a, 0.0F, 1.0F));
      return al << 24 | (c & 0xFFFFFF);
   }

   private static int mix(int a, int b, float t) {
      float u = Mth.clamp(t, 0.0F, 1.0F);
      int r = Math.round(Mth.lerp(u, a >> 16 & 255, b >> 16 & 255));
      int gr = Math.round(Mth.lerp(u, a >> 8 & 255, b >> 8 & 255));
      int bl = Math.round(Mth.lerp(u, a & 255, b & 255));
      return rgb(r, gr, bl);
   }

   private static int accent() {
      try {
         Color c = daamky.ua.api.theme.ThemeManager.current().accent();
         return rgb(c.getRed(), c.getGreen(), c.getBlue());
      } catch (RuntimeException e) {
         return rgb(236, 236, 240);
      }
   }

   private static float approach(float cur, float target, float speed) {
      float next = cur + (target - cur) * (1.0F - (float)Math.exp(-dt * speed));
      return Math.abs(target - next) < 0.01F ? target : next;
   }

   // ---- fonts / primitives ----
   private static final class F {
      final FontAtlas atlas;
      final float size;

      F(String name, float size) {
         FontAtlas a = null;
         for (String p : new String[]{name, "msdf/" + name}) {
            try {
               a = Fonts.get(p);
               if (a != null) {
                  break;
               }
            } catch (Throwable ignored) {
            }
         }

         this.atlas = a != null ? a : Fonts.regular();
         this.size = size;
      }

      float h() {
         return this.atlas.lineHeight * this.size;
      }

      float w(String s) {
         return s == null || s.isEmpty() ? 0.0F : MsdfText.width(this.atlas, s, this.size);
      }

      String clip(String s, float max) {
         if (s == null) {
            return "";
         }

         int n = s.length();
         while (n > 0 && this.w(s.substring(0, n)) > max) {
            n--;
         }

         return s.substring(0, n);
      }
   }

   private static F title, text, small, big;

   private static void fonts() {
      if (title == null) {
         title = new F("newsemibold", 5.6F);
         text = new F("newmedium", 5.2F);
         small = new F("newregular", 4.6F);
         big = new F("newsemibold", 6.2F);
      }
   }

   private static void rect(float x, float y, float w, float h, float r, int c) {
      if ((c >>> 24) > 0 && w > 0.0F && h > 0.0F) {
         SdfRect.fill(m, x, y, w, h, r, c);
      }
   }

   private static void panel(float x, float y, float w, float h, float a) {
      rect(x, y, w, h, RADIUS, fade(PANEL, a));
      if (a > 0.0F) {
         SdfRect.border(m, x, y, w, h, RADIUS, 0.5F, fade(BORDER, a));
      }
   }

   private static void txt(F f, String s, float x, float yTop, float boxH, int c) {
      if (s != null && !s.isEmpty() && (c >>> 24) > 0) {
         MsdfText.draw(m, f.atlas, s, x, yTop + (boxH - f.h()) / 2.0F, f.size, c, MsdfText.baseWeight);
      }
   }

   // ---- element base ----
   private abstract static class El {
      final String id;
      final float dfx;
      final float dfy;
      float fx, fy, x, y, w, h, shown;

      El(String id, float fx, float fy) {
         this.id = id;
         this.dfx = this.fx = fx;
         this.dfy = this.fy = fy;
      }

      abstract boolean on();

      /** Should be visible now (given chat edit mode). */
      abstract boolean want(boolean chat);

      /** Measure (set w/h) and animate. */
      abstract void layout();

      abstract void draw(float a);
   }

   private static final class Seg {
      final boolean logo;
      final List<String[]> parts = new ArrayList<>();

      Seg(boolean logo) {
         this.logo = logo;
      }

      Seg add(String t, boolean bright) {
         this.parts.add(new String[]{t, bright ? "1" : "0"});
         return this;
      }
   }

   private abstract static class Island extends El {
      static final float H = 17.0F, PAD = 8.0F, GAP = 6.0F;
      List<Seg> segs = new ArrayList<>();
      float animW;

      Island(String id, float fx, float fy) {
         super(id, fx, fy);
      }

      abstract void collect(List<Seg> out);

      boolean want(boolean chat) {
         return true;
      }

      void layout() {
         this.segs = new ArrayList<>();
         if (mc.player != null) {
            this.collect(this.segs);
         }

         float need = PAD * 2.0F;
         for (int i = 0; i < this.segs.size(); i++) {
            Seg s = this.segs.get(i);
            if (s.logo) {
               need += 13.0F;
            }

            for (String[] p : s.parts) {
               need += (s.logo ? title : text).w(p[0]);
            }

            if (i < this.segs.size() - 1) {
               need += GAP * 2.0F + 0.5F;
            }
         }

         this.animW = this.animW <= 0.0F ? need : approach(this.animW, need, 14.0F);
         this.w = this.animW;
         this.h = H;
      }

      void draw(float a) {
         panel(this.x, this.y, this.w, H, a);
         float cx = this.x + PAD;
         for (int i = 0; i < this.segs.size(); i++) {
            Seg s = this.segs.get(i);
            if (s.logo) {
               rect(cx, this.y + (H - 8.0F) / 2.0F, 8.0F, 8.0F, 2.5F, fade(accent(), a));
               rect(cx + 2.5F, this.y + (H - 3.0F) / 2.0F, 3.0F, 3.0F, 1.5F, fade(PANEL, a));
               cx += 13.0F;
            }

            for (String[] p : s.parts) {
               F f = s.logo ? title : text;
               txt(f, p[0], cx, this.y, H, fade(p[1].equals("1") ? TEXT : DIM, a));
               cx += f.w(p[0]);
            }

            if (i < this.segs.size() - 1) {
               cx += GAP;
               rect(cx, this.y + (H - 8.0F) / 2.0F, 0.5F, 8.0F, 0.0F, fade(BORDER, a));
               cx += 0.5F + GAP;
            }
         }
      }
   }

   private static final class Row {
      final String key;
      final String left;
      final String right;
      final int dot;
      float alpha;

      Row(String key, String left, String right, int dot) {
         this.key = key;
         this.left = left;
         this.right = right;
         this.dot = dot;
      }
   }

   private abstract static class ListEl extends El {
      static final float HEAD = 17.0F, ROW = 13.0F, PAD = 8.0F;
      Map<String, Row> rows = new LinkedHashMap<>();
      int alive;
      float animW, rowsH;

      ListEl(String id, float fx, float fy) {
         super(id, fx, fy);
      }

      abstract String title();

      abstract void collect(List<Row> out);

      String empty() {
         return "Empty";
      }

      boolean want(boolean chat) {
         return true;
      }

      void layout() {
         List<Row> now = new ArrayList<>();
         if (mc.player != null) {
            this.collect(now);
         }

         Map<String, Row> next = new LinkedHashMap<>();
         for (Row n : now) {
            Row old = this.rows.get(n.key);
            n.alpha = old == null ? 0.0F : old.alpha;
            next.put(n.key, n);
         }

         for (Row old : this.rows.values()) {
            if (!next.containsKey(old.key) && old.alpha > 0.02F) {
               next.put(old.key, old);
            }
         }

         this.alive = now.size();
         for (Row r : next.values()) {
            r.alpha = approach(r.alpha, now.contains(r) ? 1.0F : 0.0F, 14.0F);
         }

         this.rows = next;
         boolean editing = mc.screen instanceof ChatScreen;
         float need = PAD + 8.0F + title.w(this.title()) + 14.0F + small.w(String.valueOf(this.alive)) + 8.0F + PAD;
         for (Row r : this.rows.values()) {
            float chip = r.right == null || r.right.isEmpty() ? 0.0F : small.w(r.right) + 9.0F;
            float dot = r.dot == 0 ? 0.0F : 7.0F;
            need = Math.max(need, PAD + dot + text.w(r.left) + 12.0F + chip + PAD);
         }

         this.animW = this.animW <= 0.0F ? need : approach(this.animW, need, 14.0F);
         this.rowsH = 0.0F;
         for (Row r : this.rows.values()) {
            this.rowsH += ROW * r.alpha;
         }

         if (this.rows.isEmpty() && editing) {
            this.rowsH = ROW;
         }

         this.w = this.animW;
         this.h = HEAD + (this.rowsH > 0.0F ? 2.0F + this.rowsH + 3.0F : 0.0F);
      }

      void draw(float a) {
         float x = this.x, y = this.y, w = this.w;
         panel(x, y, w, this.h, a);
         rect(x + PAD, y + (HEAD - 4.0F) / 2.0F, 4.0F, 4.0F, 2.0F, fade(accent(), a));
         txt(title, this.title(), x + PAD + 8.0F, y, HEAD, fade(TEXT, a));
         String count = String.valueOf(this.alive);
         txt(small, count, x + w - PAD - small.w(count), y, HEAD, fade(DIM, a));
         if (this.rowsH > 0.0F) {
            rect(x + PAD, y + HEAD, w - PAD * 2.0F, 0.5F, 0.0F, fade(BORDER, a));
            float yy = y + HEAD + 2.0F;
            if (this.rows.isEmpty()) {
               txt(text, this.empty(), x + PAD, yy, ROW, fade(DIM, a));
            }

            for (Row r : this.rows.values()) {
               float ra = a * r.alpha;
               float ry = yy - (1.0F - r.alpha) * 2.0F;
               float tx = x + PAD;
               if (r.dot != 0) {
                  rect(tx, ry + (ROW - 3.0F) / 2.0F, 3.0F, 3.0F, 1.5F, fade(r.dot, ra));
                  tx += 7.0F;
               }

               float chip = r.right == null || r.right.isEmpty() ? 0.0F : small.w(r.right) + 9.0F;
               txt(text, text.clip(r.left, w - PAD * 2.0F - (tx - x - PAD) - chip - 6.0F), tx, ry, ROW, fade(TEXT, ra));
               if (chip > 0.0F) {
                  float cx = x + w - PAD - chip;
                  rect(cx, ry + (ROW - 10.0F) / 2.0F, chip, 10.0F, 5.0F, fade(CHIP, ra));
                  txt(small, r.right, cx + 4.5F, ry, ROW, fade(MUTED, ra));
               }

               yy += ROW * r.alpha;
            }
         }
      }
   }

   private static void item(ItemStack stack, float x, float y, float scale) {
      g.pose().pushMatrix();
      g.pose().translate(x, y);
      g.pose().scale(scale, scale);
      g.renderItem(stack, 0, 0);
      g.pose().popMatrix();
   }

   private static String keyLabel(Mod mod) {
      return mod.keyDisplay();
   }

   private static double bps() {
      return Math.hypot(mc.player.getX() - mc.player.xo, mc.player.getZ() - mc.player.zo) * 20.0;
   }

   // ---- elements ----
   private static final El WATERMARK = new Island("watermark", 0.006F, 0.012F) {
      boolean on() {
         return Modules.WM_ON.value;
      }

      void collect(List<Seg> out) {
         out.add(new Seg(true).add("Daamky", true));
         out.add(new Seg(false).add(String.valueOf(mc.getFps()), true).add(" fps", false));
         String ping = "-";
         if (mc.getConnection() != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            ping = info == null ? "-" : String.valueOf(Math.max(0, info.getLatency()));
         }

         out.add(new Seg(false).add(ping, true).add(" ms", false));
         out.add(new Seg(false).add(String.format(Locale.US, "%.1f", Mth.clamp(Network.getTPS(), 0.0F, 20.0F)), true).add(" tps", false));
      }
   };

   private static final El COORDS = new Island("coords", 0.006F, 0.052F) {
      boolean on() {
         Hud h = Hud.getInstance();
         return h != null && h.guiCoords();
      }

      void collect(List<Seg> out) {
         out.add(new Seg(false).add("x ", false).add(String.valueOf((int)mc.player.getX()), true).add("  y ", false)
            .add(String.valueOf((int)mc.player.getY()), true).add("  z ", false).add(String.valueOf((int)mc.player.getZ()), true));
         out.add(new Seg(false).add(String.format(Locale.US, "%.1f", bps()), true).add(" bps", false));
      }
   };

   private static final El KEYBINDS = new ListEl("keybinds", 0.006F, 0.13F) {
      boolean on() {
         return Modules.KB_ON.value;
      }

      String title() {
         return "Keybinds";
      }

      String empty() {
         return "No bound modules";
      }

      void collect(List<Row> out) {
         List<Mod> mods = new ArrayList<>();
         for (Mod mod : Modules.ALL) {
            if (mod != null && mod.enabled && mod.hasBind()) {
               mods.add(mod);
            }
         }

         mods.sort((a, b) -> a.name.compareToIgnoreCase(b.name));
         for (Mod mod : mods) {
            out.add(new Row(mod.name, mod.name, keyLabel(mod), accent()));
         }
      }
   };

   private static final El POTIONS = new ListEl("potions", 0.006F, 0.42F) {
      boolean on() {
         return Modules.PO_ON.value;
      }

      String title() {
         return "Potions";
      }

      String empty() {
         return "No effects";
      }

      void collect(List<Row> out) {
         List<MobEffectInstance> effects = new ArrayList<>(mc.player.getActiveEffectsMap().values());
         effects.sort((a, b) -> {
            boolean ga = a.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL;
            boolean gb = b.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL;
            return ga != gb ? (ga ? -1 : 1) : Integer.compare(b.getDuration(), a.getDuration());
         });
         for (MobEffectInstance e : effects) {
            MobEffectCategory cat = e.getEffect().value().getCategory();
            int dot = cat == MobEffectCategory.BENEFICIAL ? GOOD : (cat == MobEffectCategory.HARMFUL ? BAD : MUTED);
            String id = e.getEffect().value().getDescriptionId();
            String name = I18n.get(id) + (e.getAmplifier() > 0 ? " " + (e.getAmplifier() + 1) : "");
            String time;
            if (e.isInfiniteDuration()) {
               time = "inf";
            } else {
               int sec = Math.max(0, e.getDuration() / 20);
               time = sec / 60 + ":" + String.format("%02d", sec % 60);
            }

            out.add(new Row(id + e.getAmplifier(), name, time, dot));
         }
      }
   };

   private static final String[] STAFF_WORDS = {"admin", "moder", "helper", "owner", "curator", "staff", "dev", "support",
      "админ", "модер", "хелпер", "куратор", "стаж", "владел", "разработ", "саппорт"};

   private static final El STAFF = new ListEl("staff", 0.80F, 0.30F) {
      boolean on() {
         return Modules.SV_ON.value;
      }

      String title() {
         return "Staff";
      }

      String empty() {
         return "Nobody online";
      }

      void collect(List<Row> out) {
         if (mc.getConnection() == null || mc.level == null) {
            return;
         }

         for (PlayerInfo e : mc.getConnection().getOnlinePlayers()) {
            String name = e.getProfile().name();
            if (name.equals(mc.player.getGameProfile().name())) {
               continue;
            }

            PlayerTeam t = mc.level.getScoreboard().getPlayersTeam(name);
            String tag = ((t == null ? "" : t.getPlayerPrefix().getString()) + (e.getTabListDisplayName() == null ? "" : e.getTabListDisplayName().getString())).toLowerCase(Locale.ROOT);
            boolean staff = false;
            for (String wd : STAFF_WORDS) {
               if (tag.contains(wd)) {
                  staff = true;
                  break;
               }
            }

            if (!staff) {
               continue;
            }

            boolean vanished = e.getGameMode() == net.minecraft.world.level.GameType.SPECTATOR;
            String prefix = tag.replace(name.toLowerCase(Locale.ROOT), "").trim();
            out.add(new Row(name, name, vanished ? "vanish" : (prefix.isEmpty() ? "staff" : prefix), vanished ? DIM : BAD));
         }
      }
   };

   private static final El TIMER = new El("timer", 0.42F, 0.62F) {
      float charge;

      boolean on() {
         return true;
      }

      boolean want(boolean chat) {
         return chat || timerOn();
      }

      boolean timerOn() {
         return Manager.getModules() != null && Manager.getModules().getByType(Timer.class).filter(daamky.ua.api.module.Module::isEnabled).isPresent();
      }

      void layout() {
         this.w = 96.0F;
         this.h = 22.0F;
         this.charge = approach(this.charge, Mth.clamp((Timer.getCurrentMultiplier() - 1.0F) / 2.0F, 0.0F, 1.0F), 16.0F);
      }

      void draw(float a) {
         panel(this.x, this.y, this.w, this.h, a);
         String value = "x" + String.format(Locale.US, "%.2f", Timer.getCurrentMultiplier());
         txt(text, "Timer", this.x + 8.0F, this.y, this.h - 4.0F, fade(TEXT, a));
         txt(title, value, this.x + this.w - 8.0F - title.w(value), this.y, this.h - 4.0F, fade(MUTED, a));
         float bx = this.x + 8.0F, bw = this.w - 16.0F, by = this.y + this.h - 6.0F;
         rect(bx, by, bw, 2.0F, 1.0F, fade(BORDER, a));
         if (this.charge > 0.005F) {
            rect(bx, by, Math.max(2.0F, bw * this.charge), 2.0F, 1.0F, fade(accent(), a));
         }
      }
   };

   private static final El TARGET = new El("target", 0.42F, 0.34F) {
      LivingEntity last;
      float lastSeen = -100.0F, health = 1.0F, absorb;
      float clock;

      boolean on() {
         return Modules.TH_ON.value;
      }

      boolean want(boolean chat) {
         this.clock += dt;
         LivingEntity t = null;
         if (chat || Modules.TH_TEST.value) {
            t = mc.player;
         } else if (AuraModule.target != null && AuraModule.target.isAlive()) {
            t = AuraModule.target;
         } else if (mc.crosshairPickEntity instanceof LivingEntity le && le.isAlive()) {
            t = le;
         }

         if (t != null) {
            this.last = t;
            this.lastSeen = this.clock;
         }

         return this.last != null && this.clock - this.lastSeen < 1.5F;
      }

      void layout() {
         this.w = 120.0F;
         this.h = 28.0F;
         if (this.last != null) {
            float hp = this.last.getHealth() + this.last.getAbsorptionAmount();
            float max = Math.max(1.0F, this.last.getMaxHealth());
            this.health = approach(this.health, Mth.clamp(this.last.getHealth() / max, 0.0F, 1.0F), 12.0F);
            this.absorb = approach(this.absorb, Mth.clamp(Math.max(0.0F, hp - max) / max, 0.0F, 1.0F), 12.0F);
         }
      }

      void draw(float a) {
         LivingEntity e = this.last;
         if (e == null) {
            return;
         }

         float hp = Mth.clamp(e.getHealth() + e.getAbsorptionAmount(), 0.0F, 999.0F);
         panel(this.x, this.y, this.w, this.h, a);
         String name = title.clip(e.getName().getString(), this.w - 16.0F - 28.0F);
         String num = String.valueOf(Math.round(hp));
         txt(title, name, this.x + 8.0F, this.y + 2.0F, 16.0F, fade(TEXT, a));
         txt(text, num, this.x + this.w - 8.0F - text.w(num), this.y + 2.0F, 16.0F, fade(MUTED, a));
         float bx = this.x + 8.0F, bw = this.w - 16.0F, by = this.y + this.h - 9.0F;
         float low = Mth.clamp((0.35F - this.health) / 0.35F, 0.0F, 1.0F);
         rect(bx, by, bw, 3.0F, 1.5F, fade(BORDER, a));
         if (this.health > 0.005F) {
            rect(bx, by, Math.max(3.0F, bw * this.health), 3.0F, 1.5F, fade(mix(accent(), BAD, low), a));
         }

         if (this.absorb > 0.005F) {
            rect(bx, by, Math.max(3.0F, bw * this.absorb), 3.0F, 1.5F, fade(GOLD, a));
         }
      }
   };

   private static final El ARMOR = new El("armor", 0.42F, 0.86F) {
      static final float SLOT = 20.0F;

      boolean on() {
         Hud h = Hud.getInstance();
         return h != null && h.guiArmor();
      }

      boolean want(boolean chat) {
         return true;
      }

      void layout() {
         this.w = SLOT * 4.0F;
         this.h = SLOT;
      }

      void draw(float a) {
         panel(this.x, this.y, this.w, this.h, a);
         EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
         for (int i = 0; i < 4; i++) {
            float sx = this.x + i * SLOT;
            ItemStack s = mc.player.getItemBySlot(slots[i]);
            if (s.isEmpty()) {
               rect(sx + SLOT / 2.0F - 1.5F, this.y + SLOT / 2.0F - 1.5F, 3.0F, 3.0F, 1.5F, fade(BORDER, a));
            } else {
               item(s, sx + 3.6F, this.y + 3.6F, 0.8F);
            }
         }
      }
   };

   private static final El INVENTORY = new El("inventory", 0.75F, 0.80F) {
      static final float CELL = 15.0F, PAD = 3.0F;

      boolean on() {
         Hud h = Hud.getInstance();
         return h != null && h.guiInventory();
      }

      boolean want(boolean chat) {
         return true;
      }

      void layout() {
         this.w = CELL * 9.0F + PAD * 2.0F;
         this.h = CELL * 3.0F + PAD * 2.0F;
      }

      void draw(float a) {
         panel(this.x, this.y, this.w, this.h, a);
         for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
               ItemStack s = mc.player.getInventory().getItem(9 + row * 9 + col);
               float sx = this.x + PAD + col * CELL, sy = this.y + PAD + row * CELL;
               if (s.isEmpty()) {
                  rect(sx + CELL / 2.0F - 0.75F, sy + CELL / 2.0F - 0.75F, 1.5F, 1.5F, 0.75F, fade(BORDER, a));
                  continue;
               }

               item(s, sx + (CELL - 11.2F) / 2.0F, sy + (CELL - 11.2F) / 2.0F, 0.7F);
               if (s.getCount() > 1) {
                  String c = String.valueOf(s.getCount());
                  txt(small, c, sx + CELL - small.w(c) - 0.5F, sy + CELL - small.h() - 0.5F, small.h(), fade(TEXT, a));
               }
            }
         }
      }
   };

   private static final El TOTEMS = new El("totems", 0.55F, 0.86F) {
      boolean on() {
         Hud h = Hud.getInstance();
         return h != null && h.guiTotems();
      }

      boolean want(boolean chat) {
         return true;
      }

      void layout() {
         this.w = 46.0F;
         this.h = 20.0F;
      }

      void draw(float a) {
         int count = 0;
         for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
            ItemStack s = mc.player.getInventory().getItem(i);
            if (s.is(Items.TOTEM_OF_UNDYING)) {
               count += s.getCount();
            }
         }

         boolean offhand = mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING);
         panel(this.x, this.y, this.w, this.h, a);
         item(Items.TOTEM_OF_UNDYING.getDefaultInstance(), this.x + 5.0F, this.y + 3.0F, 0.8F);
         String t = String.valueOf(count);
         txt(big, t, this.x + 22.0F + (24.0F - big.w(t)) / 2.0F - 2.0F, this.y, this.h, fade(count > 0 ? TEXT : BAD, a));
         rect(this.x + 4.0F, this.y + this.h - 3.0F, this.w - 8.0F, 1.5F, 0.75F, fade(offhand ? GOOD : BAD, a));
      }
   };

   private static final El[] ELEMENTS = {WATERMARK, COORDS, KEYBINDS, POTIONS, STAFF, TIMER, TARGET, ARMOR, INVENTORY, TOTEMS};

   // ---- drag / persistence ----
   private static El dragEl;
   private static float gx, gy;
   private static boolean wasDown;

   private static float mouseX() {
      return (float)(mc.mouseHandler.xpos() * sw / mc.getWindow().getScreenWidth());
   }

   private static float mouseY() {
      return (float)(mc.mouseHandler.ypos() * sh / mc.getWindow().getScreenHeight());
   }

   private static void handleDrag(boolean chat) {
      if (!chat) {
         if (dragEl != null) {
            save();
         }

         dragEl = null;
         wasDown = false;
         return;
      }

      float mx = mouseX(), my = mouseY();
      boolean down = GLFW.glfwGetMouseButton(mc.getWindow().handle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
      if (down && !wasDown) {
         for (int i = ELEMENTS.length - 1; i >= 0; i--) {
            El e = ELEMENTS[i];
            if (e.shown > 0.5F && mx >= e.x && mx < e.x + e.w && my >= e.y && my < e.y + e.h) {
               dragEl = e;
               gx = mx - e.x;
               gy = my - e.y;
               break;
            }
         }
      }

      if (!down) {
         if (dragEl != null) {
            save();
         }

         dragEl = null;
      }

      if (dragEl != null) {
         dragEl.fx = Math.max(0.0F, Math.min(sw - dragEl.w, mx - gx)) / sw;
         dragEl.fy = Math.max(0.0F, Math.min(sh - dragEl.h, my - gy)) / sh;
      }

      wasDown = down;
   }

   private static void load() {
      loaded = true;
      try {
         Path file = ConfigManager.systemDirectory().resolve(FILE);
         if (Files.exists(file)) {
            JsonObject json = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            for (El e : ELEMENTS) {
               if (json.has(e.id)) {
                  JsonObject o = json.getAsJsonObject(e.id);
                  e.fx = o.get("x").getAsFloat();
                  e.fy = o.get("y").getAsFloat();
               }
            }
         }
      } catch (Exception ignored) {
      }
   }

   private static void save() {
      try {
         JsonObject json = new JsonObject();
         for (El e : ELEMENTS) {
            JsonObject o = new JsonObject();
            o.addProperty("x", e.fx);
            o.addProperty("y", e.fy);
            json.add(e.id, o);
         }

         Path file = ConfigManager.systemDirectory().resolve(FILE);
         Files.createDirectories(file.getParent());
         Files.writeString(file, GSON.toJson(json), StandardCharsets.UTF_8);
      } catch (Exception ignored) {
      }
   }

   public static void render(GuiGraphics graphics) {
      Modules.refreshFromTarget();
      mc = Minecraft.getInstance();
      if (Modules.HUD == null || !Modules.HUD.enabled || mc.player == null || mc.level == null || mc.options.hideGui || Fonts.regular() == null) {
         return;
      }

      g = graphics;
      Gfx.ctx = graphics;
      MsdfText.msdfMode = Modules.useMsdf();
      MsdfText.baseWeight = Modules.weight();
      long now = System.nanoTime();
      dt = lastNs == 0L ? 0.016F : Math.min(0.05F, (now - lastNs) / 1.0E9F);
      lastNs = now;
      sw = mc.getWindow().getGuiScaledWidth();
      sh = mc.getWindow().getGuiScaledHeight();
      fonts();
      if (!loaded) {
         load();
      }

      m = new Matrix3x2f(graphics.pose());
      boolean chat = mc.screen instanceof ChatScreen;
      handleDrag(chat);
      for (El e : ELEMENTS) {
         boolean show = e.on() && e.want(chat);
         e.shown = approach(e.shown, show ? 1.0F : 0.0F, 14.0F);
         if (e.shown < 0.01F) {
            continue;
         }

         e.layout();
         e.x = Math.max(0.0F, Math.min(sw - e.w, e.fx * sw));
         e.y = Math.max(0.0F, Math.min(sh - e.h, e.fy * sh));
         e.draw(Math.min(1.0F, e.shown));
         if (chat && (e == dragEl || (mouseX() >= e.x && mouseX() < e.x + e.w && mouseY() >= e.y && mouseY() < e.y + e.h))) {
            SdfRect.border(m, e.x - 2.0F, e.y - 2.0F, e.w + 4.0F, e.h + 4.0F, RADIUS + 2.0F, 1.0F, e == dragEl ? 0xCCFFFFFF : 0x55FFFFFF);
         }
      }
   }
}
