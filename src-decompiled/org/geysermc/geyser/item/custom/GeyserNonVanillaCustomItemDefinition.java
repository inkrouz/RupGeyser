package org.geysermc.geyser.item.custom;

import lombok.Generated;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.item.custom.v2.CustomItemBedrockOptions;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;
import org.geysermc.geyser.api.item.custom.v2.NonVanillaCustomItemDefinition;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponent;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.PredicateStrategy;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.api.util.Identifier;

public class GeyserNonVanillaCustomItemDefinition extends GeyserCustomItemDefinition implements NonVanillaCustomItemDefinition {
   @NonNull
   private final Identifier identifier;
   private final int javaId;
   private final String translationString;

   public GeyserNonVanillaCustomItemDefinition(GeyserNonVanillaCustomItemDefinition.Builder builder) {
      super(builder);
      this.identifier = builder.identifier;
      this.javaId = builder.javaId;
      this.translationString = builder.translationString;
   }

   @NonNull
   @Override
   public Identifier identifier() {
      return this.identifier;
   }

   @NonNegative
   @Override
   public int javaId() {
      return this.javaId;
   }

   @Nullable
   @Override
   public String translationString() {
      return this.translationString;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof GeyserNonVanillaCustomItemDefinition other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (!super.equals(o)) {
         return false;
      } else if (this.javaId != other.javaId) {
         return false;
      } else {
         Object this$identifier = this.identifier;
         Object other$identifier = other.identifier;
         if (this$identifier == null ? other$identifier == null : this$identifier.equals(other$identifier)) {
            Object this$translationString = this.translationString;
            Object other$translationString = other.translationString;
            return this$translationString == null ? other$translationString == null : this$translationString.equals(other$translationString);
         } else {
            return false;
         }
      }
   }

   @Generated
   @Override
   protected boolean canEqual(final Object other) {
      return other instanceof GeyserNonVanillaCustomItemDefinition;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = super.hashCode();
      result = result * 59 + this.javaId;
      Object $identifier = this.identifier;
      result = result * 59 + ($identifier == null ? 43 : $identifier.hashCode());
      Object $translationString = this.translationString;
      return result * 59 + ($translationString == null ? 43 : $translationString.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "GeyserNonVanillaCustomItemDefinition(identifier="
         + this.identifier
         + ", javaId="
         + this.javaId
         + ", translationString="
         + this.translationString
         + ")";
   }

   public static class Builder extends GeyserCustomItemDefinition.Builder implements NonVanillaCustomItemDefinition.Builder {
      private final Identifier identifier;
      private final int javaId;
      private String translationString;

      public Builder(@NonNull Identifier identifier, @NonNull Identifier bedrockIdentifier, int javaId) {
         super(bedrockIdentifier, identifier);
         this.identifier = identifier;
         this.javaId = javaId;
      }

      @Override
      public NonVanillaCustomItemDefinition.Builder displayName(@NonNull String displayName) {
         return (GeyserNonVanillaCustomItemDefinition.Builder)super.displayName(displayName);
      }

      @Override
      public NonVanillaCustomItemDefinition.Builder priority(int priority) {
         throw new IllegalArgumentException("Predicates are not supported for non-vanilla custom item definitions");
      }

      @Override
      public NonVanillaCustomItemDefinition.Builder bedrockOptions(@NonNull CustomItemBedrockOptions.Builder options) {
         return (GeyserNonVanillaCustomItemDefinition.Builder)super.bedrockOptions(options);
      }

      @Override
      public CustomItemDefinition.Builder predicate(@NonNull MinecraftPredicate<? super ItemPredicateContext> predicate) {
         throw new IllegalArgumentException("Predicates are not supported for non-vanilla custom item definitions");
      }

      @Override
      public CustomItemDefinition.Builder predicateStrategy(@NonNull PredicateStrategy strategy) {
         throw new IllegalArgumentException("Predicates are not supported for non-vanilla custom item definitions");
      }

      @Override
      public <T> NonVanillaCustomItemDefinition.Builder component(@NonNull ItemDataComponent<T> component, @NonNull T value) {
         return (GeyserNonVanillaCustomItemDefinition.Builder)super.component(component, value);
      }

      @Override
      public CustomItemDefinition.Builder removeComponent(@NonNull Identifier component) {
         throw new UnsupportedOperationException("Removing default item components is not supported for non-vanilla items");
      }

      @Override
      public NonVanillaCustomItemDefinition.Builder translationString(@Nullable String translationString) {
         this.translationString = translationString;
         return this;
      }

      @Override
      public NonVanillaCustomItemDefinition build() {
         return new GeyserNonVanillaCustomItemDefinition(this);
      }
   }
}
