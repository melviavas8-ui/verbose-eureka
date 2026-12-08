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
    public static final String DARKLAYER = "Darklayer";
    public static final String LEGACY = "Legacy";
    public static final List<String> NAMES = List.of(WINDOW, DROPDOWN, RADIAL);

    private static final Gson GSON = new Gson();
    private static final String FILE = "gui.daamky";
    private static final String STYLE_FILE = "interface.daamky";
    private static String current = load();
    private static String currentUiStyle = loadUiStyle();

    private GuiStyle() {}

    public static String current() { return current; }

    /** The top-level interface skin. Darklayer is the first-launch default. */
    public static String uiStyle() { return currentUiStyle; }

    public static boolean isDarklayer() { return DARKLAYER.equals(currentUiStyle); }

    public static boolean isLegacy() { return LEGACY.equals(currentUiStyle); }

    public static void selectUiStyle(String name) {
        if (name == null) return;
        String normalized = name.equalsIgnoreCase(DARKLAYER) ? DARKLAYER
                : name.equalsIgnoreCase(LEGACY) ? LEGACY : null;
        if (normalized != null && !normalized.equals(currentUiStyle)) {
            currentUiStyle = normalized;
            saveUiStyle();
        }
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
        return screen instanceof SystemGuiScreen || screen instanceof DaamkyClickGui || screen instanceof DaamkyDropDownGui || screen instanceof DaamkyRadialGui;
    }

    /** Creates the ClickGUI screen for the selected style. */
    public static Screen create() {
        if (isDarklayer()) return new SystemGuiScreen();
        if (isRadial()) return new DaamkyRadialGui();
        return isDropDown() ? new DaamkyDropDownGui() : new DaamkyClickGui();
    }


    private static String loadUiStyle() {
        try {
            Path file = ConfigManager.systemDirectory().resolve(STYLE_FILE);
            if (!Files.exists(file)) return DARKLAYER;
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                JsonObject json = GSON.fromJson(reader, JsonObject.class);
                if (json != null && json.has("style")) {
                    String value = json.get("style").getAsString();
                    if (value.equalsIgnoreCase(LEGACY)) return LEGACY;
                    if (value.equalsIgnoreCase(DARKLAYER)) return DARKLAYER;
                }
            }
        } catch (Exception ignored) {
        }
        return DARKLAYER;
    }

    private static void saveUiStyle() {
        try {
            Files.createDirectories(ConfigManager.systemDirectory());
            Path file = ConfigManager.systemDirectory().resolve(STYLE_FILE);
            JsonObject json = new JsonObject();
            json.addProperty("style", currentUiStyle);
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(json, writer);
            }
        } catch (Exception ignored) {
        }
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

    private static void save() {
        try {
            Files.createDirectories(ConfigManager.systemDirectory());
            Path file = ConfigManager.systemDirectory().resolve(FILE);
            JsonObject json = new JsonObject();
            json.addProperty("type", current);
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(json, writer);
            }
        } catch (Exception ignored) {
            // Not being able to persist the style must never break the GUI.
        }
    }
}
