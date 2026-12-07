package org.geysermc.geyser.registry.populator;

import org.cloudburstmc.protocol.bedrock.packet.BedrockPacket;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.AnnotationUtils;
import org.geysermc.mcprotocollib.network.packet.Packet;

public class PacketRegistryPopulator {
   public static void populate() {
      for (Class<?> clazz : AnnotationUtils.getGeneratedClassesForAnnotation(Translator.class)) {
         Class<?> packet = clazz.getAnnotation(Translator.class).packet();
         GeyserImpl.getInstance().getLogger().debug("Found annotated translator: " + clazz.getCanonicalName() + " : " + packet.getSimpleName());

         try {
            if (Packet.class.isAssignableFrom(packet)) {
               PacketTranslator<? extends Packet> translator = (PacketTranslator<? extends Packet>)clazz.getConstructor().newInstance();
               Registries.JAVA_PACKET_TRANSLATORS.register((Class<? extends Packet>)packet, translator);
            } else if (BedrockPacket.class.isAssignableFrom(packet)) {
               PacketTranslator<? extends BedrockPacket> translator = (PacketTranslator<? extends BedrockPacket>)clazz.getConstructor().newInstance();
               Registries.BEDROCK_PACKET_TRANSLATORS.register((Class<? extends BedrockPacket>)packet, translator);
            } else {
               GeyserImpl.getInstance()
                  .getLogger()
                  .error("Class " + clazz.getCanonicalName() + " is annotated as a translator but has an invalid target packet.");
            }
         } catch (Exception var5) {
            GeyserImpl.getInstance().getLogger().error("Could not instantiate annotated translator " + clazz.getCanonicalName());
         }
      }
   }
}
