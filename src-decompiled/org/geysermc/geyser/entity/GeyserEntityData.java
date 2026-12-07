package org.geysermc.geyser.entity;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.packet.EmotePacket;
import org.geysermc.geyser.api.entity.EntityData;
import org.geysermc.geyser.api.entity.type.GeyserEntity;
import org.geysermc.geyser.api.entity.type.player.GeyserPlayerEntity;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.input.InputLocksFlag;
import org.geysermc.geyser.session.GeyserSession;

public class GeyserEntityData implements EntityData {
   private final GeyserSession session;
   private final Set<UUID> movementLockOwners = ConcurrentHashMap.newKeySet();

   public GeyserEntityData(GeyserSession session) {
      this.session = session;
   }

   @NonNull
   @Override
   public CompletableFuture<GeyserEntity> entityByJavaId(@NonNegative int javaId) {
      CompletableFuture<GeyserEntity> future = new CompletableFuture<>();
      this.session.ensureInEventLoop(() -> future.complete(this.session.getEntityCache().getEntityByJavaId(javaId)));
      return future;
   }

   @Nullable
   @Override
   public GeyserEntity byJavaId(@NonNegative int javaId) {
      if (javaId < 0) {
         throw new IllegalArgumentException("entity id cannot be negative! (got: " + javaId + ")");
      } else {
         return this.session.getEntityCache().getEntityByJavaId(javaId);
      }
   }

   @Nullable
   @Override
   public GeyserEntity byUuid(@NonNull UUID javaUuid) {
      Objects.requireNonNull(javaUuid, "javaUuid");
      return this.session.getEntityCache().getEntityByUuid(javaUuid);
   }

   @Nullable
   @Override
   public GeyserEntity byGeyserId(@NonNegative long geyserId) {
      if (geyserId < 0L) {
         throw new IllegalArgumentException("geyser entity id cannot be negative! (got: " + geyserId + ")");
      } else {
         return this.session.getEntityCache().getEntityByGeyserId(geyserId);
      }
   }

   @Override
   public void showEmote(@NonNull GeyserPlayerEntity emoter, @NonNull String emoteId) {
      Objects.requireNonNull(emoter, "emoter must not be null!");
      Entity entity = (Entity)emoter;
      if (entity.getSession() != this.session) {
         throw new IllegalStateException("Given entity must be from this session!");
      } else {
         EmotePacket packet = new EmotePacket();
         packet.setRuntimeEntityId(entity.geyserId());
         packet.setXuid("");
         packet.setPlatformId("");
         packet.setEmoteId(emoteId);
         this.session.sendUpstreamPacket(packet);
      }
   }

   @NonNull
   @Override
   public GeyserPlayerEntity playerEntity() {
      return this.session.getPlayerEntity();
   }

   @Override
   public boolean lockMovement(boolean lock, @NonNull UUID owner) {
      Objects.requireNonNull(owner, "owner must not be null!");
      if (lock) {
         this.movementLockOwners.add(owner);
      } else {
         this.movementLockOwners.remove(owner);
      }

      this.session.executeInEventLoop(() -> {
         this.session.setLockInput(InputLocksFlag.MOVEMENT, this.isMovementLocked());
         this.session.updateInputLocks();
      });
      return this.isMovementLocked();
   }

   @Override
   public boolean isMovementLocked() {
      return !this.movementLockOwners.isEmpty();
   }

   @Override
   public void switchHands() {
      this.session.requestOffhandSwap();
   }
}
