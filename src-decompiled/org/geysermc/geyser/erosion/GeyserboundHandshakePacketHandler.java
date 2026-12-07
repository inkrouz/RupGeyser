package org.geysermc.geyser.erosion;

import io.netty.channel.Channel;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.erosion.netty.NettyPacketSender;
import org.geysermc.erosion.packet.ErosionPacketHandler;
import org.geysermc.erosion.packet.ErosionPacketSender;
import org.geysermc.erosion.packet.backendbound.BackendboundPacket;
import org.geysermc.erosion.packet.geyserbound.GeyserboundHandshakePacket;
import org.geysermc.geyser.session.GeyserSession;

public final class GeyserboundHandshakePacketHandler extends AbstractGeyserboundPacketHandler {
   public GeyserboundHandshakePacketHandler(GeyserSession session) {
      super(session);
   }

   @Override
   public void handleHandshake(GeyserboundHandshakePacket packet) {
      boolean useTcp = packet.getTransportType().getSocketAddress() == null;
      GeyserboundPacketHandlerImpl handler = new GeyserboundPacketHandlerImpl(
         this.session, (ErosionPacketSender<BackendboundPacket>)(useTcp ? new GeyserErosionPacketSender(this.session) : new NettyPacketSender<>())
      );
      if (!useTcp) {
         if (this.session.getGeyser().getErosionUnixListener() == null) {
            this.session.disconnect("Erosion configurations using Unix socket handling are not supported on this hardware!");
            return;
         }

         this.session.getGeyser().getErosionUnixListener().createClient(handler, packet.getTransportType().getSocketAddress());
      } else {
         handler.onConnect();
      }

      this.session.setErosionHandler(handler);
      this.session.ensureInEventLoop(() -> this.session.getChunkCache().clear());
   }

   @Override
   public boolean isActive() {
      return false;
   }

   @Nullable
   @Override
   public GeyserboundPacketHandlerImpl getAsActive() {
      return null;
   }

   @Nullable
   @Override
   public ErosionPacketHandler setChannel(Channel channel) {
      return null;
   }
}
