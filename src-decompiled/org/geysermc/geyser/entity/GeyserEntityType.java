package org.geysermc.geyser.entity;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.entity.definition.GeyserEntityDefinition;
import org.geysermc.geyser.api.entity.definition.JavaEntityType;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.data.game.entity.type.EntityType;

public record GeyserEntityType(Identifier identifier, EntityType mcpl) implements JavaEntityType {
   private static final Identifier UNREGISTERED = Identifier.of("geyser_custom", "unregistered_sadface");
   private static final Map<EntityType, GeyserEntityType> VANILLA = new EnumMap<>(EntityType.class);

   private GeyserEntityType(EntityType builtin) {
      this(Identifier.of(builtin.name().toLowerCase(Locale.ROOT)), builtin);
   }

   public boolean isUnregistered() {
      return this.identifier.equals(UNREGISTERED);
   }

   @Override
   public boolean vanilla() {
      return true;
   }

   @Override
   public float width() {
      EntityTypeDefinition<?> definition = Registries.JAVA_ENTITY_TYPES.get(this);
      if (definition == null) {
         throw new IllegalStateException("No entity definition registered for " + this);
      } else {
         return definition.width();
      }
   }

   @Override
   public float height() {
      EntityTypeDefinition<?> definition = Registries.JAVA_ENTITY_TYPES.get(this);
      if (definition == null) {
         throw new IllegalStateException("No entity definition registered for " + this);
      } else {
         return definition.height();
      }
   }

   @Nullable
   @Override
   public GeyserEntityDefinition defaultBedrockDefinition() {
      EntityTypeDefinition<?> definition = Registries.JAVA_ENTITY_TYPES.get(this);
      if (definition == null) {
         throw new IllegalStateException("No entity definition registered for " + this);
      } else {
         return definition.defaultBedrockDefinition();
      }
   }

   public boolean is(EntityType type) {
      return this.mcpl == type;
   }

   public static GeyserEntityType ofVanilla(EntityType builtin) {
      return VANILLA.computeIfAbsent(builtin, GeyserEntityType::new);
   }

   public static GeyserEntityType ofVanilla(Identifier javaIdentifier) {
      return ofVanilla(EntityType.valueOf(javaIdentifier.path().toUpperCase(Locale.ROOT)));
   }

   public static GeyserEntityType of(int javaId) {
      return ofVanilla(EntityType.from(javaId));
   }

   @Nullable
   public static GeyserEntityType of(Key javaKey) {
      if (javaKey.namespace().equals("minecraft")) {
         try {
            return ofVanilla(MinecraftKey.keyToIdentifier(javaKey));
         } catch (IllegalArgumentException var2) {
            return null;
         }
      } else {
         throw new IllegalArgumentException("Unsupported mcpl: " + javaKey.getClass().getName());
      }
   }

   public static GeyserEntityType of(EntityType type) {
      return ofVanilla(type);
   }
}
