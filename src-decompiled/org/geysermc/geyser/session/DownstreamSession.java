package org.geysermc.geyser.session;

import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.mcprotocollib.network.ClientSession;
import org.geysermc.mcprotocollib.network.packet.Packet;

public class DownstreamSession {
   private final ClientSession session;

   public void sendPacket(@NonNull Packet packet) {
      this.session.send(packet);
   }

   public void disconnect(Component reason) {
      this.session.disconnect(reason);
   }

   public void disconnect(Component reason, Throwable throwable) {
      this.session.disconnect(reason, throwable);
   }

   public boolean isClosed() {
      return !this.session.isConnected();
   }

   @Generated
   public ClientSession getSession() {
      return this.session;
   }

   @Generated
   public DownstreamSession(final ClientSession session) {
      this.session = session;
   }
}
