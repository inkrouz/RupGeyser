package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.loader;

import java.net.URL;
import java.nio.file.Path;
import java.util.Set;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.BasicConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;

public interface ConfigurationFormat {
   static ConfigurationFormat forExtension(final String extension) {
      ConfigurationFormats.Holder holder = ConfigurationFormats.BY_EXTENSION.get(extension);
      return holder == null ? null : holder.get();
   }

   static Set<ConfigurationFormat> supportedFormats() {
      return ConfigurationFormats.unwrappedFormats();
   }

   String id();

   Set<String> supportedExtensions();

   default ConfigurationLoader<?> create(Path file) {
      return this.create(file, BasicConfigurationNode.factory().createNode());
   }

   ConfigurationLoader<?> create(Path file, ConfigurationNode options);

   default ConfigurationLoader<?> create(URL url) {
      return this.create(url, BasicConfigurationNode.factory().createNode());
   }

   ConfigurationLoader<?> create(URL url, ConfigurationNode options);
}
