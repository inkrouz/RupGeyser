package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml;

import java.util.Set;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.CommentedConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.loader.AbstractConfigurationFormat;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.util.UnmodifiableCollections;

public class YamlConfigurationFormat extends AbstractConfigurationFormat<CommentedConfigurationNode, YamlConfigurationLoader, YamlConfigurationLoader.Builder> {
   private static final Set<String> SUPPORTED_EXTENSIONS = UnmodifiableCollections.toSet("yaml", "yml");

   public YamlConfigurationFormat() {
      super("yaml", YamlConfigurationLoader::builder, SUPPORTED_EXTENSIONS);
   }
}
