package uwukozhurok.daamky.core;

import uwukozhurok.daamky.events.EventKey;

public final class ClientTickChannel {
   public static final EventKey<net.minecraft.client.Minecraft> a = EventKey.a("client_tick");

   private ClientTickChannel() {
   }
}
