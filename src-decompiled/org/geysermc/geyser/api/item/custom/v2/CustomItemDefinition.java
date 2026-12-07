package org.geysermc.geyser.api.item.custom.v2;

import java.util.List;
import java.util.Objects;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponent;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponentMap;
import org.geysermc.geyser.api.predicate.MinecraftPredicate;
import org.geysermc.geyser.api.predicate.PredicateStrategy;
import org.geysermc.geyser.api.predicate.context.item.ItemPredicateContext;
import org.geysermc.geyser.api.util.GenericBuilder;
import org.geysermc.geyser.api.util.Identifier;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface CustomItemDefinition {
   Identifier bedrockIdentifier();

   String displayName();

   Identifier model();

   String icon();

   List<MinecraftPredicate<? super ItemPredicateContext>> predicates();

   PredicateStrategy predicateStrategy();

   int priority();

   CustomItemBedrockOptions bedrockOptions();

   ItemDataComponentMap components();

   List<Identifier> removedComponents();

   static CustomItemDefinition.Builder builder(Identifier bedrockIdentifier, Identifier itemModel) {
      return GeyserApi.api().provider(CustomItemDefinition.Builder.class, bedrockIdentifier, itemModel);
   }

   public interface Builder extends GenericBuilder<CustomItemDefinition> {
      @This
      CustomItemDefinition.Builder displayName(String displayName);

      @This
      CustomItemDefinition.Builder priority(int priority);

      @This
      CustomItemDefinition.Builder bedrockOptions(CustomItemBedrockOptions.Builder options);

      @This
      CustomItemDefinition.Builder predicate(MinecraftPredicate<? super ItemPredicateContext> predicate);

      @This
      CustomItemDefinition.Builder predicateStrategy(PredicateStrategy strategy);

      @This
      <T> CustomItemDefinition.Builder component(ItemDataComponent<T> component, T value);

      @This
      default <T> CustomItemDefinition.Builder component(ItemDataComponent<T> component, GenericBuilder<T> builder) {
         return this.component(component, builder.build());
      }

      @This
      CustomItemDefinition.Builder removeComponent(Identifier component);

      @This
      default CustomItemDefinition.Builder removeComponent(ItemDataComponent<?> component) {
         Objects.requireNonNull(component);
         if (!component.vanilla()) {
            throw new IllegalArgumentException("Cannot remove non-vanilla component");
         } else {
            return this.removeComponent(component.identifier());
         }
      }

      CustomItemDefinition build();
   }
}
