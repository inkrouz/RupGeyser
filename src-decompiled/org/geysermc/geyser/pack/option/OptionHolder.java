package org.geysermc.geyser.pack.option;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.pack.ResourcePack;
import org.geysermc.geyser.api.pack.option.PriorityOption;
import org.geysermc.geyser.api.pack.option.ResourcePackOption;

public class OptionHolder extends HashMap<ResourcePackOption.Type, ResourcePackOption<?>> {
   public OptionHolder() {
   }

   public OptionHolder(PriorityOption option) {
      this.put(option.type(), option);
   }

   public void validateAndAdd(ResourcePack pack, ResourcePackOption<?>... options) {
      for (ResourcePackOption<?> option : options) {
         option.validate(pack);
         if (super.containsKey(option.type())) {
            super.replace(option.type(), option);
         } else {
            super.put(option.type(), option);
         }
      }
   }

   public static <T> T valueOrFallback(
      @NonNull ResourcePackOption.Type type, @Nullable OptionHolder sessionPackOptions, @NonNull OptionHolder resourcePackOptions, @NonNull T defaultValue
   ) {
      if (sessionPackOptions != null) {
         ResourcePackOption<?> option = sessionPackOptions.get(type);
         if (option != null) {
            return (T)option.value();
         }
      }

      ResourcePackOption<?> option = resourcePackOptions.get(type);
      return (T)(option != null ? option.value() : defaultValue);
   }

   @Nullable
   public static ResourcePackOption<?> optionByType(
      @NonNull ResourcePackOption.Type type, @Nullable OptionHolder sessionPackOptions, @NonNull OptionHolder resourcePackOptions
   ) {
      if (sessionPackOptions != null) {
         ResourcePackOption<?> option = sessionPackOptions.get(type);
         if (option != null) {
            return option;
         }
      }

      return resourcePackOptions.get(type);
   }

   public void remove(ResourcePackOption<?> option) {
      super.remove(option.type());
   }

   public Collection<ResourcePackOption<?>> immutableValues() {
      return Collections.unmodifiableCollection(this.values());
   }

   public Collection<ResourcePackOption<?>> immutableValues(OptionHolder defaultValues) {
      Map<ResourcePackOption.Type, ResourcePackOption<?>> combinedOptions = new HashMap<>(this);
      defaultValues.forEach(combinedOptions::putIfAbsent);
      return Collections.unmodifiableCollection(combinedOptions.values());
   }
}
