package org.geysermc.geyser.erosion;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.erosion.packet.geyserbound.GeyserboundBatchBlockIdPacket;
import org.geysermc.erosion.packet.geyserbound.GeyserboundBlockEntityPacket;
import org.geysermc.erosion.packet.geyserbound.GeyserboundBlockIdPacket;
import org.geysermc.erosion.packet.geyserbound.GeyserboundBlockLookupFailPacket;
import org.geysermc.erosion.packet.geyserbound.GeyserboundBlockPlacePacket;
import org.geysermc.erosion.packet.geyserbound.GeyserboundPacket;
import org.geysermc.erosion.packet.geyserbound.GeyserboundPacketHandler;
import org.geysermc.erosion.packet.geyserbound.GeyserboundPickBlockPacket;
import org.geysermc.erosion.packet.geyserbound.GeyserboundPistonEventPacket;
import org.geysermc.geyser.session.GeyserSession;

public abstract class AbstractGeyserboundPacketHandler implements GeyserboundPacketHandler {
   protected final GeyserSession session;

   public AbstractGeyserboundPacketHandler(GeyserSession session) {
      this.session = session;
   }

   @Override
   public void handleBatchBlockId(GeyserboundBatchBlockIdPacket packet) {
      this.illegalPacket(packet);
   }

   @Override
   public void handleBlockEntity(GeyserboundBlockEntityPacket packet) {
      this.illegalPacket(packet);
   }

   @Override
   public void handleBlockId(GeyserboundBlockIdPacket packet) {
      this.illegalPacket(packet);
   }

   @Override
   public void handleBlockLookupFail(GeyserboundBlockLookupFailPacket packet) {
      this.illegalPacket(packet);
   }

   @Override
   public void handleBlockPlace(GeyserboundBlockPlacePacket packet) {
      this.illegalPacket(packet);
   }

   @Override
   public void handlePistonEvent(GeyserboundPistonEventPacket packet) {
      this.illegalPacket(packet);
   }

   @Override
   public void handlePickBlock(GeyserboundPickBlockPacket packet) {
      this.illegalPacket(packet);
   }

   public abstract boolean isActive();

   @Nullable
   public abstract GeyserboundPacketHandlerImpl getAsActive();

   public void close() {
   }

   protected final void illegalPacket(GeyserboundPacket packet) {
      this.session.getGeyser().getLogger().warning("Illegal packet sent from backend server! " + packet);
   }
}
