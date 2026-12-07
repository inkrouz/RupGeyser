package org.geysermc.geyser.entity.type.player;

import java.util.Collections;
import java.util.Map;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityLinkData.Type;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityLinkPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAttributesPacket;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket.Action;
import org.cloudburstmc.protocol.bedrock.packet.PlayerListPacket.Entry;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.entity.type.player.GeyserPlayerEntity;
import org.geysermc.geyser.entity.VanillaEntities;
import org.geysermc.geyser.entity.attribute.GeyserAttributeType;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.living.animal.tameable.ParrotEntity;
import org.geysermc.geyser.util.PlayerListUtils;
import org.geysermc.mcprotocollib.auth.GameProfile;
import org.geysermc.mcprotocollib.auth.texture.Texture;
import org.geysermc.mcprotocollib.auth.texture.TextureType;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.Pose;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.FloatEntityMetadata;

public class PlayerEntity extends AvatarEntity implements GeyserPlayerEntity {
   @Nullable
   private ParrotEntity leftParrot;
   @Nullable
   private ParrotEntity rightParrot;
   private boolean listed = false;

   public PlayerEntity(EntitySpawnContext context, GameProfile profile) {
      super(context, profile.getName());
      this.customNameVisible = true;

      try {
         this.textures = profile.getTextures(true);
      } catch (Exception var4) {
         GeyserImpl.getInstance().getLogger().debug("Error loading textures for profile %s! Got: %s", profile, var4);
         this.textures = null;
      }
   }

   public PlayerEntity(EntitySpawnContext context, String username, @Nullable Map<TextureType, Texture> textureMap) {
      super(context, username);
      this.customNameVisible = true;
      this.textures = textureMap;
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      this.setNametagAlwaysShow(true);
   }

   @Override
   public void despawnEntity() {
      super.despawnEntity();
      if (PlayerListUtils.shouldLimitPlayerListEntries(this.session)) {
         PlayerListPacket packet = new PlayerListPacket();
         Entry entry = new Entry(this.getTabListUuid());
         entry.setAction(Action.REMOVE);
         packet.getEntries().add(entry);
         packet.setAction(Action.REMOVE);
         this.session.sendUpstreamPacket(packet);
      }

      this.resetMetadata();
      this.nametag = this.username;
      this.equipment.clear();
   }

   public void resetMetadata() {
      this.flags.clear();
      this.initializeMetadata();
      this.setParrot(OptionalInt.empty(), true);
      this.setParrot(OptionalInt.empty(), false);
   }

   public void sendPlayer() {
      if (this.session.getEntityCache().getPlayerEntity(this.uuid) == null) {
         GeyserImpl.getInstance().getLogger().warning("Attempted to spawn player, but player could not be found in entity cache!");
      } else {
         this.session.getEntityCache().spawnEntity(this);
      }
   }

   @Override
   public void moveAbsoluteRaw(Vector3f position, float yaw, float pitch, float headYaw, boolean isOnGround, boolean teleported) {
      super.moveAbsoluteRaw(position, yaw, pitch, headYaw, isOnGround, teleported);
      if (this.leftParrot != null) {
         this.leftParrot.moveAbsoluteRaw(position, yaw, pitch, headYaw, true, teleported);
      }

      if (this.rightParrot != null) {
         this.rightParrot.moveAbsoluteRaw(position, yaw, pitch, headYaw, true, teleported);
      }
   }

   @Override
   public void moveRelativeRaw(double relX, double relY, double relZ, float yaw, float pitch, float headYaw, boolean isOnGround) {
      super.moveRelativeRaw(relX, relY, relZ, yaw, pitch, headYaw, isOnGround);
      if (this.leftParrot != null) {
         this.leftParrot.moveRelativeRaw(relX, relY, relZ, yaw, pitch, headYaw, true);
      }

      if (this.rightParrot != null) {
         this.rightParrot.moveRelativeRaw(relX, relY, relZ, yaw, pitch, headYaw, true);
      }
   }

   public void setAbsorptionHearts(FloatEntityMetadata entityMetadata) {
      UpdateAttributesPacket attributesPacket = new UpdateAttributesPacket();
      attributesPacket.setRuntimeEntityId(this.geyserId);
      attributesPacket.setAttributes(Collections.singletonList(GeyserAttributeType.ABSORPTION.getAttribute(entityMetadata.getPrimitiveValue())));
      this.session.sendUpstreamPacket(attributesPacket);
   }

   public void setLeftParrot(EntityMetadata<OptionalInt, ?> entityMetadata) {
      this.setParrot(entityMetadata.getValue(), true);
   }

   public void setRightParrot(EntityMetadata<OptionalInt, ?> entityMetadata) {
      this.setParrot(entityMetadata.getValue(), false);
   }

   protected void setParrot(OptionalInt variant, boolean isLeft) {
      if (variant.isPresent()) {
         if (isLeft && this.leftParrot != null || !isLeft && this.rightParrot != null) {
            return;
         }

         EntitySpawnContext context = EntitySpawnContext.inherited(this.session, VanillaEntities.PARROT, this, this.position());
         if (!context.callParrotEvent(this, variant.getAsInt(), !isLeft)) {
            GeyserImpl.getInstance().getLogger().debug(this.session, "Cancelled parrot spawn event!");
            return;
         }

         ParrotEntity parrot = new ParrotEntity(context);
         parrot.getMetadata().put(EntityDataTypes.VARIANT, variant.getAsInt());
         if (context.consumers() != null) {
            context.consumers().forEach(consumer -> consumer.accept(parrot));
         }

         parrot.spawnEntity();
         float offset = isLeft ? 0.4F : -0.4F;
         parrot.getMetadata().put(EntityDataTypes.SEAT_OFFSET, Vector3f.from((double)offset, -0.22, -0.1));
         parrot.getMetadata().put(EntityDataTypes.SEAT_LOCK_RIDER_ROTATION, true);
         parrot.updateBedrockMetadata();
         SetEntityLinkPacket linkPacket = new SetEntityLinkPacket();
         Type type = isLeft ? Type.RIDER : Type.PASSENGER;
         linkPacket.setEntityLink(new EntityLinkData(this.geyserId, parrot.geyserId(), type, false, false, 0.0F));
         this.session.scheduleInEventLoop(() -> this.session.sendUpstreamPacket(linkPacket), 500L, TimeUnit.MILLISECONDS);
         if (isLeft) {
            this.leftParrot = parrot;
         } else {
            this.rightParrot = parrot;
         }
      } else {
         Entity parrotx = isLeft ? this.leftParrot : this.rightParrot;
         if (parrotx != null) {
            parrotx.despawnEntity();
            if (isLeft) {
               this.leftParrot = null;
            } else {
               this.rightParrot = null;
            }
         }
      }
   }

   @Override
   public String teamIdentifier() {
      return this.username;
   }

   @Override
   protected void setNametag(@Nullable String nametag, boolean applyTeamStyling) {
      if (nametag == null && !applyTeamStyling) {
         nametag = this.username;
      }

      super.setNametag(nametag, applyTeamStyling);
   }

   public void setUsername(String username) {
      this.username = username;
   }

   public UUID getTabListUuid() {
      return this.uuid();
   }

   public Pose getDesiredPose() {
      if (this.getBedPosition() != null) {
         return Pose.SLEEPING;
      } else if (this.getFlag(EntityFlag.SWIMMING) || this.getFlag(EntityFlag.CRAWLING)) {
         return Pose.SWIMMING;
      } else if (this.getFlag(EntityFlag.GLIDING)) {
         return Pose.FALL_FLYING;
      } else if (this.getFlag(EntityFlag.DAMAGE_NEARBY_MOBS)) {
         return Pose.SPIN_ATTACK;
      } else {
         return this.getFlag(EntityFlag.SNEAKING) && !this.session.isFlying() ? Pose.SNEAKING : Pose.STANDING;
      }
   }

   @Generated
   @Nullable
   public ParrotEntity getLeftParrot() {
      return this.leftParrot;
   }

   @Generated
   @Nullable
   public ParrotEntity getRightParrot() {
      return this.rightParrot;
   }

   @Generated
   @Override
   public boolean isListed() {
      return this.listed;
   }

   @Generated
   public void setListed(final boolean listed) {
      this.listed = listed;
   }
}
