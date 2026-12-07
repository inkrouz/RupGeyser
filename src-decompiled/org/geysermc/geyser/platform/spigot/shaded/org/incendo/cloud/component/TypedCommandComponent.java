package org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.component;

import java.util.Collection;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.platform.spigot.shaded.io.leangen.geantyref.TypeToken;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.component.preprocessor.ComponentPreprocessor;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.description.Description;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.key.CloudKey;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.key.CloudKeyHolder;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.parser.ArgumentParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.suggestion.SuggestionProvider;

@API(
   status = Status.STABLE
)
public final class TypedCommandComponent<C, T> extends CommandComponent<C> implements CloudKeyHolder<T> {
   TypedCommandComponent(
      @NonNull final String name,
      @NonNull final ArgumentParser<C, ?> parser,
      @NonNull final TypeToken<?> valueType,
      @NonNull final Description description,
      @NonNull final CommandComponent.ComponentType componentType,
      @Nullable final DefaultValue<C, ?> defaultValue,
      @NonNull final SuggestionProvider<C> suggestionProvider,
      @NonNull final Collection<ComponentPreprocessor<C>> componentPreprocessors
   ) {
      super(name, parser, valueType, description, componentType, defaultValue, suggestionProvider, componentPreprocessors);
   }

   @NonNull
   @Override
   public TypeToken<T> valueType() {
      return (TypeToken<T>)super.valueType();
   }

   @NonNull
   @Override
   public ArgumentParser<C, T> parser() {
      return (ArgumentParser<C, T>)super.parser();
   }

   @Nullable
   @Override
   public DefaultValue<C, T> defaultValue() {
      return (DefaultValue<C, T>)super.defaultValue();
   }

   @NonNull
   @Override
   public CloudKey<T> key() {
      return CloudKey.of(this.name(), this.valueType());
   }
}
