package org.geysermc.geyser.util;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.math.vector.Vector3f;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtType;
import org.cloudburstmc.protocol.bedrock.data.GameType;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityProperty;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.entity.custom.CustomEntityDefinition;
import org.geysermc.geyser.api.entity.definition.GeyserEntityDefinition;
import org.geysermc.geyser.api.entity.property.GeyserEntityProperty;
import org.geysermc.geyser.api.entity.property.type.GeyserFloatEntityProperty;
import org.geysermc.geyser.api.entity.property.type.GeyserStringEnumProperty;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineEntitiesEvent;
import org.geysermc.geyser.api.event.lifecycle.GeyserDefineEntityPropertiesEvent;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.entity.BedrockEntityDefinition;
import org.geysermc.geyser.entity.CustomBedrockEntityDefinition;
import org.geysermc.geyser.entity.GeyserEntityType;
import org.geysermc.geyser.entity.VanillaEntities;
import org.geysermc.geyser.entity.properties.type.BooleanProperty;
import org.geysermc.geyser.entity.properties.type.EnumProperty;
import org.geysermc.geyser.entity.properties.type.FloatProperty;
import org.geysermc.geyser.entity.properties.type.IntProperty;
import org.geysermc.geyser.entity.properties.type.PropertyType;
import org.geysermc.geyser.entity.properties.type.StringEnumProperty;
import org.geysermc.geyser.entity.type.BoatEntity;
import org.geysermc.geyser.entity.type.ChestBoatEntity;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.geyser.entity.type.TextDisplayEntity;
import org.geysermc.geyser.entity.type.living.ArmorStandEntity;
import org.geysermc.geyser.entity.type.living.animal.AnimalEntity;
import org.geysermc.geyser.entity.type.living.animal.HappyGhastEntity;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.tags.GeyserHolderSet;
import org.geysermc.geyser.text.MinecraftLocale;
import org.geysermc.mcprotocollib.protocol.data.game.entity.Effect;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.GameMode;
import org.geysermc.mcprotocollib.protocol.data.game.entity.player.Hand;
import org.geysermc.mcprotocollib.protocol.data.game.entity.type.EntityType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Equippable;

public final class EntityUtils {
   private static final AtomicInteger RUNTIME_ID_ALLOCATOR = new AtomicInteger(100000);
   public static final Hand[] HANDS = Hand.values();

   public static String[] getAllEffectIdentifiers() {
      String[] identifiers = new String[Effect.VALUES.length];

      for (int i = 0; i < Effect.VALUES.length; i++) {
         identifiers[i] = "minecraft:" + Effect.VALUES[i].name().toLowerCase(Locale.ROOT);
      }

      return identifiers;
   }

   private static float getMountedHeightOffset(Entity mount) {
      if (mount instanceof BoatEntity boat && boat.getVariant() != BoatEntity.BoatVariant.BAMBOO) {
         return -0.1F;
      }

      float height = mount.getBoundingBoxHeight();
      float mountedHeightOffset = height * 0.75F;
      switch (mount.getEntityType()) {
         case CAMEL: {
            boolean isBaby = mount.getFlag(EntityFlag.BABY);
            mountedHeightOffset = height - (isBaby ? 0.35F : 0.6F);
            break;
         }
         case CAVE_SPIDER:
         case CHICKEN:
         case SPIDER:
            mountedHeightOffset = height * 0.5F;
            break;
         case DONKEY:
         case MULE:
            mountedHeightOffset -= 0.25F;
            break;
         case TRADER_LLAMA:
         case LLAMA:
            mountedHeightOffset = height * 0.6F;
            break;
         case MINECART:
         case HOPPER_MINECART:
         case TNT_MINECART:
         case CHEST_MINECART:
         case FURNACE_MINECART:
         case SPAWNER_MINECART:
         case COMMAND_BLOCK_MINECART:
            mountedHeightOffset = 0.0F;
            break;
         case BAMBOO_RAFT:
         case BAMBOO_CHEST_RAFT:
            mountedHeightOffset = 0.25F;
            break;
         case HOGLIN:
         case ZOGLIN: {
            boolean isBaby = mount.getFlag(EntityFlag.BABY);
            mountedHeightOffset = height - (isBaby ? 0.2F : 0.15F);
            break;
         }
         case PIGLIN:
            mountedHeightOffset = height * 0.92F;
            break;
         case PHANTOM:
            mountedHeightOffset = height * 0.35F;
            break;
         case PLAYER:
         case MANNEQUIN:
            mountedHeightOffset = height;
            break;
         case RAVAGER:
            mountedHeightOffset = 2.1F;
            break;
         case SKELETON_HORSE:
            mountedHeightOffset -= 0.1875F;
            break;
         case SNIFFER:
            mountedHeightOffset = 1.8F;
            break;
         case STRIDER:
            mountedHeightOffset = height - 0.19F;
      }

      return mountedHeightOffset;
   }

   private static float getHeightOffset(Entity passenger) {
      switch (passenger.getEntityType()) {
         case PIGLIN:
         case PIGLIN_BRUTE:
         case ZOMBIFIED_PIGLIN: {
            boolean isBaby = passenger.getFlag(EntityFlag.BABY);
            return isBaby ? -0.05F : -0.45F;
         }
         case PLAYER:
            return -0.35F;
         case RAVAGER:
         case EVOKER:
         case ILLUSIONER:
         case PILLAGER:
         case VINDICATOR:
         case WITCH:
            return -0.45F;
         case ALLAY:
         case VEX:
            return 0.4F;
         case SKELETON:
         case STRAY:
         case WITHER_SKELETON:
            return -0.6F;
         case ARMOR_STAND:
            if (((ArmorStandEntity)passenger).isMarker()) {
               return 0.0F;
            }

            return 0.1F;
         case ENDERMITE:
         case SILVERFISH:
            return 0.1F;
         case DROWNED:
         case HUSK:
         case ZOMBIE_VILLAGER:
         case ZOMBIE: {
            boolean isBaby = passenger.getFlag(EntityFlag.BABY);
            return isBaby ? 0.0F : -0.45F;
         }
         case SHULKER:
            Entity vehicle = passenger.getVehicle();
            if (vehicle instanceof BoatEntity || vehicle.getJavaDefinition() == VanillaEntities.MINECART) {
               return 0.1875F - getMountedHeightOffset(vehicle);
            }
         case PHANTOM:
         case MANNEQUIN:
         case SKELETON_HORSE:
         case SNIFFER:
         case STRIDER:
         default:
            return passenger instanceof AnimalEntity ? 0.14F : 0.0F;
      }
   }

   public static void updateMountOffset(Entity passenger, Entity mount, boolean rider, boolean riding, int index, int passengers) {
      passenger.setFlag(EntityFlag.RIDING, riding);
      if (riding) {
         float mountedHeightOffset = getMountedHeightOffset(mount);
         float heightOffset = getHeightOffset(passenger);
         float xOffset = 0.0F;
         float yOffset = mountedHeightOffset + heightOffset;
         float zOffset = 0.0F;
         switch (mount.getEntityType()) {
            case CAMEL:
               zOffset = 0.5F;
               if (passengers > 1) {
                  if (!rider) {
                     zOffset = -0.7F;
                  }

                  if (passenger instanceof AnimalEntity) {
                     zOffset += 0.2F;
                  }
               }

               if (mount.getFlag(EntityFlag.SITTING)) {
                  if (mount.getFlag(EntityFlag.BABY)) {
                     yOffset += 0.715F;
                  } else {
                     yOffset++;
                  }
               }
               break;
            case CHICKEN:
               zOffset = -0.1F;
               break;
            case TRADER_LLAMA:
            case LLAMA:
               zOffset = -0.3F;
               break;
            case PLAYER:
               if (passenger instanceof TextDisplayEntity textDisplay) {
                  Vector3f displayTranslation = textDisplay.getTranslation();
                  int lines = textDisplay.getLineCount();
                  if (displayTranslation != null && lines != 0) {
                     float multiplier = 0.1414F;
                     xOffset = displayTranslation.getX();
                     yOffset += displayTranslation.getY() + multiplier * (float)lines;
                     zOffset = displayTranslation.getZ();
                  }
               }
               break;
            case TEXT_DISPLAY:
               if (passenger instanceof TextDisplayEntity textDisplayx) {
                  Vector3f displayTranslation = textDisplayx.getTranslation();
                  if (displayTranslation == null) {
                     return;
                  }

                  xOffset = displayTranslation.getX();
                  yOffset = displayTranslation.getY() + 0.2F;
                  zOffset = displayTranslation.getZ();
               }
               break;
            case HAPPY_GHAST:
               int seatingIndex = Math.min(index, 4);
               xOffset = HappyGhastEntity.X_OFFSETS[seatingIndex];
               yOffset = 3.4F;
               zOffset = HappyGhastEntity.Z_OFFSETS[seatingIndex];
         }

         if (mount instanceof ChestBoatEntity) {
            xOffset = 0.15F;
         } else if (mount instanceof BoatEntity && passengers > 1) {
            xOffset = rider ? 0.2F : -0.6F;
            if (passenger instanceof AnimalEntity) {
               xOffset += 0.2F;
            }
         }

         if (mount.getJavaDefinition() == VanillaEntities.PLAYER) {
            yOffset -= VanillaEntities.PLAYER.offset();
         }

         if (passenger.getJavaDefinition() == VanillaEntities.PLAYER) {
            yOffset += VanillaEntities.PLAYER.offset();
         }

         switch (mount.getEntityType()) {
            case MINECART:
            case HOPPER_MINECART:
            case TNT_MINECART:
            case CHEST_MINECART:
            case FURNACE_MINECART:
            case SPAWNER_MINECART:
            case COMMAND_BLOCK_MINECART:
               yOffset -= mount.getJavaDefinition().height() * 0.5F;
            default:
               switch (passenger.getEntityType()) {
                  case MINECART:
                  case HOPPER_MINECART:
                  case TNT_MINECART:
                  case CHEST_MINECART:
                  case FURNACE_MINECART:
                  case SPAWNER_MINECART:
                  case COMMAND_BLOCK_MINECART:
                  case SHULKER:
                     yOffset += passenger.getJavaDefinition().height() * 0.5F;
                     break;
                  case FALLING_BLOCK:
                     yOffset += 0.995F;
               }

               if (mount instanceof BoatEntity) {
                  yOffset -= mount.getJavaDefinition().height() * 0.5F;
               }

               if (passenger instanceof BoatEntity) {
                  yOffset += passenger.getJavaDefinition().height() * 0.5F;
               }

               if (mount instanceof ArmorStandEntity armorStand) {
                  yOffset -= armorStand.getYOffset();
               }

               passenger.setRiderSeatPosition(Vector3f.from(xOffset, yOffset, zOffset));
         }
      }
   }

   public static void updateRiderRotationLock(Entity passenger, Entity mount, boolean isRiding) {
      if (isRiding && mount instanceof BoatEntity) {
         passenger.getMetadata().put(EntityDataTypes.SEAT_LOCK_RIDER_ROTATION, true);
         passenger.getMetadata().put(EntityDataTypes.SEAT_LOCK_RIDER_ROTATION_DEGREES, 90.0F);
         passenger.getMetadata().put(EntityDataTypes.SEAT_HAS_ROTATION, true);
         passenger.getMetadata().put(EntityDataTypes.SEAT_ROTATION_OFFSET_DEGREES, -90.0F);
      } else {
         passenger.getMetadata().put(EntityDataTypes.SEAT_LOCK_RIDER_ROTATION, false);
         passenger.getMetadata().put(EntityDataTypes.SEAT_LOCK_RIDER_ROTATION_DEGREES, 0.0F);
         passenger.getMetadata().put(EntityDataTypes.SEAT_HAS_ROTATION, false);
         passenger.getMetadata().put(EntityDataTypes.SEAT_ROTATION_OFFSET_DEGREES, 0.0F);
      }
   }

   public static boolean attemptToBucket(GeyserItemStack itemInHand) {
      return itemInHand.is(Items.WATER_BUCKET);
   }

   public static InteractionResult attemptToSaddle(Entity entityToSaddle, GeyserItemStack itemInHand) {
      return itemInHand.is(Items.SADDLE) && !entityToSaddle.getFlag(EntityFlag.SADDLED) && !entityToSaddle.getFlag(EntityFlag.BABY)
         ? InteractionResult.SUCCESS
         : InteractionResult.PASS;
   }

   public static GameType toBedrockGamemode(GameMode gamemode) {
      return switch (gamemode) {
         case CREATIVE -> GameType.CREATIVE;
         case ADVENTURE -> GameType.ADVENTURE;
         case SPECTATOR -> GameType.SURVIVAL_VIEWER;
         default -> GameType.SURVIVAL;
      };
   }

   private static String translatedEntityName(@NonNull String namespace, @NonNull String name, @NonNull GeyserSession session) {
      return EnvironmentUtils.IS_UNIT_TESTING
         ? "entity." + namespace + "." + name
         : MinecraftLocale.getLocaleString("entity." + namespace + "." + name, session.locale());
   }

   public static String translatedEntityName(@NonNull Key type, @NonNull GeyserSession session) {
      return translatedEntityName(type.namespace(), type.value(), session);
   }

   public static String translatedEntityName(@Nullable GeyserEntityType type, @NonNull GeyserSession session) {
      if (type == null || type.isUnregistered()) {
         return "entity.unregistered_sadface";
      } else if (type.is(EntityType.PLAYER)) {
         return "Player";
      } else {
         Identifier typeName = type.identifier();
         return translatedEntityName(typeName.namespace(), typeName.path(), session);
      }
   }

   public static boolean equipmentUsableByEntity(GeyserSession session, Equippable equippable, GeyserEntityType entity) {
      if (equippable.allowedEntities() == null) {
         return true;
      } else {
         GeyserHolderSet<GeyserEntityType> holderSet = GeyserHolderSet.fromHolderSet(JavaRegistries.ENTITY_TYPE, equippable.allowedEntities());
         return holderSet.contains(session, entity);
      }
   }

   public static UUID uuidFromIntArray(int[] uuid) {
      return uuid != null && uuid.length == 4
         ? new UUID((long)uuid[0] << 32 | (long)uuid[1] & 4294967295L, (long)uuid[2] << 32 | (long)uuid[3] & 4294967295L)
         : null;
   }

   public static void callEntityEvents() {
      final List<CustomBedrockEntityDefinition> customEntities = new ArrayList<>();
      GeyserImpl.getInstance()
         .getEventBus()
         .fire(
            new GeyserDefineEntitiesEvent() {
               @NonNull
               @Override
               public Collection<GeyserEntityDefinition> entities() {
                  return Collections.unmodifiableCollection(Registries.BEDROCK_ENTITY_DEFINITIONS.get().values());
               }

               @NonNull
               @Override
               public Collection<CustomEntityDefinition> customEntities() {
                  return Collections.unmodifiableCollection(customEntities);
               }

               @Override
               public void register(@NonNull CustomEntityDefinition entityDefinition) {
                  Objects.requireNonNull(entityDefinition);
                  if (entityDefinition instanceof CustomBedrockEntityDefinition bedrockEntityDefinition) {
                     if (entityDefinition.registered()) {
                        throw new IllegalStateException("Duplicate custom entity definition: " + entityDefinition.identifier());
                     } else {
                        Registries.BEDROCK_ENTITY_DEFINITIONS.register(bedrockEntityDefinition.identifier(), bedrockEntityDefinition);
                        customEntities.add(bedrockEntityDefinition);
                     }
                  } else {
                     throw new IllegalArgumentException(
                        "Only CustomBedrockEntityDefinition instances may be registered. Use CustomEntityDefinition.of() to create one. Found: "
                           + entityDefinition.getClass().getSimpleName()
                     );
                  }
               }
            }
         );
      if (!customEntities.isEmpty()) {
         NbtMap nbt = (NbtMap)Registries.BEDROCK_ENTITY_IDENTIFIERS.get();
         List<NbtMap> idlist = new ArrayList<>(nbt.getList("idlist", NbtType.COMPOUND));

         for (BedrockEntityDefinition definition : customEntities) {
            idlist.add(
               NbtMap.builder()
                  .putBoolean("hasSpawnEgg", false)
                  .putString("id", definition.identifier().toString())
                  .putBoolean("summonable", true)
                  .putString("bid", "")
                  .putInt("rid", RUNTIME_ID_ALLOCATOR.getAndIncrement())
                  .putBoolean("experimental", false)
                  .build()
            );
            GeyserImpl.getInstance().getLogger().debug("Registered custom entity " + definition.identifier());
         }

         NbtMap newIdentifiers = nbt.toBuilder().putList("idlist", NbtType.COMPOUND, idlist).build();
         Registries.BEDROCK_ENTITY_IDENTIFIERS.set(newIdentifiers);
         if (!customEntities.isEmpty()) {
            GeyserImpl.getInstance().getLogger().info("Registered " + customEntities.size() + " custom entities");
         }
      }

      GeyserImpl.getInstance()
         .getEventBus()
         .fire(
            new GeyserDefineEntityPropertiesEvent() {
               @NonNull
               @Override
               public GeyserFloatEntityProperty registerFloatProperty(
                  @NonNull Identifier identifier, @NonNull Identifier propertyId, float min, float max, @Nullable Float defaultValue
               ) {
                  Objects.requireNonNull(identifier);
                  Objects.requireNonNull(propertyId);
                  if (propertyId.vanilla()) {
                     throw new IllegalArgumentException("Cannot register custom property in vanilla namespace! " + propertyId);
                  } else {
                     FloatProperty property = new FloatProperty(propertyId, max, min, defaultValue);
                     EntityUtils.registerProperty(identifier, property);
                     return property;
                  }
               }

               @NonNull
               public IntProperty registerIntegerProperty(
                  @NonNull Identifier identifier, @NonNull Identifier propertyId, int min, int max, @Nullable Integer defaultValue
               ) {
                  Objects.requireNonNull(identifier);
                  Objects.requireNonNull(propertyId);
                  if (propertyId.vanilla()) {
                     throw new IllegalArgumentException("Cannot register custom property in vanilla namespace! " + propertyId);
                  } else {
                     IntProperty property = new IntProperty(propertyId, max, min, defaultValue);
                     EntityUtils.registerProperty(identifier, property);
                     return property;
                  }
               }

               @NonNull
               public BooleanProperty registerBooleanProperty(@NonNull Identifier identifier, @NonNull Identifier propertyId, boolean defaultValue) {
                  Objects.requireNonNull(identifier);
                  Objects.requireNonNull(propertyId);
                  if (propertyId.vanilla()) {
                     throw new IllegalArgumentException("Cannot register custom property in vanilla namespace! " + propertyId);
                  } else {
                     BooleanProperty property = new BooleanProperty(propertyId, defaultValue);
                     EntityUtils.registerProperty(identifier, property);
                     return property;
                  }
               }

               @NonNull
               public <E extends Enum<E>> EnumProperty<E> registerEnumProperty(
                  @NonNull Identifier identifier, @NonNull Identifier propertyId, @NonNull Class<E> enumClass, @Nullable E defaultValue
               ) {
                  Objects.requireNonNull(identifier);
                  Objects.requireNonNull(propertyId);
                  Objects.requireNonNull(enumClass);
                  if (propertyId.vanilla()) {
                     throw new IllegalArgumentException("Cannot register custom property in vanilla namespace! " + propertyId);
                  } else {
                     EnumProperty<E> property = new EnumProperty<>(propertyId, enumClass, defaultValue == null ? enumClass.getEnumConstants()[0] : defaultValue);
                     EntityUtils.registerProperty(identifier, property);
                     return property;
                  }
               }

               @NonNull
               @Override
               public GeyserStringEnumProperty registerEnumProperty(
                  @NonNull Identifier identifier, @NonNull Identifier propertyId, @NonNull List<String> values, @Nullable String defaultValue
               ) {
                  Objects.requireNonNull(identifier);
                  Objects.requireNonNull(propertyId);
                  Objects.requireNonNull(values);
                  if (propertyId.vanilla()) {
                     throw new IllegalArgumentException("Cannot register custom property in vanilla namespace! " + propertyId);
                  } else {
                     StringEnumProperty property = new StringEnumProperty(propertyId, values, defaultValue);
                     EntityUtils.registerProperty(identifier, property);
                     return property;
                  }
               }

               @NonNull
               @Override
               public Collection<GeyserEntityProperty<?>> properties(@NonNull Identifier identifier) {
                  Objects.requireNonNull(identifier);
                  BedrockEntityDefinition definition = Registries.BEDROCK_ENTITY_DEFINITIONS.get(identifier);
                  if (definition == null) {
                     throw new IllegalArgumentException("Unknown entity type: " + identifier);
                  } else {
                     return List.copyOf(definition.registeredProperties().getProperties());
                  }
               }
            }
         );

      for (BedrockEntityDefinition definition : Registries.BEDROCK_ENTITY_DEFINITIONS.get().values()) {
         if (!definition.registeredProperties().isEmpty()) {
            Registries.BEDROCK_ENTITY_PROPERTIES.get().add(definition.registeredProperties().toNbtMap(definition.identifier().toString()));
         }
      }
   }

   private static <T> void registerProperty(Identifier entityType, PropertyType<T, ?> property) {
      BedrockEntityDefinition definition = Registries.BEDROCK_ENTITY_DEFINITIONS.get(entityType);
      if (definition == null) {
         throw new IllegalArgumentException("Unknown entity type: " + entityType);
      } else {
         definition.registeredProperties().add(entityType.toString(), (PropertyType<T, ? extends EntityProperty>)property);
      }
   }

   private EntityUtils() {
   }
}
