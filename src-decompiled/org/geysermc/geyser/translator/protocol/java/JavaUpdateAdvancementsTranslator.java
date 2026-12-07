package org.geysermc.geyser.translator.protocol.java;

import java.util.Locale;
import org.geysermc.geyser.level.GeyserAdvancement;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.AdvancementsCache;
import org.geysermc.geyser.text.MinecraftLocale;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.advancement.Advancement;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundUpdateAdvancementsPacket;

@Translator(
   packet = ClientboundUpdateAdvancementsPacket.class
)
public class JavaUpdateAdvancementsTranslator extends PacketTranslator<ClientboundUpdateAdvancementsPacket> {
   public void translate(GeyserSession session, ClientboundUpdateAdvancementsPacket packet) {
      AdvancementsCache advancementsCache = session.getAdvancementsCache();
      if (packet.isReset()) {
         advancementsCache.getStoredAdvancements().clear();
         advancementsCache.getStoredAdvancementProgress().clear();
      }

      for (String removedAdvancement : packet.getRemovedAdvancements()) {
         advancementsCache.getStoredAdvancements().remove(removedAdvancement);
      }

      advancementsCache.getStoredAdvancementProgress().putAll(packet.getProgress());

      for (Advancement advancement : packet.getAdvancements()) {
         if (advancement.getDisplayData() != null) {
            GeyserAdvancement geyserAdvancement = GeyserAdvancement.from(advancement);
            advancementsCache.getStoredAdvancements().put(advancement.getId(), geyserAdvancement);
         } else {
            advancementsCache.getStoredAdvancements().remove(advancement.getId());
         }
      }

      this.sendAdvancementToasts(session, packet);
   }

   public void sendAdvancementToasts(GeyserSession session, ClientboundUpdateAdvancementsPacket packet) {
      if (!packet.isReset()) {
         for (String advancementId : packet.getProgress().keySet()) {
            GeyserAdvancement advancement = session.getAdvancementsCache().getStoredAdvancements().get(advancementId);
            if (advancement != null
               && advancement.getDisplayData() != null
               && advancement.getDisplayData().isShowToast()
               && session.getAdvancementsCache().isEarned(advancement)) {
               String frameType = advancement.getDisplayData().getAdvancementType().toString().toLowerCase(Locale.ROOT);
               String frameTitle = advancement.getDisplayColor() + MinecraftLocale.getLocaleString("advancements.toast." + frameType, session.locale());
               String advancementName = MessageTranslator.convertMessage(advancement.getDisplayData().getTitle(), session.locale());
               session.sendToast(frameTitle, advancementName);
            }
         }
      }
   }
}
