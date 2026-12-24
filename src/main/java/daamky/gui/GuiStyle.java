package daamky.gui;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import daamky.ua.api.config.ConfigManager;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import net.minecraft.client.gui.screens.Screen;

/**
 * Selected ClickGUI style. Like the client theme it lives in its own file (system/gui.daamky),
 * so loading somebody else's config never switches your GUI behind your back.
 */
public final class GuiStyle {
    public static final String WINDOW = "Window";
    public static final String DROPDOWN = "DropDown";
    public static final String RADIAL = "Radial";
    public static final List<String> NAMES = List.of(WINDOW, DROPDOWN, RADIAL);

    private static final Gson GSON = new Gson();
    private static final String FILE = "gui.daamky";
    private static String current = load();

    /** Darklayer = the single System GUI (default), Legacy = the old Window / DropDown / Radial GUIs. */
    public static final String DARKLAYER = "Darklayer";
    public static final String LEGACY = "Legacy";
    public static final String EXILED = "Exiled";
    public static final List<String> LAYERS = List.of(EXILED, DARKLAYER, LEGACY);
    private static String layer = loadLayer();
    private static boolean glass = loadGlass();
    // glass tuning, 0..100 each (Appearance sliders)
    private static float glassBlur = loadNum("glassBlur", 60.0F);
    private static float glassRefract = loadNum("glassRefract", 55.0F);
    private static float glassFrost = loadNum("glassFrost", 45.0F);

    private GuiStyle() {}

    public static String current() { return current; }

    public static String layer() { return layer; }

    /** Darklayer-family GUI: Darklayer and Exiled. */
    public static boolean darklayer() { return !LEGACY.equals(layer); }

    public static boolean exiled() { return EXILED.equals(layer); }

    /** Glass look (blurred glass panels) for the Darklayer ClickGUI and HUD. */
    public static boolean glass() { return glass; }

    public static void setGlass(boolean value) {
        if (glass != value) {
            glass = value;
            save();
        }
    }

    /** Blur radius of the glass in Render2D (design) units. */
    public static float glassBlur() { return 6.0F + glassBlur * 0.36F; }

    /** Refraction strength passed to the glass shader. */
    public static float glassRefraction() { return glassRefract / 100.0F * 0.08F; }

    /** How milky / tinted the glass is, 0..1. */
    public static float glassFrost() { return glassFrost / 100.0F; }

    /** Raw 0..100 slider value: glassBlur, glassRefract or glassFrost. */
    public static float glassValue(String key) {
        switch (key) {
            case "glassBlur": return glassBlur;
            case "glassRefract": return glassRefract;
            default: return glassFrost;
        }
    }

    public static void setGlassValue(String key, float value) {
        float v = Math.max(0.0F, Math.min(100.0F, value));
        switch (key) {
            case "glassBlur": glassBlur = v; break;
            case "glassRefract": glassRefract = v; break;
            default: glassFrost = v; break;
        }
        save();
    }

    public static String findLayer(String name) {
        if (name != null) {
            for (String l : LAYERS) {
                if (l.equalsIgnoreCase(name.trim())) return l;
            }
        }
        return layer;
    }

    /** Switches Darklayer / Legacy and swaps an open ClickGUI for the matching one. */
    public static void selectLayer(String name) {
        String exact = findLayer(name);
        if (exact.equals(layer)) return;
        layer = exact;
        save();
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        mc.execute(() -> {
            if (isClientGui(mc.screen)) mc.setScreen(create());
        });
    }

    public static boolean isDropDown() { return DROPDOWN.equals(current); }

    public static boolean isRadial() { return RADIAL.equals(current); }

    /** Returns the canonical style name for the input, or the current style when it is unknown. */
    public static String find(String name) {
        String exact = findExact(name);
        return exact == null ? current : exact;
    }

    public static void select(String name) {
        String exact = findExact(name);
        if (exact != null && !exact.equals(current)) {
            current = exact;
            save();
        }
    }

    /** True for any of the client's own ClickGUI screens, whatever style is selected. */
    public static boolean isClientGui(Screen screen) {
        return screen instanceof uwukozhurok.daamky.ui.settings.SettingsScreen || screen instanceof SystemGuiScreen || screen instanceof DaamkyClickGui || screen instanceof DaamkyDropDownGui || screen instanceof DaamkyRadialGui;
    }

    /** Creates the ClickGUI screen for the selected style. */
    public static Screen create() {
        if (exiled()) return uwukozhurok.daamky.ui.navigation.ScreenRouter.a((Screen) null);
        if (darklayer()) return new SystemGuiScreen();
        if (isRadial()) return new DaamkyRadialGui();
        return isDropDown() ? new DaamkyDropDownGui() : new DaamkyClickGui();
    }

    private static String findExact(String name) {
        if (name != null) {
            for (String style : NAMES) {
                if (style.equalsIgnoreCase(name.trim())) return style;
            }
        }
        return null;
    }

    private static String load() {
        try {
            Path file = ConfigManager.systemDirectory().resolve(FILE);
            if (!Files.exists(file)) return WINDOW;
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                JsonObject json = GSON.fromJson(reader, JsonObject.class);
                if (json != null && json.has("type")) {
                    String exact = findExact(json.get("type").getAsString());
                    if (exact != null) return exact;
                }
            }
        } catch (Exception ignored) {
            // Fall back to the default window style.
        }
        return WINDOW;
    }

    private static String loadLayer() {
        try {
            Path file = ConfigManager.systemDirectory().resolve(FILE);
            if (Files.exists(file)) {
                try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    JsonObject json = GSON.fromJson(reader, JsonObject.class);
                    if (json != null && json.has("layer13")) {
                        String l = json.get("layer13").getAsString();
                        if (LEGACY.equalsIgnoreCase(l)) return LEGACY;
                        if (DARKLAYER.equalsIgnoreCase(l)) return DARKLAYER;
                    }
                }
            }
        } catch (Exception ignored) {
            // Default to Exiled.
        }
        return EXILED;
    }

    private static float loadNum(String key, float def) {
        try {
            Path file = ConfigManager.systemDirectory().resolve(FILE);
            if (Files.exists(file)) {
                try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    JsonObject json = GSON.fromJson(reader, JsonObject.class);
                    if (json != null && json.has(key)) return json.get(key).getAsFloat();
                }
            }
        } catch (Exception ignored) {
            // Use the default.
        }
        return def;
    }

    private static boolean loadGlass() {
        try {
            Path file = ConfigManager.systemDirectory().resolve(FILE);
            if (Files.exists(file)) {
                try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    JsonObject json = GSON.fromJson(reader, JsonObject.class);
                    if (json != null && json.has("glass")) return json.get("glass").getAsBoolean();
                }
            }
        } catch (Exception ignored) {
            // Glass is off by default.
        }
        return false;
    }

    private static void save() {
        try {
            Files.createDirectories(ConfigManager.systemDirectory());
            Path file = ConfigManager.systemDirectory().resolve(FILE);
            JsonObject json = new JsonObject();
            json.addProperty("type", current);
            json.addProperty("layer13", layer);
            json.addProperty("glass", glass);
            json.addProperty("glassBlur", glassBlur);
            json.addProperty("glassRefract", glassRefract);
            json.addProperty("glassFrost", glassFrost);
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(json, writer);
            }
        } catch (Exception ignored) {
            // Not being able to persist the style must never break the GUI.
        }
    }
}
