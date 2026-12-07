package org.geysermc.geyser.translator.protocol.java;

import com.google.common.base.Charsets;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.nio.charset.StandardCharsets;
import org.cloudburstmc.protocol.bedrock.packet.TransferPacket;
import org.cloudburstmc.protocol.bedrock.packet.UnknownPacket;
import org.geysermc.cumulus.Forms;
import org.geysermc.cumulus.form.Form;
import org.geysermc.cumulus.form.util.FormType;
import org.geysermc.erosion.packet.ErosionPacket;
import org.geysermc.erosion.packet.Packets;
import org.geysermc.erosion.packet.geyserbound.GeyserboundPacket;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.GeyserLogger;
import org.geysermc.geyser.api.network.AuthType;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.mcprotocollib.protocol.packet.common.clientbound.ClientboundCustomPayloadPacket;
import org.geysermc.mcprotocollib.protocol.packet.common.serverbound.ServerboundCustomPayloadPacket;

@Translator(
   packet = ClientboundCustomPayloadPacket.class
)
public class JavaCustomPayloadTranslator extends PacketTranslator<ClientboundCustomPayloadPacket> {
   private final GeyserLogger logger = GeyserImpl.getInstance().getLogger();

   public void translate(GeyserSession session, ClientboundCustomPayloadPacket packet) {
      if (session.getGeyser().config().java().authType() == AuthType.FLOODGATE) {
         String channel = packet.getChannel().asString();
         if (channel.equals("erosion:msg")) {
            ByteBuf buf = Unpooled.wrappedBuffer(packet.getData());
            ErosionPacket<?> erosionPacket = Packets.decode(buf);
            ((GeyserboundPacket)erosionPacket).handle(session.getErosionHandler());
         } else {
            switch (channel) {
               case "floodgate:form":
                  session.ensureInEventLoop(() -> {
                     byte[] data = packet.getData();
                     if (data.length == 0) {
                        session.closeForm();
                     } else {
                        FormType type = FormType.fromOrdinal(data[0]);
                        if (type == null) {
                           throw new NullPointerException("Got type " + data[0] + " which isn't a valid form type!");
                        } else {
                           String dataString = new String(data, 3, data.length - 3, Charsets.UTF_8);
                           Form form = Forms.fromJson(dataString, type, (ignored, response) -> {
                              byte[] finalData;
                              if (response == null) {
                                 finalData = new byte[]{data[1], data[2]};
                              } else {
                                 byte[] raw = response.getBytes(StandardCharsets.UTF_8);
                                 finalData = new byte[raw.length + 2];
                                 finalData[0] = data[1];
                                 finalData[1] = data[2];
                                 System.arraycopy(raw, 0, finalData, 2, raw.length);
                              }

                              session.sendDownstreamPacket(new ServerboundCustomPayloadPacket(packet.getChannel(), finalData));
                           });
                           session.sendForm(form);
                        }
                     }
                  });
                  break;
               case "floodgate:transfer":
                  session.ensureInEventLoop(() -> {
                     byte[] data = packet.getData();
                     if (data.length < 5) {
                        throw new NullPointerException("Transfer data should be at least 5 bytes long");
                     } else {
                        int port = data[0] << 24 | (data[1] & 255) << 16 | (data[2] & 255) << 8 | data[3] & 255;
                        String address = new String(data, 4, data.length - 4);
                        if (this.logger.isDebug()) {
                           this.logger.info("Transferring client to: " + address + ":" + port);
                        }

                        TransferPacket transferPacket = new TransferPacket();
                        transferPacket.setAddress(address);
                        transferPacket.setPort(port);
                        session.sendUpstreamPacket(transferPacket);
                     }
                  });
                  break;
               case "floodgate:packet":
                  session.ensureInEventLoop(() -> {
                     this.logger.debug("A packet has been sent using the Floodgate api");
                     byte[] data = packet.getData();
                     if (data.length < 2) {
                        throw new IllegalStateException("Packet data should be at least 2 bytes long");
                     } else {
                        int packetId = data[0] & 255;
                        ByteBuf packetData = Unpooled.wrappedBuffer(data, 1, data.length - 1);
                        UnknownPacket toSend = new UnknownPacket();
                        toSend.setPacketId(packetId);
                        toSend.setPayload(packetData);
                        session.sendUpstreamPacket(toSend);
                     }
                  });
            }
         }
      }
   }
}
