package org.geysermc.geyser.registry;

import io.netty.channel.EventLoop;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import org.cloudburstmc.protocol.bedrock.packet.ServerboundDiagnosticsPacket;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.erosion.ErosionCancellationException;
import org.geysermc.geyser.registry.loader.RegistryLoaders;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundDelimiterPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundTabListPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundChunkBatchStartPacket;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundLightUpdatePacket;

public class PacketTranslatorRegistry<T>
   extends AbstractMappedRegistry<Class<? extends T>, PacketTranslator<? extends T>, IdentityHashMap<Class<? extends T>, PacketTranslator<? extends T>>> {
   private static final Set<Class<?>> IGNORED_PACKETS = Collections.newSetFromMap(new IdentityHashMap<>());

   protected PacketTranslatorRegistry() {
      super(null, RegistryLoaders.empty(IdentityHashMap::new));
   }

   public <P extends T> boolean translate(Class<? extends P> clazz, P packet, GeyserSession session, boolean canRunImmediately) {
      if (!session.getUpstream().isClosed() && !session.isClosed()) {
         PacketTranslator<P> translator = (PacketTranslator<P>)this.mappings.get(clazz);
         if (translator == null) {
            if (GeyserImpl.getInstance().config().debugMode() && !IGNORED_PACKETS.contains(clazz)) {
               GeyserImpl.getInstance()
                  .getLogger()
                  .debug("Could not find packet for " + (packet.toString().length() > 25 ? packet.getClass().getSimpleName() : packet));
            }

            return false;
         } else {
            EventLoop eventLoop = session.getTickEventLoop();
            if (!canRunImmediately && translator.shouldExecuteInEventLoop() && !eventLoop.inEventLoop()) {
               eventLoop.execute(() -> this.translate0(session, translator, packet));
            } else {
               this.translate0(session, translator, packet);
            }

            return true;
         }
      } else {
         return false;
      }
   }

   private <P extends T> void translate0(GeyserSession session, PacketTranslator<P> translator, P packet) {
      if (!session.isClosed()) {
         try {
            translator.translate(session, packet);
         } catch (ErosionCancellationException var5) {
            GeyserImpl.getInstance().getLogger().debug("Caught ErosionCancellationException");
         } catch (Throwable var6) {
            GeyserImpl.getInstance()
               .getLogger()
               .error(GeyserLocale.getLocaleStringLog("geyser.network.translator.packet.failed", packet.getClass().getSimpleName()), var6);
            var6.printStackTrace();
         }
      }
   }

   public static <T> PacketTranslatorRegistry<T> create() {
      return new PacketTranslatorRegistry<>();
   }

   static {
      IGNORED_PACKETS.add(ClientboundChunkBatchStartPacket.class);
      IGNORED_PACKETS.add(ClientboundDelimiterPacket.class);
      IGNORED_PACKETS.add(ClientboundLightUpdatePacket.class);
      IGNORED_PACKETS.add(ClientboundTabListPacket.class);
      IGNORED_PACKETS.add(ServerboundDiagnosticsPacket.class);
   }
}
