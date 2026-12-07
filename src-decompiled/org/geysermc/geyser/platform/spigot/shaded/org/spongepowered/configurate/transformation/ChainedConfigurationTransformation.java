package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.transformation;

import java.util.Arrays;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurateException;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;

class ChainedConfigurationTransformation implements ConfigurationTransformation {
   private final ConfigurationTransformation[] transformations;

   ChainedConfigurationTransformation(final ConfigurationTransformation[] transformations) {
      this.transformations = Arrays.copyOf(transformations, transformations.length);
   }

   @Override
   public void apply(final ConfigurationNode node) throws ConfigurateException {
      ConfigurateException thrown = null;

      for (ConfigurationTransformation transformation : this.transformations) {
         try {
            transformation.apply(node);
         } catch (ConfigurateException var8) {
            if (thrown == null) {
               thrown = var8;
            } else {
               thrown.addSuppressed(var8);
            }
         }
      }

      if (thrown != null) {
         throw thrown;
      }
   }
}
