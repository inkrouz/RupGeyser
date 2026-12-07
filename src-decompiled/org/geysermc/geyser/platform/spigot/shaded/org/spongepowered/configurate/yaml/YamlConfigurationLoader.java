package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml;

import java.io.BufferedReader;
import java.io.Writer;
import java.math.BigInteger;
import java.sql.Timestamp;
import java.util.Date;
import java.util.Set;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.CommentedConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationOptions;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.RepresentationHint;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.loader.AbstractConfigurationLoader;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.loader.CommentHandler;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.loader.CommentHandlers;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.loader.LoaderOptionSource;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.util.UnmodifiableCollections;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.DumperOptions;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.LoaderOptions;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.Yaml;

public final class YamlConfigurationLoader extends AbstractConfigurationLoader<CommentedConfigurationNode> {
   private static final Set<Class<?>> NATIVE_TYPES = UnmodifiableCollections.toSet(
      Boolean.class, Integer.class, Long.class, BigInteger.class, Double.class, byte[].class, String.class, Date.class, java.sql.Date.class, Timestamp.class
   );
   public static final RepresentationHint<ScalarStyle> SCALAR_STYLE = RepresentationHint.of("configurate:yaml/scalarstyle", ScalarStyle.class);
   public static final RepresentationHint<NodeStyle> NODE_STYLE = RepresentationHint.of("configurate:yaml/nodestyle", NodeStyle.class);
   private final ThreadLocal<YamlConstructor> constructor;
   private final ThreadLocal<Yaml> yaml;

   public static YamlConfigurationLoader.Builder builder() {
      return new YamlConfigurationLoader.Builder();
   }

   private YamlConfigurationLoader(final YamlConfigurationLoader.Builder builder) {
      super(builder, new CommentHandler[]{CommentHandlers.HASH});
      LoaderOptions loaderOpts = new LoaderOptions().setAcceptTabs(true).setProcessComments(builder.commentsEnabled());
      loaderOpts.setCodePointLimit(Integer.MAX_VALUE);
      DumperOptions opts = builder.options;
      opts.setDefaultFlowStyle(NodeStyle.asSnakeYaml(builder.style));
      opts.setProcessComments(builder.commentsEnabled());
      opts.setWidth(builder.lineLength());
      opts.setIndicatorIndent(builder.indent());
      opts.setIndentWithIndicator(true);
      this.constructor = ThreadLocal.withInitial(() -> new YamlConstructor(loaderOpts));
      this.yaml = ThreadLocal.withInitial(() -> new Yaml(this.constructor.get(), new YamlRepresenter(true, opts), opts, loaderOpts));
   }

   protected void loadInternal(final CommentedConfigurationNode node, final BufferedReader reader) {
      this.constructor.get().options = node.options();
      CommentedConfigurationNode loaded = this.yaml.get().load(reader);
      if (loaded == null) {
         loaded = CommentedConfigurationNode.root(node.options());
      }

      node.from(loaded);
   }

   @Override
   protected void saveInternal(final ConfigurationNode node, final Writer writer) {
      this.yaml.get().dump(node, writer);
   }

   public CommentedConfigurationNode createNode(final ConfigurationOptions options) {
      return CommentedConfigurationNode.root(options);
   }

   public static final class Builder extends AbstractConfigurationLoader.Builder<YamlConfigurationLoader.Builder, YamlConfigurationLoader> {
      private final DumperOptions options = new DumperOptions();
      @Nullable
      private NodeStyle style;
      private boolean enableComments;
      private int lineLength;

      Builder() {
         this.indent(4);
         this.defaultOptions(o -> o.nativeTypes(YamlConfigurationLoader.NATIVE_TYPES));
         this.from(DEFAULT_OPTIONS_SOURCE);
      }

      @Override
      protected void populate(final LoaderOptionSource options) {
         NodeStyle declared = options.getEnum(NodeStyle.class, "yaml", "node-style");
         if (declared != null) {
            this.style = declared;
         }

         this.enableComments = options.getBoolean(true, "yaml", "comments-enabled");
         this.lineLength = options.getInt(150, "yaml", "line-length");
      }

      public YamlConfigurationLoader.Builder indent(final int indent) {
         this.options.setIndent(indent);
         return this;
      }

      public int indent() {
         return this.options.getIndent();
      }

      public YamlConfigurationLoader.Builder nodeStyle(@Nullable final NodeStyle style) {
         this.style = style;
         return this;
      }

      @Nullable
      public NodeStyle nodeStyle() {
         return this.style;
      }

      public YamlConfigurationLoader.Builder commentsEnabled(final boolean enableComments) {
         this.enableComments = enableComments;
         return this;
      }

      public boolean commentsEnabled() {
         return this.enableComments;
      }

      public YamlConfigurationLoader.Builder lineLength(final int lineLength) {
         this.lineLength = lineLength;
         return this;
      }

      public int lineLength() {
         return this.lineLength;
      }

      public YamlConfigurationLoader build() {
         return new YamlConfigurationLoader(this);
      }
   }
}
