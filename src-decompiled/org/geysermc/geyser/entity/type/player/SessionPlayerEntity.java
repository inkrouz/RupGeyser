package org.geysermc.geyser.entity.type.player;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector2f;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.AttributeData;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.MovePlayerPacket;
import org.cloudburstmc.protocol.bedrock.packet.SetEntityMotionPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAttributesPacket;
import org.cloudburstmc.protocol.bedrock.packet.MovePlayerPacket.Mode;
import org.cloudburstmc.protocol.bedrock.packet.MovePlayerPacket.TeleportationCause;
import org.geysermc.geyser.entity.VanillaEntities;
import org.geysermc.geyser.entity.attribute.GeyserAttributeType;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.BoatEntity;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.input.InputLocksFlag;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.level.block.Blocks;
import org.geysermc.geyser.level.block.property.Properties;
import org.geysermc.geyser.level.block.type.BlockState;
import org.geysermc.geyser.level.block.type.TrapDoorBlock;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.TeleportCache;
import org.geysermc.geyser.session.cache.tags.BlockTag;
import org.geysermc.geyser.util.AttributeUtils;
import org.geysermc.geyser.util.DimensionUtils;
import org.geysermc.geyser.util.MathUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.Effect;
import org.geysermc.mcprotocollib.protocol.data.game.entity.EquipmentSlot;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.Attribute;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.AttributeType.Builtin;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.GlobalPos;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.Pose;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.FloatEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Equippable;

public class SessionPlayerEntity extends PlayerEntity {
   protected final Map<GeyserAttributeType, AttributeData> attributes = new Object2ObjectOpenHashMap<>();
   private double blockInteractionRange = (double)GeyserAttributeType.BLOCK_INTERACTION_RANGE.getDefaultValue();
   private double miningEfficiency = (double)GeyserAttributeType.MINING_EFFICIENCY.getDefaultValue();
   private double blockBreakSpeed = (double)GeyserAttributeType.BLOCK_BREAK_SPEED.getDefaultValue();
   private double submergedMiningSpeed = (double)GeyserAttributeType.SUBMERGED_MINING_SPEED.getDefaultValue();
   private boolean isRidingInFront;
   private Vector2f vehicleInput = Vector2f.ZERO;
   private int vehicleJumpStrength;
   private int lastAirSupply = this.getMaxAir();
   private boolean insideScaffolding = false;
   private Vector3f lastTickEndVelocity = Vector3f.ZERO;
   private Vector2f bedrockInteractRotation = Vector2f.ZERO;
   private float javaYaw;
   private boolean collidingVertically;
   @Nullable
   private Integer removedPlayerVehicleId = null;

   public SessionPlayerEntity(GeyserSession session) {
      super(new EntitySpawnContext(session, VanillaEntities.PLAYER, -1, null), null, null);
      this.valid = true;
   }

   @Override
   protected void initializeMetadata() {
      super.initializeMetadata();
      this.setFlag(EntityFlag.PUSH_TOWARDS_CLOSEST_SPACE, true);
   }

   @Override
   protected void setClientSideSilent() {
   }

   @Override
   public void spawnEntity() {
   }

   @Override
   public void setYaw(float yaw) {
      super.setYaw(yaw);
      this.javaYaw = yaw;
   }

   @Override
   public Vector3f bedrockPosition() {
      TeleportCache unconfirmedTeleport = this.session.getUnconfirmedTeleport();
      return unconfirmedTeleport != null ? unconfirmedTeleport.getAdjustedPosition().up(this.getOffset()) : super.bedrockPosition();
   }

   @Override
   public void moveRelativeRaw(double relX, double relY, double relZ, float yaw, float pitch, float headYaw, boolean isOnGround) {
      super.moveRelativeRaw(relX, relY, relZ, yaw, pitch, headYaw, isOnGround);
      this.session.getCollisionManager().updatePlayerBoundingBox(this.position);
   }

   @Override
   public void setPosition(Vector3f position) {
      if (this.valid) {
         this.session.getCollisionManager().updatePlayerBoundingBox(position);
         if (this.session.isNoClip() && position.getY() >= (float)(this.session.getBedrockDimension().minY() - 5)) {
            this.session.setNoClip(false);
         }
      }

      this.position = position;
   }

   @Override
   public void updateHeadLookRotation(float headYaw) {
      if (this.vehicle != null) {
         this.setHeadYaw(headYaw);
      } else {
         super.updateHeadLookRotation(headYaw);
      }
   }

   public void updateOwnRotation(float yaw, float pitch, float headYaw) {
      this.setYaw(yaw);
      this.setPitch(pitch);
      this.setHeadYaw(headYaw);
      if (this.vehicle == null) {
         MovePlayerPacket movePlayerPacket = new MovePlayerPacket();
         movePlayerPacket.setRuntimeEntityId(this.geyserId);
         movePlayerPacket.setPosition(this.bedrockPosition());
         movePlayerPacket.setRotation(this.bedrockRotation());
         movePlayerPacket.setOnGround(this.isOnGround());
         movePlayerPacket.setMode(Mode.TELEPORT);
         movePlayerPacket.setTeleportationCause(TeleportationCause.BEHAVIOR);
         this.session.sendUpstreamPacket(movePlayerPacket);
         SetEntityMotionPacket entityMotionPacket = new SetEntityMotionPacket();
         entityMotionPacket.setRuntimeEntityId(this.geyserId);
         entityMotionPacket.setMotion(this.motion);
         this.session.sendUpstreamPacket(entityMotionPacket);
      }
   }

   public void setPositionFromBedrockPos(Vector3f position) {
      if (this.vehicle != null) {
         this.position = position.down(this.vehicle.getOffset());
      } else {
         this.position = position.down(this.getOffset());
      }

      if (this.session.isNoClip() && this.position.getY() >= (float)(this.session.getBedrockDimension().minY() - 5)) {
         this.session.setNoClip(false);
      }
   }

   @Override
   public void setFlags(ByteEntityMetadata entityMetadata) {
      if (!this.session.getGameMode().equals(GameMode.SPECTATOR)) {
         super.setFlags(entityMetadata);
      }
   }

   @Override
   protected void setSneaking(boolean value) {
      if (value) {
         this.session.startSneaking(false);
      } else {
         this.session.setShouldSendSneak(false);
         this.session.stopSneaking(false);
      }
   }

   @Override
   protected void setAttributeScale(float scale) {
      super.setAttributeScale(scale);
      this.session.getCollisionManager().setScale(this.attributeScale);
      this.session.getCollisionManager().updatePlayerBoundingBox();
   }

   public void updateBoundingBox() {
      this.metadata.put(EntityDataTypes.HEIGHT, this.getBoundingBoxHeight());
      this.metadata.put(EntityDataTypes.WIDTH, this.getBoundingBoxWidth());
      this.updateBedrockMetadata();
   }

   @Override
   public boolean setBoundingBoxHeight(float height) {
      if (super.setBoundingBoxHeight(height)) {
         if (this.valid) {
            this.session.getCollisionManager().updatePlayerBoundingBox();
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void setPose(Pose pose) {
      super.setPose(pose);
      if (pose != this.session.getPose()) {
         this.session.setPose(pose);
         this.updateBedrockMetadata();
      }
   }

   @Override
   public void setPitch(float pitch) {
      this.pitch = pitch;
   }

   public float getMaxHealth() {
      return this.maxHealth;
   }

   public float getHealth() {
      return this.health;
   }

   public void setHealth(float health) {
      this.health = health;
   }

   @Override
   protected void setAirSupply(int amount) {
      this.setFlag(EntityFlag.BREATHING, amount >= this.lastAirSupply);
      this.lastAirSupply = amount;
      super.setAirSupply(amount);
   }

   @Override
   public void setRiderSeatPosition(Vector3f position) {
      super.setRiderSeatPosition(position);
      this.isRidingInFront = position != null && position.getX() > 0.0F;
   }

   @Override
   public AttributeData createHealthAttribute() {
      if (this.maxHealth % 2.0F == 1.0F) {
         this.maxHealth++;
      }

      return super.createHealthAttribute();
   }

   @Override
   protected boolean hasEnderEye(boolean offhand) {
      return offhand
         ? this.session.getPlayerInventory().getOffhand().is(Items.ENDER_EYE)
         : this.session.getPlayerInventory().getItemInHand().is(Items.ENDER_EYE);
   }

   @Override
   protected boolean hasShield(boolean offhand) {
      return offhand ? this.session.getPlayerInventory().getOffhand().is(Items.SHIELD) : this.session.getPlayerInventory().getItemInHand().is(Items.SHIELD);
   }

   @Override
   protected boolean hasChargedProjectiles() {
      List<ItemStack> chargedProjectiles = this.session.getPlayerInventory().getItemInHand().getComponent(DataComponentTypes.CHARGED_PROJECTILES);
      return chargedProjectiles != null && !chargedProjectiles.isEmpty();
   }

   @Override
   protected void updateAttribute(Attribute javaAttribute, List<AttributeData> newAttributes) {
      if (javaAttribute.getType() instanceof Builtin type) {
         switch (type) {
            case ATTACK_SPEED:
               this.session.setAttackSpeed(AttributeUtils.calculateValue(javaAttribute));
               break;
            case BLOCK_INTERACTION_RANGE:
               this.blockInteractionRange = AttributeUtils.calculateValue(javaAttribute);
               break;
            case MINING_EFFICIENCY:
               this.miningEfficiency = AttributeUtils.calculateValue(javaAttribute);
               break;
            case BLOCK_BREAK_SPEED:
               this.blockBreakSpeed = AttributeUtils.calculateValue(javaAttribute);
               break;
            case SUBMERGED_MINING_SPEED:
               this.submergedMiningSpeed = AttributeUtils.calculateValue(javaAttribute);
               break;
            default:
               super.updateAttribute(javaAttribute, newAttributes);
         }
      }
   }

   @Override
   protected AttributeData calculateAttribute(Attribute javaAttribute, GeyserAttributeType type) {
      AttributeData attributeData = super.calculateAttribute(javaAttribute, type);
      this.attributes.put(type, attributeData);
      return attributeData;
   }

   public float attributeOrDefault(GeyserAttributeType type) {
      AttributeData attribute = this.attributes.get(type);
      return attribute == null ? type.getDefaultValue() : attribute.getValue();
   }

   public void setLastDeathPosition(@Nullable GlobalPos pos) {
      if (pos != null) {
         this.metadata.put(EntityDataTypes.PLAYER_LAST_DEATH_POS, pos.getPosition());
         this.metadata.put(EntityDataTypes.PLAYER_LAST_DEATH_DIMENSION, DimensionUtils.javaToBedrock(pos.getDimension().asString()));
         this.metadata.put(EntityDataTypes.PLAYER_HAS_DIED, true);
      } else {
         this.metadata.put(EntityDataTypes.PLAYER_HAS_DIED, false);
      }
   }

   @Override
   public UUID getTabListUuid() {
      return this.session.getAuthData().uuid();
   }

   @Override
   public void setAbsorptionHearts(FloatEntityMetadata entityMetadata) {
      this.attributes.put(GeyserAttributeType.ABSORPTION, GeyserAttributeType.ABSORPTION.getAttribute(entityMetadata.getPrimitiveValue()));
      super.setAbsorptionHearts(entityMetadata);
   }

   @Override
   public void setLivingEntityFlags(ByteEntityMetadata entityMetadata) {
      super.setLivingEntityFlags(entityMetadata);
      byte xd = entityMetadata.getPrimitiveValue();
      boolean isUsingOffhand = (xd & 2) == 2;
      if (this.session.getWorldCache().hasCooldown(isUsingOffhand ? this.getOffHandItem() : this.getMainHandItem())) {
         this.setFlag(EntityFlag.BLOCKING, false);
      }

      this.forceFlagUpdate();
   }

   @Override
   public void resetMetadata() {
      super.resetMetadata();
      this.resetAir();
      this.attributes.remove(GeyserAttributeType.ABSORPTION);
      UpdateAttributesPacket attributesPacket = new UpdateAttributesPacket();
      attributesPacket.setRuntimeEntityId(this.geyserId);
      attributesPacket.setAttributes(Collections.singletonList(GeyserAttributeType.ABSORPTION.getAttribute(0.0F)));
      this.session.sendUpstreamPacket(attributesPacket);
      this.metadata.put(EntityDataTypes.EFFECT_AMBIENCE, (byte)0);
      this.metadata.put(EntityDataTypes.FREEZING_EFFECT_STRENGTH, 0.0F);
      this.metadata.put(EntityDataTypes.VISIBLE_MOB_EFFECTS, 0L);
      this.silent = false;
   }

   public void resetAttributes() {
      this.attributes.clear();
      this.maxHealth = GeyserAttributeType.MAX_HEALTH.getDefaultValue();
      this.blockInteractionRange = (double)GeyserAttributeType.BLOCK_INTERACTION_RANGE.getDefaultValue();
      UpdateAttributesPacket attributesPacket = new UpdateAttributesPacket();
      attributesPacket.setRuntimeEntityId(this.geyserId);
      attributesPacket.setAttributes(Collections.singletonList(GeyserAttributeType.MOVEMENT_SPEED.getAttribute()));
      this.session.sendUpstreamPacket(attributesPacket);
   }

   public void resetAir() {
      this.setAirSupply(this.getMaxAir());
   }

   public void setVehicleInput(Vector2f vehicleInput) {
      this.vehicleInput = Vector2f.from(MathUtils.clamp(vehicleInput.getX(), -1.0F, 1.0F), MathUtils.clamp(vehicleInput.getY(), -1.0F, 1.0F));
   }

   public void setVehicleJumpStrength(int vehicleJumpStrength) {
      this.vehicleJumpStrength = MathUtils.constrain(vehicleJumpStrength, 0, 100);
   }

   @Override
   public void setVehicle(Entity entity) {
      if (entity instanceof BoatEntity) {
         entity.setBoundingBoxWidth(1.375F);
         entity.setBoundingBoxHeight(0.5625F);
         entity.updateBedrockMetadata();
      } else if (entity == null && this.vehicle instanceof BoatEntity) {
         this.vehicle.setBoundingBoxWidth(this.vehicle.getJavaDefinition().width());
         this.vehicle.setBoundingBoxHeight(this.vehicle.getJavaDefinition().height());
         this.vehicle.updateBedrockMetadata();
      }

      if (entity != null) {
         this.removedPlayerVehicleId = null;
      }

      this.session.setLockInput(InputLocksFlag.JUMP, entity != null && entity.doesJumpDismount());
      this.session.updateInputLocks();
      super.setVehicle(entity);
   }

   public float getJumpVelocity() {
      float velocity = 0.42F;
      if (this.session.getGeyser().getWorldManager().blockAt(this.session, this.position.down(0.1F).toInt()).is(Blocks.HONEY_BLOCK)) {
         velocity *= 0.6F;
      }

      return velocity + 0.1F * (float)this.session.getEffectCache().getJumpPower();
   }

   public boolean isOnClimbableBlock() {
      if (this.session.getGameMode() == GameMode.SPECTATOR) {
         return false;
      } else {
         Vector3i pos = this.position.toInt();
         BlockState state = this.session.getGeyser().getWorldManager().blockAt(this.session, pos);
         if (state.block().is(this.session, BlockTag.CLIMBABLE)) {
            return true;
         } else if (state.block() instanceof TrapDoorBlock) {
            if (!state.getValue(Properties.OPEN)) {
               return false;
            } else {
               BlockState belowState = this.session.getGeyser().getWorldManager().blockAt(this.session, pos.down());
               return belowState.is(Blocks.LADDER) && belowState.getValue(Properties.HORIZONTAL_FACING) == state.getValue(Properties.HORIZONTAL_FACING);
            }
         } else {
            return false;
         }
      }
   }

   public boolean canStartGliding() {
      if (this.session.getEffectCache().getEntityEffects().contains(Effect.LEVITATION)) {
         return false;
      } else if (!this.isOnClimbableBlock() && !this.session.getPlayerEntity().isOnGround()) {
         if (this.session.getCollisionManager().isPlayerTouchingWater()) {
            return false;
         } else {
            for (Entry<EquipmentSlot, GeyserItemStack> entry : this.session.getPlayerInventory().getEquipment().entrySet()) {
               if (entry.getValue().getComponent(DataComponentTypes.GLIDER) != null) {
                  Equippable equippable = entry.getValue().getComponent(DataComponentTypes.EQUIPPABLE);
                  if (equippable != null && equippable.slot() == entry.getKey() && !entry.getValue().nextDamageWillBreak()) {
                     return true;
                  }
               }

               if (entry.getKey() == EquipmentSlot.CHESTPLATE && !entry.getValue().is(Items.ELYTRA)) {
                  return false;
               }
            }

            return false;
         }
      } else {
         return false;
      }
   }

   public void forceFlagUpdate() {
      this.setFlagsDirty(true);
   }

   public boolean isGliding() {
      return this.getFlag(EntityFlag.GLIDING);
   }

   @Generated
   public Map<GeyserAttributeType, AttributeData> getAttributes() {
      return this.attributes;
   }

   @Generated
   public double getBlockInteractionRange() {
      return this.blockInteractionRange;
   }

   @Generated
   public double getMiningEfficiency() {
      return this.miningEfficiency;
   }

   @Generated
   public double getBlockBreakSpeed() {
      return this.blockBreakSpeed;
   }

   @Generated
   public double getSubmergedMiningSpeed() {
      return this.submergedMiningSpeed;
   }

   @Generated
   public boolean isRidingInFront() {
      return this.isRidingInFront;
   }

   @Generated
   public Vector2f getVehicleInput() {
      return this.vehicleInput;
   }

   @Generated
   public int getVehicleJumpStrength() {
      return this.vehicleJumpStrength;
   }

   @Generated
   public boolean isInsideScaffolding() {
      return this.insideScaffolding;
   }

   @Generated
   public void setInsideScaffolding(final boolean insideScaffolding) {
      this.insideScaffolding = insideScaffolding;
   }

   @Generated
   public Vector3f getLastTickEndVelocity() {
      return this.lastTickEndVelocity;
   }

   @Generated
   public void setLastTickEndVelocity(final Vector3f lastTickEndVelocity) {
      this.lastTickEndVelocity = lastTickEndVelocity;
   }

   @Generated
   public Vector2f getBedrockInteractRotation() {
      return this.bedrockInteractRotation;
   }

   @Generated
   public void setBedrockInteractRotation(final Vector2f bedrockInteractRotation) {
      this.bedrockInteractRotation = bedrockInteractRotation;
   }

   @Generated
   public float getJavaYaw() {
      return this.javaYaw;
   }

   @Generated
   public void setJavaYaw(final float javaYaw) {
      this.javaYaw = javaYaw;
   }

   @Generated
   public boolean isCollidingVertically() {
      return this.collidingVertically;
   }

   @Generated
   public void setCollidingVertically(final boolean collidingVertically) {
      this.collidingVertically = collidingVertically;
   }

   @Generated
   @Nullable
   public Integer getRemovedPlayerVehicleId() {
      return this.removedPlayerVehicleId;
   }

   @Generated
   public void setRemovedPlayerVehicleId(@Nullable final Integer removedPlayerVehicleId) {
      this.removedPlayerVehicleId = removedPlayerVehicleId;
   }
}
