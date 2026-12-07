package org.geysermc.geyser.configuration;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.CommentedConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationVisitor;

public final class ConfigurationCommentMover implements ConfigurationVisitor.Stateless<RuntimeException> {
   private final CommentedConfigurationNode otherRoot;

   private ConfigurationCommentMover(@NonNull CommentedConfigurationNode otherNode) {
      this.otherRoot = otherNode;
   }

   @Override
   public void enterNode(final ConfigurationNode node) {
      if (node instanceof CommentedConfigurationNode destination) {
         CommentedConfigurationNode source = this.otherRoot.node(node.path());
         moveSingle(source, destination);
      } else {
         throw new IllegalStateException(node.path() + " is not a CommentedConfigurationNode");
      }
   }

   private static void moveSingle(@NonNull CommentedConfigurationNode source, @NonNull CommentedConfigurationNode destination) {
      String comment = source.comment();
      if (comment != null) {
         destination.comment(comment);
      }
   }

   public static void moveComments(@NonNull CommentedConfigurationNode source, @NonNull CommentedConfigurationNode destination) {
      if (source.parent() != null) {
         throw new IllegalArgumentException("source is not the base of the tree it is within: " + source.path());
      } else {
         if (source.isNull()) {
            moveSingle(source, destination);
         } else {
            destination.visit(new ConfigurationCommentMover(source));
         }
      }
   }
}
