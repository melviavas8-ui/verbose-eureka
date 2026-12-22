package ru.morevisuals.loader.mixin;

import com.mojang.text2speech.Narrator;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.NarratorManager;
import net.minecraft.sound.SoundCategory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import ru.morevisuals.loader.NarratorDuck;

@Mixin(NarratorManager.class)
public abstract class GameNarratorMixin implements NarratorDuck {
   @Shadow
   @Final
   private Narrator narrator;
   @Shadow
   @Final
   private MinecraftClient client;

   @Override
   public boolean morevisuals$speak(String text) {
      if (!text.isEmpty() && this.narrator.active()) {
         this.narrator.clear();
         this.narrator.say(text, true, this.client.options.getSoundVolume(SoundCategory.VOICE));
         return true;
      } else {
         return false;
      }
   }
}
