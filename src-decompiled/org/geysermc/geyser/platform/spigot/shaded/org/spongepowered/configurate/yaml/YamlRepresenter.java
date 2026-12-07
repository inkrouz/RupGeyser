package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map.Entry;
import java.util.stream.Collectors;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.CommentedConfigurationNodeIntermediary;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.loader.AbstractConfigurationLoader;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.DumperOptions;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.comments.CommentLine;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.comments.CommentType;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.nodes.MappingNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.nodes.Node;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.nodes.NodeTuple;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.nodes.ScalarNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.nodes.SequenceNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.nodes.Tag;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.representer.Represent;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.internal.snakeyaml.representer.Representer;

final class YamlRepresenter extends Representer {
   private static final CommentLine BLANK_LINE = new CommentLine(null, null, "", CommentType.BLANK_LINE);
   private final boolean padComments;

   YamlRepresenter(final boolean padComments, final DumperOptions options) {
      super(options);
      this.padComments = padComments;
      this.multiRepresenters.put(ConfigurationNode.class, new YamlRepresenter.ConfigurationNodeRepresent());
      this.nullRepresenter = new YamlRepresenter.EmptyNullRepresenter();
   }

   private final class ConfigurationNodeRepresent implements Represent {
      private ConfigurationNodeRepresent() {
      }

      @Override
      public Node representData(final Object nodeObject) {
         ConfigurationNode node = (ConfigurationNode)nodeObject;
         Node yamlNode;
         if (node.isMap()) {
            List<NodeTuple> children = new ArrayList<>();
            boolean first = true;

            for (Entry<Object, ? extends ConfigurationNode> ent : node.childrenMap().entrySet()) {
               Node value = YamlRepresenter.this.represent(ent.getValue());
               Node key = YamlRepresenter.this.represent(ent.getKey());
               key.setBlockComments(value.getBlockComments());
               value.setBlockComments(Collections.emptyList());
               if (!first && (node.parent() == null || !node.parent().isList()) && key.getBlockComments() != null && !key.getBlockComments().isEmpty()) {
                  key.getBlockComments().add(0, YamlRepresenter.BLANK_LINE);
               }

               first = false;
               children.add(new NodeTuple(key, value));
            }

            yamlNode = new MappingNode(Tag.MAP, children, this.flowStyle(node));
         } else if (node.isList()) {
            List<Node> children = new ArrayList<>();

            for (ConfigurationNode ent : node.childrenList()) {
               children.add(YamlRepresenter.this.represent(ent));
            }

            yamlNode = new SequenceNode(Tag.SEQ, children, this.flowStyle(node));
         } else {
            Node optionNode = YamlRepresenter.this.represent(node.rawScalar());
            ScalarStyle requestedStyle = node.ownHint(YamlConfigurationLoader.SCALAR_STYLE);
            if (optionNode instanceof ScalarNode && requestedStyle != null) {
               ScalarNode scalar = (ScalarNode)optionNode;
               yamlNode = new ScalarNode(
                  scalar.getTag(),
                  scalar.getValue(),
                  scalar.getStartMark(),
                  scalar.getEndMark(),
                  ScalarStyle.asSnakeYaml(requestedStyle, scalar.getScalarStyle())
               );
            } else {
               yamlNode = optionNode;
            }
         }

         if (node instanceof CommentedConfigurationNodeIntermediary) {
            String nodeComment = ((CommentedConfigurationNodeIntermediary)node).comment();
            if (nodeComment != null) {
               yamlNode.setBlockComments(
                  Arrays.stream(AbstractConfigurationLoader.CONFIGURATE_LINE_PATTERN.split(nodeComment)).map(this::commentLineFor).collect(Collectors.toList())
               );
            }
         }

         return yamlNode;
      }

      private DumperOptions.FlowStyle flowStyle(final ConfigurationNode node) {
         NodeStyle requested = node.ownHint(YamlConfigurationLoader.NODE_STYLE);
         return NodeStyle.asSnakeYaml(requested);
      }

      private CommentLine commentLineFor(final String comment) {
         if (comment.isEmpty()) {
            return YamlRepresenter.BLANK_LINE;
         } else {
            return YamlRepresenter.this.padComments && comment.charAt(0) != '#'
               ? new CommentLine(null, null, " " + comment, CommentType.BLOCK)
               : new CommentLine(null, null, comment, CommentType.BLOCK);
         }
      }
   }

   private static final class EmptyNullRepresenter implements Represent {
      private EmptyNullRepresenter() {
      }

      @Override
      public Node representData(final Object data) {
         return new ScalarNode(Tag.NULL, "", null, null, DumperOptions.ScalarStyle.PLAIN);
      }
   }
}
