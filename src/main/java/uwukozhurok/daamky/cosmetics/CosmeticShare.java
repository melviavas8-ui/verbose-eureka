package uwukozhurok.daamky.cosmetics;

import com.google.gson.JsonArray;
import daamky.ua.newyear.CosmeticSync;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;

/**
 * Sends the wardrobe's 3D cosmetics through the Daamky server as ids "q.slot.value" and rebuilds
 * them for other players. Colour is "q.slotc.rrggbb|rainbow", size "q.slots.percent".
 */
public final class CosmeticShare {
    private static final Map<String, CosmeticState> BUILT = new HashMap<>();

    private CosmeticShare() {
    }

    public static void append(JsonArray out) {
        try {
            CosmeticState s = CosmeticState.b();
            if (s.hat() != null) {
                put(out, "hat", s.hat());
                colour(out, "hat", s.hatTint());
                size(out, "hat", s.hatSize());
            }
            boolean acc = false;
            acc |= worn(out, "face", s.face());
            acc |= worn(out, "back", s.back());
            acc |= worn(out, "hands", s.hands());
            acc |= worn(out, "feet", s.feet());
            if (acc) {
                colour(out, "acc", s.accTint());
                out.add("q.acch." + (s.accHelmet() ? "1" : "0"));
            }
            if (s.wings() != null) {
                put(out, "wings", s.wings());
                colour(out, "wings", s.wingsTint());
                size(out, "wings", s.wingsSize());
            }
            if (s.pet() != null) {
                put(out, "pet", s.pet());
                colour(out, "pet", s.petTint());
            }
            if (s.sword() != null) {
                put(out, "sword", s.sword());
                colour(out, "sword", s.swordTint());
                size(out, "sword", s.swordSize());
            }
            if (s.model() != null) {
                put(out, "model", s.model());
                colour(out, "model", s.modelTint());
            }
        } catch (Throwable t) {
            System.err.println("[Daamky] cosmetic share failed: " + t);
        }
    }

    private static void put(JsonArray out, String slot, Enum<?> value) {
        out.add("q." + slot + "." + value.name().toLowerCase(Locale.ROOT));
    }

    private static boolean worn(JsonArray out, String slot, Enum<?> value) {
        if (value == null || value.name().equals("NONE")) return false;
        put(out, slot, value);
        return true;
    }

    private static void colour(JsonArray out, String slot, CosmeticState.Data data) {
        out.add("q." + slot + "c." + (data.rainbow() ? "rainbow" : String.format(Locale.ROOT, "%06x", data.rgb() & 0xFFFFFF)));
    }

    private static void size(JsonArray out, String slot, float value) {
        out.add("q." + slot + "s." + Math.round(value * 100f));
    }

    /** What another player wears, or null. Plugged into CosmeticStateCache. */
    public static CosmeticState remote(UUID uuid) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) return null;
        Player player = mc.level.getPlayerByUUID(uuid);
        if (player == null) return null;
        List<String> ids = CosmeticSync.nearby(player.getGameProfile().name());
        Map<String, String> map = new HashMap<>();
        for (String id : ids) {
            String[] p = id.split("\\.");
            if (p.length == 3 && p[0].equals("q")) map.put(p[1], p[2]);
        }
        if (map.isEmpty()) return null;
        if (BUILT.size() > 256) BUILT.clear();
        return BUILT.computeIfAbsent(String.join(",", ids), key -> build(map));
    }

    private static <E extends Enum<E>> E read(Map<String, String> map, String slot, Class<E> type, E fallback) {
        String v = map.get(slot);
        if (v != null) {
            for (E e : type.getEnumConstants()) {
                if (e.name().equalsIgnoreCase(v)) return e;
            }
        }
        return fallback;
    }

    private static CosmeticState.Data tint(Map<String, String> map, String slot) {
        String v = map.get(slot + "c");
        if (v == null) return CosmeticState.Data.a;
        if (v.equals("rainbow")) return new CosmeticState.Data(0, true);
        try {
            return new CosmeticState.Data(Integer.parseInt(v, 16) & 0xFFFFFF, false);
        } catch (NumberFormatException e) {
            return CosmeticState.Data.a;
        }
    }

    private static float scale(Map<String, String> map, String slot) {
        try {
            int v = Integer.parseInt(map.getOrDefault(slot + "s", "100"));
            return Math.max(50, Math.min(200, v)) / 100f;
        } catch (NumberFormatException e) {
            return 1f;
        }
    }

    private static CosmeticState build(Map<String, String> m) {
        return new CosmeticState(
                read(m, "hat", HatFeature.Mode.class, null), tint(m, "hat"), scale(m, "hat"),
                read(m, "face", AccessoriesFeature.Mode3.class, AccessoriesFeature.Mode3.NONE),
                read(m, "back", AccessoriesFeature.Mode2.class, AccessoriesFeature.Mode2.NONE),
                read(m, "hands", AccessoriesFeature.Mode.class, AccessoriesFeature.Mode.NONE),
                read(m, "feet", AccessoriesFeature.Mode4.class, AccessoriesFeature.Mode4.NONE),
                tint(m, "acc"), !"0".equals(m.get("acch")),
                read(m, "wings", WingsFeature.Mode.class, null), tint(m, "wings"), scale(m, "wings"),
                read(m, "pet", PetsFeature.Mode2.class, null), tint(m, "pet"),
                read(m, "sword", SwordsFeature.Mode.class, null), tint(m, "sword"), scale(m, "sword"),
                read(m, "model", ModelsFeature.Mode.class, null), tint(m, "model"));
    }
}
