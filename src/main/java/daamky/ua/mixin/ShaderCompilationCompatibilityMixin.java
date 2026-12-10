package daamky.ua.mixin;

import com.mojang.blaze3d.shaders.ShaderType;
import daamky.ua.utils.render.world.ambience.ShaderDepthCompatibility;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Injects Dimasik's backend-aware depth conversion into its GLSL sources. */
@Mixin(targets = "net.minecraft.client.renderer.ShaderManager$CompilationCache")
public abstract class ShaderCompilationCompatibilityMixin {
    @Inject(method = "getShaderSource", at = @At("RETURN"), cancellable = true)
    private void daamky$injectDepthConvention(Identifier shaderId, ShaderType shaderType,
                                               CallbackInfoReturnable<String> cir) {
        cir.setReturnValue(ShaderDepthCompatibility.injectDepthMacro(shaderId, cir.getReturnValue()));
    }
}
