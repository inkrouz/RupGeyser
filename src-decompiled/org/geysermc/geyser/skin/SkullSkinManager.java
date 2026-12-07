package org.geysermc.geyser.skin;

import java.awt.Color;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import org.cloudburstmc.protocol.bedrock.data.skin.ImageData;
import org.cloudburstmc.protocol.bedrock.data.skin.SerializedSkin;
import org.cloudburstmc.protocol.bedrock.packet.PlayerSkinPacket;
import org.geysermc.geyser.api.skin.Skin;
import org.geysermc.geyser.entity.type.player.SkullPlayerEntity;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.util.PlayerListUtils;

public class SkullSkinManager extends SkinManager {
   public static SerializedSkin buildSkullEntryManually(GeyserSession session, String skinId, byte[] skinData) {
      skinId = skinId + "_skull";
      return SerializedSkin.builder()
         .skinId(skinId)
         .skinResourcePatch(SkinProvider.SKULL_GEOMETRY.geometryName())
         .skinData(ImageData.of(skinData))
         .capeData(ImageData.of(SkinProvider.EMPTY_CAPE.capeData()))
         .geometryData(SkinProvider.SKULL_GEOMETRY.geometryData())
         .premium(true)
         .capeId(SkinProvider.EMPTY_CAPE.capeId())
         .fullSkinId(skinId)
         .geometryDataEngineVersion(session.getClientData().getGameVersion())
         .color(new Color(0, true))
         .trusted(true)
         .profileHash("")
         .build();
   }

   public static void requestAndHandleSkin(SkullPlayerEntity entity, GeyserSession session, Consumer<Skin> skinConsumer) {
      BiConsumer<Skin, Throwable> applySkin = (skin, throwable) -> {
         SerializedSkin serializedSkin = buildSkullEntryManually(session, skin.textureUrl(), skin.skinData());
         if (GameProtocol.is1_21_130orHigher(session.protocolVersion())) {
            PlayerListUtils.sendSkinUsingPlayerList(session, PlayerListUtils.forSkullPlayerEntity(entity, serializedSkin), entity, false);
         } else {
            PlayerSkinPacket packet = new PlayerSkinPacket();
            packet.setUuid(entity.uuid());
            packet.setOldSkinName("");
            packet.setNewSkinName(skin.textureUrl());
            packet.setSkin(serializedSkin);
            packet.setTrustedSkin(true);
            session.sendUpstreamPacket(packet);
         }

         if (skinConsumer != null) {
            skinConsumer.accept(skin);
         }
      };
      SkinProvider.requestSkin(entity.uuid(), entity.getSkinUrl(), true).whenCompleteAsync(applySkin);
   }
}
