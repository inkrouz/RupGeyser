package org.geysermc.geyser.translator.protocol.java.level;

import org.cloudburstmc.protocol.bedrock.packet.SetSpawnPositionPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetSpawnPositionPacket.Type;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.DimensionUtils;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundSetDefaultSpawnPositionPacket;

@Translator(
   packet = ClientboundSetDefaultSpawnPositionPacket.class
)
public class JavaSetDefaultSpawnPositionTranslator extends PacketTranslator<ClientboundSetDefaultSpawnPositionPacket> {
   public void translate(GeyserSession session, ClientboundSetDefaultSpawnPositionPacket packet) {
      SetSpawnPositionPacket spawnPositionPacket = new SetSpawnPositionPacket();
      spawnPositionPacket.setBlockPosition(packet.getGlobalPos().getPosition());
      spawnPositionPacket.setDimensionId(DimensionUtils.javaToBedrock(packet.getGlobalPos().getDimension().asString()));
      spawnPositionPacket.setSpawnType(Type.WORLD_SPAWN);
      session.sendUpstreamPacket(spawnPositionPacket);
   }
}
