package daamky.training;

import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelResource;

import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.zip.ZipInputStream;

public final class Training {
    enum Tier {
        EASY("Лёгкая", "beginner"), NORMAL("Средняя", "average"), HARD("Сложная", "expert");
        final String label, preset;
        Tier(String label, String preset) { this.label = label; this.preset = preset; }
    }

    private static volatile Training active;
    private final Path folder;
    private final Tier tier;
    private volatile MinecraftServer server;
    private volatile UUID opponent;
    private String name;
    private int waited, joinedTicks;
    private java.lang.reflect.Method diedTick;
    private boolean finished;

    private Training(Path folder, Tier tier) {
        this.folder = folder;
        this.tier = tier;
    }

    public static boolean isOpponent(LivingEntity entity) {
        Training t = active;
        return t != null && entity.getUUID().equals(t.opponent)
            && Minecraft.getInstance().getSingleplayerServer() == t.server;
    }

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTING.register(s -> {
            Training t = active;
            if (t != null && !s.isDedicatedServer() && t.folder.equals(
                    s.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize())) t.server = s;
        });
        ServerTickEvents.END_SERVER_TICK.register(s -> {
            Training t = active;
            if (t != null && s == t.server && !t.finished) {
                try { t.tick(); }
                catch (RuntimeException ex) {
                    t.finished = true;
                    LogUtils.getLogger().error("Training setup failed", ex);
                    s.getPlayerList().broadcastSystemMessage(Component.literal("Ошибка тренировки. Проверь latest.log"), false);
                }
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> {
            Training t = active;
            if (t != null && t.server == s) {
                active = null;
                // Wait for the integrated server to close the level lock.
                CompletableFuture.runAsync(() -> {
                    try { s.getRunningThread().join(); t.cleanup(); }
                    catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
                });
            }
        });
    }

    static void open(Minecraft mc, TrainingScreen screen, Tier tier) {
        String id = "Daamky-Training-" + UUID.randomUUID();
        Training t = new Training(mc.getLevelSource().getLevelPath(id).toAbsolutePath().normalize(), tier);
        CompletableFuture.runAsync(() -> {
            try {
                Files.createDirectory(t.folder);
                try { t.extract(); }
                catch (IOException | RuntimeException e) { t.cleanup(); throw e; }
            } catch (IOException e) { throw new java.io.UncheckedIOException(e); }
        }).whenCompleteAsync((unused, failure) -> {
            if (failure != null) {
                LogUtils.getLogger().error("Arena extraction failed", failure);
                screen.failed();
                return;
            }
            if (mc.screen != screen) { t.cleanup(); return; }
            active = t;
            mc.createWorldOpenFlows().openWorld(id, () -> {
                if (active == t && t.server == null) { active = null; t.cleanup(); }
                screen.failed();
            });
        }, mc);
    }

    private void extract() throws IOException {
        Files.createDirectory(folder.resolve("region"));
        try (var stream = Training.class.getResourceAsStream("/daamky/training/arena.zip")) {
            if (stream == null) throw new IOException("Missing arena");
            try (var zip = new ZipInputStream(stream)) {
                for (var entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry()) {
                    String path = entry.getName();
                    if (!path.matches("level[.]dat|region/r[.]-?[0-9]+[.]-?[0-9]+[.]mca"))
                        throw new IOException("Unexpected arena entry");
                    Files.copy(zip, folder.resolve(path));
                }
            }
        }
        if (!Files.exists(folder.resolve("level.dat")) || !Files.exists(folder.resolve("region/r.-1.-1.mca")))
            throw new IOException("Incomplete arena");
    }

    private void cleanup() {
        try (var files = Files.walk(folder)) {
            for (Path path : files.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
        } catch (IOException e) { LogUtils.getLogger().warn("Could not remove temporary arena", e); }
    }

    private void tick() {
        var profile = server.getSingleplayerProfile();
        if (profile == null) return;
        ServerPlayer owner = server.getPlayerList().getPlayer(profile.id());
        if (owner == null) return;
        if (name == null) {
            name = profile.name().equalsIgnoreCase("DaamkyBot") ? "ArenaBot" : "DaamkyBot";
            owner.setGameMode(GameType.SURVIVAL);
            owner.teleportTo(server.overworld(), -3.5, 34, -22.5, Set.of(), -90, 0, true);
            equip(owner);
            owner.connection.send(new ClientboundSetHeldSlotPacket(2));
            command("bot spawn " + name + " sword " + tier.preset + " at 4.5 34 -22.5");
            return;
        }
        ServerPlayer bot = server.getPlayerList().getPlayerByName(name);
        if (opponent == null) {
            // Carpet applies the built-in sword kit on login, sometimes asynchronously.
            if (bot == null || ++joinedTicks < 3) {
                if (++waited > 600) {
                    finished = true;
                    owner.sendSystemMessage(Component.literal("Бот не появился. Проверь настройки Carpet PvP."));
                }
                return;
            }
            // Carpet 19 resets health during death and respawns the same entity.
            // Its death timestamp survives this reset. Keep Carpet optional at startup.
            try {
                diedTick = bot.getClass().getMethod("diedTick");
            } catch (NoSuchMethodException e) {
                throw new IllegalStateException("Expected Carpet PvP 19 fake player", e);
            }
            equip(bot);
            command("bot option " + name + " autototem true");
            command("bot option " + name + " targetplayers true");
            opponent = bot.getUUID();
            owner.sendSystemMessage(Component.literal("Тренировка • " + tier.label));
        }
        if (!owner.isAlive() || bot == null || !bot.isAlive() || died(bot)) {
            finished = true;
            opponent = null;
            if (bot != null && bot.isAlive()) command("bot stop " + name);
            owner.sendSystemMessage(Component.literal(owner.isAlive() ? "Победа!" : "Поражение"));
            return;
        }
        if (bot.getOffhandItem().isEmpty()) {
            var inv = bot.getInventory();
            for (int i = 35; i >= 0; --i) {
                if (inv.getItem(i).is(Items.TOTEM_OF_UNDYING)) {
                    bot.setItemSlot(EquipmentSlot.OFFHAND, inv.removeItem(i, 1));
                    break;
                }
            }
        }
    }

    private boolean died(ServerPlayer bot) {
        try {
            return (long) diedTick.invoke(bot) != Long.MIN_VALUE;
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private void command(String cmd) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack().withSuppressedOutput(), cmd);
    }

    private static void equip(ServerPlayer p) {
        var inv = p.getInventory();
        inv.clearContent();
        p.removeAllEffects();
        p.setHealth(p.getMaxHealth());
        var ench = p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        inv.setItem(0, new ItemStack(Items.GOLDEN_APPLE, 64));
        inv.setItem(1, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 16));
        ItemStack sword = new ItemStack(Items.NETHERITE_SWORD);
        sword.enchant(ench.getOrThrow(Enchantments.SHARPNESS), 5);
        inv.setItem(2, sword);
        inv.setSelectedSlot(2);
        for (int i = 3; i < 36; i++) inv.setItem(i, new ItemStack(Items.TOTEM_OF_UNDYING));
        armor(p, EquipmentSlot.HEAD, Items.NETHERITE_HELMET);
        armor(p, EquipmentSlot.CHEST, Items.NETHERITE_CHESTPLATE);
        armor(p, EquipmentSlot.LEGS, Items.NETHERITE_LEGGINGS);
        armor(p, EquipmentSlot.FEET, Items.NETHERITE_BOOTS);
        p.inventoryMenu.broadcastChanges();
    }

    private static void armor(ServerPlayer p, EquipmentSlot slot, Item item) {
        var ench = p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        ItemStack stack = new ItemStack(item);
        stack.enchant(ench.getOrThrow(Enchantments.PROTECTION), 4);
        stack.enchant(ench.getOrThrow(Enchantments.UNBREAKING), 255);
        p.setItemSlot(slot, stack);
    }
}
