package ru.morevisuals.menu;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.util.Identifier;
final class MenuTextures {
   static TextureSetup a(Identifier identifier, boolean enabled) {
      AbstractTexture texture2 = MinecraftClient.getInstance().getTextureManager().getTexture(identifier);
      return TextureSetup.of(texture2.getGlTextureView(), RenderSystem.getSamplerCache().get(enabled ? FilterMode.NEAREST : FilterMode.LINEAR));
   }

}
