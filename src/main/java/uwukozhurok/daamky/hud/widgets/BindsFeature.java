package uwukozhurok.daamky.hud.widgets;

import daamky.ua.api.module.Module;
import daamky.ua.api.settings.bind.KeyBind;
import daamky.ua.manager.Manager;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import net.minecraft.client.DeltaTracker;
import uwukozhurok.daamky.config.ConfigManager;
import uwukozhurok.daamky.config.SettingTypes;
import uwukozhurok.daamky.core.ClientRuntime;
import uwukozhurok.daamky.core.Feature;
import uwukozhurok.daamky.core.FeatureCategory;
import uwukozhurok.daamky.core.FeatureDescriptor;
import uwukozhurok.daamky.core.FeatureRegistry;
import uwukozhurok.daamky.core.KeyNames;
import uwukozhurok.daamky.hud.HudRenderer;
import uwukozhurok.daamky.hud.VanillaHudLayout;
import uwukozhurok.daamky.render.canvas.Canvas;
import uwukozhurok.daamky.text.Translations;
import uwukozhurok.daamky.ui.layout.ThemeColors;

public final class BindsFeature extends Feature implements HudRenderer {
   public static final String gi = "hud.binds";
   private VanillaHudLayout.Entry k;
   private List<HudListPanel.Row> rows = List.of();
   private final HudListPanel panel = new HudListPanel();
   private long nextRefresh;

   public BindsFeature() {
      super(FeatureDescriptor.b(gi).a(FeatureCategory.RENDER).a("keyboard").a(0, 0)
         .c("keybinds", "hotkeys", "бинды", "клавиши", "список функций").a(true).a());
   }

   @Override
   protected void a(ConfigManager configManager) {
      this.k = VanillaHudLayout.a(configManager, gi, VanillaHudLayout.Mode.FREE, 140.0F, 49.0F,
         (w, h, s) -> new float[]{w - 148.0F * s, h * 0.7F - 28.5F * s});
   }

   private void refresh() {
      Map<String, String> binds = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
      Manager manager = Manager.getInstance();
      if (manager != null && manager.getModuleManager() != null) {
         for (Module module : manager.getModuleManager().getModules()) {
            KeyBind key = module.getBind();
            if (module.isEnabled() && key != null && key.isBound()) {
               binds.put(module.getName(), key.getDisplayName());
            }
         }
      }
      // Native Exiled features may have their own key in FeatureRegistry, separate from Daamky's module bind.
      FeatureRegistry registry = ClientRuntime.a_method249();
      for (Feature feature : registry.b()) {
         String id = feature.featureId();
         if (!registry.c(id)) continue;
         SettingTypes.KeybindSetting key = registry.a_method253(id);
         if (key != null && (Integer)key.a() >= 0) {
            binds.putIfAbsent(Translations.y("qjangle.feature." + id), KeyNames.f((Integer)key.a()));
         }
      }
      ArrayList<HudListPanel.Row> updated = new ArrayList<>(binds.size());
      binds.forEach((name, key) -> updated.add(new HudListPanel.Row(name, key, ThemeColors.nh)));
      rows = List.copyOf(updated);
   }

   @Override
   public void a(Canvas canvas, DeltaTracker tickCounter) {
      long now = System.nanoTime();
      if (now >= nextRefresh) {
         refresh();
         nextRefresh = now + 100_000_000L;
      }
      panel.draw(canvas, gi, "Keybinds", k, rows, true, true, "No bound modules");
   }

   // Kept for compatibility with older configurations/source references.
   public enum Mode { BINDS, ACTIVE }
}
