package daamky.ua.newyear;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import daamky.ua.access.CosmeticRenderStateAccessor;
import daamky.ua.newyear.CosmeticCatalog;
import daamky.ua.newyear.NewYearStore;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.resources.Identifier;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.player.LocalPlayer;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class CosmeticRenderer {
    private static final Map<String, Model> MODELS = new HashMap<String, Model>();
    private static final Vector3f POS = new Vector3f();
    private static final Vector3f NORMAL = new Vector3f();
    private static final int[][] QUADS = new int[][]{{0, 1, 2, 3, 0}, {5, 4, 7, 6, 1}, {4, 0, 3, 7, 2}, {1, 5, 6, 2, 3}, {4, 5, 1, 0, 4}, {3, 2, 6, 7, 5}};
    private static final String[] FACE_NAMES = new String[]{"north", "south", "west", "east", "up", "down"};

    private CosmeticRenderer() {
    }

    public static void submit(AvatarRenderState state, PoseStack poseStack, SubmitNodeCollector collector) {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || state == null) {
            return;
        }
        String owner = null;
        if (state instanceof CosmeticRenderStateAccessor) {
            owner = ((CosmeticRenderStateAccessor) (Object) state).daamky$getCosmeticOwner();
        }
        if (owner == null || owner.isEmpty()) {
            if (state.id != player.getId()) {
                return;
            }
            owner = player.getScoreboardName();
        }
        if (state.isInvisible) {
            return;
        }
        // Hide only our own cosmetics in first person; other players must always be drawn.
        if (state.id == player.getId() && mc.screen == null && mc.options != null
                && mc.options.getCameraType().isFirstPerson()) {
            return;
        }
        Map<String, String> equipped = NewYearStore.get().equippedCopy(owner);
        if (equipped.isEmpty()) {
            return;
        }
        java.util.HashSet<String> drawn = new java.util.HashSet<String>();
        for (String id : equipped.values()) {
            if (id == null || !drawn.add(id)) continue;
            Model model;
            CosmeticCatalog.Item item = CosmeticCatalog.byId(id);
            if (item == null || (model = CosmeticRenderer.model(item)) == null || model.quads.isEmpty()) continue;
            Identifier texture = Identifier.fromNamespaceAndPath((String)"daamky", (String)("textures/cosmetics/" + item.model + ".png"));
            RenderType type = model.translucent ? RenderTypes.entityTranslucent((Identifier)texture, (boolean)false) : RenderTypes.entityCutoutNoCull((Identifier)texture);
            collector.submitCustomGeometry(poseStack, type, (pose, consumer) -> {
                Matrix4f root = new Matrix4f((Matrix4fc)pose.pose());
                root.scale(0.0625f);
                model.render(root, consumer, state, item);
            });
        }
    }

    private static Model model(CosmeticCatalog.Item item) {
        Model parsed;
        block9: {
            Model cached = MODELS.get(item.model);
            if (cached != null) {
                return cached;
            }
            parsed = null;
            Identifier id = Identifier.fromNamespaceAndPath((String)"daamky", (String)("cosmetics/models/" + item.model + ".json"));
            try {
                Minecraft mc = Minecraft.getInstance();
                if (mc == null || mc.getResourceManager() == null) break block9;
                try (InputStreamReader reader = new InputStreamReader(mc.getResourceManager().open(id), StandardCharsets.UTF_8);){
                    JsonElement root = JsonParser.parseReader((Reader)reader);
                    if (root != null && root.isJsonObject()) {
                        parsed = Model.parse(root.getAsJsonObject(), item);
                    }
                }
            }
            catch (Throwable throwable) {
                // empty catch block
            }
        }
        MODELS.put(item.model, parsed == null ? Model.EMPTY : parsed);
        return parsed;
    }

    private static Matrix4f anchor(String anchor, AvatarRenderState state) {
        Matrix4f m = new Matrix4f();
        float speed = Mth.clamp((float)state.walkAnimationSpeed, (float)0.0f, (float)1.0f);
        float swing = Mth.cos((double)(state.walkAnimationPos * 0.6662f)) * speed;
        switch (anchor) {
            case "HEAD": {
                m.rotateY((float)Math.toRadians(state.yRot));
                m.rotateX((float)Math.toRadians(state.xRot));
                break;
            }
            case "RIGHT_ARM": {
                m.translate(-5.0f, 2.0f, 0.0f);
                m.rotateX(-swing * 0.75f);
                m.rotateZ((float)Math.toRadians(-2.0));
                break;
            }
            case "LEFT_ARM": {
                m.translate(5.0f, 2.0f, 0.0f);
                m.rotateX(swing * 0.75f);
                m.rotateZ((float)Math.toRadians(2.0));
                break;
            }
            case "RIGHT_LEG": {
                m.translate(-1.9f, 12.0f, 0.0f);
                m.rotateX(swing * 1.35f);
                break;
            }
            case "LEFT_LEG": {
                m.translate(1.9f, 12.0f, 0.0f);
                m.rotateX(-swing * 1.35f);
                break;
            }
            case "PET": {
                m.translate(10.5f, -1.6f + Mth.sin((double)(state.ageInTicks * 0.09f)) * 1.25f, 1.0f);
                m.rotateY(Mth.sin((double)(state.ageInTicks * 0.03f)) * 0.16f);
                break;
            }
            case "WEAPON": {
                // Held in the right hand: follow the shoulder translation and arm
                // swing, then move down the arm to the grip. Weapon models point
                // their blade toward -Y in player-model space, which is "up".
                m.translate(-5.0f, 2.0f, 0.0f);
                m.rotateX(-swing * 0.75f);
                m.rotateZ((float)Math.toRadians(-2.0));
                m.translate(-0.4f, 9.5f, -0.8f);
                m.rotateX((float)Math.toRadians(10.0));
                m.rotateZ((float)Math.toRadians(-12.0));
                break;
            }
        }
        return m;
    }

    private static float[] vec(JsonObject json, String key) {
        if (!json.has(key)) {
            return new float[3];
        }
        JsonElement element = json.get(key);
        if (!element.isJsonArray()) {
            return new float[3];
        }
        JsonArray array = element.getAsJsonArray();
        float[] out = new float[3];
        for (int i = 0; i < Math.min(3, array.size()); ++i) {
            out[i] = array.get(i).getAsFloat();
        }
        return out;
    }

    private static final class Model {
        static final Model EMPTY = new Model();
        final List<Bone> bones = new ArrayList<Bone>();
        final List<Quad> quads = new ArrayList<Quad>();
        boolean translucent;
        boolean cape;
        int texW = 64;
        int texH = 128;

        private Model() {
        }

        static Model parse(JsonObject json, CosmeticCatalog.Item item) {
            Bone bone2;
            Model model = new Model();
            try {
                JsonArray size;
                JsonObject tex;
                JsonObject jsonObject = tex = json.has("texture") && json.get("texture").isJsonObject() ? json.getAsJsonObject("texture") : null;
                if (tex != null && tex.has("size") && tex.get("size").isJsonArray() && (size = tex.getAsJsonArray("size")).size() >= 2) {
                    model.texW = Math.max(1, size.get(0).getAsInt());
                    model.texH = Math.max(1, size.get(1).getAsInt());
                }
                if (json.has("bones") && json.get("bones").isJsonArray()) {
                    for (JsonElement element : json.getAsJsonArray("bones")) {
                        if (!element.isJsonObject()) continue;
                        model.bones.add(Bone.parse(element.getAsJsonObject()));
                    }
                }
            }
            catch (Throwable ignored) {
                return null;
            }
            if (model.bones.isEmpty()) {
                return null;
            }
            HashMap<String, Integer> index = new HashMap<String, Integer>();
            for (int i = 0; i < model.bones.size(); ++i) {
                index.put(model.bones.get((int)i).name, i);
            }
            for (Bone boneEntry : model.bones) {
                bone2 = boneEntry;
                if (bone2.parent != null) {
                    bone2.parentIndex = index.getOrDefault(bone2.parent, -1);
                }
                bone2.local = new Matrix4f().translate(bone2.px, bone2.py, bone2.pz).rotateZ((float)Math.toRadians(bone2.rz)).rotateY((float)Math.toRadians(bone2.ry)).rotateX((float)Math.toRadians(bone2.rx));
            }
            model.cape = item.id.startsWith("cape_");
            for (int i = 0; i < model.bones.size(); ++i) {
                bone2 = model.bones.get(i);
                if (!model.cape || bone2.anchor != null) continue;
                Bone parent = bone2.parentIndex >= 0 ? model.bones.get(bone2.parentIndex) : null;
                bone2.sway = parent != null && (parent.anchor != null || parent.sway);
            }
            for (int bi = 0; bi < model.bones.size(); ++bi) {
                bone2 = model.bones.get(bi);
                for (Cube cube : bone2.cubes) {
                    model.addCube(cube, bone2.local, bi);
                }
            }
            if (model.quads.isEmpty()) {
                return null;
            }
            return model;
        }

        private void addCube(Cube cube, Matrix4f bone, int boneIndex) {
            float inflate = cube.inflate;
            float x0 = cube.fx - inflate;
            float x1 = cube.fx + cube.sx + inflate;
            float y0 = cube.fy - inflate;
            float y1 = cube.fy + cube.sy + inflate;
            float z0 = cube.fz - inflate;
            float z1 = cube.fz + cube.sz + inflate;
            Vector3f[] c = new Vector3f[]{new Vector3f(x0, y0, z0), new Vector3f(x1, y0, z0), new Vector3f(x1, y1, z0), new Vector3f(x0, y1, z0), new Vector3f(x0, y0, z1), new Vector3f(x1, y0, z1), new Vector3f(x1, y1, z1), new Vector3f(x0, y1, z1)};
            if (cube.rx != 0.0f || cube.ry != 0.0f || cube.rz != 0.0f) {
                Matrix4f matrix4f = new Matrix4f().translate(cube.ox, cube.oy, cube.oz).rotateZ((float)Math.toRadians(cube.rz)).rotateY((float)Math.toRadians(cube.ry)).rotateX((float)Math.toRadians(cube.rx)).translate(-cube.ox, -cube.oy, -cube.oz);
                Vector3f[] vector3fArray = c;
                int n = vector3fArray.length;
                for (int i = 0; i < n; ++i) {
                    Vector3f vertex = vector3fArray[i];
                    matrix4f.transformPosition(vertex);
                }
            }
            // Cube coordinates are stored in bone-local space (relative to the
            // bone pivot). The bake step must NOT apply the bone matrix here:
            // Model.render applies it once per vertex through the bone chain.
            // Applying it twice displaced every child part of pets farther
            // than the visible model, which made pets look like they were
            // missing their body parts.
            for (int[] q : QUADS) {
                FaceUv uv = cube.uv.get(FACE_NAMES[q[4]]);
                if (uv == null) continue;
                Quad quad = new Quad();
                quad.bone = boneIndex;
                quad.translucent = cube.translucent;
                Vector3f a = c[q[0]];
                Vector3f b = c[q[1]];
                Vector3f d = c[q[3]];
                NORMAL.set((Vector3fc)b).sub((Vector3fc)a).cross(d.x - a.x, d.y - a.y, d.z - a.z);
                if (NORMAL.lengthSquared() < 1.0E-9f) {
                    NORMAL.set(0.0f, 1.0f, 0.0f);
                } else {
                    NORMAL.normalize();
                }
                quad.nx = CosmeticRenderer.NORMAL.x;
                quad.ny = CosmeticRenderer.NORMAL.y;
                quad.nz = CosmeticRenderer.NORMAL.z;
                for (int k = 0; k < 4; ++k) {
                    Vector3f p = c[q[k]];
                    quad.pos[k * 3] = p.x;
                    quad.pos[k * 3 + 1] = p.y;
                    quad.pos[k * 3 + 2] = p.z;
                }
                if (uv.corners != null) {
                    for (int k = 0; k < 4; ++k) {
                        quad.uv[k * 2] = uv.corners[k * 2] / (float)this.texW;
                        quad.uv[k * 2 + 1] = uv.corners[k * 2 + 1] / (float)this.texH;
                    }
                } else {
                    quad.uv[0] = uv.u0 / (float)this.texW;
                    quad.uv[1] = uv.v0 / (float)this.texH;
                    quad.uv[2] = uv.u1 / (float)this.texW;
                    quad.uv[3] = uv.v0 / (float)this.texH;
                    quad.uv[4] = uv.u1 / (float)this.texW;
                    quad.uv[5] = uv.v1 / (float)this.texH;
                    quad.uv[6] = uv.u0 / (float)this.texW;
                    quad.uv[7] = uv.v1 / (float)this.texH;
                }
                if (quad.translucent) {
                    this.translucent = true;
                }
                this.quads.add(quad);
            }
        }

        void render(Matrix4f rootPose, VertexConsumer consumer, AvatarRenderState state, CosmeticCatalog.Item item) {
            Matrix4f[] dyn = new Matrix4f[this.bones.size()];
            String fallback = item.slot == CosmeticCatalog.Slot.PET ? "PET"
                    : (item.slot == CosmeticCatalog.Slot.HEAD ? "HEAD"
                    : (item.slot == CosmeticCatalog.Slot.WEAPON ? "WEAPON" : "BODY"));
            for (int i = 0; i < this.bones.size(); ++i) {
                Bone bone = this.bones.get(i);
                String anchor = bone.anchor != null ? bone.anchor : (bone.parentIndex < 0 ? fallback : null);
                Matrix4f base = anchor != null ? CosmeticRenderer.anchor(anchor, state) : (bone.parentIndex >= 0 && dyn[bone.parentIndex] != null ? dyn[bone.parentIndex] : new Matrix4f());
                Matrix4f matrix = new Matrix4f((Matrix4fc)base).mul((Matrix4fc)bone.local);
                if (bone.sway) {
                    float swing = Mth.clamp((float)state.walkAnimationSpeed, (float)0.0f, (float)1.0f);
                    float angle = (float)Math.sin(state.ageInTicks * 0.13f + (float)i * 0.85f) * (0.045f + swing * 0.075f) + swing * 0.11f + state.capeFlap * 0.16f;
                    Matrix4f extra = new Matrix4f((Matrix4fc)base).translate(bone.px, bone.py, bone.pz).rotateX(angle).translate(-bone.px, -bone.py, -bone.pz);
                    matrix = extra.mul((Matrix4fc)bone.local);
                }
                dyn[i] = matrix;
            }
            int light = state.lightCoords;
            Matrix4f scratch = new Matrix4f();
            Matrix4f identity = new Matrix4f();
            for (Quad quad : this.quads) {
                Matrix4f matrix = scratch.set((Matrix4fc)rootPose).mul((Matrix4fc)(dyn[quad.bone] == null ? identity : dyn[quad.bone]));
                matrix.transformDirection(NORMAL.set(quad.nx, quad.ny, quad.nz)).normalize();
                for (int k = 0; k < 4; ++k) {
                    POS.set(quad.pos[k * 3], quad.pos[k * 3 + 1], quad.pos[k * 3 + 2]);
                    matrix.transformPosition(POS);
                    consumer.addVertex(CosmeticRenderer.POS.x, CosmeticRenderer.POS.y, CosmeticRenderer.POS.z).setColor(255, 255, 255, 255).setUv(quad.uv[k * 2], quad.uv[k * 2 + 1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light).setNormal(CosmeticRenderer.NORMAL.x, CosmeticRenderer.NORMAL.y, CosmeticRenderer.NORMAL.z);
                }
            }
        }
    }

    private static final class FaceUv {
        float u0;
        float v0;
        float u1;
        float v1;
        // Optional explicit per-corner texel coordinates (k0u,k0v,k1u,k1v,k2u,k2v,k3u,k3v)
        // used for faces with rotated UVs. When present it overrides the 4-value rectangle.
        float[] corners;

        private FaceUv() {
        }
    }

    private static final class Quad {
        final float[] pos = new float[12];
        final float[] uv = new float[8];
        float nx;
        float ny;
        float nz;
        int bone;
        boolean translucent;

        private Quad() {
        }
    }

    private static final class Cube {
        float fx;
        float fy;
        float fz;
        float sx;
        float sy;
        float sz;
        float rx;
        float ry;
        float rz;
        float ox;
        float oy;
        float oz;
        float inflate;
        boolean translucent;
        final Map<String, FaceUv> uv = new HashMap<String, FaceUv>();

        private Cube() {
        }

        static Cube parse(JsonObject json) {
            Cube cube = new Cube();
            float[] from = CosmeticRenderer.vec(json, "from");
            cube.fx = from[0];
            cube.fy = from[1];
            cube.fz = from[2];
            float[] size = CosmeticRenderer.vec(json, "size");
            cube.sx = size[0];
            cube.sy = size[1];
            cube.sz = size[2];
            float[] rotation = CosmeticRenderer.vec(json, "rotation");
            cube.rx = rotation[0];
            cube.ry = rotation[1];
            cube.rz = rotation[2];
            float[] origin = CosmeticRenderer.vec(json, "origin");
            cube.ox = origin[0];
            cube.oy = origin[1];
            cube.oz = origin[2];
            cube.inflate = json.has("inflate") ? json.get("inflate").getAsFloat() : 0.0f;
            boolean bl = cube.translucent = json.has("translucent") && json.get("translucent").getAsBoolean();
            if (json.has("faces") && json.get("faces").isJsonObject()) {
                JsonObject faces = json.getAsJsonObject("faces");
                for (String key : faces.keySet()) {
                    JsonElement uv;
                    JsonElement value = faces.get(key);
                    JsonArray arr = null;
                    if (value.isJsonArray()) {
                        arr = value.getAsJsonArray();
                    } else if (value.isJsonObject() && value.getAsJsonObject().has("uv") && (uv = value.getAsJsonObject().get("uv")).isJsonArray()) {
                        arr = uv.getAsJsonArray();
                    }
                    if (arr == null || arr.size() < 4) continue;
                    FaceUv face = new FaceUv();
                    if (arr.size() >= 8) {
                        face.corners = new float[8];
                        for (int i = 0; i < 8; ++i) {
                            face.corners[i] = arr.get(i).getAsFloat();
                        }
                        face.u0 = face.corners[0];
                        face.v0 = face.corners[1];
                        face.u1 = face.corners[4];
                        face.v1 = face.corners[5];
                    } else {
                        face.u0 = arr.get(0).getAsFloat();
                        face.v0 = arr.get(1).getAsFloat();
                        face.u1 = arr.get(2).getAsFloat();
                        face.v1 = arr.get(3).getAsFloat();
                    }
                    cube.uv.put(key, face);
                }
            }
            return cube;
        }
    }

    private static final class Bone {
        String name;
        String parent;
        String anchor;
        float px;
        float py;
        float pz;
        float rx;
        float ry;
        float rz;
        int parentIndex = -1;
        boolean sway;
        Matrix4f local = new Matrix4f();
        final List<Cube> cubes = new ArrayList<Cube>();

        private Bone() {
        }

        static Bone parse(JsonObject json) {
            Bone bone = new Bone();
            bone.name = json.has("name") ? json.get("name").getAsString() : "bone";
            bone.parent = json.has("parent") ? json.get("parent").getAsString() : null;
            bone.anchor = json.has("anchor") ? json.get("anchor").getAsString() : null;
            float[] pivot = CosmeticRenderer.vec(json, "pivot");
            bone.px = pivot[0];
            bone.py = pivot[1];
            bone.pz = pivot[2];
            float[] rotation = CosmeticRenderer.vec(json, "rotation");
            bone.rx = rotation[0];
            bone.ry = rotation[1];
            bone.rz = rotation[2];
            if (json.has("cubes") && json.get("cubes").isJsonArray()) {
                for (JsonElement element : json.getAsJsonArray("cubes")) {
                    if (!element.isJsonObject()) continue;
                    bone.cubes.add(Cube.parse(element.getAsJsonObject()));
                }
            }
            return bone;
        }
    }
}

