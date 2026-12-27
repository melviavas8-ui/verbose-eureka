package daamky.ua.newyear;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;

/**
 * Talks to the cosmetics server (api.daamkydlc.online).
 *
 * All cosmetics are free. The server decides what is shown to other players: the client only draws what the
 * server returned for nearby nicknames.
 * All network work is asynchronous and never blocks the render or tick thread.
 */
public final class CosmeticSync {
    private static final String BASE = "https://api.daamkydlc.online/v1/";
    private static final Pattern TOKEN_RE = Pattern.compile("^[A-Za-z0-9_-]{32,128}$");
    private static final Pattern NICK_RE = Pattern.compile("^[A-Za-z0-9_]{3,16}$");
    private static final long SYNC_MS = 45_000L;
    private static final long DIRTY_MS = 2_000L;
    private static final long NEW_PLAYER_MS = 10_000L;
    private static final String PREFIX = "\u00a76[Daamky] \u00a7f";

    private static final CosmeticSync INSTANCE = new CosmeticSync();
    private static final Gson GSON = new Gson();
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .build();

    // Snapshot published to other threads.
    private volatile Set<String> free = Collections.emptySet();
    private volatile Set<String> owned = Collections.emptySet();
    private volatile Map<String, List<String>> nearby = Collections.emptyMap();
    private volatile boolean hasData;
    private volatile String presence = "";

    private String token;
    private volatile String session;
    private volatile boolean stopped;
    private volatile boolean busy;
    private volatile boolean dirty;
    private long lastSyncMs;
    private Set<String> requested = new HashSet<String>();
    private String lastRejectedKey = "";
    private String lastPresenceNote = "";

    private CosmeticSync() {
    }

    // ---------------------------------------------------------------- public API

    /** Called every client tick from the main thread. */
    public static void tick() {
        uwukozhurok.daamky.cosmetics.DaamkyWardrobe.mirror();
        try {
            INSTANCE.doTick();
        } catch (Throwable ignored) {
            // never break the game loop because of cosmetics
        }
    }

    /** True if the item can be worn by this player (free or granted by the server). */
    public static boolean owns(String id) {
        if (id == null) {
            return false;
        }
        if (CosmeticCatalog.byId(id) == null) {
            return false;
        }
        // Everything is free; once the server answered, only ids it knows can be worn.
        return !INSTANCE.hasData || INSTANCE.free.contains(id) || INSTANCE.owned.contains(id);
    }

    /** Cosmetic ids the server reported for a nearby player (lower-cased nickname), empty if none. */
    public static List<String> nearby(String nick) {
        if (nick == null) {
            return Collections.emptyList();
        }
        List<String> ids = INSTANCE.nearby.get(nick.toLowerCase(Locale.ROOT));
        return ids == null ? Collections.<String>emptyList() : ids;
    }

    /** True if the server currently accepts our own cosmetics for display. */
    public static boolean selfVisible() {
        String p = INSTANCE.presence;
        return !"nick_taken".equals(p) && !"bad_nick".equals(p);
    }

    /** Own nickname as the server sees it. */
    public static String ownNick() {
        try {
            Minecraft mc = Minecraft.getInstance();
            if (mc != null && mc.getUser() != null) {
                return mc.getUser().getName();
            }
        } catch (Throwable ignored) {
            // ignore
        }
        return "";
    }

    /** Call after any change of equipped items so the server learns about it quickly. */
    public static void markDirty() {
        INSTANCE.dirty = true;
    }

    public static boolean loginPending() { return INSTANCE.busy; }

    public static boolean menuReady() {
        return !INSTANCE.busy && connected() && INSTANCE.session != null && !INSTANCE.session.isBlank();
    }

    public static void menuLogin() {
        if (INSTANCE.busy) return;
        INSTANCE.session = null;
        INSTANCE.hasData = false;
        INSTANCE.stopped = false;
        try {
            uwukozhurok.daamky.cosmetics.DaamkyWardrobe.mirror();
            INSTANCE.send(Minecraft.getInstance(), ownNick(), Set.of(), System.currentTimeMillis());
        } catch (RuntimeException ex) {
            INSTANCE.busy = false;
        }
    }

    public static boolean connected() {
        return INSTANCE.hasData && !INSTANCE.stopped;
    }

    /** The recovery code is the token itself; keep it private. */
    public static synchronized String recoveryCode() {
        return INSTANCE.token();
    }

    /** Replaces the token with a recovery code from another device. Returns false if the code is malformed. */
    public static synchronized boolean importRecoveryCode(String code) {
        if (code == null) {
            return false;
        }
        String c = code.trim();
        if (!TOKEN_RE.matcher(c).matches()) {
            return false;
        }
        INSTANCE.token = c;
        INSTANCE.writeToken(c);
        INSTANCE.session = null;
        INSTANCE.stopped = false;
        INSTANCE.hasData = false;
        INSTANCE.nearby = Collections.emptyMap();
        return true;
    }

    // ---------------------------------------------------------------- tick

    private void doTick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.player == null || mc.level == null) {
            return;
        }
        long now = System.currentTimeMillis();
        if (this.stopped || this.busy) {
            return;
        }
        String nick = ownNick();
        Set<String> names = this.nearbyNames(mc, nick);
        boolean newcomers = false;
        for (String n : names) {
            if (!this.requested.contains(n)) {
                newcomers = true;
                break;
            }
        }
        long since = now - this.lastSyncMs;
        boolean due = this.session == null
                ? since >= 5_000L
                : since >= SYNC_MS
                        || (this.dirty && since >= DIRTY_MS)
                        || (newcomers && since >= NEW_PLAYER_MS);
        if (!due) {
            return;
        }
        this.send(mc, nick, names, now);
    }

    private Set<String> nearbyNames(Minecraft mc, String own) {
        Set<String> names = new LinkedHashSet<String>();
        if (NICK_RE.matcher(own).matches()) {
            names.add(own.toLowerCase(Locale.ROOT));
        }
        for (AbstractClientPlayer p : mc.level.players()) {
            String n = p.getScoreboardName();
            if (n != null && NICK_RE.matcher(n).matches()) {
                names.add(n.toLowerCase(Locale.ROOT));
            }
            if (names.size() >= 64) {
                break;
            }
        }
        return names;
    }

    // ---------------------------------------------------------------- network

    private void send(Minecraft mc, String nick, Set<String> names, long now) {
        this.busy = true;
        this.dirty = false;
        this.lastSyncMs = now;
        this.requested = new HashSet<String>(names);

        JsonObject body = new JsonObject();
        body.addProperty("token", this.token());
        body.addProperty("nick", nick);
        JsonArray eq = new JsonArray();
        for (String id : NewYearStore.get().equippedCopy().values()) {
            if (id != null) {
                eq.add(id);
            }
        }
        uwukozhurok.daamky.cosmetics.CosmeticShare.append(eq);
        body.add("equipped", eq);
        boolean hello = this.session == null;
        if (!hello) {
            body.addProperty("session", this.session);
            JsonArray near = new JsonArray();
            for (String n : names) {
                near.add(n);
            }
            body.add("nearby", near);
        }
        HttpRequest request = HttpRequest.newBuilder(URI.create(BASE + (hello ? "hello" : "sync")))
                .timeout(Duration.ofSeconds(10))
                .header("content-type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(body), StandardCharsets.UTF_8))
                .build();
        HTTP.sendAsync(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8))
                .whenComplete((resp, err) -> {
                    try {
                        if (err != null || resp == null) {
                            this.lastSyncMs = System.currentTimeMillis() + 25_000L;
                            return;
                        }
                        this.handle(hello, resp.statusCode(), resp.body());
                    } catch (Throwable ignored) {
                        // malformed answer: try again later
                        this.lastSyncMs = System.currentTimeMillis() + 25_000L;
                    } finally {
                        this.busy = false;
                    }
                });
    }

    private void handle(boolean hello, int status, String text) {
        if (status == 409) {
            this.stopped = true;
            this.hasData = false;
            this.nearby = Collections.emptyMap();
            this.chat("\u00a7c\u0422\u043e\u043a\u0435\u043d \u043a\u043e\u0441\u043c\u0435\u0442\u0438\u043a\u0438 "
                    + "\u043e\u0442\u043a\u0440\u044b\u0442 \u043d\u0430 \u0434\u0440\u0443\u0433\u043e\u043c "
                    + "\u0443\u0441\u0442\u0440\u043e\u0439\u0441\u0442\u0432\u0435. \u0421\u0438\u043d\u0445\u0440"
                    + "\u043e\u043d\u0438\u0437\u0430\u0446\u0438\u044f \u043e\u0442\u043a\u043b\u044e\u0447\u0435"
                    + "\u043d\u0430 \u0434\u043e \u043f\u0435\u0440\u0435\u0437\u0430\u043f\u0443\u0441\u043a\u0430.");
            return;
        }
        if (status != 200) {
            this.lastSyncMs = System.currentTimeMillis() + 25_000L;
            return;
        }
        JsonObject o = JsonParser.parseString(text).getAsJsonObject();
        if (hello && o.has("session")) {
            this.session = o.get("session").getAsString();
        }
        if (o.has("free")) {
            this.free = strings(o, "free");
        }
        if (o.has("owned")) {
            this.owned = strings(o, "owned");
        }
        if (o.has("nearby") && o.get("nearby").isJsonObject()) {
            Map<String, List<String>> map = new HashMap<String, List<String>>();
            for (Map.Entry<String, JsonElement> e : o.getAsJsonObject("nearby").entrySet()) {
                List<String> ids = new ArrayList<String>(strings(e.getValue()));
                if (!ids.isEmpty()) {
                    map.put(e.getKey().toLowerCase(Locale.ROOT), ids);
                }
            }
            this.nearby = map;
        }
        this.hasData = true;
        this.presence = o.has("presence") ? o.get("presence").getAsString() : "";
        this.notices(strings(o, "rejected"));
    }

    private void notices(Set<String> rejected) {
        String p = this.presence;
        String note = p;
        if (!note.equals(this.lastPresenceNote)) {
            this.lastPresenceNote = note;
            if ("nick_taken".equals(p)) {
                this.chat("\u00a7c\u041d\u0438\u043a \u0437\u0430\u043d\u044f\u0442 \u0434\u0440\u0443\u0433\u0438\u043c "
                        + "\u0438\u0433\u0440\u043e\u043a\u043e\u043c Daamky: \u0432\u0430\u0448\u0430 "
                        + "\u043a\u043e\u0441\u043c\u0435\u0442\u0438\u043a\u0430 \u043d\u0435 "
                        + "\u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0435\u0442\u0441\u044f "
                        + "\u0434\u0440\u0443\u0433\u0438\u043c.");
            } else if ("bad_nick".equals(p)) {
                this.chat("\u00a7c\u041d\u0438\u043a \u0441\u043e\u0434\u0435\u0440\u0436\u0438\u0442 "
                        + "\u043d\u0435\u0434\u043e\u043f\u0443\u0441\u0442\u0438\u043c\u044b\u0435 "
                        + "\u0441\u0438\u043c\u0432\u043e\u043b\u044b: \u043a\u043e\u0441\u043c\u0435\u0442\u0438\u043a\u0430 "
                        + "\u043d\u0435 \u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0435\u0442\u0441\u044f "
                        + "\u0434\u0440\u0443\u0433\u0438\u043c.");
            }
        }
        String key = String.join(",", rejected);
        if (!key.equals(this.lastRejectedKey)) {
            this.lastRejectedKey = key;
            if (!rejected.isEmpty()) {
                List<String> names = new ArrayList<String>();
                for (String id : rejected) {
                    CosmeticCatalog.Item item = CosmeticCatalog.byId(id);
                    names.add(item == null ? id : item.name);
                }
                this.chat("\u00a7e\u041a\u043e\u0441\u043c\u0435\u0442\u0438\u043a\u0430 \u043d\u0435 "
                        + "\u043f\u043e\u043a\u0430\u0437\u044b\u0432\u0430\u0435\u0442\u0441\u044f "
                        + "\u0434\u0440\u0443\u0433\u0438\u043c \u0438\u0433\u0440\u043e\u043a\u0430\u043c "
                        + "(\u043d\u0435\u0442 \u0432 \u0432\u0430\u0448\u0435\u0439 \u043a\u043e\u043b\u043b\u0435"
                        + "\u043a\u0446\u0438\u0438): \u00a7f" + String.join(", ", names));
            }
        }
    }

    private void chat(String message) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null) {
            return;
        }
        mc.execute(() -> {
            try {
                if (mc.player != null && mc.gui != null) {
                    mc.gui.getChat().addMessage(Component.literal(PREFIX + message));
                }
            } catch (Throwable ignored) {
                // ignore
            }
        });
    }

    // ---------------------------------------------------------------- helpers

    private static Set<String> strings(JsonObject o, String key) {
        return o.has(key) ? strings(o.get(key)) : Collections.<String>emptySet();
    }

    private static Set<String> strings(JsonElement e) {
        Set<String> out = new LinkedHashSet<String>();
        if (e != null && e.isJsonArray()) {
            for (JsonElement x : e.getAsJsonArray()) {
                if (x.isJsonPrimitive()) {
                    out.add(x.getAsString());
                }
            }
        }
        return out;
    }

    private synchronized String token() {
        if (this.token != null) {
            return this.token;
        }
        File f = this.tokenFile();
        try {
            if (f.exists()) {
                String t = Files.readString(f.toPath(), StandardCharsets.UTF_8).trim();
                if (TOKEN_RE.matcher(t).matches()) {
                    this.token = t;
                    return t;
                }
            }
        } catch (Throwable ignored) {
            // regenerate below
        }
        byte[] raw = new byte[36];
        new SecureRandom().nextBytes(raw);
        this.token = Base64.getUrlEncoder().withoutPadding().encodeToString(raw);
        this.writeToken(this.token);
        return this.token;
    }

    private void writeToken(String t) {
        try {
            File f = this.tokenFile();
            File parent = f.getParentFile();
            if (parent != null && !parent.exists()) {
                parent.mkdirs();
            }
            Files.writeString(f.toPath(), t, StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
            // the token still works for this session
        }
    }

    private File tokenFile() {
        File dir;
        try {
            Minecraft mc = Minecraft.getInstance();
            dir = mc != null && mc.gameDirectory != null ? new File(mc.gameDirectory, "config") : new File("config");
        } catch (Throwable t) {
            dir = new File("config");
        }
        return new File(dir, "daamky_cosmetics_token.txt");
    }
}
