package daamky.mv;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.io.File;
import java.io.InputStream;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Properties;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;

/**
 * Skins for the main-menu character: Steve / Alex from the game resources plus any
 * PNG dropped into  .minecraft/daamky/skins/  . The choice is saved in
 * .minecraft/daamky/menu_skin.properties .
 */
public final class SkinStore {
    public static final class Skin {
        public final String name;
        public final GpuTextureView view;
        public final int texW, texH;
        public boolean slim;

        Skin(String name, GpuTextureView view, int w, int h, boolean slim) {
            this.name = name;
            this.view = view;
            this.texW = w;
            this.texH = h;
            this.slim = slim;
        }

        /** Old 64x32 skins have no separate left limbs and no overlay layers. */
        public boolean legacy() {
            return texH * 2 <= texW;
        }
    }

    private static final String STEVE = "Steve", ALEX = "Alex";
    private static final Map<String, Skin> CACHE = new HashMap<>();
    private static final List<String> NAMES = new ArrayList<>();
    private static final Properties PROPS = new Properties();
    private static boolean loaded;
    private static String current = ALEX;

    private SkinStore() {}

    private static File dir() {
        Minecraft mc = Minecraft.getInstance();
        File base = mc != null && mc.gameDirectory != null ? mc.gameDirectory : new File(".");
        File d = new File(base, "daamky");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    private static File skinsDir() {
        File d = new File(dir(), "skins");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    private static void ensureProps() {
        if (loaded) return;
        loaded = true;
        File f = new File(dir(), "menu_skin.properties");
        if (f.isFile()) {
            try (InputStream in = Files.newInputStream(f.toPath())) {
                PROPS.load(in);
            } catch (Exception ignored) {
            }
        }
        current = PROPS.getProperty("skin", ALEX);
    }

    private static void saveProps() {
        try {
            PROPS.setProperty("skin", current);
            File f = new File(dir(), "menu_skin.properties");
            try (var out = Files.newOutputStream(f.toPath())) {
                PROPS.store(out, "Daamky main menu character");
            }
        } catch (Exception ignored) {
        }
    }

    /** Rescans the skins folder. Call when the menu opens. */
    public static void refresh() {
        ensureProps();
        NAMES.clear();
        NAMES.add(STEVE);
        NAMES.add(ALEX);
        File[] files = skinsDir().listFiles((d, n) -> n.toLowerCase(Locale.ROOT).endsWith(".png"));
        if (files != null) {
            java.util.Arrays.sort(files);
            for (File f : files) {
                String n = f.getName().substring(0, f.getName().length() - 4);
                if (!NAMES.contains(n)) NAMES.add(n);
            }
        }
        if (!NAMES.contains(current)) current = ALEX;
    }

    public static List<String> names() {
        if (NAMES.isEmpty()) refresh();
        return NAMES;
    }

    public static String currentName() {
        names();
        return current;
    }

    public static void select(int delta) {
        List<String> n = names();
        int i = n.indexOf(current);
        i = ((i + delta) % n.size() + n.size()) % n.size();
        current = n.get(i);
        saveProps();
    }

    public static void toggleSlim() {
        Skin s = current();
        if (s == null) return;
        s.slim = !s.slim;
        PROPS.setProperty("slim." + s.name, Boolean.toString(s.slim));
        saveProps();
    }

    /** Returns the selected skin, or null if nothing could be loaded. */
    public static Skin current() {
        names();
        Skin s = CACHE.get(current);
        if (s != null) return s;
        s = load(current);
        if (s == null && !current.equals(STEVE)) s = load(STEVE);
        if (s != null) CACHE.put(current, s);
        return s;
    }

    private static boolean defaultSlim(String name) {
        String saved = PROPS.getProperty("slim." + name);
        if (saved != null) return Boolean.parseBoolean(saved);
        String l = name.toLowerCase(Locale.ROOT);
        return l.equals("alex") || l.contains("slim");
    }

    private static Skin load(String name) {
        try {
            if (name.equals(STEVE)) return fromResource(name, "textures/entity/player/wide/steve.png", false);
            if (name.equals(ALEX)) {
                Skin s = fromResource(name, "textures/entity/player/slim/alex.png", true);
                return s != null ? s : fromResource(name, "textures/entity/player/wide/alex.png", true);
            }
            File f = new File(skinsDir(), name + ".png");
            if (!f.isFile()) return null;
            try (InputStream in = Files.newInputStream(f.toPath())) {
                return make(name, NativeImage.read(in), defaultSlim(name));
            }
        } catch (Throwable t) {
            t.printStackTrace();
            return null;
        }
    }

    private static Skin fromResource(String name, String path, boolean slim) {
        try (InputStream in = Minecraft.getInstance().getResourceManager().open(Identifier.withDefaultNamespace(path))) {
            return make(name, NativeImage.read(in), slim ? defaultSlim(name) : false);
        } catch (Throwable t) {
            return null;
        }
    }

    private static Skin make(String name, NativeImage img, boolean slim) {
        int w = img.getWidth(), h = img.getHeight();
        // The texture owns the image from here on; textures are cached and never closed.
        DynamicTexture tex = new DynamicTexture(() -> "daamky menu skin " + name, img);
        return new Skin(name, tex.getTextureView(), w, h, slim);
    }
}
