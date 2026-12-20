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
    private final Random random = new Random();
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
            if (d.advent == null) {
                d.advent = new ArrayList<String>();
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

    public int coins() {
        return this.player().coins;
    }

    public boolean owns(String id) {
        return id != null && this.player().owned.contains(id);
    }

    public boolean canClaimDaily() {
        LocalDate today = LocalDate.now(NewYearCalendar.MOSCOW);
        String stamp = today.toString();
        PlayerData d = this.player();
        return !stamp.equals(d.lastDaily);
    }

    public DailyResult claimDaily() {
        PlayerData d = this.player();
        String today = LocalDate.now(NewYearCalendar.MOSCOW).toString();
        if (today.equals(d.lastDaily)) {
            return null;
        }
        boolean yesterday = false;
        try {
            if (!d.lastDaily.isEmpty()) {
                yesterday = LocalDate.parse(d.lastDaily).plusDays(1L).toString().equals(today);
            }
        }
        catch (Throwable throwable) {
            // empty catch block
        }
        int amount = 35 + this.random.nextInt(116);
        d.streak = yesterday ? d.streak + 1 : 1;
        d.lastDaily = today;
        d.coins += amount;
        this.save();
        return new DailyResult(amount, d.streak);
    }

    public boolean adventClaimed(int day) {
        PlayerData d = this.player();
        this.resetAdventYear(d);
        return d.advent.contains(String.valueOf(day));
    }

    public boolean adventAvailable(int day) {
        int today = NewYearCalendar.adventToday();
        return today > 0 && day >= 1 && day <= 25 && day <= today && !this.adventClaimed(day);
    }

    private void resetAdventYear(PlayerData d) {
        int year = NewYearCalendar.adventYear();
        if (d.adventYear != year) {
            d.adventYear = year;
            d.advent.clear();
            this.save();
        }
    }

    public AdventResult claimAdvent(int day) {
        Object message;
        PlayerData d = this.player();
        this.resetAdventYear(d);
        if (!this.adventAvailable(day)) {
            return null;
        }
        String rewardId = null;
        int coins = 0;
        if (day == 25) {
            ArrayList<CosmeticCatalog.Item> missing = new ArrayList<CosmeticCatalog.Item>();
            for (CosmeticCatalog.Item item : CosmeticCatalog.items()) {
                if (d.owned.contains(item.id)) continue;
                missing.add(item);
            }
            if (!missing.isEmpty()) {
                CosmeticCatalog.Item gift = (CosmeticCatalog.Item)missing.get(this.random.nextInt(missing.size()));
                d.owned.add(gift.id);
                rewardId = gift.id;
                message = gift.name;
            } else {
                coins = 300;
                message = "300 \u043c\u043e\u043d\u0435\u0442";
            }
        } else {
            coins = 25 + this.random.nextInt(46) + (day % 7 == 0 ? 70 : 0);
            message = coins + " \u043c\u043e\u043d\u0435\u0442";
        }
        d.coins += coins;
        d.advent.add(String.valueOf(day));
        this.save();
        return new AdventResult(day, coins, rewardId, (String)message);
    }

    public boolean buy(String id) {
        CosmeticCatalog.Item item = CosmeticCatalog.byId(id);
        if (item == null) {
            return false;
        }
        PlayerData d = this.player();
        if (d.owned.contains(id) || d.coins < item.price()) {
            return false;
        }
        d.coins -= item.price();
        d.owned.add(id);
        d.equipped.put(CosmeticCatalog.slotKey(item.slot), id);
        this.save();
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
        if (item == null || !this.player().owned.contains(id)) {
            return;
        }
        String slot = CosmeticCatalog.slotKey(item.slot);
        if (id.equals(this.player().equipped.get(slot))) {
            this.player().equipped.remove(slot);
        } else {
            this.player().equipped.put(slot, id);
        }
        this.save();
    }

    public Map<String, String> equippedCopy() {
        return this.equippedCopy(this.key());
    }

    /**
     * Returns a copy of the equipped cosmetics of any player listed in the
     * shared config, so cosmetics are visible on every player and not only
     * on the local client player.
     */
    public synchronized Map<String, String> equippedCopy(String playerName) {
        this.load();
        if (playerName == null || playerName.isEmpty()) {
            return new LinkedHashMap<String, String>();
        }
        PlayerData data = this.root.players.get(playerName);
        if (data == null) {
            String wanted = playerName.trim();
            for (PlayerData candidate : this.root.players.values()) {
                if (candidate == null) continue;
                if (wanted.equals(candidate.name)) {
                    data = candidate;
                    break;
                }
            }
        }
        if (data == null || data.equipped == null || data.equipped.isEmpty()) {
            return new LinkedHashMap<String, String>();
        }
        return new LinkedHashMap<String, String>(data.equipped);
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
        int coins;
        String lastDaily = "";
        int streak;
        List<String> owned = new ArrayList<String>();
        Map<String, String> equipped = new LinkedHashMap<String, String>();
        int adventYear;
        List<String> advent = new ArrayList<String>();

        public int coins() {
            return this.coins;
        }

        public int streak() {
            return this.streak;
        }
    }

    public static final class DailyResult {
        public final int amount;
        public final int streak;

        DailyResult(int amount, int streak) {
            this.amount = amount;
            this.streak = streak;
        }
    }

    public static final class AdventResult {
        public final int day;
        public final int coins;
        public final String cosmeticId;
        public final String message;

        AdventResult(int day, int coins, String cosmeticId, String message) {
            this.day = day;
            this.coins = coins;
            this.cosmeticId = cosmeticId;
            this.message = message;
        }
    }
}

