package org.geysermc.geyser.configuration;

import com.google.common.annotations.VisibleForTesting;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.function.Consumer;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.checkerframework.common.returnsreceiver.qual.This;
import org.geysermc.geyser.GeyserBootstrap;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.util.PlatformType;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.CommentedConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurateException;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.InterfaceDefaultOptions;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.meta.Processor;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.transformation.ConfigurationTransformation;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.NodeStyle;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.YamlConfigurationLoader;
import org.geysermc.geyser.text.GeyserLocale;

public final class ConfigLoader {
   private static final String HEADER = "--------------------------------\nGeyser Configuration File\n\nA bridge between Minecraft: Bedrock Edition and Minecraft: Java Edition.\n\nGitHub: https://github.com/GeyserMC/Geyser\nDiscord: https://discord.gg/geysermc\nWiki: https://geysermc.org/wiki\n\nNOTICE: See https://geysermc.org/wiki/geyser/setup/ for the setup guide. Many video tutorials are outdated.\nIn most cases, especially with server hosting providers, further hosting-specific configuration is required.\n--------------------------------";
   @Nullable
   private final GeyserBootstrap bootstrap;
   private PlatformType platformType;
   @Nullable
   private Consumer<CommentedConfigurationNode> transformer;
   private File configFile;
   @VisibleForTesting
   CommentedConfigurationNode configurationNode;

   public ConfigLoader(GeyserBootstrap bootstrap) {
      this.bootstrap = bootstrap;
      this.platformType = bootstrap.platformType();
      this.configFile = new File(bootstrap.getConfigFolder().toFile(), "config.yml");
   }

   @VisibleForTesting
   ConfigLoader(File file, PlatformType type) {
      this.bootstrap = null;
      this.platformType = type;
      this.configFile = file;
   }

   @This
   public ConfigLoader createFolder() {
      Path dataFolder = this.bootstrap.getConfigFolder();
      if (!dataFolder.toFile().exists() && !dataFolder.toFile().mkdir()) {
         GeyserImpl.getInstance().getLogger().warning("Failed to create config folder: " + dataFolder);
      }

      return this;
   }

   @This
   public ConfigLoader transformer(Consumer<CommentedConfigurationNode> transformer) {
      this.transformer = transformer;
      return this;
   }

   @This
   public ConfigLoader configFile(File configFile) {
      this.configFile = configFile;
      return this;
   }

   @Nullable
   public <T extends GeyserConfig> T load(Class<T> configClass) {
      try {
         return this.load0(configClass);
      } catch (IOException var3) {
         this.bootstrap.getGeyserLogger().error(GeyserLocale.getLocaleStringLog("geyser.config.failed"), var3);
         return null;
      }
   }

   <T extends GeyserConfig> T load0(Class<T> configClass) throws ConfigurateException {
      YamlConfigurationLoader loader = this.createLoader(this.configFile);
      CommentedConfigurationNode node = loader.load();
      boolean originallyEmpty = !this.configFile.exists() || node.isNull();
      ConfigurationTransformation.Versioned migrations = ConfigMigrations.TRANSFORMER.apply(configClass, this.bootstrap);
      int currentVersion = migrations.version(node);
      migrations.apply(node);
      int newVersion = migrations.version(node);
      T config = (T)node.get(configClass);
      CommentedConfigurationNode newRoot = CommentedConfigurationNode.root(loader.defaultOptions());
      newRoot.set(config);
      if (originallyEmpty || currentVersion != newVersion) {
         if (!originallyEmpty && currentVersion > 4) {
            ConfigurationCommentMover.moveComments(node, newRoot);
         }

         loader.save(newRoot);
      }

      if (this.transformer != null) {
         this.transformer.accept(newRoot);
         config = (T)newRoot.get(configClass);
      }

      if (this.bootstrap != null) {
         this.bootstrap.getGeyserLogger().setDebug(config.debugMode());
      } else {
         this.configurationNode = newRoot;
      }

      return config;
   }

   @VisibleForTesting
   CommentedConfigurationNode loadConfigurationNode(Class<? extends GeyserConfig> configClass) throws ConfigurateException {
      this.load0(configClass);
      return this.configurationNode.copy();
   }

   private YamlConfigurationLoader createLoader(File file) {
      return YamlConfigurationLoader.builder()
         .file(file)
         .indent(2)
         .nodeStyle(NodeStyle.BLOCK)
         .defaultOptions(
            options -> InterfaceDefaultOptions.addTo(
                     options,
                     builder -> builder.addProcessor(ExcludePlatform.class, excludePlatform(this.platformType.platformName()))
                           .addProcessor(IncludePlatform.class, includePlatform(this.platformType.platformName()))
                           .addProcessor(PluginSpecific.class, integrationSpecific(this.platformType != PlatformType.STANDALONE))
                  )
                  .shouldCopyDefaults(false)
                  .header(
                     "--------------------------------\nGeyser Configuration File\n\nA bridge between Minecraft: Bedrock Edition and Minecraft: Java Edition.\n\nGitHub: https://github.com/GeyserMC/Geyser\nDiscord: https://discord.gg/geysermc\nWiki: https://geysermc.org/wiki\n\nNOTICE: See https://geysermc.org/wiki/geyser/setup/ for the setup guide. Many video tutorials are outdated.\nIn most cases, especially with server hosting providers, further hosting-specific configuration is required.\n--------------------------------"
                  )
                  .serializers(builder -> builder.register(new LowercaseEnumSerializer()))
         )
         .build();
   }

   private static Processor.Factory<ExcludePlatform, Object> excludePlatform(String thisPlatform) {
      return (data, fieldType) -> (value, destination) -> {
            for (String platform : data.platforms()) {
               if (thisPlatform.equals(platform)) {
                  destination.parent().removeChild(destination.key());
                  break;
               }
            }
         };
   }

   private static Processor.Factory<IncludePlatform, Object> includePlatform(String thisPlatform) {
      return (data, fieldType) -> (value, destination) -> {
            boolean matches = false;

            for (String platform : data.platforms()) {
               if (thisPlatform.equals(platform)) {
                  matches = true;
                  break;
               }
            }

            if (!matches) {
               destination.parent().removeChild(destination.key());
            }
         };
   }

   private static Processor.Factory<PluginSpecific, Object> integrationSpecific(boolean thisConfigPlugin) {
      return (data, fieldType) -> (value, destination) -> {
            if (data.forPlugin() != thisConfigPlugin) {
               destination.parent().removeChild(destination.key());
            }
         };
   }
}
