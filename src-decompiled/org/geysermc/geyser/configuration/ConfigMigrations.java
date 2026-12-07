package org.geysermc.geyser.configuration;

import java.util.Arrays;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiFunction;
import org.geysermc.geyser.GeyserBootstrap;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurateException;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.NodePath;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.transformation.ConfigurationTransformation;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.transformation.TransformAction;

public class ConfigMigrations {
   public static final BiFunction<Class<? extends GeyserConfig>, GeyserBootstrap, ConfigurationTransformation.Versioned> TRANSFORMER = (configClass, bootstrap) -> ConfigurationTransformation.versionedBuilder()
         .versionKey("config-version")
         .addVersion(
            5,
            ConfigurationTransformation.builder()
               .addAction(NodePath.path("remote"), TransformAction.rename("java"))
               .addAction(NodePath.path("remote", "address"), (path, value) -> {
                  if ("auto".equals(value.getString())) {
                     value.set("127.0.0.1");
                  }

                  return null;
               })
               .addAction(NodePath.path("bedrock", "motd1"), renameAndMove("motd", "primary-motd"))
               .addAction(NodePath.path("bedrock", "motd2"), renameAndMove("motd", "secondary-motd"))
               .addAction(NodePath.path("passthrough-motd"), moveTo("motd"))
               .addAction(NodePath.path("passthrough-player-counts"), moveTo("motd"))
               .addAction(NodePath.path("ping-passthrough-interval"), moveTo("motd"))
               .addAction(NodePath.path("max-players"), moveTo("motd"))
               .addAction(NodePath.path("legacy-ping-passthrough"), configClass == GeyserRemoteConfig.class ? TransformAction.remove() : (path, value) -> {
                  value.set(!value.getBoolean());
                  return new Object[]{"motd", "integrated-ping-passthrough"};
               })
               .addAction(NodePath.path("command-suggestions"), moveTo("gameplay"))
               .addAction(NodePath.path("forward-player-ping"), moveTo("gameplay"))
               .addAction(NodePath.path("show-cooldown"), (path, value) -> {
                  String s = value.getString();
                  if (s != null) {
                     switch (s) {
                        case "true":
                           value.set("title");
                           break;
                        case "false":
                           value.set("disabled");
                     }
                  }

                  return new Object[]{"gameplay", "show-cooldown"};
               })
               .addAction(NodePath.path("bedrock", "server-name"), moveTo("gameplay"))
               .addAction(NodePath.path("show-coordinates"), moveTo("gameplay"))
               .addAction(NodePath.path("disable-bedrock-scaffolding"), moveTo("gameplay"))
               .addAction(NodePath.path("custom-skull-render-distance"), moveTo("gameplay"))
               .addAction(NodePath.path("force-resource-packs"), moveTo("gameplay"))
               .addAction(NodePath.path("xbox-achievements-enabled"), moveTo("gameplay"))
               .addAction(NodePath.path("unusable-space-block"), moveTo("gameplay"))
               .addAction(NodePath.path("unusable-space-block"), moveTo("gameplay"))
               .addAction(NodePath.path("add-non-bedrock-items"), renameAndMove("gameplay", "enable-custom-content"))
               .addAction(NodePath.path("above-bedrock-nether-building"), renameAndMove("gameplay", "nether-roof-workaround"))
               .addAction(NodePath.path("xbox-achievements-enabled"), moveTo("gameplay"))
               .addAction(NodePath.path("max-visible-custom-skulls"), (path, value) -> {
                  ConfigurationNode parent = value.parent();
                  if (parent != null && parent.isMap()) {
                     ConfigurationNode allowCustomSkulls = parent.childrenMap().get("allow-custom-skulls");
                     if (allowCustomSkulls != null && !allowCustomSkulls.getBoolean()) {
                        value.set(0);
                     }
                  }

                  return new Object[]{"gameplay", "max-visible-custom-skulls"};
               })
               .addAction(
                  NodePath.path("emote-offhand-workaround"),
                  (path, value) -> {
                     String previous = value.getString();
                     if (!Objects.equals(previous, "disabled") && bootstrap != null) {
                        bootstrap.getGeyserLogger()
                           .warning(
                              "The emote-offhand-workaround option has been removed from Geyser. If you still wish to have this functionality, use this Geyser extension: https://github.com/GeyserMC/EmoteOffhandExtension/"
                           );
                     }

                     if (Objects.equals(previous, "no-emotes")) {
                        value.set(false);
                        return new Object[]{"gameplay", "emotes-enabled"};
                     } else {
                        return null;
                     }
                  }
               )
               .addAction(
                  NodePath.path("allow-third-party-capes"),
                  (node, value) -> {
                     if (bootstrap != null) {
                        bootstrap.getGeyserLogger()
                           .warning(
                              "Third-party ears/capes have been removed from Geyser. If you still wish to have this functionality, use this Geyser extension: https://github.com/GeyserMC/ThirdPartyCosmetics"
                           );
                     }

                     return null;
                  }
               )
               .addAction(
                  NodePath.path("allow-third-party-ears"),
                  (node, value) -> {
                     if (bootstrap != null) {
                        bootstrap.getGeyserLogger()
                           .warning(
                              "Third-party ears/capes have been removed from Geyser. If you still wish to have this functionality, use this Geyser extension: https://github.com/GeyserMC/ThirdPartyCosmetics"
                           );
                     }

                     return null;
                  }
               )
               .addAction(NodePath.path("cache-images"), moveTo("advanced"))
               .addAction(NodePath.path("scoreboard-packet-threshold"), moveTo("advanced"))
               .addAction(NodePath.path("add-team-suggestions"), moveTo("advanced"))
               .addAction(NodePath.path("floodgate-key-file"), (path, value) -> {
                  if ("public-key.pem".equals(value.getString())) {
                     value.set("key.pem");
                  }

                  return new Object[]{"advanced", "floodgate-key-file"};
               })
               .addAction(NodePath.path("bedrock", "broadcast-port"), moveTo("advanced", "bedrock"))
               .addAction(NodePath.path("bedrock", "compression-level"), moveTo("advanced", "bedrock"))
               .addAction(NodePath.path("bedrock", "enable-proxy-protocol"), renameAndMove("advanced", "bedrock", "use-haproxy-protocol"))
               .addAction(NodePath.path("bedrock", "proxy-protocol-whitelisted-ips"), renameAndMove("advanced", "bedrock", "haproxy-protocol-whitelisted-ips"))
               .addAction(NodePath.path("mtu"), moveTo("advanced", "bedrock"))
               .addAction(NodePath.path("remote", "use-proxy-protocol"), renameAndMove("advanced", "java", "use-haproxy-protocol"))
               .addAction(NodePath.path("disable-compression"), moveTo("advanced", "java"))
               .addAction(NodePath.path("use-direct-connection"), moveTo("advanced", "java"))
               .addAction(NodePath.path("default-locale"), (path, value) -> {
                  if (value.getString() == null) {
                     value.set("system");
                  }

                  return null;
               })
               .addAction(NodePath.path("metrics", "uuid"), (path, value) -> {
                  if ("generateduuid".equals(value.getString())) {
                     value.set(UUID.randomUUID());
                  }

                  return new Object[]{"metrics-uuid"};
               })
               .addAction(NodePath.path("metrics", "enabled"), (path, value) -> new Object[]{"enable-metrics"})
               .build()
         )
         .addVersion(6, ConfigurationTransformation.builder().addAction(NodePath.path("gameplay", "show-cooldown"), (path, value) -> {
            String s = value.getString();
            if (s != null && !"disabled".equals(s)) {
               value.set("crosshair");
            }

            return new Object[]{"gameplay", "show-cooldown"};
         }).build())
         .addVersion(
            7,
            ConfigurationTransformation.builder()
               .addAction(NodePath.path("gameplay", "show-cooldown"), TransformAction.rename(new Object[]{"gameplay", "cooldown-type"}))
               .build()
         )
         .addVersion(8, ConfigurationTransformation.empty())
         .build();

   static TransformAction renameAndMove(String... newPath) {
      return (path, value) -> Arrays.stream(newPath).toArray();
   }

   static TransformAction moveTo(String... newPath) {
      return (path, value) -> {
         Object[] arr = path.array();
         if (arr.length == 0) {
            throw new ConfigurateException(value, "The root node cannot be renamed!");
         } else {
            Object[] result = new Object[newPath.length + 1];
            System.arraycopy(newPath, 0, result, 0, newPath.length);
            result[newPath.length] = arr[arr.length - 1];
            return result;
         }
      };
   }
}
