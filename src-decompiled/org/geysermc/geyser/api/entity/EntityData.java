package org.geysermc.geyser.api.entity;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.checkerframework.checker.index.qual.NonNegative;
import org.geysermc.geyser.api.entity.type.GeyserEntity;
import org.geysermc.geyser.api.entity.type.player.GeyserPlayerEntity;
import org.jetbrains.annotations.ApiStatus.Experimental;
import org.jspecify.annotations.Nullable;

public interface EntityData {
   @Deprecated(
      since = "2.11.0"
   )
   CompletableFuture<GeyserEntity> entityByJavaId(@NonNegative int javaId);

   @Experimental
   @Nullable
   GeyserEntity byJavaId(@NonNegative int javaId);

   @Experimental
   @Nullable
   GeyserEntity byUuid(UUID javaUuid);

   @Experimental
   @Nullable
   GeyserEntity byGeyserId(@NonNegative long geyserId);

   boolean lockMovement(boolean lock, UUID owner);

   boolean isMovementLocked();

   @Deprecated(
      since = "2.9.3"
   )
   void switchHands();

   @Deprecated(
      since = "2.9.3"
   )
   void showEmote(GeyserPlayerEntity emoter, String emoteId);

   @Deprecated(
      since = "2.9.3"
   )
   GeyserPlayerEntity playerEntity();
}
