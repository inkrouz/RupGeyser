package org.geysermc.geyser.translator.protocol.java;

import java.util.Arrays;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.configuration.clientbound.ClientboundUpdateEnabledFeaturesPacket;

@Translator(
   packet = ClientboundUpdateEnabledFeaturesPacket.class
)
public class JavaUpdateEnabledFeaturesPacket extends PacketTranslator<ClientboundUpdateEnabledFeaturesPacket> {
   private static final Key MINECART_EXPERIMENT = Key.key("minecart_improvements");

   public void translate(GeyserSession session, ClientboundUpdateEnabledFeaturesPacket packet) {
      session.setUsingExperimentalMinecartLogic(Arrays.asList(packet.getFeatures()).contains(MINECART_EXPERIMENT));
   }
}
