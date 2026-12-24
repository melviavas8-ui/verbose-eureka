package uwukozhurok.daamky.menu;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;
final class MenuTextures {
   static TextureSetup a(Identifier identifier, boolean enabled) {
      AbstractTexture texture2 = Minecraft.getInstance().getTextureManager().getTexture(identifier);
      return TextureSetup.singleTexture(texture2.getTextureView(), RenderSystem.getSamplerCache().getClampToEdge(enabled ? FilterMode.NEAREST : FilterMode.LINEAR));
   }

}
