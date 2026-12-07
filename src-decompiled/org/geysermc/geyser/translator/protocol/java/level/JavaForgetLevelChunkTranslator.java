package org.geysermc.geyser.translator.protocol.java.level;

import java.util.ArrayList;
import java.util.List;
import org.cloudburstmc.math.vector.Vector3i;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.ChunkUtils;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundForgetLevelChunkPacket;

@Translator(
   packet = ClientboundForgetLevelChunkPacket.class
)
public class JavaForgetLevelChunkTranslator extends PacketTranslator<ClientboundForgetLevelChunkPacket> {
   public void translate(GeyserSession session, ClientboundForgetLevelChunkPacket packet) {
      session.getChunkCache().removeChunk(packet.getX(), packet.getZ());
      List<Vector3i> removedSkulls = new ArrayList<>();

      for (Vector3i position : session.getSkullCache().getSkulls().keySet()) {
         if (position.getX() >> 4 == packet.getX() && position.getZ() >> 4 == packet.getZ()) {
            removedSkulls.add(position);
         }
      }

      removedSkulls.forEach(session.getSkullCache()::removeSkull);
      ChunkUtils.sendEmptyChunk(session, packet.getX(), packet.getZ(), false);
   }
}
