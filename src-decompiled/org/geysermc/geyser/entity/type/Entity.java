package org.geysermc.geyser.entity.type;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Consumer;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityEventType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.AddEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.EntityEventPacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityAbsolutePacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityDeltaPacket;
import org.cloudburstmc.protocol.bedrock.packet.RemoveEntityPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityDataPacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityDeltaPacket.Flag;
import org.geysermc.geyser.api.entity.data.GeyserEntityDataType;
import org.geysermc.geyser.api.entity.definition.GeyserEntityDefinition;
import org.geysermc.geyser.api.entity.property.BatchPropertyUpdater;
import org.geysermc.geyser.api.entity.property.GeyserEntityProperty;
import org.geysermc.geyser.api.entity.type.GeyserEntity;
import org.geysermc.geyser.entity.BedrockEntityDefinition;
import org.geysermc.geyser.entity.EntityDataBehaviorRegistry;
import org.geysermc.geyser.entity.EntitySpectateHelper;
import org.geysermc.geyser.entity.EntityTypeDefinition;
import org.geysermc.geyser.entity.GeyserEntityDataManager;
import org.geysermc.geyser.entity.properties.GeyserEntityProperties;
import org.geysermc.geyser.entity.properties.GeyserEntityPropertyManager;
import org.geysermc.geyser.entity.properties.type.PropertyType;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.MobEntity;
import org.geysermc.geyser.entity.type.player.PlayerEntity;
import org.geysermc.geyser.entity.type.player.SessionPlayerEntity;
import org.geysermc.geyser.entity.vehicle.ClientVehicle;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.level.physics.BoundingBox;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.scoreboard.Team;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.geyser.util.ChunkUtils;
import org.geysermc.geyser.util.EntityUtils;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.InteractiveTag;
import org.geysermc.geyser.util.MathUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.Pose;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.BooleanEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;
import org.geysermc.mcprotocollib.protocol.data.game.entity.type.EntityType;

public class Entity implements GeyserEntity {
   private static final boolean PRINT_ENTITY_SPAWN_DEBUG = Boolean.parseBoolean(System.getProperty("Geyser.PrintEntitySpawnDebug", "false"));
   protected final GeyserSession session;
   protected BedrockEntityDefinition bedrockDefinition;
   protected EntityTypeDefinition<?> javaDefinition;
   protected int entityId;
   protected long geyserId;
   protected UUID uuid;
   protected String nametag = "";
   protected boolean customNameVisible;
   protected Vector3f position;
   protected Vector3f motion;
   private float offset;
   @Nullable
   private volatile Float offsetOverride;
   protected float yaw;
   protected float pitch;
   protected float headYaw;
   protected boolean onGround;
   protected boolean valid;
   private float boundingBoxHeight;
   private float boundingBoxWidth;
   @Nullable
   protected String customName = null;
   protected boolean silent = false;
   protected List<Entity> passengers = Collections.emptyList();
   protected Entity vehicle;
   protected final GeyserEntityDataManager metadata = new GeyserEntityDataManager();
   protected final EnumMap<EntityFlag, Boolean> flags = new EnumMap<>(EntityFlag.class);
   private boolean flagsDirty = false;
   protected float scale = 1.0F;
   @Nullable
   protected final GeyserEntityPropertyManager propertyManager;

   public Entity(EntitySpawnContext context) {
      this.session = context.session();
      this.javaDefinition = context.entityTypeDefinition();
      this.bedrockDefinition = context.bedrockEntityDefinition();
      this.entityId = context.javaId();
      this.geyserId = context.geyserId();
      this.uuid = context.uuid();
      this.motion = context.motion();
      this.yaw = context.yaw();
      this.pitch = context.pitch();
      this.headYaw = context.headYaw();
      this.valid = false;
      this.propertyManager = this.bedrockDefinition.registeredProperties().isEmpty()
         ? null
         : new GeyserEntityPropertyManager(this.bedrockDefinition.registeredProperties());
      this.setOffset(this.javaDefinition.offset());
      this.setPosition(context.position());
      this.setAirSupply(this.getMaxAir());
      this.initializeMetadata();
   }

   protected void initializeMetadata() {
      this.metadata.put(EntityDataTypes.SCALE, this.scale);
      this.metadata.put(EntityDataTypes.COLOR, (byte)0);
      this.metadata.put(EntityDataTypes.AIR_SUPPLY_MAX, this.getMaxAir());
      this.setDimensionsFromPose(Pose.STANDING);
      this.metadata.put(EntityDataTypes.WIDTH, this.boundingBoxWidth);
      this.metadata.put(EntityDataTypes.HEIGHT, this.boundingBoxHeight);
      this.setFlag(EntityFlag.HAS_GRAVITY, true);
      this.setFlag(EntityFlag.HAS_COLLISION, true);
      this.setFlag(EntityFlag.CAN_SHOW_NAME, true);
      this.setFlag(EntityFlag.CAN_CLIMB, true);
      this.setFlag(EntityFlag.HIDDEN_WHEN_INVISIBLE, true);
      this.setClientSideSilent();
   }

   protected void setClientSideSilent() {
      this.setFlag(EntityFlag.SILENT, true);
   }

   public void spawnEntity() {
      AddEntityPacket addEntityPacket = new AddEntityPacket();
      addEntityPacket.setIdentifier(this.bedrockDefinition.identifier().toString());
      addEntityPacket.setRuntimeEntityId(this.geyserId);
      addEntityPacket.setUniqueEntityId(this.geyserId);
      addEntityPacket.setPosition(this.spawnPosition(this.bedrockPosition()));
      addEntityPacket.setMotion(this.motion);
      addEntityPacket.setRotation(Vector2f.from(this.pitch, this.yaw));
      addEntityPacket.setHeadRotation(this.headYaw);
      addEntityPacket.setBodyRotation(this.yaw);
      addEntityPacket.getMetadata().putFlags(this.flags);
      this.metadata.apply(addEntityPacket.getMetadata());
      if (this.propertyManager != null) {
         this.propertyManager.applyIntProperties(addEntityPacket.getProperties().getIntProperties());
         this.propertyManager.applyFloatProperties(addEntityPacket.getProperties().getFloatProperties());
      }

      this.addAdditionalSpawnData(addEntityPacket);
      this.valid = true;
      this.session.sendUpstreamPacket(addEntityPacket);
      this.flagsDirty = false;
      if (this.session.getGeyser().config().debugMode() && PRINT_ENTITY_SPAWN_DEBUG) {
         this.session
            .getGeyser()
            .getLogger()
            .debug(
               "Spawned entity "
                  + this.javaDefinition.type()
                  + " at location "
                  + this.position
                  + " with id "
                  + this.geyserId
                  + " (java id "
                  + this.entityId
                  + ")"
            );
      }
   }

   public void addAdditionalSpawnData(AddEntityPacket addEntityPacket) {
   }

   protected Vector3f spawnPosition(Vector3f packetPosition) {
      int radius = ChunkUtils.squareToCircle(this.session.getServerRenderDistance());
      if (this.session.getClientRenderDistance() > 0) {
         radius = Math.min(radius, this.session.getClientRenderDistance());
      }

      if (this.session.isSpawned() && radius >= 2) {
         Vector3f playerPosition = this.session.getPlayerEntity().position();
         float dx = packetPosition.getX() - playerPosition.getX();
         float dz = packetPosition.getZ() - playerPosition.getZ();
         float limit = (float)(radius << 4);
         float distanceSquared = dx * dx + dz * dz;
         if (distanceSquared <= limit * limit) {
            return packetPosition;
         } else {
            float scale = (limit - 16.0F) / (float)Math.sqrt((double)distanceSquared);
            return Vector3f.from(playerPosition.getX() + dx * scale, packetPosition.getY(), playerPosition.getZ() + dz * scale);
         }
      } else {
         return packetPosition;
      }
   }

   public void despawnEntity() {
      if (this.valid) {
         for (Entity passenger : this.passengers) {
            if (passenger != null) {
               passenger.setVehicle(null);
               passenger.setFlag(EntityFlag.RIDING, false);
               passenger.updateBedrockMetadata();
               if (passenger instanceof SessionPlayerEntity entity) {
                  entity.setRemovedPlayerVehicleId(this.entityId);
               }
            }
         }

         RemoveEntityPacket removeEntityPacket = new RemoveEntityPacket();
         removeEntityPacket.setUniqueEntityId(this.geyserId);
         this.session.sendUpstreamPacket(removeEntityPacket);
         this.valid = false;
      }
   }

   public void moveRelative(double relX, double relY, double relZ, float yaw, float pitch, float headYaw, boolean isOnGround) {
      this.moveRelativeRaw(relX, relY, relZ, yaw, pitch, headYaw, isOnGround);
   }

   public void moveRelativeRaw(double relX, double relY, double relZ, float yaw, float pitch, float headYaw, boolean isOnGround) {
      if (this instanceof ClientVehicle clientVehicle) {
         if (clientVehicle.shouldSimulateMovement()) {
            return;
         }

         clientVehicle.getVehicleComponent().moveRelative(relX, relY, relZ);
      }

      this.setPosition(this.position.add(relX, relY, relZ));
      this.setOnGround(isOnGround);
      boolean dirtyPitch = false;
      boolean dirtyYaw = false;
      boolean dirtyHeadYaw = false;
      if (pitch != this.pitch) {
         this.pitch = pitch;
         dirtyPitch = true;
      }

      if (yaw != this.yaw) {
         this.yaw = yaw;
         dirtyYaw = true;
      }

      if (headYaw != this.headYaw) {
         this.headYaw = headYaw;
         dirtyHeadYaw = true;
      }

      if (this.isValid()) {
         MoveEntityDeltaPacket moveEntityPacket = new MoveEntityDeltaPacket();
         moveEntityPacket.setRuntimeEntityId(this.geyserId);
         if (relX != 0.0) {
            moveEntityPacket.setX(this.bedrockPosition().getX());
            moveEntityPacket.getFlags().add(Flag.HAS_X);
         }

         if (relY != 0.0) {
            moveEntityPacket.setY(this.bedrockPosition().getY());
            moveEntityPacket.getFlags().add(Flag.HAS_Y);
         }

         if (relZ != 0.0) {
            moveEntityPacket.setZ(this.bedrockPosition().getZ());
            moveEntityPacket.getFlags().add(Flag.HAS_Z);
         }

         if (dirtyPitch) {
            moveEntityPacket.setPitch(pitch);
            moveEntityPacket.getFlags().add(Flag.HAS_PITCH);
         }

         if (dirtyYaw) {
            moveEntityPacket.setYaw(yaw);
            moveEntityPacket.getFlags().add(Flag.HAS_YAW);
         }

         if (dirtyHeadYaw) {
            moveEntityPacket.setHeadYaw(headYaw);
            moveEntityPacket.getFlags().add(Flag.HAS_HEAD_YAW);
         }

         if (isOnGround) {
            moveEntityPacket.getFlags().add(Flag.ON_GROUND);
         }

         this.session.sendUpstreamPacket(moveEntityPacket);
      }
   }

   public void moveAbsolute(Vector3f position, float yaw, float pitch, boolean isOnGround, boolean teleported) {
      this.moveAbsolute(position, yaw, pitch, this.getHeadYaw(), isOnGround, teleported);
   }

   public void moveAbsolute(Vector3f position, float yaw, float pitch, float headYaw, boolean isOnGround, boolean teleported) {
      this.moveAbsoluteRaw(position, yaw, pitch, headYaw, isOnGround, teleported);
   }

   public void moveAbsoluteRaw(Vector3f position, float yaw, float pitch, float headYaw, boolean isOnGround, boolean teleported) {
      this.setPosition(position);
      this.setYaw(yaw);
      this.setPitch(pitch);
      this.setHeadYaw(headYaw);
      this.setOnGround(isOnGround);
      if (this.isValid()) {
         MoveEntityAbsolutePacket moveEntityPacket = new MoveEntityAbsolutePacket();
         moveEntityPacket.setRuntimeEntityId(this.geyserId);
         moveEntityPacket.setPosition(this.bedrockPosition());
         moveEntityPacket.setRotation(this.bedrockRotation());
         moveEntityPacket.setOnGround(isOnGround);
         moveEntityPacket.setTeleported(teleported);
         this.session.sendUpstreamPacket(moveEntityPacket);
      }
   }

   public void teleport(Vector3f position, float yaw, float pitch, boolean isOnGround) {
      this.moveAbsolute(position, yaw, pitch, yaw, isOnGround, false);
   }

   public void updateHeadLookRotation(float headYaw) {
      this.moveRelativeRaw(0.0, 0.0, 0.0, this.getYaw(), this.getPitch(), headYaw, this.isOnGround());
   }

   public void updatePositionAndRotation(double moveX, double moveY, double moveZ, float yaw, float pitch, boolean isOnGround) {
      this.moveRelative(moveX, moveY, moveZ, yaw, pitch, this.getHeadYaw(), isOnGround);
   }

   public void updateRotation(float yaw, float pitch, boolean isOnGround) {
      this.updatePositionAndRotation(0.0, 0.0, 0.0, yaw, pitch, isOnGround);
   }

   public final boolean getFlag(EntityFlag flag) {
      Boolean value = this.flags.get(flag);
      return value != null && value;
   }

   public final void setFlag(EntityFlag flag, boolean value) {
      Boolean previous = this.flags.get(flag);
      if (previous == null || value != previous) {
         this.flagsDirty = true;
      }

      this.flags.put(flag, value);
   }

   public void updateBedrockMetadata() {
      if (this.isValid()) {
         if (this.metadata.hasEntries() || this.flagsDirty || this.propertyManager != null && this.propertyManager.hasProperties()) {
            SetEntityDataPacket entityDataPacket = new SetEntityDataPacket();
            entityDataPacket.setRuntimeEntityId(this.geyserId);
            if (this.flagsDirty) {
               if (this.session.getSpectatedEntity() == this && this.session.getSpectateMode() == EntitySpectateHelper.SpectateMode.FIRST_PERSON) {
                  entityDataPacket.getMetadata().putFlags(this.spectateHiddenFlags());
               } else {
                  entityDataPacket.getMetadata().putFlags(this.flags);
               }

               this.flagsDirty = false;
            }

            this.metadata.apply(entityDataPacket.getMetadata());
            if (this.propertyManager != null && this.propertyManager.hasProperties()) {
               this.propertyManager.applyIntProperties(entityDataPacket.getProperties().getIntProperties());
               this.propertyManager.applyFloatProperties(entityDataPacket.getProperties().getFloatProperties());
            }

            this.session.sendUpstreamPacket(entityDataPacket);
         }
      }
   }

   public void sendSpectateInvisible(boolean hidden) {
      if (this.valid) {
         SetEntityDataPacket packet = new SetEntityDataPacket();
         packet.setRuntimeEntityId(this.geyserId);
         packet.getMetadata().putFlags(hidden ? this.spectateHiddenFlags() : this.flags);
         this.session.sendUpstreamPacket(packet);
      }
   }

   protected EnumMap<EntityFlag, Boolean> spectateHiddenFlags() {
      EnumMap<EntityFlag, Boolean> overridden = new EnumMap<>(this.flags);
      overridden.put(EntityFlag.INVISIBLE, true);
      return overridden;
   }

   public void updateBedrockEntityProperties() {
      if (this.valid) {
         if (this.propertyManager != null && this.propertyManager.hasProperties()) {
            SetEntityDataPacket entityDataPacket = new SetEntityDataPacket();
            entityDataPacket.setRuntimeEntityId(this.geyserId);
            this.propertyManager.applyIntProperties(entityDataPacket.getProperties().getIntProperties());
            this.propertyManager.applyFloatProperties(entityDataPacket.getProperties().getFloatProperties());
            this.session.sendUpstreamPacket(entityDataPacket);
         }
      }
   }

   public void setFlags(ByteEntityMetadata entityMetadata) {
      byte xd = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.ON_FIRE, (xd & 1) == 1 && !this.getFlag(EntityFlag.FIRE_IMMUNE));
      this.setSneaking((xd & 2) == 2);
      this.setSprinting((xd & 8) == 8);
      this.setGliding((xd & 128) == 128);
      this.setInvisible((xd & 32) == 32);
   }

   protected void setInvisible(boolean value) {
      this.setFlag(EntityFlag.INVISIBLE, value);
   }

   protected void setGliding(boolean value) {
      this.setFlag(EntityFlag.GLIDING, value);
   }

   protected void setSprinting(boolean value) {
      this.setFlag(EntityFlag.SPRINTING, value);
   }

   protected void setSneaking(boolean value) {
      this.setFlag(EntityFlag.SNEAKING, value);
   }

   public final void setAir(IntEntityMetadata entityMetadata) {
      this.setAirSupply(entityMetadata.getPrimitiveValue());
   }

   protected void setAirSupply(int amount) {
      this.metadata.put(EntityDataTypes.AIR_SUPPLY, (short)MathUtils.constrain(amount, 0, this.getMaxAir()));
   }

   protected short getMaxAir() {
      return 300;
   }

   public String teamIdentifier() {
      return this.uuid != null ? this.uuid.toString() : null;
   }

   public void setCustomName(EntityMetadata<Optional<Component>, ?> entityMetadata) {
      Optional<Component> name = entityMetadata.getValue();
      if (name.isPresent()) {
         this.customName = MessageTranslator.convertMessageRaw(name.get(), this.session.locale());
         this.setNametag(this.customName, true);
      } else {
         this.customName = null;
         this.setNametag(this.getDisplayName(this.customNameVisible), true);
      }
   }

   protected String standardDisplayName() {
      return EntityUtils.translatedEntityName(this.javaDefinition.type(), this.session);
   }

   protected void setNametag(@Nullable String nametag, boolean applyTeamStyling) {
      if (nametag != null && applyTeamStyling) {
         Team team = this.session.getWorldCache().getScoreboard().getTeamFor(this.teamIdentifier());
         if (team != null) {
            this.updateNametag(team);
            return;
         }
      }

      if (nametag == null) {
         nametag = "";
      }

      boolean changed = !Objects.equals(this.nametag, nametag);
      this.nametag = nametag;
      if (changed) {
         this.setNameEntityData(nametag);
         this.scoreVisibility(!nametag.isEmpty());
      }
   }

   protected void setNameEntityData(String nametag) {
      this.metadata.put(EntityDataTypes.NAME, nametag);
   }

   public void updateNametag(@Nullable Team team) {
      this.updateNametag(team, true);
   }

   protected void updateNametag(@Nullable Team team, boolean visible) {
      if (!visible) {
         this.setNametag("", false);
      } else if (team != null) {
         this.setNametag(team.displayName(this.getDisplayName(true)), false);
      } else {
         this.setNametag(this.getDisplayName(this.customNameVisible), false);
      }
   }

   protected void scoreVisibility(boolean show) {
   }

   @Nullable
   public String getDisplayName(boolean includeStandardName) {
      if (this.customName != null) {
         return this.customName;
      } else {
         return includeStandardName ? this.standardDisplayName() : null;
      }
   }

   public void setCustomNameVisible(BooleanEntityMetadata entityMetadata) {
      this.customNameVisible = entityMetadata.getPrimitiveValue();
      this.setNametag(this.getDisplayName(this.customNameVisible), true);
      this.setNametagAlwaysShow(this.customNameVisible);
   }

   public void setNametagAlwaysShow(boolean value) {
      this.metadata.put(EntityDataTypes.NAMETAG_ALWAYS_SHOW, (byte)(value ? 1 : 0));
   }

   public final void setSilent(BooleanEntityMetadata entityMetadata) {
      this.silent = entityMetadata.getPrimitiveValue();
   }

   public void setGravity(BooleanEntityMetadata entityMetadata) {
      this.setFlag(EntityFlag.HAS_GRAVITY, !entityMetadata.getPrimitiveValue());
   }

   public void setPose(Pose pose) {
      this.setFlag(EntityFlag.SLEEPING, pose.equals(Pose.SLEEPING));
      this.setFlag(EntityFlag.SWIMMING, pose.equals(Pose.SWIMMING));
      this.setDimensionsFromPose(pose);
   }

   protected void setDimensionsFromPose(Pose pose) {
      this.setBoundingBoxHeight(this.javaDefinition.height());
      this.setBoundingBoxWidth(this.javaDefinition.width());
   }

   public boolean setBoundingBoxHeight(float height) {
      if (height != this.boundingBoxHeight) {
         this.boundingBoxHeight = height;
         this.metadata.put(EntityDataTypes.HEIGHT, this.boundingBoxHeight);
         this.updatePassengerOffsets();
         return true;
      } else {
         return false;
      }
   }

   public void setBoundingBoxWidth(float width) {
      if (width != this.boundingBoxWidth) {
         this.boundingBoxWidth = width;
         this.metadata.put(EntityDataTypes.WIDTH, this.boundingBoxWidth);
      }
   }

   public void setScale(float scale) {
      this.scale = scale;
      this.applyScale();
   }

   protected void applyScale() {
      this.metadata.put(EntityDataTypes.SCALE, this.scale);
   }

   public float setFreezing(IntEntityMetadata entityMetadata) {
      int freezingTicks = Math.min(entityMetadata.getPrimitiveValue(), 140);
      float freezingPercentage = (float)freezingTicks / 140.0F;
      this.metadata.put(EntityDataTypes.FREEZING_EFFECT_STRENGTH, freezingPercentage);
      return freezingPercentage;
   }

   public void setRiderSeatPosition(Vector3f position) {
      this.metadata.put(EntityDataTypes.SEAT_OFFSET, position);
   }

   protected boolean isShaking() {
      return false;
   }

   public boolean doesJumpDismount() {
      return true;
   }

   public Vector3f bedrockRotation() {
      return Vector3f.from(this.getPitch(), this.getYaw(), this.getHeadYaw());
   }

   public Vector3f bedrockPosition() {
      float offset = this.getOffset();
      return offset == 0.0F ? this.position : this.position.up(offset);
   }

   protected void updatePassengerOffsets() {
      for (int i = 0; i < this.passengers.size(); i++) {
         Entity passenger = this.passengers.get(i);
         if (passenger != null) {
            boolean rider = i == 0;
            EntityUtils.updateMountOffset(passenger, this, rider, true, i, this.passengers.size());
            passenger.updateBedrockMetadata();
         }
      }
   }

   protected void updateMountOffset() {
      if (this.vehicle != null) {
         boolean rider = this.vehicle.getPassengers().getFirst() == this;
         EntityUtils.updateMountOffset(this, this.vehicle, rider, true, this.vehicle.getPassengers().indexOf(this), this.vehicle.getPassengers().size());
         this.updateBedrockMetadata();
      }
   }

   @Override
   public int javaId() {
      return this.entityId;
   }

   public boolean isAlive() {
      return this.valid;
   }

   public final void updateInteractiveTag() {
      InteractiveTag tag = InteractiveTag.NONE;

      for (Hand hand : EntityUtils.HANDS) {
         tag = this.testInteraction(hand);
         if (tag != InteractiveTag.NONE) {
            break;
         }
      }

      this.session.getPlayerEntity().getMetadata().put(EntityDataTypes.INTERACT_TEXT, tag.getValue());
      this.session.getPlayerEntity().updateBedrockMetadata();
   }

   protected InteractiveTag testInteraction(Hand hand) {
      if (this.isAlive() && this instanceof Leashable leashable) {
         if (leashable.leashHolderBedrockId() == this.session.getPlayerEntity().geyserId()) {
            return InteractiveTag.REMOVE_LEASH;
         }

         if (this.session.getPlayerInventory().getItemInHand(hand).is(Items.LEAD) && leashable.canBeLeashed()) {
            return InteractiveTag.LEASH;
         }
      }

      return InteractiveTag.NONE;
   }

   public InteractionResult interact(Hand hand) {
      Item itemInHand = this.session.getPlayerInventory().getItemInHand(hand).asItem();
      if (itemInHand == Items.SHEARS) {
         if (this.hasLeashesToDrop()) {
            return InteractionResult.SUCCESS;
         }

         if (this instanceof MobEntity mob && !this.session.isSneaking() && mob.canShearEquipment()) {
            return InteractionResult.SUCCESS;
         }
      } else if (this.isAlive() && this instanceof Leashable leashable) {
         if (leashable.leashHolderBedrockId() == this.session.getPlayerEntity().geyserId()) {
            return InteractionResult.SUCCESS;
         }

         if (this.session.getPlayerInventory().getItemInHand(hand).is(Items.LEAD)
            && !(this.session.getEntityCache().getEntityByGeyserId(leashable.leashHolderBedrockId()) instanceof PlayerEntity)) {
            return InteractionResult.SUCCESS;
         }
      }

      return InteractionResult.PASS;
   }

   public boolean hasLeashesToDrop() {
      BoundingBox searchBB = new BoundingBox((double)this.position.getX(), (double)this.position.getY(), (double)this.position.getZ(), 32.0, 32.0, 32.0);
      List<Leashable> leashedInRange = this.session
         .getEntityCache()
         .getEntitiesUnsafe()
         .values()
         .stream()
         .filter(entity -> {
            if (entity instanceof Leashable leashablex && leashablex.leashHolderBedrockId() == this.geyserId()) {
               return true;
            }

            return false;
         })
         .filter(
            entity -> {
               BoundingBox leashedBB = new BoundingBox(
                  entity.position().toDouble(), (double)entity.boundingBoxWidth, (double)entity.boundingBoxHeight, (double)entity.boundingBoxWidth
               );
               return searchBB.checkIntersection(leashedBB);
            }
         )
         .map(Leashable.class::cast)
         .toList();
      boolean found = !leashedInRange.isEmpty();
      if (this instanceof Leashable leashable && leashable.isLeashed()) {
         found = true;
      }

      return found;
   }

   public InteractionResult interactAt(Hand hand) {
      return InteractionResult.PASS;
   }

   public final void playEntityEvent(EntityEventType type) {
      this.playEntityEvent(type, 0);
   }

   public final void playEntityEvent(EntityEventType type, int data) {
      EntityEventPacket packet = new EntityEventPacket();
      packet.setRuntimeEntityId(this.geyserId);
      packet.setType(type);
      packet.setData(data);
      this.session.sendUpstreamPacket(packet);
   }

   @Nullable
   @Override
   public GeyserEntity vehicle() {
      return this.vehicle;
   }

   @NonNull
   @Override
   public List<GeyserEntity> passengers() {
      return List.copyOf(this.passengers);
   }

   @Override
   public void updatePropertiesBatched(@NonNull Consumer<BatchPropertyUpdater> consumer, boolean immediate) {
      if (this.propertyManager == null) {
         throw new IllegalArgumentException("Given entity has no registered properties!");
      } else {
         Objects.requireNonNull(consumer);
         this.session.ensureInEventLoop(() -> {
            final GeyserEntityProperties propertyDefinitions = this.bedrockDefinition.registeredProperties();
            consumer.accept(new BatchPropertyUpdater() {
               @Override
               public <T> void update(@NonNull GeyserEntityProperty<T> property, @Nullable T value) {
                  Objects.requireNonNull(property, "property must not be null!");
                  if (property instanceof PropertyType<T, ?> propertyType) {
                     int index = propertyDefinitions.getPropertyIndex(property.identifier().toString());
                     if (index < 0) {
                        throw new IllegalArgumentException("No property with the name " + property.identifier() + " has been registered.");
                     } else {
                        PropertyType<?, ?> expectedProperty = propertyDefinitions.getProperties().get(index);
                        if (!expectedProperty.equals(propertyType)) {
                           throw new IllegalArgumentException("The supplied property was not registered with this entity type!");
                        } else {
                           propertyType.apply(Entity.this.propertyManager, value);
                        }
                     }
                  } else {
                     throw new IllegalArgumentException("Invalid property implementation! Got: " + property.getClass().getSimpleName());
                  }
               }
            });
            if (this.propertyManager.hasProperties()) {
               if (immediate) {
                  SetEntityDataPacket packet = new SetEntityDataPacket();
                  packet.setRuntimeEntityId(this.geyserId());
                  this.propertyManager.applyFloatProperties(packet.getProperties().getFloatProperties());
                  this.propertyManager.applyIntProperties(packet.getProperties().getIntProperties());
                  this.session.sendUpstreamPacketImmediately(packet);
               } else {
                  this.session.getEntityCache().markDirty(this);
               }
            }
         });
      }
   }

   public float getOffset() {
      return Objects.requireNonNullElse(this.offsetOverride, this.offset);
   }

   public void setOffsetOverride(@Nullable Float offset) {
      this.offsetOverride = offset;
      if (this.isValid()) {
         this.moveRelativeRaw(0.0, 0.0, 0.0, 0.0F, 0.0F, 0.0F, this.isOnGround());
      }
   }

   @NonNull
   @Override
   public GeyserEntityDefinition definition() {
      return this.bedrockDefinition;
   }

   @NonNull
   @Override
   public Vector3f position() {
      return this.position;
   }

   @Override
   public <T> void override(@NonNull GeyserEntityDataType<T> dataType, @Nullable T value) {
      this.session.ensureInEventLoop(() -> {
         EntityDataBehaviorRegistry.update(this, dataType, value);
         this.session.getEntityCache().markDirty(this);
      });
   }

   @Nullable
   @Override
   public <T> T value(@NonNull GeyserEntityDataType<T> dataType) {
      return EntityDataBehaviorRegistry.value(this, dataType);
   }

   @Nullable
   @Override
   public <T> T override(@NonNull GeyserEntityDataType<T> dataType) {
      return EntityDataBehaviorRegistry.override(this, dataType);
   }

   public EntityType getEntityType() {
      return this.javaDefinition.type().mcpl();
   }

   @Generated
   public GeyserSession getSession() {
      return this.session;
   }

   @Generated
   public BedrockEntityDefinition bedrockDefinition() {
      return this.bedrockDefinition;
   }

   @Generated
   public EntityTypeDefinition<?> getJavaDefinition() {
      return this.javaDefinition;
   }

   @Generated
   public int getEntityId() {
      return this.entityId;
   }

   @Generated
   @Override
   public long geyserId() {
      return this.geyserId;
   }

   @Generated
   @Override
   public UUID uuid() {
      return this.uuid;
   }

   @Generated
   public String getNametag() {
      return this.nametag;
   }

   @Generated
   public boolean isCustomNameVisible() {
      return this.customNameVisible;
   }

   @Generated
   public Vector3f getPosition() {
      return this.position;
   }

   @Generated
   public Vector3f getMotion() {
      return this.motion;
   }

   @Generated
   @Nullable
   public Float getOffsetOverride() {
      return this.offsetOverride;
   }

   @Generated
   public float getYaw() {
      return this.yaw;
   }

   @Generated
   public float getPitch() {
      return this.pitch;
   }

   @Generated
   public float getHeadYaw() {
      return this.headYaw;
   }

   @Generated
   public boolean isOnGround() {
      return this.onGround;
   }

   @Generated
   public boolean isValid() {
      return this.valid;
   }

   @Generated
   public float getBoundingBoxHeight() {
      return this.boundingBoxHeight;
   }

   @Generated
   public float getBoundingBoxWidth() {
      return this.boundingBoxWidth;
   }

   @Generated
   public boolean isSilent() {
      return this.silent;
   }

   @Generated
   public List<Entity> getPassengers() {
      return this.passengers;
   }

   @Generated
   public Entity getVehicle() {
      return this.vehicle;
   }

   @Generated
   public GeyserEntityDataManager getMetadata() {
      return this.metadata;
   }

   @Generated
   public float getScale() {
      return this.scale;
   }

   @Generated
   @Nullable
   public GeyserEntityPropertyManager getPropertyManager() {
      return this.propertyManager;
   }

   @Generated
   public Entity bedrockDefinition(final BedrockEntityDefinition bedrockDefinition) {
      this.bedrockDefinition = bedrockDefinition;
      return this;
   }

   @Generated
   public void setJavaDefinition(final EntityTypeDefinition<?> javaDefinition) {
      this.javaDefinition = javaDefinition;
   }

   @Generated
   public void setEntityId(final int entityId) {
      this.entityId = entityId;
   }

   @Generated
   public Entity uuid(final UUID uuid) {
      this.uuid = uuid;
      return this;
   }

   @Generated
   public void setPosition(final Vector3f position) {
      this.position = position;
   }

   @Generated
   public void setMotion(final Vector3f motion) {
      this.motion = motion;
   }

   @Generated
   public void setOffset(final float offset) {
      this.offset = offset;
   }

   @Generated
   public void setYaw(final float yaw) {
      this.yaw = yaw;
   }

   @Generated
   public void setPitch(final float pitch) {
      this.pitch = pitch;
   }

   @Generated
   public void setHeadYaw(final float headYaw) {
      this.headYaw = headYaw;
   }

   @Generated
   public void setOnGround(final boolean onGround) {
      this.onGround = onGround;
   }

   @Generated
   public void setValid(final boolean valid) {
      this.valid = valid;
   }

   @Generated
   public void setPassengers(final List<Entity> passengers) {
      this.passengers = passengers;
   }

   @Generated
   public void setVehicle(final Entity vehicle) {
      this.vehicle = vehicle;
   }

   @Generated
   protected void setFlagsDirty(final boolean flagsDirty) {
      this.flagsDirty = flagsDirty;
   }
}
