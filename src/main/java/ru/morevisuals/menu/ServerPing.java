package ru.morevisuals.menu;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerData.State;
import net.minecraft.client.multiplayer.ServerData.Type;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.ServerStatusPinger;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.server.network.EventLoopGroupHolder;
import org.jspecify.annotations.Nullable;

final class ServerPing implements AutoCloseable {
   private final Map k_recovered1;
   private static final ExecutorService a_recovered1 = Executors.newFixedThreadPool(2, runnable -> {
      Thread thread = new Thread(runnable, "MoreVisuals server ping");
      thread.setDaemon(true);
      return thread;
   });
   private final ServerStatusPinger a_recovered2 = new ServerStatusPinger();
   private final ServerList a_recovered3;
   private int jm;
   private final Map<Object, ServerPing.Data> t;
   private final List<ServerData> bd = new ArrayList();
   private final Minecraft a_recovered4;
   static final int ro = 4;
   private static final long ca = 30000L;
   private final List k_recovered2;

   int ao() {
      return this.a_recovered3.size();
   }

   ServerData a(String text, String text2) {
      for (ServerData serverInfo : this.bd) {
         if (serverInfo.ip.equalsIgnoreCase(text)) {
            return serverInfo;
         }
      }

      for (int index = 0; index < this.a_recovered3.size(); index++) {
         ServerData serverInfo2 = this.a_recovered3.get(index);
         if (serverInfo2.ip.equalsIgnoreCase(text)) {
            this.bd.add(0, serverInfo2);
            if (this.bd.size() > 4) {
               this.bd.remove(this.bd.size() - 1);
            }

            return serverInfo2;
         }
      }

      ServerData serverInfo3 = new ServerData(text2, text, Type.OTHER);
      this.k_recovered2.add(serverInfo3);
      return serverInfo3;
   }

   @Override
   public void close() {
      this.a_recovered2.removeAll();

      for (ServerPing.Data data : this.t.values()) {
         this.a_recovered4.getTextureManager().release(data.id());
      }

      this.t.clear();
   }

   @Nullable Identifier a(ServerData serverInfo4) {
      byte[] favicon = serverInfo4.getIconBytes();
      ServerPing.Data data2 = (ServerPing.Data)this.t.get(serverInfo4);
      if (favicon == null) {
         return data2 != null ? data2.id() : null;
      }

      if (data2 != null && Arrays.equals(data2.bytes(), favicon)) {
         return data2.id();
      }

      try {
         NativeImage nativeImage = NativeImage.read(favicon);
         Identifier identifier = Identifier.fromNamespaceAndPath("morevisuals", "porog/server_" + this.jm++);
         DynamicTexture nativeImageBackedTexture = new DynamicTexture(() -> "MoreVisuals server icon", nativeImage);
         this.a_recovered4.getTextureManager().register(identifier, nativeImageBackedTexture);
         if (data2 != null) {
            this.a_recovered4.getTextureManager().release(data2.id());
         }

         this.t.put(serverInfo4, new ServerPing.Data(favicon, identifier, nativeImageBackedTexture));
         return identifier;
      } catch (Exception exception) {
         return data2 != null ? data2.id() : null;
      }
   }

   private void f(ServerData serverInfo5) {
      serverInfo5.setState(State.PINGING);
      a_recovered1.submit(
         () -> {
            try {
               this.a_recovered2
                  .pingServer(
                     serverInfo5,
                     () -> {},
                     () -> serverInfo5.setState(serverInfo5.protocol == SharedConstants.getCurrentVersion().protocolVersion() ? State.SUCCESSFUL : State.INCOMPATIBLE),
                     EventLoopGroupHolder.remote(this.a_recovered4.options.useNativeTransport())
                  );
            } catch (Exception exception2) {
               serverInfo5.setState(State.UNREACHABLE);
            }
         }
      );
   }

   ServerPing(Minecraft client2) {
      this.t = new HashMap();
      this.k_recovered1 = new HashMap();
      this.k_recovered2 = new ArrayList();
      this.a_recovered4 = client2;
      this.a_recovered3 = new ServerList(client2);
      this.a_recovered3.load();

      for (int index2 = 0; index2 < this.a_recovered3.size() && this.bd.size() < 4; index2++) {
         ServerData serverInfo6 = this.a_recovered3.get(index2);
         if (!serverInfo6.isLan()) {
            this.bd.add(serverInfo6);
         }
      }
   }

   void ab() {
      this.a_recovered2.tick();
      long timestamp = System.currentTimeMillis();
      ArrayList<ServerData> items = new ArrayList(this.bd);
      items.addAll(this.k_recovered2);

      for (ServerData serverInfo7 : items) {
         Long result = (Long)this.k_recovered1.get(serverInfo7);
         if (result == null || timestamp - result > 30000L && serverInfo7.state() != State.PINGING) {
            this.k_recovered1.put(serverInfo7, timestamp);
            this.f(serverInfo7);
         }
      }
   }

   List g() {
      return this.bd;
   }

   private record Data(byte[] bytes, Identifier id, DynamicTexture texture) {
   }
}
