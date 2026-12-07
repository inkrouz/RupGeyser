package org.geysermc.geyser.translator.protocol.bedrock;

import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.packet.PositionTrackingDBClientRequestPacket;
import org.cloudburstmc.protocol.bedrock.packet.PositionTrackingDBServerBroadcastPacket;
import org.cloudburstmc.protocol.bedrock.packet.PositionTrackingDBServerBroadcastPacket.Action;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.LodestoneCache;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.DimensionUtils;

@Translator(
   packet = PositionTrackingDBClientRequestPacket.class
)
public class BedrockPositionTrackingDBClientRequestTranslator extends PacketTranslator<PositionTrackingDBClientRequestPacket> {
   public void translate(GeyserSession session, PositionTrackingDBClientRequestPacket packet) {
      PositionTrackingDBServerBroadcastPacket broadcastPacket = new PositionTrackingDBServerBroadcastPacket();
      broadcastPacket.setTrackingId(packet.getTrackingId());
      LodestoneCache.LodestonePos pos = session.getLodestoneCache().getPos(packet.getTrackingId());
      if (pos == null) {
         broadcastPacket.setAction(Action.NOT_FOUND);
         session.sendUpstreamPacket(broadcastPacket);
      } else {
         broadcastPacket.setAction(Action.UPDATE);
         NbtMapBuilder builder = NbtMap.builder();
         builder.putInt("dim", DimensionUtils.javaToBedrock(pos.dimension().asString()));
         builder.putString("id", "0x" + String.format("%08X", packet.getTrackingId()));
         builder.putByte("version", (byte)1);
         builder.putByte("status", (byte)0);
         builder.putList("pos", NbtType.INT, pos.x(), pos.y(), pos.z());
         broadcastPacket.setTag(builder.build());
         session.sendUpstreamPacket(broadcastPacket);
      }
   }
}
