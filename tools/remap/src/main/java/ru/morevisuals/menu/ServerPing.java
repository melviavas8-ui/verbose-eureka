package ru.morevisuals.menu;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.SharedConstants;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.MultiplayerServerListPinger;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.network.ServerInfo.ServerType;
import net.minecraft.client.network.ServerInfo.Status;
import net.minecraft.client.option.ServerList;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.network.NetworkingBackend;
import net.minecraft.util.Identifier;
import org.jspecify.annotations.Nullable;

final class ServerPing implements AutoCloseable {
   private final Map k_recovered1;
   private static final ExecutorService a_recovered1 = Executors.newFixedThreadPool(2, runnable -> {
      Thread thread = new Thread(runnable, "MoreVisuals server ping");
      thread.setDaemon(true);
      return thread;
   });
   private final MultiplayerServerListPinger a_recovered2 = new MultiplayerServerListPinger();
   private final ServerList a_recovered3;
   private int jm;
   private final Map<Object, ServerPing.Data> t;
   private final List<ServerInfo> bd = new ArrayList();
   private final MinecraftClient a_recovered4;
   static final int ro = 4;
   private static final long ca = 30000L;
   private final List k_recovered2;

   int ao() {
      return this.a_recovered3.size();
   }

   ServerInfo a(String text, String text2) {
      for (ServerInfo serverInfo : this.bd) {
         if (serverInfo.address.equalsIgnoreCase(text)) {
            return serverInfo;
         }
      }

      for (int index = 0; index < this.a_recovered3.size(); index++) {
         ServerInfo serverInfo2 = this.a_recovered3.get(index);
         if (serverInfo2.address.equalsIgnoreCase(text)) {
            this.bd.add(0, serverInfo2);
            if (this.bd.size() > 4) {
               this.bd.remove(this.bd.size() - 1);
            }

            return serverInfo2;
         }
      }

      ServerInfo serverInfo3 = new ServerInfo(text2, text, ServerType.OTHER);
      this.k_recovered2.add(serverInfo3);
      return serverInfo3;
   }

   @Override
   public void close() {
      this.a_recovered2.cancel();

      for (ServerPing.Data data : this.t.values()) {
         this.a_recovered4.getTextureManager().destroyTexture(data.id());
      }

      this.t.clear();
   }

   @Nullable Identifier a(ServerInfo serverInfo4) {
      byte[] favicon = serverInfo4.getFavicon();
      ServerPing.Data data2 = (ServerPing.Data)this.t.get(serverInfo4);
      if (favicon == null) {
         return data2 != null ? data2.id() : null;
      }

      if (data2 != null && Arrays.equals(data2.bytes(), favicon)) {
         return data2.id();
      }

      try {
         NativeImage nativeImage = NativeImage.read(favicon);
         Identifier identifier = Identifier.of("morevisuals", "porog/server_" + this.jm++);
         NativeImageBackedTexture nativeImageBackedTexture = new NativeImageBackedTexture(() -> "MoreVisuals server icon", nativeImage);
         this.a_recovered4.getTextureManager().registerTexture(identifier, nativeImageBackedTexture);
         if (data2 != null) {
            this.a_recovered4.getTextureManager().destroyTexture(data2.id());
         }

         this.t.put(serverInfo4, new ServerPing.Data(favicon, identifier, nativeImageBackedTexture));
         return identifier;
      } catch (Exception exception) {
         return data2 != null ? data2.id() : null;
      }
   }

   private void f(ServerInfo serverInfo5) {
      serverInfo5.setStatus(Status.PINGING);
      a_recovered1.submit(
         () -> {
            try {
               this.a_recovered2
                  .add(
                     serverInfo5,
                     () -> {},
                     () -> serverInfo5.setStatus(serverInfo5.protocolVersion == SharedConstants.getGameVersion().protocolVersion() ? Status.SUCCESSFUL : Status.INCOMPATIBLE),
                     NetworkingBackend.remote(this.a_recovered4.options.shouldUseNativeTransport())
                  );
            } catch (Exception exception2) {
               serverInfo5.setStatus(Status.UNREACHABLE);
            }
         }
      );
   }

   ServerPing(MinecraftClient client2) {
      this.t = new HashMap();
      this.k_recovered1 = new HashMap();
      this.k_recovered2 = new ArrayList();
      this.a_recovered4 = client2;
      this.a_recovered3 = new ServerList(client2);
      this.a_recovered3.loadFile();

      for (int index2 = 0; index2 < this.a_recovered3.size() && this.bd.size() < 4; index2++) {
         ServerInfo serverInfo6 = this.a_recovered3.get(index2);
         if (!serverInfo6.isLocal()) {
            this.bd.add(serverInfo6);
         }
      }
   }

   void ab() {
      this.a_recovered2.tick();
      long timestamp = System.currentTimeMillis();
      ArrayList<ServerInfo> items = new ArrayList(this.bd);
      items.addAll(this.k_recovered2);

      for (ServerInfo serverInfo7 : items) {
         Long result = (Long)this.k_recovered1.get(serverInfo7);
         if (result == null || timestamp - result > 30000L && serverInfo7.getStatus() != Status.PINGING) {
            this.k_recovered1.put(serverInfo7, timestamp);
            this.f(serverInfo7);
         }
      }
   }

   List g() {
      return this.bd;
   }

   private record Data(byte[] bytes, Identifier id, NativeImageBackedTexture texture) {
   }
}
