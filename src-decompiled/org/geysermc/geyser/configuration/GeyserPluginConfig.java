package org.geysermc.geyser.configuration;

import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.Field;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.meta.Comment;

@ConfigSerializable
public interface GeyserPluginConfig extends GeyserConfig {
   GeyserPluginConfig.IntegratedJavaConfig java();

   GeyserPluginConfig.PluginMotdConfig motd();

   @ConfigSerializable
   public interface IntegratedJavaConfig extends GeyserConfig.JavaConfig {
      @Field
      @Override
      String address();

      @Override
      void address(String address);

      @Field
      @Override
      int port();

      @Override
      void port(int port);

      @Override
      default boolean forwardHostname() {
         return true;
      }
   }

   @ConfigSerializable
   public interface PluginMotdConfig extends GeyserConfig.MotdConfig {
      @Comment("How often to ping the Java server to refresh MOTD and player count, in seconds.\nOnly relevant if integrated-ping-passthrough is disabled.")
      @Override
      int pingPassthroughInterval();
   }
}
