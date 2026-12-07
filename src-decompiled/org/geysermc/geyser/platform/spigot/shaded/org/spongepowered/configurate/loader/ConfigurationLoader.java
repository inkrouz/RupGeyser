package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.loader;

import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurateException;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNodeFactory;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationOptions;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.reference.ConfigurationReference;

public interface ConfigurationLoader<N extends ConfigurationNode> extends ConfigurationNodeFactory<N> {
   default N load() throws ConfigurateException {
      return this.load(this.defaultOptions());
   }

   N load(ConfigurationOptions options) throws ConfigurateException;

   ConfigurationReference<N> loadToReference() throws ConfigurateException;

   void save(ConfigurationNode node) throws ConfigurateException;

   default boolean canLoad() {
      return true;
   }

   default boolean canSave() {
      return true;
   }
}
