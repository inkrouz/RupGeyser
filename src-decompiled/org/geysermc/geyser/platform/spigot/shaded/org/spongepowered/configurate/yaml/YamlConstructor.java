package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;
import org.checkerframework.checker.nullness.qual.EnsuresNonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.CommentedConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationOptions;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.LoaderOptions;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.comments.CommentLine;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.constructor.Constructor;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.nodes.MappingNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.nodes.Node;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.nodes.NodeId;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.nodes.NodeTuple;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.nodes.ScalarNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.nodes.SequenceNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.nodes.Tag;

class YamlConstructor extends Constructor {
   private static final Pattern LINE_BREAK_PATTERN = Pattern.compile("\\R");
   @Nullable
   ConfigurationOptions options;

   YamlConstructor(final LoaderOptions loadingConfig) {
      super(loadingConfig);
   }

   @EnsuresNonNull({"options"})
   @Override
   public Object getSingleData(final Class<?> type) {
      if (this.options == null) {
         throw new IllegalStateException("options must be set before calling load!");
      } else {
         return super.getSingleData(type);
      }
   }

   @Override
   protected Object constructObjectNoCheck(final Node yamlNode) {
      CommentedConfigurationNode node = CommentedConfigurationNode.root(this.options);
      if (yamlNode.getTag() == Tag.COMMENT) {
         return node;
      } else if (yamlNode.getNodeId() == NodeId.mapping) {
         node.raw(Collections.emptyMap());
         MappingNode mapping = (MappingNode)yamlNode;
         if (mapping.getFlowStyle() != null) {
            node.hint(YamlConfigurationLoader.NODE_STYLE, NodeStyle.fromSnakeYaml(mapping.getFlowStyle()));
         }

         for (NodeTuple tuple : mapping.getValue()) {
            ConfigurationNode keyNode = (ConfigurationNode)this.constructObject(tuple.getKeyNode());
            Node valueNode = tuple.getValueNode();
            node.node(new Object[]{keyNode.raw()})
               .from((ConfigurationNode)this.constructObject(valueNode))
               .comment(commentFor(tuple.getKeyNode().getBlockComments()));
         }

         return node.comment(commentFor(yamlNode.getBlockComments()));
      } else {
         Object raw = super.constructObjectNoCheck(yamlNode);
         if (raw instanceof Collection) {
            node.raw(Collections.emptyList());
            if (((SequenceNode)yamlNode).getFlowStyle() != null) {
               node.hint(YamlConfigurationLoader.NODE_STYLE, NodeStyle.fromSnakeYaml(((SequenceNode)yamlNode).getFlowStyle()));
            }

            for (Object value : (Collection)raw) {
               node.appendListNode().from((ConfigurationNode)value);
            }
         } else {
            if (yamlNode instanceof ScalarNode) {
               node.hint(YamlConfigurationLoader.SCALAR_STYLE, ScalarStyle.fromSnakeYaml(((ScalarNode)yamlNode).getScalarStyle()));
            }

            node.raw(raw);
         }

         return node.comment(commentFor(yamlNode.getBlockComments()));
      }
   }

   @Nullable
   private static String commentFor(@Nullable final List<CommentLine> commentLines) {
      if (commentLines != null && !commentLines.isEmpty()) {
         StringBuilder outputBuilder = new StringBuilder();

         for (CommentLine line : commentLines) {
            if (outputBuilder.length() > 0) {
               outputBuilder.append("\n");
            }

            String lineStripped = removeLineBreaksForLine(line.getValue());
            if (!lineStripped.isEmpty() && lineStripped.charAt(0) == ' ') {
               outputBuilder.append(lineStripped, 1, lineStripped.length());
            } else {
               outputBuilder.append(lineStripped);
            }
         }

         return outputBuilder.toString();
      } else {
         return null;
      }
   }

   private static String removeLineBreaksForLine(final String line) {
      return LINE_BREAK_PATTERN.matcher(line).replaceAll("");
   }
}
