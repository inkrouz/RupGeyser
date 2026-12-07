package org.geysermc.geyser.entity;

import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.entity.custom.CustomEntityDefinition;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.entity.properties.GeyserEntityProperties;
import org.geysermc.geyser.registry.Registries;

public final class CustomBedrockEntityDefinition extends BedrockEntityDefinition implements CustomEntityDefinition {
   public CustomBedrockEntityDefinition(@NonNull Identifier identifier, @NonNull GeyserEntityProperties registeredProperties) {
      super(identifier, registeredProperties);
   }

   public static CustomBedrockEntityDefinition getOrCreate(@NonNull Identifier identifier) {
      Objects.requireNonNull(identifier, "identifier");
      BedrockEntityDefinition existing = Registries.BEDROCK_ENTITY_DEFINITIONS.get().get(identifier);
      if (existing instanceof CustomBedrockEntityDefinition) {
         return (CustomBedrockEntityDefinition)existing;
      } else if (identifier.vanilla()) {
         throw new IllegalArgumentException("Cannot create custom entity in vanilla namespace! " + identifier);
      } else {
         return new CustomBedrockEntityDefinition(identifier, new GeyserEntityProperties());
      }
   }

   @Override
   public boolean vanilla() {
      return false;
   }

   @Override
   public String toString() {
      return "CustomBedrockEntityDefinition[identifier=" + this.identifier() + ", registeredProperties=" + this.registeredProperties() + "]";
   }
}
