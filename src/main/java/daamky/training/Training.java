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

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import java.io.IOException;
import java.nio.file.*;
import java.util.Comparator;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicReference;
import java.util.Properties;
import java.util.zip.ZipInputStream;

public final class Training {
    enum Tier {
        EASY("Лёгкая", "beginner"), NORMAL("Средняя", "average"), HARD("Сложная", "expert");
        final String label, preset;
        Tier(String label, String preset) { this.label = label; this.preset = preset; }
    }

    private static final AtomicReference<Training> active = new AtomicReference<>();
    private static final String PREFIX = "Daamky-Training-";
    private static final String SETTINGS = ".daamky-training.properties";
    private final Path folder;
    private final Tier tier;
    private final boolean regeneration, strength;
    private ServerPlayer fighter;
    private int eatingSlot = -1, eatingCount, eatingStarted, nextApple;
    private Object actionPack;
    private java.lang.reflect.Method stopActions;
    private volatile MinecraftServer server;
    private volatile UUID opponent;
    private String name;
    private int waited, joinedTicks;
    private java.lang.reflect.Method diedTick;
    private boolean finished;

    private Training(Path folder, Tier tier, boolean regeneration, boolean strength) {
        this.folder = folder;
        this.tier = tier;
        this.regeneration = regeneration;
        this.strength = strength;
    }

    public static boolean isOpponent(LivingEntity entity) {
        Training t = active.get();
        return t != null && entity.getUUID().equals(t.opponent)
            && Minecraft.getInstance().getSingleplayerServer() == t.server;
    }

    public static void register() {
        ServerLifecycleEvents.SERVER_STARTING.register(s -> {
            Training t = active.get();
            if (t != null) t.bind(s);
        });
        ServerTickEvents.END_SERVER_TICK.register(s -> {
            Training t = active.get();
            if (t != null && t.bind(s) && !t.finished) {
                try { t.tick(); }
                catch (RuntimeException ex) {
                    t.finished = true;
                    LogUtils.getLogger().error("Training setup failed", ex);
                    s.getPlayerList().broadcastSystemMessage(Component.literal("Ошибка тренировки. Проверь latest.log"), false);
                }
            }
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> {
            Training t = active.get();
            if (t != null && t.server == s) {
                active.compareAndSet(t, null);
                // Wait for the integrated server to close the level lock.
                CompletableFuture.runAsync(() -> {
                    try { s.getRunningThread().join(); t.cleanup(); }
                    catch (InterruptedException ex) { Thread.currentThread().interrupt(); }
                });
            }
        });
    }

    private boolean bind(MinecraftServer s) {
        if (s.isDedicatedServer()) return false;
        if (server != null) return server == s;
        Path path = s.getWorldPath(LevelResource.ROOT).toAbsolutePath().normalize();
        boolean matches = folder.equals(path);
        if (!matches) {
            try { matches = Files.isSameFile(folder, path); }
            catch (IOException ignored) {}
        }
        if (matches) server = s;
        return matches;
    }

    public static boolean isArenaId(String id) {
        return id != null && id.matches("(?i)Daamky-Training-[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}");
    }

    // Even the vanilla world list or a cached quick-play link must never resume
    // an exhausted training arena. Open a new copy with the previous settings.
    public static boolean redirectOldArena(Minecraft mc, String id, Runnable failed) {
        if (!isArenaId(id)) return false;
        Path path = mc.getLevelSource().getLevelPath(id).toAbsolutePath().normalize();
        Training t = active.get();
        if (t != null && t.server == null && t.folder.equals(path)) return false;
        Properties settings = new Properties();
        try (var in = Files.newInputStream(path.resolve(SETTINGS))) {
            settings.load(in);
        } catch (IOException | IllegalArgumentException ignored) {}
        Tier tier;
        try { tier = Tier.valueOf(settings.getProperty("tier", "NORMAL")); }
        catch (IllegalArgumentException ex) { tier = Tier.NORMAL; }
        open(mc, mc.screen, tier, Boolean.parseBoolean(settings.getProperty("regeneration")),
                Boolean.parseBoolean(settings.getProperty("strength")), failed);
        return true;
    }

    static void open(Minecraft mc, Screen screen, Tier tier, boolean regen, boolean strength, Runnable failed) {
        String id = PREFIX + UUID.randomUUID();
        Training t = new Training(mc.getLevelSource().getLevelPath(id).toAbsolutePath().normalize(), tier, regen, strength);
        CompletableFuture.runAsync(() -> {
            try {
                Files.createDirectory(t.folder);
                try {
                    t.extract();
                    Properties settings = new Properties();
                    settings.setProperty("tier", tier.name());
                    settings.setProperty("regeneration", Boolean.toString(regen));
                    settings.setProperty("strength", Boolean.toString(strength));
                    try (var out = Files.newOutputStream(t.folder.resolve(SETTINGS))) {
                        settings.store(out, "Daamky training");
                    }
                }
                catch (IOException | RuntimeException e) { t.cleanup(); throw e; }
            } catch (IOException e) { throw new java.io.UncheckedIOException(e); }
        }).whenCompleteAsync((unused, failure) -> {
            if (failure != null) {
                LogUtils.getLogger().error("Arena extraction failed", failure);
                failed.run();
                return;
            }
            if (mc.screen != screen) { t.cleanup(); return; }
            active.set(t);
            mc.createWorldOpenFlows().openWorld(id, () -> {
                if (t.server == null && active.compareAndSet(t, null)) t.cleanup();
                failed.run();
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
        ServerPlayer owner = profile == null ? null : server.getPlayerList().getPlayer(profile.id());
        if (owner == null) {
            owner = server.getPlayerList().getPlayers().stream()
                    .filter(p -> server.isSingleplayerOwner(p.nameAndId())).findFirst().orElse(null);
        }
        if (owner == null) return;
        if (name == null) {
            name = owner.getGameProfile().name().equalsIgnoreCase("DaamkyBot") ? "ArenaBot" : "DaamkyBot";
            prepareOwner(owner);
            LogUtils.getLogger().info("Preparing fresh training arena {} ({})", folder.getFileName(), tier);
            command("bot spawn " + name + " sword " + tier.preset + " at 4.5 34 -22.5");
            return;
        }
        ServerPlayer bot = server.getPlayerList().getPlayerByName(name);
        if (opponent == null) {
            // Carpet applies the built-in sword kit on login, sometimes asynchronously.
            if (bot == null || ++joinedTicks < 3) {
                ++waited;
                if (bot == null && (waited == 100 || waited == 300)) {
                    command("bot spawn " + name + " sword " + tier.preset + " at 4.5 34 -22.5");
                }
                if (waited > 600) {
                    finished = true;
                    owner.sendSystemMessage(Component.literal("Бот не появился. Проверь настройки Carpet PvP."));
                }
                return;
            }
            // Carpet 19 resets health during death and respawns the same entity.
            // Its death timestamp survives this reset. Keep Carpet optional at startup.
            try {
                diedTick = bot.getClass().getMethod("diedTick");
                actionPack = bot.getClass().getMethod("getActionPack").invoke(bot);
                stopActions = actionPack.getClass().getMethod("stopAll");
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Expected Carpet PvP 19 fake player", e);
            }
            fighter = bot;
            // Reapply both kits after Carpet's asynchronous login/kit setup.
            prepareOwner(owner);
            bot.teleportTo(server.overworld(), 4.5, 34, -22.5, Set.of(), 90, 0, true);
            equip(bot);
            command("bot option " + name + " autofood false");
            command("bot option " + name + " autototem true");
            command("bot option " + name + " targetplayers true");
            opponent = bot.getUUID();
            owner.sendSystemMessage(Component.literal("Тренировка • " + tier.label));
        }
        if (!owner.isAlive() || bot == null || !bot.isAlive() || died(bot)) {
            finished = true;
            opponent = null;
            if (bot == fighter && bot != null) removeFighter();
            owner.sendSystemMessage(Component.literal(owner.isAlive() ? "Победа!" : "Поражение"));
            return;
        }
        if (bot != fighter) return;
        // A totem clears both effects. Leave stronger temporary effects intact.
        if (strength) maintain(bot, MobEffects.STRENGTH);
        if (regeneration) maintain(bot, MobEffects.REGENERATION);
        eatIfNeeded(bot);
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

    // Carpet schedules a teleport and health reset even when a disconnect is pending.
    public static boolean preventRespawn(Object player) {
        Training t = active.get();
        if (t == null || t.fighter != player) return false;
        if (!t.finished) {
            t.finished = true;
            t.opponent = null;
            t.removeFighter();
            t.server.getPlayerList().broadcastSystemMessage(Component.literal("Победа!"), false);
        }
        return true;
    }

    private void removeFighter() {
        command("bot stop " + name);
        fighter.stopUsingItem();
        // Carpet overrides kill(ServerLevel) to disconnect the fake player.
        fighter.kill(fighter.level());
    }

    private static void maintain(ServerPlayer bot, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect) {
        var current = bot.getEffect(effect);
        if (current == null || current.getAmplifier() < 1 ||
                (current.getAmplifier() == 1 && !current.isInfiniteDuration())) {
            bot.addEffect(new MobEffectInstance(effect, -1, 1, false, false));
        }
    }

    /** Suppress Carpet's action updates during a real vanilla food-use cycle. */
    public static boolean isEating(Object pack) {
        Training t = active.get();
        return t != null && !t.finished && t.actionPack == pack && t.eatingSlot >= 0;
    }

    private void eatIfNeeded(ServerPlayer bot) {
        var inv = bot.getInventory();
        int tick = server.getTickCount();
        if (eatingSlot >= 0) {
            ItemStack stack = inv.getItem(eatingSlot);
            if (stack.getCount() < eatingCount) {
                // Vanilla has finished consuming the apple and applied its effects.
                finishEating(bot, tick);
                return;
            }
            if (tick - eatingStarted > 160) {
                // Recover from an unexpected inventory or item-use failure.
                finishEating(bot, tick);
                return;
            }
            // A hit or inventory change can interrupt use. Restart the entire
            // vanilla use cycle instead of treating an interruption as a meal.
            inv.setSelectedSlot(eatingSlot);
            if (!bot.isUsingItem()) bot.startUsingItem(InteractionHand.MAIN_HAND);
            return;
        }
        if (tick < nextApple || bot.isUsingItem() || bot.getHealth() > 15) return;
        boolean urgent = bot.getHealth() <= 9 && bot.getAbsorptionAmount() < 4;
        if (!urgent && bot.getAbsorptionAmount() >= 2) return;
        int slot = urgent && inv.getItem(2).is(Items.ENCHANTED_GOLDEN_APPLE) ? 2 : 1;
        if (slot == 1 && !inv.getItem(1).is(Items.GOLDEN_APPLE)) {
            if (!inv.getItem(2).is(Items.ENCHANTED_GOLDEN_APPLE)) return;
            slot = 2;
        }
        // Stop queued attacks/use actions before beginning the meal. The mixin
        // pauses Carpet's controller until the actual apple count decreases.
        command("bot stop " + name);
        try {
            stopActions.invoke(actionPack);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Could not pause Carpet action pack", e);
        }
        bot.stopUsingItem();
        bot.setSprinting(false);
        eatingSlot = slot;
        eatingCount = inv.getItem(slot).getCount();
        eatingStarted = tick;
        inv.setSelectedSlot(slot);
        bot.startUsingItem(InteractionHand.MAIN_HAND);
    }

    private void finishEating(ServerPlayer bot, int tick) {
        eatingSlot = -1;
        bot.stopUsingItem();
        bot.getInventory().setSelectedSlot(0);
        command("bot option " + name + " combat true");
        nextApple = tick + 80;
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

    private void prepareOwner(ServerPlayer owner) {
        owner.setGameMode(GameType.SURVIVAL);
        owner.teleportTo(server.overworld(), -3.5, 34, -22.5, Set.of(), -90, 0, true);
        equip(owner);
        owner.connection.send(new ClientboundSetHeldSlotPacket(0));
    }

    private static void equip(ServerPlayer p) {
        var inv = p.getInventory();
        p.stopUsingItem();
        inv.clearContent();
        p.removeAllEffects();
        p.setAbsorptionAmount(0);
        p.clearFire();
        p.setAirSupply(p.getMaxAirSupply());
        p.setDeltaMovement(0, 0, 0);
        p.resetFallDistance();
        p.setHealth(p.getMaxHealth());
        p.getFoodData().setFoodLevel(20);
        p.getFoodData().setSaturation(20);
        p.setExperienceLevels(0);
        p.setExperiencePoints(0);
        var ench = p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        inv.setItem(1, new ItemStack(Items.GOLDEN_APPLE, 64));
        inv.setItem(2, new ItemStack(Items.ENCHANTED_GOLDEN_APPLE, 16));
        ItemStack sword = new ItemStack(Items.NETHERITE_SWORD);
        sword.enchant(ench.getOrThrow(Enchantments.SHARPNESS), 5);
        inv.setItem(0, sword);
        inv.setSelectedSlot(0);
        for (int i = 3; i < 36; i++) inv.setItem(i, new ItemStack(Items.TOTEM_OF_UNDYING));
        armor(p, EquipmentSlot.HEAD, Items.NETHERITE_HELMET);
        armor(p, EquipmentSlot.CHEST, Items.NETHERITE_CHESTPLATE);
        armor(p, EquipmentSlot.LEGS, Items.NETHERITE_LEGGINGS);
        armor(p, EquipmentSlot.FEET, Items.NETHERITE_BOOTS);
        p.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.TOTEM_OF_UNDYING));
        p.inventoryMenu.broadcastFullState();
        p.resetSentInfo();
    }

    private static void armor(ServerPlayer p, EquipmentSlot slot, Item item) {
        var ench = p.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        ItemStack stack = new ItemStack(item);
        stack.enchant(ench.getOrThrow(Enchantments.PROTECTION), 4);
        stack.enchant(ench.getOrThrow(Enchantments.UNBREAKING), 255);
        p.setItemSlot(slot, stack);
    }
}
