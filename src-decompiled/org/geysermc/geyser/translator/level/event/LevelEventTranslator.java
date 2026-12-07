package org.geysermc.geyser.translator.level.event;

import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundLevelEventPacket;

public interface LevelEventTranslator {
   void translate(GeyserSession session, ClientboundLevelEventPacket packet);
}
