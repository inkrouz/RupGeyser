package org.geysermc.geyser.entity;

import java.util.List;
import java.util.Objects;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.entity.definition.GeyserEntityDefinition;
import org.geysermc.geyser.api.entity.property.GeyserEntityProperty;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.entity.properties.GeyserEntityProperties;
import org.geysermc.geyser.registry.Registries;

public class BedrockEntityDefinition implements GeyserEntityDefinition {
   private final Identifier identifier;
   private final GeyserEntityProperties registeredProperties;

   protected BedrockEntityDefinition(@NonNull Identifier identifier, @NonNull GeyserEntityProperties registeredProperties) {
      this.identifier = Objects.requireNonNull(identifier, "identifier");
      this.registeredProperties = Objects.requireNonNull(registeredProperties, "registeredProperties");
   }

   public static BedrockEntityDefinition.Builder builder() {
      return new BedrockEntityDefinition.Builder();
   }

   static BedrockEntityDefinition ofVanilla(Identifier identifier) {
      BedrockEntityDefinition bedrockEntityDefinition = builder().identifier(identifier).build();
      Registries.BEDROCK_ENTITY_DEFINITIONS.register(identifier, bedrockEntityDefinition);
      return bedrockEntityDefinition;
   }

   public static BedrockEntityDefinition getVanilla(@NonNull Identifier identifier) {
      Objects.requireNonNull(identifier, "identifier");
      BedrockEntityDefinition existing = Registries.BEDROCK_ENTITY_DEFINITIONS.get().get(identifier);
      if (existing != null && !(existing instanceof CustomBedrockEntityDefinition)) {
         return existing;
      } else {
         throw new IllegalArgumentException("Unknown vanilla Bedrock entity definition: " + identifier);
      }
   }

   @NonNull
   @Override
   public Identifier identifier() {
      return this.identifier;
   }

   @NonNull
   public GeyserEntityProperties registeredProperties() {
      return this.registeredProperties;
   }

   @NonNull
   @Override
   public List<GeyserEntityProperty<?>> properties() {
      return this.registeredProperties.isEmpty() ? List.of() : List.copyOf(this.registeredProperties.getProperties());
   }

   @Override
   public boolean vanilla() {
      return this.identifier.vanilla();
   }

   @Override
   public boolean registered() {
      return Registries.BEDROCK_ENTITY_DEFINITIONS.get().containsKey(this.identifier);
   }

   @Override
   public boolean equals(Object o) {
      if (this == o) {
         return true;
      } else {
         return !(o instanceof BedrockEntityDefinition that)
            ? false
            : this.identifier.equals(that.identifier) && this.registeredProperties.equals(that.registeredProperties);
      }
   }

   @Override
   public int hashCode() {
      return Objects.hash(this.identifier, this.registeredProperties);
   }

   @Override
   public String toString() {
      return "BedrockEntityDefinition[identifier=" + this.identifier + ", registeredProperties=" + this.registeredProperties + "]";
   }

   public static class Builder {
      private Identifier identifier;
      protected GeyserEntityProperties.Builder propertiesBuilder;

      public BedrockEntityDefinition.Builder identifier(Identifier identifier) {
         this.identifier = identifier;
         return this;
      }

      public BedrockEntityDefinition.Builder properties(@Nullable GeyserEntityProperties.Builder propertiesBuilder) {
         this.propertiesBuilder = propertiesBuilder;
         return this;
      }

      BedrockEntityDefinition build() {
         return new BedrockEntityDefinition(this.identifier, this.propertiesBuilder != null ? this.propertiesBuilder.build() : new GeyserEntityProperties());
      }
   }
}
