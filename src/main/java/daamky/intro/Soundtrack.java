package daamky.intro;

import com.mojang.logging.LogUtils;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.*;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import javax.sound.sampled.*;
import java.util.*;

public final class Soundtrack {
    private static final int SILENT=-1, INTRO=0, MENU=1, JOIN=2, FIGHT=3;
    private static final String[] FILES={"loading","mainmenu","server","cycle"};
    private static volatile int mode=SILENT;
    private static volatile float volume;
    private static volatile long pop;
    private static Player target;
    private static boolean started;
    private static volatile boolean audioReady;
    private static volatile long completed;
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
        if(!started) {
            started=true;
            Thread mixer=new Thread(Soundtrack::play,"Daamky music");
            mixer.setDaemon(true);
            mixer.start();
        }
        volume=mc.options.getSoundSourceVolume(SoundSource.MASTER)*mc.options.getSoundSourceVolume(SoundSource.MUSIC)*0.55f;
        long now=System.nanoTime();
        if(!attacks.isEmpty()) attacks.values().removeIf(t->now-t>2_000_000_000L);
        if(target!=null && (target.isRemoved() || !target.isAlive() || target.level()!=mc.level || mc.player==null || !mc.player.isAlive())) clearCombat();
        if (target!=null && completed==pop) clearCombat();
        if(mc.screen instanceof ConnectScreen || mc.screen instanceof LevelLoadingScreen ||
            (mc.level==null && (mc.screen instanceof ProgressScreen || mc.screen instanceof GenericMessageScreen))) {
            mode=JOIN;
        } else if(mc.level==null) {
            attacks.clear();
            clearCombat();
            mode=uwukozhurok.daamky.menu.Welcome.active()?INTRO:MENU;
        } else if(mode!=FIGHT) mode=SILENT;
        if(audioReady && mode!=SILENT) mc.getMusicManager().stopPlaying();
    }

    // One PCM stream keeps playing while the render thread is busy opening a world.
    private static void play() {
        AudioFormat fmt=new AudioFormat(44100,16,2,true,false);
        try(SourceDataLine line=AudioSystem.getSourceDataLine(fmt)) {
            line.open(fmt, 16384);
            line.start();
            byte[][] data=new byte[4][];
            for(int i=0;i<FILES.length;i++) {
                try(var in=Soundtrack.class.getResourceAsStream("/daamky/music/"+FILES[i]+".pcm")) {
                    if(in==null) throw new java.io.IOException(FILES[i]);
                    data[i]=in.readAllBytes();
                }
            }
            audioReady=true;
            int[] pos=new int[4];
            double[] gain=new double[4];
            long lastPop=0;
            boolean ended=false;
            byte[] out=new byte[2048];
            float master=0;
            while(!Thread.currentThread().isInterrupted()) {
                int wanted=mode;
                long stamp=pop;
                if(wanted==FIGHT && stamp!=lastPop) {
                    if(gain[FIGHT]==0) pos[FIGHT]=0;
                    lastPop=stamp;
                    ended=false;
                }
                if(wanted==FIGHT && ended) wanted=SILENT;
                if(wanted==SILENT && gain[0]+gain[1]+gain[2]+gain[3]==0) {
                    Thread.sleep(12);
                    continue;
                }
                boolean repeat=stamp!=0 && System.nanoTime()-stamp<8_000_000_000L;
                for(int n=0;n<out.length;n+=4) {
                    master+=(volume-master)*0.001f;
                    double l=0,r=0;
                    for(int i=0;i<4;i++) {
                        if(i!=wanted && gain[i]==0) continue;
                        byte[] a=data[i];
                        int p=pos[i];
                        boolean loop=i!=FIGHT || repeat;
                        int left=(a.length-p)/4;
                        if(i==FIGHT && !loop && left<=22051 && i==wanted) {
                            ended=true;
                            wanted=SILENT;
                        }
                        double step=1.0/(i==FIGHT?22050:52920);
                        gain[i]=i==wanted?Math.min(1,gain[i]+step):Math.max(0,gain[i]-step);
                        if(gain[i]==0) {
                            pos[i]=0;
                            if(i==FIGHT && ended) completed=lastPop;
                            continue;
                        }
                        double g=Math.sin(gain[i]*Math.PI/2);
                        double x=sample(a,p),y=sample(a,p+2);
                        if(loop && left<=4410) {
                            int q=(4410-left)*4;
                            double f=left/4410.0;
                            x=x*f+sample(a,q)*(1-f);
                            y=y*f+sample(a,q+2)*(1-f);
                        }
                        l+=g*x;r+=g*y;
                        pos[i]=left>1?p+4:loop?4410*4:0;
                    }
                    int a=(int)Math.clamp(l*master,-32768,32767), b=(int)Math.clamp(r*master,-32768,32767);
                    out[n]=(byte)a;out[n+1]=(byte)(a>>8);out[n+2]=(byte)b;out[n+3]=(byte)(b>>8);
                }
                line.write(out,0,out.length);
            }
        } catch(Exception e) {audioReady=false; LogUtils.getLogger().warn("Daamky music unavailable",e);}
    }

    private static int sample(byte[] bytes,int i) {return (bytes[i]&255)|(bytes[i+1]<<8);}
}
