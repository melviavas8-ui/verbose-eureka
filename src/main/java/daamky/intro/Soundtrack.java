package daamky.intro;

import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.*;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import java.util.*;

public final class Soundtrack {
    private static final int SILENT=-1, INTRO=0, MENU=1, JOIN=2, FIGHT=3;
    private static final String[] FILES={"loading","mainmenu","server","cycle"};
    private static volatile int mode=SILENT;
    private static long pop;
    private static Player target;
    private static final Track[] tracks = new Track[FILES.length];
    private static final long[] retryAt = new long[FILES.length];
    private static final long CYCLE_NS = 17_328_141_000L;
    private static final Map<UUID,Long> attacks=new HashMap<>();

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(Soundtrack::tick);
    }

    public static void attack(Entity e) {
        if(e instanceof Player) attacks.put(e.getUUID(),System.nanoTime());
    }

    public static void event(ClientboundEntityEventPacket packet) {
        Minecraft mc=Minecraft.getInstance();
        if(!mc.isSameThread() || mc.level==null) return;
        int id=packet.getEventId();
        if(id!=35 && id!=3) return;
        if(!(packet.getEntity(mc.level) instanceof Player p) || p==mc.player) return;
        if(id==3) {
            if(p==target) clearCombat();
            return;
        }
        long now=System.nanoTime();
        Long hit=attacks.remove(p.getUUID());
        if(hit==null || now-hit>2_000_000_000L) return;
        target=p;
        pop=now;
        mode=FIGHT;
    }

    private static void clearCombat() {
        target=null;
        pop=0;
        if(mode==FIGHT) mode=SILENT;
    }

    public static void screen(Screen s) {
        if(s instanceof ConnectScreen || s instanceof LevelLoadingScreen ||
           (Minecraft.getInstance().level==null && (s instanceof ProgressScreen || s instanceof GenericMessageScreen))) {
            clearCombat();
            mode=JOIN;
        }
    }

    private static void tick(Minecraft mc) {
        long now=System.nanoTime();
        if(!attacks.isEmpty()) attacks.values().removeIf(t->now-t>2_000_000_000L);
        if(target!=null && (target.isRemoved() || !target.isAlive() || target.level()!=mc.level || mc.player==null || !mc.player.isAlive())) clearCombat();
        if(mc.screen instanceof ConnectScreen || mc.screen instanceof LevelLoadingScreen ||
            (mc.level==null && (mc.screen instanceof ProgressScreen || mc.screen instanceof GenericMessageScreen))) {
            mode=JOIN;
        } else if(mc.level==null) {
            attacks.clear();
            clearCombat();
            mode=uwukozhurok.daamky.menu.Welcome.active()?INTRO:MENU;
        } else if(mode!=FIGHT) mode=SILENT;
        updateMusic(mc, now);
    }

    private static void updateMusic(Minecraft mc, long now) {
        var manager = mc.getSoundManager();
        boolean audible = mc.options.getSoundSourceVolume(SoundSource.MASTER) > 0
                && mc.options.getSoundSourceVolume(SoundSource.UI) > 0;
        for (int i = 0; i < tracks.length; i++) {
            Track track = tracks[i];
            if (track != null && (!audible || !manager.isActive(track))) {
                manager.stop(track);
                tracks[i] = track = null;
            }
            if (!audible) continue;
            if (i == FIGHT && mode == FIGHT) {
                if (track == null && now - pop >= 8_000_000_000L) clearCombat();
                if (track != null && now >= track.end - 500_000_000L) {
                    if (track.end - pop >= 8_000_000_000L) clearCombat();
                    else if (now >= track.end) track.end += CYCLE_NS;
                }
            }
            if (track == null && i == mode && now >= retryAt[i]) {
                track = new Track(i, now);
                if (manager.play(track) == SoundEngine.PlayResult.NOT_STARTED) {
                    if (retryAt[i] == 0) LogUtils.getLogger().warn("Daamky could not start {}", track.getIdentifier());
                    retryAt[i] = now + 2_000_000_000L;
                    continue;
                }
                retryAt[i] = 0;
                tracks[i] = track;
            }
            if (track == null) continue;
            if (i == mode) mc.getMusicManager().stopPlaying();
            if (!track.fade(i == mode)) {
                manager.stop(track);
                tracks[i] = null;
            }
        }
    }

    private static final class Track extends AbstractTickableSoundInstance {
        private final int steps;
        private int progress;
        private long end;

        Track(int index, long now) {
            super(SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath(
                    "daamkydlc", "music." + FILES[index])), SoundSource.UI, SoundInstance.createUnseededRandom());
            relative = true;
            attenuation = SoundInstance.Attenuation.NONE;
            looping = true;
            volume = 0.001f;
            steps = index == FIGHT ? 10 : 24;
            end = now + CYCLE_NS;
        }

        // SoundEngine refreshes the gain of tickable instances. Advance all fades
        // together from the client tick, including while no world is loaded.
        @Override public void tick() {}

        boolean fade(boolean selected) {
            progress = Math.clamp(progress + (selected ? 1 : -1), 0, steps);
            volume = 0.55f * (float)Math.sin(progress * Math.PI / (2 * steps));
            return progress > 0;
        }
    }
}
