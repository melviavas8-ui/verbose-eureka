package ru.morevisuals.core;

import ru.morevisuals.events.EventKey;

public final class ClientTickChannel {
   public static final EventKey<net.minecraft.client.MinecraftClient> a = EventKey.a("client_tick");

   private ClientTickChannel() {
   }
}
