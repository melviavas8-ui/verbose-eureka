package daamky.hud;

import daamky.render.Gfx;
import daamky.render.SdfRect;
import daamky.render.Txt;
import daamky.ua.api.drag.core.ElementComponent;
import daamky.ua.api.drag.core.ElementManager;
import daamky.ua.api.drag.core.ElementScreen;
import daamky.ua.api.module.Module;
import daamky.ua.api.module.ModuleManager;
import daamky.ua.api.module.impl.combat.AuraModule;
import daamky.ua.api.module.impl.movement.Timer;
import daamky.ua.api.module.impl.visual.Hud;
import daamky.ua.manager.Manager;
import daamky.ua.utils.network.Network;
import daamky.ua.utils.render.item.RenderItem;
import daamky.ua.utils.render.item.RenderItemOptions;
import daamky.ua.utils.render.ui.Render2DCoordinateSpace;
import daamky.ua.utils.repository.staff.StaffUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import org.joml.Matrix3x2f;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Darklayer HUD elements using Daamky's persistent drag-position system. */
public final class DarklayerHud {
    private static final int PANEL = 0xD909090B;
    private static final int BORDER = 0xFF303035;
    private static final int WHITE = 0xFFF0F0F2;
    private static final int MUTED = 0xFF9A9AA1;
    private static final int DIM = 0xFF696970;
    private static final int ACCENT = 0xFFE5E5E8;

    private static final ElementManager ELEMENTS = ElementManager.getInstance();
    // Resolve sensible defaults against the active scaled screen; saved positions still take priority.
    private static final ElementComponent WATERMARK = register("watermark", "System Watermark", 12f, 10f);
    private static final ElementComponent ARRAY_LIST = register("arraylist", "System ArrayList", right(132f), 10f);
    private static final ElementComponent KEYBINDS = register("keybinds", "System Keybinds", 12f, 44f);
    private static final ElementComponent STAFF = register("staff", "System Staff", right(140f), 48f);
    private static final ElementComponent COORDS = register("coords", "System Coordinates", 12f, bottom(25f));
    private static final ElementComponent TIMER = register("timer", "System Timer", 12f, 135f);
    private static final ElementComponent TOTEMS = register("totems", "System Totems", right(64f), bottom(28f));
    private static final ElementComponent ARMOR = register("armor", "System Armor", right(96f), bottom(58f));
    private static final ElementComponent INVENTORY = register("inventory", "System Inventory", 12f, bottom(52f));
    private static final ElementComponent POTIONS = register("potions", "System Potions", right(146f), 132f);
    private static final ElementComponent TARGET = register("target", "System Target", centerX(136f), bottom(104f));

    private DarklayerHud() {
    }

    private static float right(float width) {
        return Math.max(12f, ElementScreen.current().width() - width - 12f);
    }

    private static float bottom(float height) {
        return Math.max(12f, ElementScreen.current().height() - height - 12f);
    }

    private static float centerX(float width) {
        return Math.max(12f, (ElementScreen.current().width() - width) * 0.5f);
    }

    private static ElementComponent register(String id, String title, float x, float y) {
        return ELEMENTS.register("hud.darklayer." + id, title, x, y).minimumSize(12f, 12f);
    }

    public static void render(GuiGraphics graphics) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || mc.options.hideGui) return;
        if (daamky.render.Fonts.regular() == null) return;

        Hud hud = Hud.getInstance();
        boolean chat = mc.screen instanceof ChatScreen;
        setVisibility(hud);
        ElementScreen screen = ElementScreen.current();
        ELEMENTS.frame(screen);
        if (chat) ELEMENTS.updateActiveElementFromMouse();

        Gfx.ctx = graphics;
        Gfx.scissor = null;
        Matrix3x2f matrix = Render2DCoordinateSpace.pose(graphics);

        RenderItem.beginFrame(graphics);
        try {
            drawWatermark(matrix, mc, hud);
            drawArrayList(matrix, hud, chat);
            drawKeybinds(matrix, chat);
            drawStaff(matrix, mc, chat);
            drawCoordinates(matrix, mc);
            drawTimer(matrix, chat);
            drawTotems(matrix, mc);
            drawArmor(matrix, mc);
            drawInventory(matrix, mc);
            drawPotions(matrix, mc, chat);
            drawTarget(matrix, mc, hud);
        } finally {
            RenderItem.flush();
            Gfx.scissor = null;
        }
        if (chat) ELEMENTS.renderEditorOverlay(graphics, screen);
    }

    private static void setVisibility(Hud hud) {
        WATERMARK.visible(hud == null || hud.guiWatermarkEnabled());
        ARRAY_LIST.visible(hud == null || hud.guiArrayListEnabled());
        KEYBINDS.visible(hud == null || hud.guiKeybindsEnabled());
        STAFF.visible(hud == null || hud.guiStaffViewerEnabled());
        COORDS.visible(hud == null || hud.guiCoordinatesEnabled());
        TIMER.visible(hud == null || hud.guiTimerEnabled());
        TOTEMS.visible(hud == null || hud.guiTotemsEnabled());
        ARMOR.visible(hud == null || hud.guiArmorEnabled());
        INVENTORY.visible(hud == null || hud.guiInventoryEnabled());
        POTIONS.visible(hud == null || hud.guiPotionsEnabled());
        TARGET.visible(hud == null || hud.guiTargetHudEnabled());
    }

    private static void place(ElementComponent element, float width, float height, ElementScreen screen) {
        element.size(width, height);
        element.clamp(screen);
    }

    private static void panel(Matrix3x2f m, float x, float y, float w, float h, float radius) {
        SdfRect.fill(m, x, y, w, h, radius, PANEL);
        SdfRect.border(m, x, y, w, h, radius, 0.8f, BORDER);
    }

    private static void text(Matrix3x2f m, String value, float x, float y, float size, int color) {
        if (value != null && !value.isEmpty()) Txt.reg(m, value, x, y, size, color);
    }

    private static void bold(Matrix3x2f m, String value, float x, float y, float size, int color) {
        if (value != null && !value.isEmpty()) Txt.bold(m, value, x, y, size, color);
    }

    private static void drawWatermark(Matrix3x2f m, Minecraft mc, Hud hud) {
        if (!WATERMARK.visible()) return;
        String user = mc.getUser().getName();
        int ping = -1;
        if (mc.getConnection() != null && mc.player != null) {
            PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
            if (info != null) ping = Math.max(0, info.getLatency());
        }
        String base = hud != null && hud.guiWatermarkLowercase() ? "daamky" : "DAAMKY";
        String value = base + "  /  " + user + "  /  " + mc.getFps() + " fps  /  "
                + (ping < 0 ? "-" : ping) + " ms  /  " + String.format(Locale.ROOT, "%.1f", Math.max(0f, Network.getTPS())) + " tps";
        float size = hud == null ? 7.5f : hud.guiWatermarkSize();
        float w = Txt.wReg(value, size) + 25f;
        float h = 24f;
        ElementScreen screen = ElementScreen.current();
        place(WATERMARK, w, h, screen);
        float x = WATERMARK.x(), y = WATERMARK.y();
        panel(m, x, y, w, h, 5f);
        bold(m, "D", x + 7f, y + 15.5f, 9f, ACCENT);
        text(m, value, x + 19f, y + 15.5f, size, WHITE);
    }

    private static void drawArrayList(Matrix3x2f m, Hud hud, boolean chat) {
        if (!ARRAY_LIST.visible()) return;
        ModuleManager manager = Manager.getModules();
        if (manager == null) return;
        List<Module> enabled = new ArrayList<>();
        for (Module module : manager.getModules()) {
            if (module != null && module.isEnabled() && !module.isHidden()
                    && !module.getName().equalsIgnoreCase("HUD")
                    && !module.getName().equalsIgnoreCase("Appearance")) enabled.add(module);
        }
        enabled.sort(Comparator.comparingDouble((Module module) -> Txt.wBold(module.getName(), 7.5f)).reversed());
        if (enabled.isEmpty() && chat) {
            place(ARRAY_LIST, 120f, 19f, ElementScreen.current());
            float x = ARRAY_LIST.x(), y = ARRAY_LIST.y();
            panel(m, x, y, 120f, 19f, 5f);
            bold(m, "Example Module", x + 7f, y + 12.5f, 7.5f, WHITE);
            return;
        }
        if (enabled.isEmpty()) return;

        float maxW = 120f;
        for (Module module : enabled) {
            String name = hud != null && hud.guiArrayListLowercase() ? module.getName().toLowerCase(Locale.ROOT) : module.getName();
            maxW = Math.max(maxW, Txt.wBold(name, 7.5f) + 18f);
        }
        float height = Math.min(enabled.size(), 8) * 22f - 3f;
        ElementScreen screen = ElementScreen.current();
        place(ARRAY_LIST, maxW, height, screen);
        float x = ARRAY_LIST.x(), y = ARRAY_LIST.y();
        int count = 0;
        for (Module module : enabled) {
            if (count++ >= 8) break;
            String name = hud != null && hud.guiArrayListLowercase() ? module.getName().toLowerCase(Locale.ROOT) : module.getName();
            float w = Txt.wBold(name, 7.5f) + 18f;
            float rowX = x + maxW - w;
            if (hud == null || hud.guiArrayListGlowEnabled()) SdfRect.glow(m, rowX, y, w, 19f, 5f, 3f, 0x28FFFFFF);
            panel(m, rowX, y, w, 19f, 5f);
            SdfRect.fill(m, rowX + w - 2f, y + 4f, 1f, 11f, 0.5f, 0xFFBEBEC4);
            bold(m, name, rowX + 7f, y + 12.5f, 7.5f, WHITE);
            y += 22f;
        }
    }

    private static void drawCoordinates(Matrix3x2f m, Minecraft mc) {
        if (!COORDS.visible()) return;
        String coords = String.format(Locale.ROOT, "X %.1f   Y %.1f   Z %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
        float w = Txt.wBold(coords, 7f) + 16f;
        place(COORDS, w, 21f, ElementScreen.current());
        float x = COORDS.x(), y = COORDS.y();
        panel(m, x, y, w, 21f, 5f);
        text(m, coords, x + 8f, y + 13.5f, 7f, WHITE);
    }

    private static void drawArmor(Matrix3x2f m, Minecraft mc) {
        if (!ARMOR.visible()) return;
        EquipmentSlot[] slots = {EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};
        place(ARMOR, 88f, 22f, ElementScreen.current());
        float x = ARMOR.x(), y = ARMOR.y();
        panel(m, x, y, 88f, 22f, 5f);
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = mc.player.getItemBySlot(slots[i]);
            if (!stack.isEmpty()) RenderItem.item(stack, x + 5f + i * 20f, y + 3f, 16f, RenderItemOptions.countNoDurability(1f));
            else SdfRect.fill(m, x + 12f + i * 20f, y + 10f, 2f, 2f, 1f, 0xFF44444A);
        }
    }

    private static void drawInventory(Matrix3x2f m, Minecraft mc) {
        if (!INVENTORY.visible()) return;
        place(INVENTORY, 126f, 47f, ElementScreen.current());
        float x = INVENTORY.x(), y = INVENTORY.y();
        panel(m, x, y, 126f, 47f, 5f);
        for (int i = 0; i < 27; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i + 9);
            int col = i % 9;
            int row = i / 9;
            float sx = x + 5f + col * 13f;
            float sy = y + 3f + row * 13f;
            if (stack.isEmpty()) SdfRect.fill(m, sx + 5f, sy + 5f, 1.5f, 1.5f, 0.75f, 0xFF303035);
            else RenderItem.item(stack, sx, sy, 12f, RenderItemOptions.defaults());
        }
    }

    private static void drawKeybinds(Matrix3x2f m, boolean chat) {
        if (!KEYBINDS.visible()) return;
        ModuleManager manager = Manager.getModules();
        if (manager == null) return;
        List<Module> bound = new ArrayList<>();
        for (Module module : manager.getModules()) {
            if (module != null && module.isEnabled() && module.getBind().isBound() && !module.isHidden()) bound.add(module);
        }
        bound.sort(Comparator.comparing(module -> module.getName().toLowerCase(Locale.ROOT)));
        int count = Math.min(5, bound.size());
        if (count == 0 && !chat) return;
        count = Math.max(1, count);
        float height = 18f + count * 13f;
        place(KEYBINDS, 126f, height, ElementScreen.current());
        float x = KEYBINDS.x(), y = KEYBINDS.y();
        panel(m, x, y, 126f, height, 5f);
        text(m, "KEYBINDS", x + 7f, y + 12f, 5.8f, MUTED);
        float rowY = y + 24f;
        if (bound.isEmpty()) {
            text(m, "Example Module", x + 7f, rowY, 6.5f, WHITE);
            text(m, "[R]", x + 119f - Txt.wReg("[R]", 5.8f), rowY, 5.8f, MUTED);
        } else {
            for (int i = 0; i < count; i++) {
                Module module = bound.get(i);
                String key = "[" + module.getBind().getDisplayName() + "]";
                text(m, clip(module.getName(), 76f, 6.5f), x + 7f, rowY, 6.5f, WHITE);
                text(m, key, x + 119f - Txt.wReg(key, 5.8f), rowY, 5.8f, MUTED);
                rowY += 13f;
            }
        }
    }

    private static void drawStaff(Matrix3x2f m, Minecraft mc, boolean chat) {
        if (!STAFF.visible() || mc.getConnection() == null || mc.level == null) return;
        List<String> names = new ArrayList<>();
        for (PlayerInfo info : mc.getConnection().getOnlinePlayers()) {
            String name = info.getProfile().name();
            if (mc.player != null && name.equals(mc.player.getGameProfile().name())) continue;
            if (StaffUtils.isStaff(name)) {
                boolean vanished = info.getGameMode() == GameType.SPECTATOR;
                names.add(name + (vanished ? "  • vanish" : "  • staff"));
            }
        }
        if (names.isEmpty() && chat) names.add("Example Staff  • staff");
        if (names.isEmpty()) return;
        int count = Math.min(3, names.size());
        float height = 18f + count * 13f;
        place(STAFF, 128f, height, ElementScreen.current());
        float x = STAFF.x(), y = STAFF.y();
        panel(m, x, y, 128f, height, 5f);
        text(m, "STAFF ONLINE", x + 7f, y + 12f, 5.8f, MUTED);
        for (int i = 0; i < count; i++) text(m, clip(names.get(i), 112f, 6.5f), x + 7f, y + 25f + i * 13f, 6.5f, WHITE);
    }

    private static void drawTimer(Matrix3x2f m, boolean chat) {
        if (!TIMER.visible()) return;
        Timer timer = Manager.getModules() == null ? null : Manager.getModules().getByType(Timer.class).orElse(null);
        boolean active = timer != null && timer.isEnabled();
        if (!active && !chat) return;
        float multiplier = active ? Timer.getCurrentMultiplier() : 1f;
        String value = String.format(Locale.ROOT, "%.2fx", multiplier);
        place(TIMER, 96f, 22f, ElementScreen.current());
        float x = TIMER.x(), y = TIMER.y();
        panel(m, x, y, 96f, 22f, 5f);
        text(m, "TIMER", x + 8f, y + 10f, 6f, MUTED);
        bold(m, value, x + 88f - Txt.wBold(value, 7f), y + 10f, 7f, WHITE);
        float ratio = Math.max(0f, Math.min(1f, multiplier / 10f));
        SdfRect.fill(m, x + 8f, y + 16f, 80f, 2f, 1f, 0xFF29292E);
        SdfRect.fill(m, x + 8f, y + 16f, 80f * ratio, 2f, 1f, ACCENT);
    }

    private static void drawTotems(Matrix3x2f m, Minecraft mc) {
        if (!TOTEMS.visible()) return;
        int count = 0;
        for (int i = 0; i < 36; i++) {
            ItemStack stack = mc.player.getInventory().getItem(i);
            if (stack.is(Items.TOTEM_OF_UNDYING)) count += stack.getCount();
        }
        if (mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) count += mc.player.getOffhandItem().getCount();
        place(TOTEMS, 56f, 24f, ElementScreen.current());
        float x = TOTEMS.x(), y = TOTEMS.y();
        panel(m, x, y, 56f, 24f, 5f);
        text(m, "TOTEM", x + 7f, y + 14.5f, 6f, MUTED);
        bold(m, Integer.toString(count), x + 7f, y + 21f, 7f, WHITE);
    }

    private static void drawPotions(Matrix3x2f m, Minecraft mc, boolean chat) {
        if (!POTIONS.visible()) return;
        List<MobEffectInstance> effects = new ArrayList<>(mc.player.getActiveEffects());
        if (effects.isEmpty()) return;
        effects.sort((a, b) -> {
            boolean goodA = a.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL;
            boolean goodB = b.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL;
            if (goodA != goodB) return goodA ? -1 : 1;
            return Integer.compare(b.getDuration(), a.getDuration());
        });
        float width = 138f;
        float height = 20f + Math.min(effects.size(), 6) * 15f;
        place(POTIONS, width, height, ElementScreen.current());
        float x = POTIONS.x(), y = POTIONS.y();
        panel(m, x, y, width, height, 5f);
        text(m, "EFFECTS", x + 8f, y + 13f, 6f, MUTED);
        float rowY = y + 27f;
        int shown = 0;
        for (MobEffectInstance effect : effects) {
            if (shown++ >= 6) break;
            String name = effect.getEffect().value().getDisplayName().getString();
            int dot = effect.getEffect().value().getCategory() == MobEffectCategory.BENEFICIAL ? 0xFF74CC92
                    : effect.getEffect().value().getCategory() == MobEffectCategory.HARMFUL ? 0xFFE26868 : 0xFF96969E;
            SdfRect.fill(m, x + 8f, rowY - 5f, 3f, 3f, 1.5f, dot);
            int seconds = effect.isInfiniteDuration() ? -1 : effect.getDuration() / 20;
            String time = seconds < 0 ? "∞" : String.format(Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
            String amplifier = effect.getAmplifier() > 0 ? " " + (effect.getAmplifier() + 1) : "";
            text(m, clip(name + amplifier, 82f, 6.7f), x + 15f, rowY, 6.7f, WHITE);
            text(m, time, x + width - 8f - Txt.wReg(time, 6.3f), rowY, 6.3f, MUTED);
            rowY += 15f;
        }
    }

    private static void drawTarget(Matrix3x2f m, Minecraft mc, Hud hud) {
        if (!TARGET.visible()) return;
        AuraModule aura = AuraModule.getInstance();
        LivingEntity target = aura != null && aura.isEnabled() ? AuraModule.target : null;
        if (target == null && mc.crosshairPickEntity instanceof LivingEntity living && living.isAlive()) target = living;
        boolean preview = hud != null && hud.guiTargetHudTestEnabled();
        if (target == null && !preview) return;
        String name = target == null ? "Target Preview" : clip(target.getName().getString(), 88f, 7.5f);
        float maxHealth = target == null ? 20f : Math.max(1f, target.getMaxHealth());
        float health = target == null ? 15f : Math.max(0f, target.getHealth());
        float absorption = target == null ? 0f : Math.max(0f, target.getAbsorptionAmount());
        float ratio = Math.max(0f, Math.min(1f, health / maxHealth));
        float absorptionRatio = Math.max(0f, Math.min(1f, absorption / maxHealth));
        place(TARGET, 136f, 39f, ElementScreen.current());
        float x = TARGET.x(), y = TARGET.y();
        panel(m, x, y, 136f, 39f, 5f);
        bold(m, name, x + 9f, y + 14f, 7.5f, WHITE);
        String hp = String.format(Locale.ROOT, "%.1f / %.1f HP", health, maxHealth);
        text(m, hp, x + 9f, y + 26f, 6.3f, MUTED);
        SdfRect.fill(m, x + 9f, y + 31f, 118f, 3f, 1.5f, 0xFF29292E);
        SdfRect.fill(m, x + 9f, y + 31f, 118f * ratio, 3f, 1.5f, ACCENT);
        if (absorptionRatio > 0.005f) SdfRect.fill(m, x + 9f, y + 31f, 118f * absorptionRatio, 3f, 1.5f, 0xFFF0C454);
    }

    private static String clip(String value, float maxWidth, float size) {
        if (value == null) return "";
        String out = value;
        while (!out.isEmpty() && Txt.wReg(out, size) > maxWidth) out = out.substring(0, out.length() - 1);
        return out.equals(value) ? out : out + "…";
    }
}
