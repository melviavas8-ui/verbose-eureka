package uwukozhurok.daamky.loader.mixin;

import com.mojang.blaze3d.shaders.ShaderType;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import uwukozhurok.daamky.loader.QjangleHooks;
import uwukozhurok.daamky.loader.ShaderSources;

@Mixin(ShaderManager.class)
public abstract class ShaderManagerMixin {
   @Inject(method = "getShader", at = @At("HEAD"), cancellable = true)
   private void qjangle$moduleShader(Identifier id, ShaderType type, CallbackInfoReturnable<String> cir) {
      String source = QjangleHooks.a_recovered1.d(id, type);
      if (source != null) {
         cir.setReturnValue(source);
      }
   }

   @Inject(method = "getShader", at = @At("RETURN"), cancellable = true)
   private void qjangle$startupShader(Identifier id, ShaderType type, CallbackInfoReturnable<String> cir) {
      if (cir.getReturnValue() == null) {
         String source = ShaderSources.c(id, type);
         if (source != null) {
            cir.setReturnValue(source);
         }
      }
   }
}
