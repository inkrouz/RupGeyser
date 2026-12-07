package org.geysermc.geyser.entity.attribute;

import lombok.Generated;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.AttributeData;

public enum GeyserAttributeType {
   FOLLOW_RANGE("minecraft:follow_range", 0.0F, 2048.0F, 32.0F),
   KNOCKBACK_RESISTANCE("minecraft:knockback_resistance", 0.0F, 1.0F, 0.0F),
   MOVEMENT_SPEED("minecraft:movement_speed", "minecraft:movement", 0.0F, 1024.0F, 0.1F),
   FLYING_SPEED("minecraft:flying_speed", "minecraft:movement", 0.0F, 1024.0F, 0.4F),
   ATTACK_DAMAGE("minecraft:attack_damage", 0.0F, 2048.0F, 1.0F),
   HORSE_JUMP_STRENGTH("minecraft:jump_strength", "minecraft:horse.jump_strength", 0.0F, 2.0F, 0.7F),
   LUCK("minecraft:luck", -1024.0F, 1024.0F, 0.0F),
   FRICTION_MODIFIER("minecraft:friction_modifier", 0.0F, 2048.0F, 1.0F),
   BOUNCINESS("minecraft:bounciness", 0.0F, 2048.0F, 1.0F),
   AIR_DRAG_MODIFIER("minecraft:air_drag_modifier", 0.0F, 1.0F, 0.0F),
   ARMOR("minecraft:armor", null, 0.0F, 30.0F, 0.0F),
   ARMOR_TOUGHNESS("minecraft:armor_toughness", null, 0.0F, 20.0F, 0.0F),
   ATTACK_KNOCKBACK("minecraft:attack_knockback", null, 1.5F, Float.MAX_VALUE, 0.0F),
   ATTACK_SPEED("minecraft:attack_speed", null, 0.0F, 1024.0F, 4.0F),
   MAX_HEALTH("minecraft:max_health", null, 0.0F, 1024.0F, 20.0F),
   SCALE("minecraft:scale", null, 0.0625F, 16.0F, 1.0F),
   BLOCK_INTERACTION_RANGE("minecraft:block_interaction_range", null, 0.0F, 64.0F, 4.5F),
   MINING_EFFICIENCY("minecraft:mining_efficiency", null, 0.0F, 1024.0F, 0.0F),
   BLOCK_BREAK_SPEED("minecraft:block_break_speed", null, 0.0F, 1024.0F, 1.0F),
   SUBMERGED_MINING_SPEED("minecraft:submerged_mining_speed", null, 0.0F, 20.0F, 0.2F),
   ABSORPTION(null, "minecraft:absorption", 0.0F, 1024.0F, 0.0F),
   EXHAUSTION(null, "minecraft:player.exhaustion", 0.0F, 20.0F, 0.0F),
   EXPERIENCE(null, "minecraft:player.experience", 0.0F, 1.0F, 0.0F),
   EXPERIENCE_LEVEL(null, "minecraft:player.level", 0.0F, 24791.0F, 0.0F),
   HEALTH(null, "minecraft:health", 0.0F, 1024.0F, 20.0F),
   HUNGER(null, "minecraft:player.hunger", 0.0F, 20.0F, 20.0F),
   SATURATION(null, "minecraft:player.saturation", 0.0F, 20.0F, 20.0F);

   private final String javaIdentifier;
   private final String bedrockIdentifier;
   private final float minimum;
   private final float maximum;
   private final float defaultValue;

   private GeyserAttributeType(String identifier, float minimum, float maxium, float defaultValue) {
      this.javaIdentifier = identifier;
      this.bedrockIdentifier = identifier;
      this.minimum = minimum;
      this.maximum = maxium;
      this.defaultValue = defaultValue;
   }

   public AttributeData getAttribute() {
      return this.getAttribute(this.defaultValue);
   }

   public AttributeData getAttribute(float value) {
      return this.getAttribute(value, this.maximum);
   }

   @Nullable
   public AttributeData getAttribute(float value, float maximum) {
      return this.bedrockIdentifier == null ? null : new AttributeData(this.bedrockIdentifier, this.minimum, maximum, value, this.defaultValue);
   }

   @Generated
   public String getJavaIdentifier() {
      return this.javaIdentifier;
   }

   @Generated
   public String getBedrockIdentifier() {
      return this.bedrockIdentifier;
   }

   @Generated
   public float getMinimum() {
      return this.minimum;
   }

   @Generated
   public float getMaximum() {
      return this.maximum;
   }

   @Generated
   public float getDefaultValue() {
      return this.defaultValue;
   }

   @Generated
   private GeyserAttributeType(final String javaIdentifier, final String bedrockIdentifier, final float minimum, final float maximum, final float defaultValue) {
      this.javaIdentifier = javaIdentifier;
      this.bedrockIdentifier = bedrockIdentifier;
      this.minimum = minimum;
      this.maximum = maximum;
      this.defaultValue = defaultValue;
   }
}
