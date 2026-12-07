package org.geysermc.geyser.translator.protocol.java.entity.player;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket.Action;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket.Entry;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.PlayerListUtils;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundPlayerInfoRemovePacket;

@Translator(
   packet = ClientboundPlayerInfoRemovePacket.class
)
public class JavaPlayerInfoRemoveTranslator extends PacketTranslator<ClientboundPlayerInfoRemovePacket> {
   public void translate(GeyserSession session, ClientboundPlayerInfoRemovePacket packet) {
      List<Entry> entries = new ArrayList<>();

      for (UUID id : packet.getProfileIds()) {
         PlayerEntity entity = session.getEntityCache().removePlayerEntity(id);
         if (entity != null && entity.isListed()) {
            Entry entry = new Entry(entity.getTabListUuid());
            entry.setAction(Action.REMOVE);
            entries.add(entry);
         }
      }

      if (!entries.isEmpty()) {
         PlayerListUtils.batchSendPlayerList(session, entries, Action.REMOVE);
      }
   }
}
