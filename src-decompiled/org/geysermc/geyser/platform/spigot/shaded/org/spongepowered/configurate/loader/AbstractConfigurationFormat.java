package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.loader;

import java.net.URL;
import java.nio.file.Path;
import java.util.Objects;
import java.util.Set;
import java.util.function.Supplier;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ScopedConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.util.UnmodifiableCollections;

public abstract class AbstractConfigurationFormat<N extends ScopedConfigurationNode<N>, L extends AbstractConfigurationLoader<N>, B extends AbstractConfigurationLoader.Builder<B, L>>
   implements ConfigurationFormat {
   private final String id;
   private final Supplier<B> builderMaker;
   private final Set<String> supportedExtensions;

   protected AbstractConfigurationFormat(final String id, final Supplier<B> builderMaker, final Set<String> supportedExtensions) {
      this.id = Objects.requireNonNull(id, "id");
      this.builderMaker = Objects.requireNonNull(builderMaker, "builderMaker");
      this.supportedExtensions = UnmodifiableCollections.copyOf(Objects.requireNonNull(supportedExtensions, "supportedExtensions"));
   }

   @Override
   public String id() {
      return this.id;
   }

   @Override
   public Set<String> supportedExtensions() {
      return this.supportedExtensions;
   }

   @Override
   public ConfigurationLoader<?> create(final Path file) {
      return this.builderMaker.get().path(file).build();
   }

   @Override
   public ConfigurationLoader<?> create(final Path file, final ConfigurationNode options) {
      return this.builderMaker.get().from(LoaderOptionSource.node(options)).path(file).build();
   }

   @Override
   public ConfigurationLoader<?> create(final URL url) {
      return this.builderMaker.get().url(url).build();
   }

   @Override
   public ConfigurationLoader<?> create(final URL url, final ConfigurationNode options) {
      return this.builderMaker.get().from(LoaderOptionSource.node(options)).url(url).build();
   }
}
