package org.geysermc.geyser.translator.protocol.java.level;

import java.util.ArrayList;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.MapDecoration;
import org.cloudburstmc.protocol.bedrock.data.MapTrackedObject;
import org.geysermc.geyser.level.BedrockMapIcon;
import org.geysermc.geyser.level.MapColor;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.longs.LongArrayList;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.DimensionUtils;
import org.geysermc.mcprotocollib.protocol.data.game.level.map.MapData;
import org.geysermc.mcprotocollib.protocol.data.game.level.map.MapIcon;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.level.ClientboundMapItemDataPacket;

@Translator(
   packet = ClientboundMapItemDataPacket.class
)
public class JavaMapItemDataTranslator extends PacketTranslator<ClientboundMapItemDataPacket> {
   public void translate(GeyserSession session, ClientboundMapItemDataPacket packet) {
      org.cloudburstmc.protocol.bedrock.packet.ClientboundMapItemDataPacket mapItemDataPacket = new org.cloudburstmc.protocol.bedrock.packet.ClientboundMapItemDataPacket();
      mapItemDataPacket.setUniqueMapId((long)packet.getMapId());
      mapItemDataPacket.setDimensionId(DimensionUtils.javaToBedrock(session));
      mapItemDataPacket.setLocked(packet.isLocked());
      mapItemDataPacket.setOrigin(Vector3i.ZERO);
      mapItemDataPacket.setScale(packet.getScale());
      mapItemDataPacket.setTrackedEntityIds(new LongArrayList(new long[]{(long)packet.getMapId()}));
      MapData data = packet.getData();
      if (data != null) {
         mapItemDataPacket.setXOffset(data.getX());
         mapItemDataPacket.setYOffset(data.getY());
         mapItemDataPacket.setWidth(data.getColumns());
         mapItemDataPacket.setHeight(data.getRows());
         int[] colors = new int[data.getData().length];
         int idx = 0;

         for (byte colorId : data.getData()) {
            colors[idx++] = MapColor.fromId(colorId & 255).getABGR();
         }

         mapItemDataPacket.setColors(colors);
      }

      if (packet.getIcons().length != 0) {
         mapItemDataPacket.setTrackedObjects(new ArrayList<>(packet.getIcons().length));
         mapItemDataPacket.setDecorations(new ArrayList<>(packet.getIcons().length));
         int id = 0;

         for (MapIcon icon : packet.getIcons()) {
            BedrockMapIcon bedrockMapIcon = BedrockMapIcon.fromType(icon.getIconType());
            mapItemDataPacket.getTrackedObjects().add(new MapTrackedObject((long)id));
            mapItemDataPacket.getDecorations()
               .add(new MapDecoration(bedrockMapIcon.getIconID(), icon.getIconRotation(), icon.getCenterX(), icon.getCenterZ(), "", bedrockMapIcon.toARGB()));
            id++;
         }
      }

      if (session.isSentSpawnPacket()) {
         session.sendUpstreamPacket(mapItemDataPacket);
      } else {
         session.getUpstream().queuePostStartGamePacket(mapItemDataPacket);
      }
   }
}
