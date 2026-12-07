package org.geysermc.geyser.api.item.custom.v2;

import java.util.List;
import org.checkerframework.checker.index.qual.NonNegative;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponent;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponentMap;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.PredicateStrategy;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.api.util.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;
import org.jspecify.annotations.Nullable;

@NonExtendable
public interface NonVanillaCustomItemDefinition extends CustomItemDefinition {
   Identifier identifier();

   @NonNegative
   int javaId();

   @Nullable
   String translationString();

   @Override
   default List<MinecraftPredicate<? super ItemPredicateContext>> predicates() {
      throw new UnsupportedOperationException("Predicates are currently not supported for use with non-vanilla custom item definitions");
   }

   @Override
   default PredicateStrategy predicateStrategy() {
      throw new UnsupportedOperationException("Predicates are currently not supported for use with non-vanilla custom item definitions");
   }

   @Override
   default int priority() {
      throw new UnsupportedOperationException("Predicates are currently not supported for use with non-vanilla custom item definitions");
   }

   @Override
   ItemDataComponentMap components();

   static NonVanillaCustomItemDefinition.Builder builder(Identifier javaIdentifier, int javaId) {
      return builder(javaIdentifier, javaIdentifier, javaId);
   }

   static NonVanillaCustomItemDefinition.Builder builder(Identifier javaIdentifier, Identifier bedrockIdentifier, int javaId) {
      return GeyserApi.api().provider(NonVanillaCustomItemDefinition.Builder.class, javaIdentifier, bedrockIdentifier, javaId);
   }

   public interface Builder extends CustomItemDefinition.Builder {
      @This
      NonVanillaCustomItemDefinition.Builder displayName(String displayName);

      @This
      NonVanillaCustomItemDefinition.Builder priority(int priority);

      @This
      NonVanillaCustomItemDefinition.Builder bedrockOptions(CustomItemBedrockOptions.Builder options);

      @This
      <T> NonVanillaCustomItemDefinition.Builder component(ItemDataComponent<T> component, T value);

      @This
      NonVanillaCustomItemDefinition.Builder translationString(@Nullable String translationString);

      NonVanillaCustomItemDefinition build();
   }
}
