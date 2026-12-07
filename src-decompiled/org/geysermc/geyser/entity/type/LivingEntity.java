package org.geysermc.geyser.entity.type;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Optional;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.GenericMath;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.math.vector.Vector3i;
import org.cloudburstmc.protocol.bedrock.data.AttributeData;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.packet.MobArmorEquipmentPacket;
import org.cloudburstmc.protocol.bedrock.packet.MobEquipmentPacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityDeltaPacket;
import org.cloudburstmc.protocol.bedrock.packet.UpdateAttributesPacket;
import org.cloudburstmc.protocol.bedrock.packet.MoveEntityDeltaPacket.Flag;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.entity.attribute.GeyserAttributeType;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.geyser.entity.type.living.animal.HappyGhastEntity;
import org.geysermc.geyser.entity.vehicle.ClientVehicle;
import org.geysermc.geyser.entity.vehicle.HappyGhastVehicleComponent;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.level.EffectType;
import org.geysermc.geyser.network.bedrock.GameProtocol;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.scoreboard.Team;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.tags.ItemTag;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.geyser.util.AttributeUtils;
import org.geysermc.geyser.util.EntityUtils;
import org.geysermc.geyser.util.InteractionResult;
import org.geysermc.geyser.util.MathUtils;
import org.geysermc.mcprotocollib.protocol.data.game.entity.EquipmentSlot;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.Attribute;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.AttributeType.Builtin;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.Pose;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.FloatEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.IntEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ObjectEntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Equippable;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.ColorParticleData;
import org.geysermc.mcprotocollib.protocol.data.game.level.particle.Particle;

public class LivingEntity extends Entity implements Tickable {
   protected EnumMap<EquipmentSlot, GeyserItemStack> equipment = new EnumMap<>(EquipmentSlot.class);
   protected float health = 1.0F;
   protected float maxHealth = 20.0F;
   private boolean isMaxFrozenState = false;
   protected float attributeScale;
   private Vector3f lerpPosition = this.position;
   private int lerpSteps;
   protected boolean dirtyYaw;
   protected boolean dirtyHeadYaw;
   protected boolean dirtyPitch;

   public LivingEntity(EntitySpawnContext context) {
      super(context);
   }

   public GeyserItemStack getItemInSlot(EquipmentSlot slot) {
      GeyserItemStack stack = this.equipment.get(slot);
      return stack == null ? GeyserItemStack.EMPTY : stack;
   }

   public GeyserItemStack getMainHandItem() {
      return this.getItemInSlot(EquipmentSlot.MAIN_HAND);
   }

   public GeyserItemStack getOffHandItem() {
      return this.getItemInSlot(EquipmentSlot.OFF_HAND);
   }

   public boolean isHolding(Item item) {
      return this.getMainHandItem().is(item) || this.getOffHandItem().is(item);
   }

   public void setHelmet(GeyserItemStack stack) {
      this.equipment.put(EquipmentSlot.HELMET, stack);
   }

   public void setChestplate(GeyserItemStack stack) {
      this.equipment.put(EquipmentSlot.CHESTPLATE, stack);
   }

   public void setLeggings(GeyserItemStack stack) {
      this.equipment.put(EquipmentSlot.LEGGINGS, stack);
   }

   public void setBoots(GeyserItemStack stack) {
      this.equipment.put(EquipmentSlot.BOOTS, stack);
   }

   public void setBody(GeyserItemStack stack) {
      this.equipment.put(EquipmentSlot.BODY, stack);
   }

   public void setSaddle(GeyserItemStack stack) {
      this.equipment.put(EquipmentSlot.SADDLE, stack);
      boolean saddled = false;
      if (!stack.isEmpty()) {
         Equippable equippable = stack.getComponent(DataComponentTypes.EQUIPPABLE);
         saddled = equippable != null && equippable.slot() == EquipmentSlot.SADDLE;
      }

      this.updateSaddled(saddled);
   }

   public void setHand(GeyserItemStack stack) {
      this.equipment.put(EquipmentSlot.MAIN_HAND, stack);
   }

   public void setOffhand(GeyserItemStack stack) {
      this.equipment.put(EquipmentSlot.OFF_HAND, stack);
   }

   protected void updateSaddled(boolean saddled) {
      this.setFlag(EntityFlag.SADDLED, saddled);
      this.updateBedrockMetadata();
      Entity mouseoverEntity = this.session.getMouseoverEntity();
      if (mouseoverEntity != null && mouseoverEntity.getEntityId() == this.entityId) {
         mouseoverEntity.updateInteractiveTag();
      }
   }

   public void switchHands() {
      GeyserItemStack offhand = this.equipment.get(EquipmentSlot.OFF_HAND);
      this.equipment.put(EquipmentSlot.OFF_HAND, this.equipment.get(EquipmentSlot.MAIN_HAND));
      this.equipment.put(EquipmentSlot.MAIN_HAND, offhand);
   }

   @Override
   protected void initializeMetadata() {
      this.scale = 1.0F;
      this.attributeScale = 1.0F;
      super.initializeMetadata();
      this.metadata.put(EntityDataTypes.STRUCTURAL_INTEGRITY, 1);
   }

   @Override
   public void updateNametag(@Nullable Team team) {
      this.updateNametag(team, this.passengers.isEmpty() && (team == null || team.isVisibleFor(this.session.getPlayerEntity().getUsername())));
   }

   @Override
   public void setPassengers(List<Entity> passengers) {
      super.setPassengers(passengers);
      this.updateNametag(this.session.getWorldCache().getScoreboard().getTeamFor(this.teamIdentifier()));
   }

   @Override
   public void setCustomName(EntityMetadata<Optional<Component>, ?> entityMetadata) {
      super.setCustomName(entityMetadata);
      if (!this.passengers.isEmpty() || this == this.session.getSpectatedEntity()) {
         this.setNametag("", false);
      }
   }

   public void setLivingEntityFlags(ByteEntityMetadata entityMetadata) {
      byte xd = entityMetadata.getPrimitiveValue();
      boolean isUsingItem = (xd & 1) == 1;
      boolean isUsingOffhand = (xd & 2) == 2;
      boolean isUsingShield = this.hasShield(isUsingOffhand);
      boolean isUsingEnderEye = this.hasEnderEye(isUsingOffhand);
      boolean isChargedProjectilesItem = this.hasChargedProjectiles();
      this.setFlag(EntityFlag.USING_ITEM, isUsingItem && !isUsingShield && !isUsingEnderEye && !isChargedProjectilesItem);
      this.setFlag(EntityFlag.BLOCKING, isUsingItem && isUsingShield);
      this.setSpinAttack((xd & 4) == 4);
      this.setFlag(EntityFlag.EMERGING, isUsingItem && isUsingOffhand);
   }

   protected void setSpinAttack(boolean value) {
      this.setFlag(EntityFlag.DAMAGE_NEARBY_MOBS, value);
   }

   public void setHealth(FloatEntityMetadata entityMetadata) {
      this.health = Math.max(0.0F, entityMetadata.getPrimitiveValue());
      if (this.health > this.maxHealth) {
         this.maxHealth = this.health;
      }

      AttributeData healthData = this.createHealthAttribute();
      UpdateAttributesPacket attributesPacket = new UpdateAttributesPacket();
      attributesPacket.setRuntimeEntityId(this.geyserId);
      attributesPacket.setAttributes(Collections.singletonList(healthData));
      this.session.sendUpstreamPacket(attributesPacket);
   }

   public void setParticles(ObjectEntityMetadata<List<Particle>> entityMetadata) {
      List<Particle> particles = entityMetadata.getValue();
      int count = 0;
      long visibleEffects = 0L;

      for (Particle particle : particles) {
         EffectType effectType = null;
         switch (particle.getType()) {
            case ENTITY_EFFECT:
               effectType = EffectType.fromColor(((ColorParticleData)particle.getData()).getColor());
               break;
            case INFESTED:
               effectType = EffectType.INFESTED;
               break;
            case ITEM_SLIME:
               effectType = EffectType.OOZING;
               break;
            case ITEM_COBWEB:
               effectType = EffectType.WEAVING;
               break;
            case SMALL_GUST:
               effectType = EffectType.WIND_CHARGED;
               break;
            case TRIAL_OMEN:
               effectType = EffectType.TRIAL_OMEN;
               break;
            case RAID_OMEN:
               effectType = EffectType.RAID_OMEN;
         }

         if (effectType == null) {
            GeyserImpl.getInstance().getLogger().debug("Could not map particle " + particle.getType() + " to an effect for entity " + this.entityId);
         } else {
            int bedrockEffectId = effectType.getBedrockId();
            int ambient = 0;
            int effectBits = (bedrockEffectId & 63) << 1 | ambient;
            visibleEffects = visibleEffects << 7 | (long)effectBits;
            if (++count >= 8) {
               break;
            }
         }
      }

      if (count != 0 || particles.isEmpty()) {
         this.metadata.put(EntityDataTypes.VISIBLE_MOB_EFFECTS, visibleEffects);
      }
   }

   @Nullable
   public Vector3i setBedPosition(EntityMetadata<Optional<Vector3i>, ?> entityMetadata) {
      Optional<Vector3i> optionalPos = entityMetadata.getValue();
      if (optionalPos.isPresent()) {
         Vector3i bedPosition = optionalPos.get();
         this.metadata.put(EntityDataTypes.BED_POSITION, bedPosition);
         this.setPosition(bedPosition.toFloat().add(0.5, 0.6875, 0.5));
         return bedPosition;
      } else {
         return null;
      }
   }

   protected boolean hasEnderEye(boolean offhand) {
      return offhand ? this.getOffHandItem().is(Items.ENDER_EYE) : this.getMainHandItem().is(Items.ENDER_EYE);
   }

   protected boolean hasShield(boolean offhand) {
      return offhand ? this.getOffHandItem().is(Items.SHIELD) : this.getMainHandItem().is(Items.SHIELD);
   }

   protected boolean hasChargedProjectiles() {
      List<ItemStack> chargedProjectiles = this.getMainHandItem().getComponent(DataComponentTypes.CHARGED_PROJECTILES);
      return chargedProjectiles != null && !chargedProjectiles.isEmpty();
   }

   @Override
   protected boolean isShaking() {
      return this.isMaxFrozenState;
   }

   @Override
   protected void setDimensionsFromPose(Pose pose) {
      if (pose == Pose.SLEEPING) {
         this.setBoundingBoxWidth(0.2F);
         this.setBoundingBoxHeight(0.2F);
      } else {
         super.setDimensionsFromPose(pose);
      }
   }

   @Override
   public float setFreezing(IntEntityMetadata entityMetadata) {
      float freezingPercentage = super.setFreezing(entityMetadata);
      this.isMaxFrozenState = freezingPercentage >= 1.0F;
      this.setFlag(EntityFlag.SHAKING, this.isShaking());
      return freezingPercentage;
   }

   protected void setAttributeScale(float scale) {
      this.attributeScale = MathUtils.clamp(scale, GeyserAttributeType.SCALE.getMinimum(), GeyserAttributeType.SCALE.getMaximum());
      this.applyScale();
   }

   @Override
   protected void applyScale() {
      this.metadata.put(EntityDataTypes.SCALE, this.scale * this.attributeScale);
   }

   protected AttributeData createHealthAttribute() {
      return new AttributeData(GeyserAttributeType.HEALTH.getBedrockIdentifier(), 0.0F, this.maxHealth, (float)Math.ceil((double)this.health), this.maxHealth);
   }

   @Override
   public boolean isAlive() {
      return this.valid && this.health > 0.0F;
   }

   @Override
   public InteractionResult interact(Hand hand) {
      GeyserItemStack itemStack = this.session.getPlayerInventory().getItemInHand(hand);
      if (itemStack.is(Items.NAME_TAG)) {
         InteractionResult result = this.checkInteractWithNameTag(itemStack);
         if (result.consumesAction()) {
            return result;
         }
      }

      Equippable equippable = itemStack.getComponent(DataComponentTypes.EQUIPPABLE);
      return equippable != null
            && equippable.equipOnInteract()
            && this.isAlive()
            && this.isEquippableInSlot(itemStack, equippable.slot())
            && this.getItemInSlot(equippable.slot()).isEmpty()
         ? InteractionResult.SUCCESS
         : super.interact(hand);
   }

   @Override
   public void moveRelative(double relX, double relY, double relZ, float yaw, float pitch, float headYaw, boolean isOnGround) {
      if (this instanceof ClientVehicle clientVehicle) {
         if (clientVehicle.shouldSimulateMovement()) {
            return;
         }

         clientVehicle.getVehicleComponent().moveRelative(relX, relY, relZ);
      }

      if (this.shouldLerp()
         && (relX != 0.0 || relY != 0.0 || relZ != 0.0)
         && this.position.distanceSquared(this.session.getPlayerEntity().position()) < 4096.0F) {
         this.dirtyPitch = pitch != this.pitch;
         this.dirtyYaw = yaw != this.yaw;
         this.dirtyHeadYaw = headYaw != this.headYaw;
         this.setYaw(yaw);
         this.setPitch(pitch);
         this.setHeadYaw(headYaw);
         this.setOnGround(isOnGround);
         this.lerpPosition = this.lerpSteps == 0 ? this.position.add(relX, relY, relZ) : this.lerpPosition.add(relX, relY, relZ);
         this.lerpSteps = 3;
      } else {
         super.moveRelative(relX, relY, relZ, yaw, pitch, headYaw, isOnGround);
      }
   }

   @Override
   public void moveAbsolute(Vector3f position, float yaw, float pitch, float headYaw, boolean isOnGround, boolean teleported) {
      if (this.shouldLerp()
         && position.distanceSquared(this.position) < 4096.0F
         && position.distanceSquared(this.session.getPlayerEntity().position()) < 4096.0F) {
         this.dirtyPitch = this.dirtyYaw = this.dirtyHeadYaw = true;
         this.setYaw(yaw);
         this.setPitch(pitch);
         this.setHeadYaw(headYaw);
         this.setOnGround(isOnGround);
         this.lerpPosition = position;
         this.lerpSteps = 3;
      } else {
         super.moveAbsolute(position, yaw, pitch, headYaw, isOnGround, teleported);
      }
   }

   public boolean shouldLerp() {
      return !(this instanceof ClientVehicle clientVehicle) ? true : !clientVehicle.shouldSimulateMovement() && !this.session.isInClientPredictedVehicle();
   }

   @Override
   public void tick() {
      if (this.lerpSteps > 0) {
         float time = 1.0F / (float)this.lerpSteps;
         float lerpXTotal = GenericMath.lerp(this.position.getX(), this.lerpPosition.getX(), time);
         float lerpYTotal = GenericMath.lerp(this.position.getY(), this.lerpPosition.getY(), time);
         float lerpZTotal = GenericMath.lerp(this.position.getZ(), this.lerpPosition.getZ(), time);
         MoveEntityDeltaPacket moveEntityPacket = new MoveEntityDeltaPacket();
         moveEntityPacket.getFlags().add(Flag.TELEPORTING);
         moveEntityPacket.setRuntimeEntityId(this.geyserId);
         if (this.onGround) {
            moveEntityPacket.getFlags().add(Flag.ON_GROUND);
         }

         if (lerpXTotal != this.position.getX()) {
            moveEntityPacket.getFlags().add(Flag.HAS_X);
         }

         if (lerpYTotal != this.position.getY()) {
            moveEntityPacket.getFlags().add(Flag.HAS_Y);
         }

         if (lerpZTotal != this.position.getZ()) {
            moveEntityPacket.getFlags().add(Flag.HAS_Z);
         }

         if (this.dirtyYaw) {
            moveEntityPacket.getFlags().add(Flag.HAS_YAW);
         }

         if (this.dirtyHeadYaw) {
            moveEntityPacket.getFlags().add(Flag.HAS_HEAD_YAW);
         }

         if (this.dirtyPitch) {
            moveEntityPacket.getFlags().add(Flag.HAS_PITCH);
         }

         this.position = Vector3f.from(lerpXTotal, lerpYTotal, lerpZTotal);
         Vector3f bedrockPosition = this.bedrockPosition();
         moveEntityPacket.setX(bedrockPosition.getX());
         moveEntityPacket.setY(bedrockPosition.getY());
         moveEntityPacket.setZ(bedrockPosition.getZ());
         moveEntityPacket.setYaw(this.getYaw());
         moveEntityPacket.setPitch(this.getPitch());
         moveEntityPacket.setHeadYaw(this.getHeadYaw());
         this.dirtyPitch = this.dirtyYaw = this.dirtyHeadYaw = false;
         this.session.getQueuedImmediatelyPackets().add(moveEntityPacket);
         this.lerpSteps--;
      }
   }

   @Override
   public boolean setBoundingBoxHeight(float height) {
      if (this.valid && this instanceof ClientVehicle clientVehicle) {
         clientVehicle.getVehicleComponent().setHeight(height);
      }

      return super.setBoundingBoxHeight(height);
   }

   @Override
   public void setBoundingBoxWidth(float width) {
      if (this.valid && this instanceof ClientVehicle clientVehicle) {
         clientVehicle.getVehicleComponent().setWidth(width);
      }

      super.setBoundingBoxWidth(width);
   }

   protected final InteractionResult checkInteractWithNameTag(GeyserItemStack itemStack) {
      return itemStack.getComponent(DataComponentTypes.CUSTOM_NAME) != null ? InteractionResult.SUCCESS : InteractionResult.PASS;
   }

   public void updateArmor() {
      if (this.valid) {
         GeyserItemStack helmet = this.getItemInSlot(EquipmentSlot.HELMET);
         GeyserItemStack chestplate = this.getItemInSlot(EquipmentSlot.CHESTPLATE);
         if (chestplate.isEmpty() && helmet.is(this.session, ItemTag.BANNERS)) {
            chestplate = helmet;
            helmet = GeyserItemStack.EMPTY;
         } else if (chestplate.is(this.session, ItemTag.BANNERS)) {
            chestplate = GeyserItemStack.EMPTY;
         }

         MobArmorEquipmentPacket armorEquipmentPacket = new MobArmorEquipmentPacket();
         armorEquipmentPacket.setRuntimeEntityId(this.geyserId);
         armorEquipmentPacket.setHelmet(ItemTranslator.translateToBedrock(this.session, helmet));
         armorEquipmentPacket.setChestplate(ItemTranslator.translateToBedrock(this.session, chestplate));
         armorEquipmentPacket.setLeggings(ItemTranslator.translateToBedrock(this.session, this.getItemInSlot(EquipmentSlot.LEGGINGS)));
         armorEquipmentPacket.setBoots(ItemTranslator.translateToBedrock(this.session, this.getItemInSlot(EquipmentSlot.BOOTS)));
         armorEquipmentPacket.setBody(ItemTranslator.translateToBedrock(this.session, this.getItemInSlot(EquipmentSlot.BODY)));
         this.session.sendUpstreamPacket(armorEquipmentPacket);
      }
   }

   public void updateMainHand() {
      if (this.valid) {
         MobEquipmentPacket handPacket = new MobEquipmentPacket();
         handPacket.setRuntimeEntityId(this.geyserId);
         handPacket.setItem(ItemTranslator.translateToBedrock(this.session, this.getMainHandItem()));
         handPacket.setHotbarSlot(-1);
         handPacket.setInventorySlot(0);
         handPacket.setContainerId(0);
         this.session.sendUpstreamPacket(handPacket);
      }
   }

   public void updateOffHand() {
      if (this.valid) {
         MobEquipmentPacket offHandPacket = new MobEquipmentPacket();
         offHandPacket.setRuntimeEntityId(this.geyserId);
         offHandPacket.setItem(ItemTranslator.translateToBedrock(this.session, this.getOffHandItem()));
         offHandPacket.setHotbarSlot(-1);
         offHandPacket.setInventorySlot(0);
         offHandPacket.setContainerId(119);
         this.session.sendUpstreamPacket(offHandPacket);
      }
   }

   public boolean useArmSwingAttack() {
      return false;
   }

   public void updateBedrockAttributes(GeyserSession session, List<Attribute> attributes) {
      if (this.valid) {
         List<AttributeData> newAttributes = new ArrayList<>();

         for (Attribute attribute : attributes) {
            this.updateAttribute(attribute, newAttributes);
         }

         if (!newAttributes.isEmpty()) {
            UpdateAttributesPacket updateAttributesPacket = new UpdateAttributesPacket();
            updateAttributesPacket.setRuntimeEntityId(this.geyserId);
            updateAttributesPacket.setAttributes(newAttributes);
            session.sendUpstreamPacket(updateAttributesPacket);
         }
      }
   }

   protected void updateAttribute(Attribute javaAttribute, List<AttributeData> newAttributes) {
      if (javaAttribute.getType() instanceof Builtin type) {
         switch (type) {
            case MAX_HEALTH:
               this.maxHealth = Math.max((float)AttributeUtils.calculateValue(javaAttribute), 1.0F);
               newAttributes.add(this.createHealthAttribute());
               break;
            case MOVEMENT_SPEED:
               AttributeData attributeDatax = this.calculateAttribute(javaAttribute, GeyserAttributeType.MOVEMENT_SPEED);
               newAttributes.add(attributeDatax);
               if (this instanceof ClientVehicle clientVehicle) {
                  clientVehicle.getVehicleComponent().setMoveSpeed(attributeDatax.getValue());
               }
               break;
            case STEP_HEIGHT:
               if (this instanceof ClientVehicle clientVehicle) {
                  clientVehicle.getVehicleComponent().setStepHeight((float)AttributeUtils.calculateValue(javaAttribute));
               }
               break;
            case GRAVITY:
               if (this instanceof ClientVehicle clientVehicle) {
                  clientVehicle.getVehicleComponent().setGravity(AttributeUtils.calculateValue(javaAttribute));
               }
               break;
            case ATTACK_DAMAGE:
               newAttributes.add(this.calculateAttribute(javaAttribute, GeyserAttributeType.ATTACK_DAMAGE));
               break;
            case FLYING_SPEED:
               AttributeData attributeData = this.calculateAttribute(javaAttribute, GeyserAttributeType.FLYING_SPEED);
               newAttributes.add(attributeData);
               if (this instanceof HappyGhastEntity ghast && ghast.getVehicleComponent() instanceof HappyGhastVehicleComponent component) {
                  component.setFlyingSpeed(attributeData.getValue());
               }
               break;
            case FOLLOW_RANGE:
               newAttributes.add(this.calculateAttribute(javaAttribute, GeyserAttributeType.FOLLOW_RANGE));
               break;
            case KNOCKBACK_RESISTANCE:
               newAttributes.add(this.calculateAttribute(javaAttribute, GeyserAttributeType.KNOCKBACK_RESISTANCE));
               break;
            case JUMP_STRENGTH:
               newAttributes.add(this.calculateAttribute(javaAttribute, GeyserAttributeType.HORSE_JUMP_STRENGTH));
               break;
            case SCALE:
               this.setAttributeScale((float)AttributeUtils.calculateValue(javaAttribute));
               this.updateBedrockMetadata();
               if (this instanceof ClientVehicle clientVehicle) {
                  clientVehicle.getVehicleComponent().setScale((double)(this.scale * this.attributeScale));
               }
               break;
            case WATER_MOVEMENT_EFFICIENCY:
               if (this instanceof ClientVehicle clientVehicle) {
                  clientVehicle.getVehicleComponent().setWaterMovementEfficiency(AttributeUtils.calculateValue(javaAttribute));
               }
               break;
            case MOVEMENT_EFFICIENCY:
               if (this instanceof ClientVehicle clientVehicle) {
                  clientVehicle.getVehicleComponent().setMovementEfficiency(AttributeUtils.calculateValue(javaAttribute));
               }
               break;
            case FRICTION_MODIFIER:
               if (GameProtocol.is26_30orHigher(this.session.protocolVersion())) {
                  newAttributes.add(this.calculateAttribute(javaAttribute, GeyserAttributeType.FRICTION_MODIFIER));
               }
               break;
            case BOUNCINESS:
               if (GameProtocol.is26_30orHigher(this.session.protocolVersion())) {
                  newAttributes.add(this.calculateAttribute(javaAttribute, GeyserAttributeType.BOUNCINESS));
               }
               break;
            case AIR_DRAG_MODIFIER:
               if (GameProtocol.is26_30orHigher(this.session.protocolVersion())) {
                  newAttributes.add(this.calculateAttribute(javaAttribute, GeyserAttributeType.AIR_DRAG_MODIFIER));
               }
         }
      }
   }

   protected boolean hasBodyArmor() {
      return this.hasValidEquippableItemForSlot(EquipmentSlot.BODY);
   }

   private boolean hasValidEquippableItemForSlot(EquipmentSlot slot) {
      GeyserItemStack itemInSlot = this.equipment.get(slot);
      if (itemInSlot == null) {
         return false;
      } else {
         Equippable equippable = itemInSlot.getComponent(DataComponentTypes.EQUIPPABLE);
         return equippable != null
            ? slot == equippable.slot() && this.canUseSlot(slot) && EntityUtils.equipmentUsableByEntity(this.session, equippable, this.javaDefinition.type())
            : slot == EquipmentSlot.MAIN_HAND && this.canUseSlot(EquipmentSlot.MAIN_HAND);
      }
   }

   public final boolean isEquippableInSlot(GeyserItemStack item, EquipmentSlot slot) {
      Equippable equippable = item.getComponent(DataComponentTypes.EQUIPPABLE);
      return equippable == null
         ? slot == EquipmentSlot.MAIN_HAND && this.canUseSlot(EquipmentSlot.MAIN_HAND)
         : slot == equippable.slot()
            && this.canUseSlot(equippable.slot())
            && EntityUtils.equipmentUsableByEntity(this.session, equippable, this.javaDefinition.type());
   }

   protected boolean canUseSlot(EquipmentSlot slot) {
      return true;
   }

   protected AttributeData calculateAttribute(Attribute javaAttribute, GeyserAttributeType type) {
      return type.getAttribute((float)AttributeUtils.calculateValue(javaAttribute));
   }

   @Generated
   public EnumMap<EquipmentSlot, GeyserItemStack> getEquipment() {
      return this.equipment;
   }

   @Generated
   public boolean isMaxFrozenState() {
      return this.isMaxFrozenState;
   }

   @Generated
   public Vector3f getLerpPosition() {
      return this.lerpPosition;
   }

   @Generated
   public int getLerpSteps() {
      return this.lerpSteps;
   }

   @Generated
   public boolean isDirtyYaw() {
      return this.dirtyYaw;
   }

   @Generated
   public boolean isDirtyHeadYaw() {
      return this.dirtyHeadYaw;
   }

   @Generated
   public boolean isDirtyPitch() {
      return this.dirtyPitch;
   }

   @Generated
   public void setEquipment(final EnumMap<EquipmentSlot, GeyserItemStack> equipment) {
      this.equipment = equipment;
   }

   @Generated
   public void setMaxHealth(final float maxHealth) {
      this.maxHealth = maxHealth;
   }

   @Generated
   public void setMaxFrozenState(final boolean isMaxFrozenState) {
      this.isMaxFrozenState = isMaxFrozenState;
   }

   @Generated
   public void setLerpPosition(final Vector3f lerpPosition) {
      this.lerpPosition = lerpPosition;
   }

   @Generated
   public void setLerpSteps(final int lerpSteps) {
      this.lerpSteps = lerpSteps;
   }

   @Generated
   public void setDirtyYaw(final boolean dirtyYaw) {
      this.dirtyYaw = dirtyYaw;
   }

   @Generated
   public void setDirtyHeadYaw(final boolean dirtyHeadYaw) {
      this.dirtyHeadYaw = dirtyHeadYaw;
   }

   @Generated
   public void setDirtyPitch(final boolean dirtyPitch) {
      this.dirtyPitch = dirtyPitch;
   }
}
