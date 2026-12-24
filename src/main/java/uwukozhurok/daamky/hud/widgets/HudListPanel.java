package uwukozhurok.daamky.hud.widgets;

import java.util.List;
import uwukozhurok.daamky.hud.VanillaHudLayout;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.render.canvas.GlassStyle;
import uwukozhurok.daamky.ui.layout.ThemeColors;

/** A lightweight Exiled glass panel shared by the two list widgets. */
final class HudListPanel {
   record Row(String name, String value, int color) {}

   private HudListPanel() {}

   static void draw(Canvas canvas, String id, String title, VanillaHudLayout.Entry place,
                    List<Row> rows, boolean rightAligned, boolean keycaps, String empty) {
      if (rows.isEmpty() && !VanillaHudLayout.editing()) return;
      float scale = canvas.d(1.0F);
      float rowHeight = 19.0F * scale;
      int maxRows = Math.max(1, (int)((canvas.e() - 34.0F * scale) / rowHeight));
      int visible = Math.min(rows.size(), maxRows);
      boolean overflow = rows.size() > visible;
      if (overflow && visible > 1) visible--;
      float width = 140.0F * scale;
      for (int i = 0; i < visible; i++) {
         Row row = rows.get(i);
         width = Math.max(width, canvas.b(HudText.ai, row.name()) + canvas.b(HudText.am, row.value()) + 42.0F * scale);
      }
      width = Math.min(canvas.r(), width);
      float height = Math.min(canvas.e(), 30.0F * scale + Math.max(1, visible + (overflow && visible < maxRows ? 1 : 0)) * rowHeight);
      float[] base = place.c(canvas.r(), canvas.e(), scale);
      float x = canvas.b(VanillaHudLayout.o((rightAligned ? canvas.r() - width - 8.0F * scale : base[0]) + place.aj() * scale, width, canvas.r()));
      float y = canvas.b(VanillaHudLayout.o(base[1] + place.bl() * scale, height, canvas.e()));
      VanillaHudLayout.a(id, x, y, width, height);
      canvas.a(x, y, width, height, 10.0F * scale, GlassStyle.b, 1.0F);
      canvas.a(HudText.dq, title, x + 12.0F * scale, canvas.a(HudText.dq, y + 14.0F * scale), ThemeColors.nh);
      canvas.a(x + 10.0F * scale, y + 26.0F * scale, Math.max(0, width - 20.0F * scale), scale, 0.0F, 352321535, 352321535, 0, false);
      if (rows.isEmpty()) {
         canvas.a(HudText.w, empty, x + 12.0F * scale, canvas.a(HudText.w, y + 29.0F * scale + rowHeight / 2.0F), ThemeColors.ua);
         return;
      }
      // Clip long names on small screens; never let a HUD panel spill across its neighbors.
      canvas.b(x, y + 28.0F * scale, width, Math.max(0, height - 28.0F * scale));
      try {
         for (int i = 0; i < visible; i++) {
            Row row = rows.get(i);
            float cy = y + 29.0F * scale + (i + 0.5F) * rowHeight;
            float keyWidth = canvas.b(HudText.am, row.value());
            float right = x + width - 12.0F * scale;
            float keyX = right - keyWidth;
            canvas.b(x + 10.0F * scale, cy - rowHeight / 2.0F, Math.max(0, keyX - x - 22.0F * scale), rowHeight);
            try {
               canvas.a(HudText.ai, row.name(), x + 12.0F * scale, canvas.a(HudText.ai, cy), -1);
            } finally {
               canvas.bm();
            }
            if (keycaps) {
               canvas.a(keyX - 4.0F * scale, cy - 7.0F * scale, keyWidth + 8.0F * scale, 14.0F * scale, 4.0F * scale,
                  805306367, 402653183, 0, false);
            }
            canvas.a(HudText.am, row.value(), keyX, canvas.a(HudText.am, cy), row.color());
         }
         if (overflow && visible < maxRows) {
            float cy = y + 29.0F * scale + (visible + 0.5F) * rowHeight;
            canvas.a(HudText.w, "+" + (rows.size() - visible), x + 12.0F * scale, canvas.a(HudText.w, cy), ThemeColors.ua);
         }
      } finally {
         canvas.bm();
      }
   }
}
