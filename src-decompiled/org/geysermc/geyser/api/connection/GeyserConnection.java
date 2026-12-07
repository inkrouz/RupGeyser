package org.geysermc.geyser.api.connection;

import java.util.Set;
import java.util.UUID;
import org.checkerframework.checker.index.qual.Positive;
import org.geysermc.api.connection.Connection;
import org.geysermc.geyser.api.bedrock.camera.CameraData;
import org.geysermc.geyser.api.bedrock.camera.CameraShake;
import org.geysermc.geyser.api.command.CommandSource;
import org.geysermc.geyser.api.entity.EntityData;
import org.geysermc.geyser.api.entity.type.player.GeyserPlayerEntity;
import org.geysermc.geyser.api.skin.SkinData;

public interface GeyserConnection extends Connection, CommandSource {
   CameraData camera();

   EntityData entities();

   int ping();

   boolean hasFormOpen();

   void closeForm();

   int protocolVersion();

   void openPauseScreenAdditions();

   void openQuickActions();

   void sendCommand(String command);

   String joinAddress();

   @Positive
   int joinPort();

   void sendSkin(UUID player, SkinData skinData);

   void showEmote(GeyserPlayerEntity emoter, String emoteId);

   @Deprecated
   void shakeCamera(float intensity, float duration, CameraShake type);

   @Deprecated
   void stopCameraShake();

   @Deprecated
   void sendFog(String... fogNameSpaces);

   @Deprecated
   void removeFog(String... fogNameSpaces);

   @Deprecated
   Set<String> fogEffects();

   GeyserPlayerEntity playerEntity();

   void requestOffhandSwap();

   String playFabId();

   void sendToast(String title, String content);
}
