package org.geysermc.geyser.configuration;

import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.defaults.DefaultNumeric;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.defaults.DefaultString;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.range.NumericRange;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.meta.Comment;
import org.geysermc.geyser.text.AsteriskSerializer;

@ConfigSerializable
public interface GeyserRemoteConfig extends GeyserConfig {
   GeyserRemoteConfig.RemoteConfig java();

   @ConfigSerializable
   public interface RemoteConfig extends GeyserConfig.JavaConfig {
      @Comment("The IP address of the Java Edition server.")
      @DefaultString("127.0.0.1")
      @AsteriskSerializer.Asterisk
      @Override
      String address();

      @Comment("The port of the Java Edition server.")
      @DefaultNumeric(25565L)
      @NumericRange(
         from = 0L,
         to = 65535L
      )
      @Override
      int port();

      @Comment("Whether to forward the hostname that the Bedrock client used to connect over to the Java server.\nThis is designed to be used for forced hosts on proxies.")
      @Override
      boolean forwardHostname();
   }
}
