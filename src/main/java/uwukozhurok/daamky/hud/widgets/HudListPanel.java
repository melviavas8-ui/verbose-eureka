package uwukozhurok.daamky.hud.widgets;

import java.util.LinkedHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import uwukozhurok.daamky.core.ClientSettings;
import uwukozhurok.daamky.hud.VanillaHudLayout;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.ui.layout.ThemeColors;

/** Independent, frame-rate-independent animation state for each Exiled list. */
final class HudListPanel {
   record Row(String name, String value, int color) {}
   private static final class AnimatedRow {
      Row row;
      float index, target, alpha;
      boolean present;
      AnimatedRow(Row row, int index) { this.row = row; this.index = index; }
   }

   private final Map<String, AnimatedRow> active = new LinkedHashMap<>();
   private long previous;
   private float opacity, widthUnits = 140F, heightUnits = 49F;

   static float approach(float value, float target, float factor) {
      float result = value + (target - value) * Math.max(0F, Math.min(1F, factor));
      return Math.abs(target - result) < 0.001F ? target : result;
   }

   void draw(Canvas canvas, String id, String title, VanillaHudLayout.Entry place,
             List<Row> rows, boolean rightAligned, boolean keycaps, String empty) {
      long now = System.nanoTime();
      float dt = previous == 0L ? 1F / 60F : Math.min(0.10F, (now - previous) / 1E9F);
      if (previous != 0L && now - previous > 500_000_000L) {
         active.clear();
         opacity = 0F;
      }
      previous = now;
      boolean editing = VanillaHudLayout.editing();
      boolean wanted = editing || !rows.isEmpty();
      boolean instant = editing || ClientSettings.bc;
      float factor = instant ? 1F : (float)(1D - Math.exp(-dt * 18D));
      opacity = approach(opacity, wanted ? 1F : 0F, factor);
      if (!wanted && opacity == 0F) {
         active.clear();
         VanillaHudLayout.clearBounds(id);
         return;
      }

      float scale = canvas.d(1F);
      float rowHeight = 19F * scale;
      int maxRows = Math.max(1, (int)((canvas.e() - 34F * scale) / rowHeight));
      int visible = Math.min(rows.size(), maxRows);
      boolean overflow = rows.size() > visible;
      if (overflow && visible > 1) visible--;
      for (AnimatedRow state : active.values()) state.present = false;
      float targetWidth = 140F;
      for (int i = 0; i < visible; i++) {
         Row row = rows.get(i);
         AnimatedRow state = active.get(row.name());
         if (state == null) {
            state = new AnimatedRow(row, i);
            active.put(row.name(), state);
         }
         state.row = row;
         state.present = true;
         state.target = i;
         targetWidth = Math.max(targetWidth, (canvas.b(HudText.ai, row.name()) + canvas.b(HudText.am, row.value())) / scale + 42F);
      }

      // Keep exiting rows alive until their own fade finishes; they move with the surviving rows.
      for (Iterator<AnimatedRow> it = active.values().iterator(); it.hasNext();) {
         AnimatedRow state = it.next();
         state.alpha = approach(state.alpha, state.present ? 1F : 0F, factor);
         state.index = approach(state.index, state.target, factor);
         if (!state.present && state.alpha == 0F) { it.remove(); continue; }
         if (!wanted) {
            targetWidth = Math.max(targetWidth, (canvas.b(HudText.ai, state.row.name()) + canvas.b(HudText.am, state.row.value())) / scale + 42F);
         }
      }
      int rowCount = Math.max(1, visible + (overflow && visible < maxRows ? 1 : 0));
      if (!wanted) {
         for (AnimatedRow state : active.values()) rowCount = Math.max(rowCount, 1 + (int)Math.ceil(state.index));
      }
      widthUnits = approach(widthUnits, targetWidth, factor);
      heightUnits = approach(heightUnits, 30F + rowCount * 19F, factor);
      float width = Math.min(canvas.r(), widthUnits * scale);
      float height = Math.min(canvas.e(), heightUnits * scale);
      float[] base = place.c(canvas.r(), canvas.e(), scale);
      float x = canvas.b(VanillaHudLayout.o((rightAligned ? canvas.r() - width - 8F * scale : base[0]) + place.aj() * scale, width, canvas.r()));
      float y = canvas.b(VanillaHudLayout.o(base[1] + place.bl() * scale, height, canvas.e()));
      VanillaHudLayout.a(id, x, y, width, height);
      // The visual moves independently of its drag bounds; no jumping when opening chat.
      float slide = (1F - opacity) * 9F * scale;
      x += rightAligned ? slide : -slide;
      canvas.a(x, y, width, height, 10F * scale, GlassStyle.b, opacity);
      canvas.a(HudText.dq, title, x + 12F * scale, canvas.a(HudText.dq, y + 14F * scale), Canvas.a(ThemeColors.nh, opacity));
      int separator = Canvas.a(352321535, opacity);
      canvas.a(x + 10F * scale, y + 26F * scale, Math.max(0, width - 20F * scale), scale, 0F, separator, separator, 0, false);
      if (editing && rows.isEmpty()) {
         canvas.a(HudText.w, empty, x + 12F * scale, canvas.a(HudText.w, y + 29F * scale + rowHeight / 2F), Canvas.a(ThemeColors.ua, opacity));
         return;
      }

      canvas.b(x, y + 28F * scale, width, Math.max(0F, height - 28F * scale));
      try {
         for (AnimatedRow state : active.values()) {
            Row row = state.row;
            float alpha = state.alpha * opacity;
            if (alpha < 0.005F) continue;
            float cy = y + 29F * scale + (state.index + 0.5F) * rowHeight;
            float rowX = x + (1F - state.alpha) * 5F * scale;
            float keyWidth = canvas.b(HudText.am, row.value());
            float keyX = x + width - 12F * scale - keyWidth;
            canvas.b(x + 10F * scale, cy - rowHeight / 2F, Math.max(0F, keyX - x - 22F * scale), rowHeight);
            try {
               canvas.a(HudText.ai, row.name(), rowX + 12F * scale, canvas.a(HudText.ai, cy), Canvas.a(-1, alpha));
            } finally { canvas.bm(); }
            if (keycaps) {
               canvas.a(keyX - 4F * scale, cy - 7F * scale, keyWidth + 8F * scale, 14F * scale,
                  4F * scale, Canvas.a(805306367, alpha), Canvas.a(402653183, alpha), 0, false);
            }
            canvas.a(HudText.am, row.value(), keyX, canvas.a(HudText.am, cy), Canvas.a(keycaps ? ThemeColors.nh : row.color(), alpha));
         }
         if (overflow && visible < maxRows) {
            float cy = y + 29F * scale + (visible + 0.5F) * rowHeight;
            canvas.a(HudText.w, "+" + (rows.size() - visible), x + 12F * scale, canvas.a(HudText.w, cy), Canvas.a(ThemeColors.ua, opacity));
         }
      } finally { canvas.bm(); }
   }
}
