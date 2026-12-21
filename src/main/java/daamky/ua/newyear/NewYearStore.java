package daamky.ua.newyear;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import daamky.ua.newyear.CosmeticCatalog;
import daamky.ua.newyear.NewYearCalendar;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;

public final class NewYearStore {
    private static final NewYearStore INSTANCE = new NewYearStore();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private Root root = new Root();
    private File file;
    private boolean loaded;
    private long lastModified;
    private long lastLength;
    private long lastCheckMillis;
    private String activeKey = "";
    private PlayerData active;

    private NewYearStore() {
    }

    public static NewYearStore get() {
        return INSTANCE;
    }

    private File file() {
        if (this.file == null) {
            File dir;
            try {
                Minecraft mc = Minecraft.getInstance();
                dir = mc != null && mc.gameDirectory != null ? new File(mc.gameDirectory, "config") : new File("config");
            }
            catch (Throwable ignored) {
                dir = new File("config");
            }
            if (!dir.exists() && !dir.mkdirs()) {
                dir = new File(".");
            }
            this.file = new File(dir, "daamky_newyear.json");
        }
        return this.file;
    }

    private synchronized void load() {
        File f = this.file();
        long now = System.currentTimeMillis();
        if (!this.loaded) {
            this.loaded = true;
            this.lastCheckMillis = now;
            if (f.exists()) {
                this.lastModified = f.lastModified();
                this.lastLength = f.length();
                this.readRoot(f);
            }
            return;
        }
        // Pick up edits made by other game instances / the sync process so that
        // cosmetics equipped by other players show up without restarting.
        if (now - this.lastCheckMillis < 1500L) {
            return;
        }
        this.lastCheckMillis = now;
        if (!f.exists()) {
            return;
        }
        long modified = f.lastModified();
        long length = f.length();
        if (modified == this.lastModified && length == this.lastLength) {
            return;
        }
        this.lastModified = modified;
        this.lastLength = length;
        this.readRoot(f);
    }

    private void readRoot(File f) {
        try (FileReader reader = new FileReader(f, StandardCharsets.UTF_8);){
            Root parsed = (Root)GSON.fromJson((Reader)reader, Root.class);
            if (parsed != null && parsed.players != null) {
                this.root = parsed;
                this.active = null;
                this.activeKey = "";
            }
        }
        catch (JsonSyntaxException | IOException throwable) {
            // empty catch block
        }
        for (PlayerData d : this.root.players.values()) {
            if (d == null) {
                continue;
            }
            if (d.owned == null) {
                d.owned = new ArrayList<String>();
            }
            if (d.equipped == null) {
                d.equipped = new LinkedHashMap<String, String>();
            }
            if (d.equipped != null && !d.equipped.isEmpty()) {
                boolean changed = false;
                LinkedHashMap<String, String> migrated = new LinkedHashMap<String, String>();
                for (Map.Entry<String, String> entry : d.equipped.entrySet()) {
                    String key = entry.getKey();
                    String id = entry.getValue();
                    CosmeticCatalog.Item item = id == null ? null : CosmeticCatalog.byId(id);
                    if (item != null) {
                        String expected = CosmeticCatalog.slotKey(item.slot);
                        if (!expected.equals(key)) {
                            key = expected;
                            changed = true;
                        }
                    }
                    migrated.put(key, id);
                }
                if (changed) {
                    d.equipped = migrated;
                }
            }
        }
    }

    private String key() {
        try {
            String name;
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.player != null && (name = mc.player.getScoreboardName()) != null && !name.isEmpty()) {
                return name;
            }
            if (mc != null && mc.getUser() != null && (name = mc.getUser().getName()) != null && !name.isEmpty()) {
                return name;
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return "local";
    }

    public PlayerData player() {
        this.load();
        String key = this.key();
        if (this.active != null && key.equals(this.activeKey)) {
            return this.active;
        }
        this.activeKey = key;
        this.active = this.root.players.computeIfAbsent(key, k -> new PlayerData());
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.player != null) {
                this.active.name = mc.player.getScoreboardName();
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        return this.active;
    }

    public boolean owns(String id) {
        return CosmeticSync.owns(id);
    }

    /** Puts a cosmetic on. All cosmetics are free; the server decides what other players see. */
    public boolean buy(String id) {
        CosmeticCatalog.Item item = CosmeticCatalog.byId(id);
        if (item == null || !CosmeticSync.owns(id)) {
            return false;
        }
        PlayerData d = this.player();
        d.equipped.put(CosmeticCatalog.slotKey(item.slot), id);
        this.save();
        CosmeticSync.markDirty();
        return true;
    }

    public boolean isEquipped(String id) {
        CosmeticCatalog.Item item = CosmeticCatalog.byId(id);
        if (item == null) {
            return false;
        }
        return id.equals(this.player().equipped.get(CosmeticCatalog.slotKey(item.slot)));
    }

    public String equipped(String slotKey) {
        return this.player().equipped.get(slotKey);
    }

    public void toggleEquip(String id) {
        CosmeticCatalog.Item item = CosmeticCatalog.byId(id);
        if (item == null || !CosmeticSync.owns(id)) {
            return;
        }
        String slot = CosmeticCatalog.slotKey(item.slot);
        if (id.equals(this.player().equipped.get(slot))) {
            this.player().equipped.remove(slot);
        } else {
            this.player().equipped.put(slot, id);
        }
        this.save();
        CosmeticSync.markDirty();
    }

    /** Own equipped items exactly as stored locally (includes ones the server may reject). */
    public Map<String, String> equippedCopy() {
        Map<String, String> copy = this.player().equipped;
        return copy == null ? new LinkedHashMap<String, String>() : new LinkedHashMap<String, String>(copy);
    }

    /**
     * What to draw on the player with this nickname. Other players: only what the server reported for them.
     * Own player: own equipped items that the server accepts (free or granted), unless the server refused the nick.
     */
    public synchronized Map<String, String> equippedCopy(String playerName) {
        Map<String, String> out = new LinkedHashMap<String, String>();
        if (playerName == null || playerName.isEmpty()) {
            return out;
        }
        if (playerName.equalsIgnoreCase(CosmeticSync.ownNick())) {
            if (!CosmeticSync.selfVisible()) {
                return out;
            }
            for (String id : this.equippedCopy().values()) {
                CosmeticCatalog.Item item = CosmeticCatalog.byId(id);
                if (item != null && CosmeticSync.owns(id)) {
                    out.put(CosmeticCatalog.slotKey(item.slot), id);
                }
            }
            return out;
        }
        for (String id : CosmeticSync.nearby(playerName)) {
            CosmeticCatalog.Item item = CosmeticCatalog.byId(id);
            if (item != null) {
                out.put(CosmeticCatalog.slotKey(item.slot), id);
            }
        }
        return out;
    }

    public synchronized void save() {
        this.load();
        try {
            File f = this.file();
            File parent = f.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            try (FileWriter writer = new FileWriter(f, StandardCharsets.UTF_8);){
                GSON.toJson((Object)this.root, (Appendable)writer);
            }
            this.lastModified = f.lastModified();
            this.lastLength = f.length();
            this.lastCheckMillis = System.currentTimeMillis();
        }
        catch (Throwable throwable) {
            // empty catch block
        }
    }

    private static final class Root {
        Map<String, PlayerData> players = new HashMap<String, PlayerData>();

        private Root() {
        }
    }

    public static final class PlayerData {
        String name = "";
        List<String> owned = new ArrayList<String>();
        Map<String, String> equipped = new LinkedHashMap<String, String>();
    }
}
