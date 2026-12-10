package daamky.ua.utils.render.world.ambience;

import net.minecraft.resources.Identifier;

/**
 * Mirrors Dimasik's depth-convention compatibility layer. Minecraft may use
 * either zero-to-one or minus-one-to-one clip-space depth depending on the
 * active graphics backend, so the GLSL helper must be injected dynamically.
 */
public final class ShaderDepthCompatibility {
    private static final String NAMESPACE = "dimasik";
    private static final String VERSION_DIRECTIVE = "#version";
    private static final boolean ZERO_TO_ONE_DEPTH = false;

    private ShaderDepthCompatibility() { }

    public static String injectDepthMacro(Identifier shaderId, String source) {
        if (shaderId == null || source == null || !NAMESPACE.equals(shaderId.getNamespace())) {
            return source;
        }
        int versionIndex = source.indexOf(VERSION_DIRECTIVE);
        if (versionIndex < 0) return source;
        int lineEnd = source.indexOf('\n', versionIndex);
        if (lineEnd < 0) return source;
        // Minecraft 1.21.11 renders through OpenGL only: clip-space depth is -1..1.
        String expression = ZERO_TO_ONE_DEPTH
            ? "(value)"
            : "((value) * 2.0 - 1.0)";
        return source.substring(0, lineEnd + 1)
            + "#define DIMASIK_DEPTH_TO_CLIP(value) " + expression + "\n"
            + source.substring(lineEnd + 1);
    }
}
