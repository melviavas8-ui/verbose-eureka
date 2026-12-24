package uwukozhurok.daamky.audio;

import java.nio.ShortBuffer;
import java.util.Arrays;
import org.lwjgl.BufferUtils;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.ALC10;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import uwukozhurok.daamky.ui.layout.UiFeedback;
import uwukozhurok.daamky.loader.internal.LoaderConstantBootstrap;

public final class UiAudio {
   private static final int rf = 8;
   private boolean fm;
   public int de;
   private static final Logger g;
   private long b;
   private final int[] p = new int[UiFeedback.State.values().length];
   private int cb;
   public static final UiAudio a_recovered1;
   private final int[] w = new int[8];
   private SoundSynthesizer.Mode a_recovered2;

   private void w(int value) {
      for (int value2 : this.w) {
         if (value2 != 0
            && (
               (AL10.alGetSourcei(value2, 4105) == value)
            )) {
            AL10.alSourceStop(value2);
            AL10.alSourcei(value2, 4105, 0);
         }
      }
   }

   static {
      {
         g = LoggerFactory.getLogger("Daamky/sound");
         a_recovered1 = new UiAudio();
      }
   }

   // $VF: Handled exception range with multiple entry points by splitting it
   // $VF: Duplicated exception handlers to handle obfuscated exceptions
   public void a(UiFeedback.State state, SoundSynthesizer.Mode mode, float amount, float amount2) {
      if (!this.fm && !(amount2 <= 0.001F)) {
         long time = ALC10.alcGetCurrentContext();
         if (time != 0L) {
            try {
               if (time != this.b) {
                  Arrays.fill(this.p, 0);
                  Arrays.fill(this.w, 0);
                  this.b = time;
                  this.a_recovered2 = null;
               }

               if (this.w[0] == 0) {
                  AL10.alGetError();
                  AL10.alGenSources(this.w);
                  if (AL10.alGetError() != 0) {
                     Arrays.fill(this.w, 0);
                     return;
                  }

                  for (int value3 : this.w) {
                     AL10.alSourcei(value3, 514, 1);
                     AL10.alSource3f(value3, 4100, 0.0F, 0.0F, 0.0F);
                     AL10.alSourcef(value3, 4129, 0.0F);
                  }
               }

               if (this.a_recovered2 != mode) {
                  for (int index = 0; index < this.p.length; index++) {
                     if (this.p[index] != 0) {
                        this.w(this.p[index]);
                        AL10.alDeleteBuffers(this.p[index]);
                     }

                     this.p[index] = 0;
                  }

                  this.a_recovered2 = mode;
               }

               int value4 = this.p[state.ordinal()];
               if (value4 == 0) {
                  short[] values2 = SoundSynthesizer.a(state, mode);
                  ShortBuffer shortBuffer = BufferUtils.createShortBuffer(values2.length).put(values2);
                  shortBuffer.flip();
                  value4 = AL10.alGenBuffers();
                  AL10.alBufferData(value4, 4353, shortBuffer, 44100);
                  this.p[state.ordinal()] = value4;
               }

               int value5 = this.w[this.cb++ % 8];
               AL10.alSourceStop(value5);
               AL10.alSourcei(value5, 4105, value4);
               AL10.alSourcef(value5, 4106, Math.min(1.0F, amount2));
               AL10.alSourcef(value5, 4099, Math.max(0.5F, Math.min(2.0F, amount)));
               AL10.alSourcePlay(value5);
               int value6 = AL10.alGetError();
               if (value6 != 0) {
                  g.debug("OpenAL error {} playing {}", value6, state);
               } else {
                  this.de++;
               }
            } catch (Throwable exception2) {
               this.fm = true;
               g.warn("Interface sounds are off: {}", exception2.toString());
            }
         }
      }
   }
}
