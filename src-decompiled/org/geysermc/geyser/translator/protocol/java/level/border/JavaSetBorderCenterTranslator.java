package org.geysermc.geyser.translator.protocol.java.level.border;

import org.cloudburstmc.math.vector.Vector2d;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.WorldBorder;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.border.ClientboundSetBorderCenterPacket;

@Translator(
   packet = ClientboundSetBorderCenterPacket.class
)
public class JavaSetBorderCenterTranslator extends PacketTranslator<ClientboundSetBorderCenterPacket> {
   public void translate(GeyserSession session, ClientboundSetBorderCenterPacket packet) {
      WorldBorder worldBorder = session.getWorldBorder();
      worldBorder.setCenter(Vector2d.from(packet.getNewCenterX(), packet.getNewCenterZ()));
      worldBorder.update();
   }
}
