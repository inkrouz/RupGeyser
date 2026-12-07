package org.geysermc.geyser.entity.spawn;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Consumer;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.common.util.TriFunction;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.entity.definition.GeyserEntityDefinition;
import org.geysermc.geyser.api.entity.definition.JavaEntityType;
import org.geysermc.geyser.api.entity.type.GeyserEntity;
import org.geysermc.geyser.api.entity.type.player.GeyserPlayerEntity;
import org.geysermc.geyser.api.event.java.ServerAttachParrotsEvent;
import org.geysermc.geyser.api.event.java.ServerSpawnEntityEvent;
import org.geysermc.geyser.entity.BedrockEntityDefinition;
import org.geysermc.geyser.entity.EntityTypeDefinition;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.entity.ClientboundAddEntityPacket;

public class EntitySpawnContext {
   private final GeyserSession session;
   private final EntityTypeDefinition<?> entityTypeDefinition;
   private int javaId;
   private final UUID uuid;
   private BedrockEntityDefinition bedrockEntityDefinition;
   private Vector3f position;
   private Vector3f motion;
   private float yaw;
   private float pitch;
   private float headYaw;
   @Nullable
   private Long geyserId;
   @Nullable
   private Collection<Consumer<GeyserEntity>> consumers;
   public static final TriFunction<GeyserSession, UUID, EntityTypeDefinition<?>, EntitySpawnContext> DUMMY_CONTEXT = (session, uuid, definition) -> new EntitySpawnContext(
         session, definition, -1, uuid
      );

   public EntitySpawnContext(GeyserSession session, EntityTypeDefinition<?> type, int javaId, UUID uuid) {
      this(session, type, javaId, uuid, type.defaultBedrockDefinition(), Vector3f.ZERO, Vector3f.ZERO, 0.0F, 0.0F, 0.0F, null);
   }

   public EntitySpawnContext(GeyserSession session, EntityTypeDefinition<?> type, int entityId, long geyserId) {
      this(session, type, entityId, null, type.defaultBedrockDefinition(), Vector3f.ZERO, Vector3f.ZERO, 0.0F, 0.0F, 0.0F, geyserId);
   }

   public static EntitySpawnContext fromPacket(GeyserSession session, EntityTypeDefinition<?> definition, ClientboundAddEntityPacket packet) {
      Vector3f position = Vector3f.from(packet.getX(), packet.getY(), packet.getZ());
      Vector3f motion = packet.getMovement().toFloat();
      return new EntitySpawnContext(
         session,
         definition,
         packet.getEntityId(),
         packet.getUuid(),
         definition.defaultBedrockDefinition(),
         position,
         motion,
         packet.getYaw(),
         packet.getPitch(),
         packet.getHeadYaw(),
         null
      );
   }

   public static EntitySpawnContext inherited(GeyserSession session, EntityTypeDefinition<?> definition, Entity base, Vector3f position) {
      return new EntitySpawnContext(
         session,
         definition,
         -1,
         null,
         definition.defaultBedrockDefinition(),
         position,
         base.getMotion(),
         base.getYaw(),
         base.getPitch(),
         base.getHeadYaw(),
         null
      );
   }

   public EntitySpawnContext(
      GeyserSession session,
      EntityTypeDefinition<?> definition,
      int javaId,
      UUID uuid,
      BedrockEntityDefinition bedrockEntityDefinition,
      Vector3f position,
      Vector3f motion,
      float yaw,
      float pitch,
      float headYaw,
      @Nullable Long geyserId
   ) {
      this.session = session;
      this.entityTypeDefinition = definition;
      this.javaId = javaId;
      this.uuid = uuid;
      this.position = position;
      this.bedrockEntityDefinition = bedrockEntityDefinition;
      this.motion = motion;
      this.yaw = yaw;
      this.pitch = pitch;
      this.headYaw = headYaw;
      this.geyserId = geyserId;
      this.consumers = null;
   }

   public boolean callServerSpawnEvent() {
      ServerSpawnEntityEvent event = new ServerSpawnEntityEvent(this.session) {
         private boolean cancelled = false;

         @Override
         public boolean isCancelled() {
            return this.cancelled || EntitySpawnContext.this.bedrockEntityDefinition == null;
         }

         @Override
         public void setCancelled(boolean cancelled) {
            this.cancelled = cancelled;
         }

         @Override
         public int entityId() {
            return EntitySpawnContext.this.javaId;
         }

         @NonNull
         @Override
         public UUID uuid() {
            return EntitySpawnContext.this.uuid;
         }

         @NonNull
         @Override
         public JavaEntityType entityType() {
            return EntitySpawnContext.this.entityTypeDefinition.type();
         }

         @Nullable
         @Override
         public GeyserEntityDefinition definition() {
            return EntitySpawnContext.this.bedrockEntityDefinition;
         }

         @Override
         public void definition(@Nullable GeyserEntityDefinition entityDefinition) {
            if (entityDefinition == null) {
               EntitySpawnContext.this.bedrockEntityDefinition = null;
               this.cancelled = true;
            } else if (entityDefinition instanceof BedrockEntityDefinition definition) {
               if (!entityDefinition.registered()) {
                  throw new IllegalStateException("%s is not registered!".formatted(entityDefinition.identifier()));
               } else {
                  EntitySpawnContext.this.bedrockEntityDefinition = definition;
               }
            } else {
               throw new IllegalStateException("Unknown implementation of GeyserEntityDefinition! Got: " + entityDefinition.getClass().getSimpleName());
            }
         }

         @Override
         public void preSpawnConsumer(@NonNull Consumer<GeyserEntity> consumer) {
            Objects.requireNonNull(consumer, "consumer cannot be null!");
            if (EntitySpawnContext.this.consumers == null) {
               EntitySpawnContext.this.consumers = new ArrayList<>();
            }

            EntitySpawnContext.this.consumers.add(consumer);
         }
      };
      GeyserImpl.getInstance().eventBus().fire(event);
      return this.bedrockEntityDefinition != null && !event.isCancelled();
   }

   public boolean callParrotEvent(PlayerEntity player, int variant, boolean right) {
      ServerAttachParrotsEvent event = new ServerAttachParrotsEvent(this.session) {
         private boolean cancelled = false;

         @NonNull
         @Override
         public GeyserPlayerEntity player() {
            return player;
         }

         @Override
         public int variant() {
            return variant;
         }

         @Override
         public boolean right() {
            return right;
         }

         @Nullable
         @Override
         public GeyserEntityDefinition definition() {
            return EntitySpawnContext.this.bedrockEntityDefinition;
         }

         @Override
         public void definition(@Nullable GeyserEntityDefinition entityDefinition) {
            if (entityDefinition == null) {
               EntitySpawnContext.this.bedrockEntityDefinition = null;
            } else if (entityDefinition instanceof BedrockEntityDefinition definition) {
               if (!entityDefinition.registered()) {
                  throw new IllegalStateException("%s is not registered!".formatted(entityDefinition.identifier()));
               } else {
                  EntitySpawnContext.this.bedrockEntityDefinition = definition;
               }
            } else {
               throw new IllegalStateException("Unknown implementation of GeyserEntityDefinition! Got: " + entityDefinition.getClass().getSimpleName());
            }
         }

         @Override
         public boolean isCancelled() {
            return this.cancelled || EntitySpawnContext.this.bedrockEntityDefinition == null;
         }

         @Override
         public void setCancelled(boolean cancelled) {
            this.cancelled = cancelled;
         }

         @Override
         public void preSpawnConsumer(@NonNull Consumer<GeyserEntity> consumer) {
            Objects.requireNonNull(consumer, "consumer cannot be null!");
            if (EntitySpawnContext.this.consumers == null) {
               EntitySpawnContext.this.consumers = new ArrayList<>();
            }

            EntitySpawnContext.this.consumers.add(consumer);
         }
      };
      GeyserImpl.getInstance().eventBus().fire(event);
      return this.bedrockEntityDefinition != null && !event.isCancelled();
   }

   public long geyserId() {
      return this.geyserId == null ? this.geyserId = this.session.getEntityCache().nextEntityId() : this.geyserId;
   }

   @Generated
   public GeyserSession session() {
      return this.session;
   }

   @Generated
   public EntityTypeDefinition<?> entityTypeDefinition() {
      return this.entityTypeDefinition;
   }

   @Generated
   public int javaId() {
      return this.javaId;
   }

   @Generated
   public UUID uuid() {
      return this.uuid;
   }

   @Generated
   public BedrockEntityDefinition bedrockEntityDefinition() {
      return this.bedrockEntityDefinition;
   }

   @Generated
   public Vector3f position() {
      return this.position;
   }

   @Generated
   public Vector3f motion() {
      return this.motion;
   }

   @Generated
   public float yaw() {
      return this.yaw;
   }

   @Generated
   public float pitch() {
      return this.pitch;
   }

   @Generated
   public float headYaw() {
      return this.headYaw;
   }

   @Generated
   @Nullable
   public Collection<Consumer<GeyserEntity>> consumers() {
      return this.consumers;
   }

   @Generated
   public EntitySpawnContext javaId(final int javaId) {
      this.javaId = javaId;
      return this;
   }

   @Generated
   public EntitySpawnContext bedrockEntityDefinition(final BedrockEntityDefinition bedrockEntityDefinition) {
      this.bedrockEntityDefinition = bedrockEntityDefinition;
      return this;
   }

   @Generated
   public EntitySpawnContext position(final Vector3f position) {
      this.position = position;
      return this;
   }

   @Generated
   public EntitySpawnContext motion(final Vector3f motion) {
      this.motion = motion;
      return this;
   }

   @Generated
   public EntitySpawnContext yaw(final float yaw) {
      this.yaw = yaw;
      return this;
   }

   @Generated
   public EntitySpawnContext pitch(final float pitch) {
      this.pitch = pitch;
      return this;
   }

   @Generated
   public EntitySpawnContext headYaw(final float headYaw) {
      this.headYaw = headYaw;
      return this;
   }

   @Generated
   public EntitySpawnContext geyserId(@Nullable final Long geyserId) {
      this.geyserId = geyserId;
      return this;
   }

   @Generated
   public EntitySpawnContext consumers(@Nullable final Collection<Consumer<GeyserEntity>> consumers) {
      this.consumers = consumers;
      return this;
   }
}
