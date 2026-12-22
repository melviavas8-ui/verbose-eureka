package ru.morevisuals.core;

import ru.morevisuals.events.EventKey;

public final class ClientTickChannel {
   public static final EventKey<net.minecraft.client.Minecraft> a = EventKey.a("client_tick");

   private ClientTickChannel() {
   }
}
