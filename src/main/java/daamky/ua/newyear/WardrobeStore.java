package daamky.ua.newyear;

import java.util.Objects;

/** Direct access to the equipped items for the wardrobe screen. */
public final class WardrobeStore {
    private WardrobeStore() {
    }

    public static String equipped(CosmeticCatalog.Slot slot) {
        return NewYearStore.get().equipped(CosmeticCatalog.slotKey(slot));
    }

    public static void set(CosmeticCatalog.Slot slot, String id) {
        NewYearStore store = NewYearStore.get();
        String key = CosmeticCatalog.slotKey(slot);
        if (Objects.equals(store.equipped(key), id)) {
            return;
        }
        if (id == null) {
            store.player().equipped.remove(key);
        } else {
            store.player().equipped.put(key, id);
        }
        store.save();
        CosmeticSync.markDirty();
    }
}
