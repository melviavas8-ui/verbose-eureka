package uwukozhurok.daamky.loader.mixin;

import com.mojang.text2speech.Narrator;
import net.minecraft.client.GameNarrator;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import uwukozhurok.daamky.loader.NarratorDuck;

@Mixin(GameNarrator.class)
public abstract class GameNarratorMixin implements NarratorDuck {
   @Shadow
   @Final
   private Narrator narrator;
   @Shadow
   @Final
   private Minecraft minecraft;

   @Override
   public boolean qjangle$speak(String text) {
      if (!text.isEmpty() && this.narrator.active()) {
         this.narrator.clear();
         this.narrator.say(text, true, this.minecraft.options.getFinalSoundSourceVolume(SoundSource.VOICE));
         return true;
      } else {
         return false;
      }
   }
}
