package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.meta;

import java.lang.annotation.Annotation;
import java.lang.reflect.AnnotatedElement;
import java.lang.reflect.Type;
import java.util.ResourceBundle;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.CommentedConfigurationNodeIntermediary;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;

@FunctionalInterface
public interface Processor<V> {
   void process(V value, ConfigurationNode destination);

   static Processor.Factory<Comment, Object> comments() {
      return (data, fieldType) -> (value, destination) -> {
            if (destination instanceof CommentedConfigurationNodeIntermediary) {
               CommentedConfigurationNodeIntermediary<?> commented = (CommentedConfigurationNodeIntermediary<?>)destination;
               if (data.override()) {
                  commented.comment(data.value());
               } else {
                  commented.commentIfAbsent(data.value());
               }
            }
         };
   }

   static Processor.Factory<Comment, Object> localizedComments(final ResourceBundle source) {
      return (data, fieldType) -> {
         String translated = Localization.key(source, data.value());
         return (value, destination) -> {
            if (destination instanceof CommentedConfigurationNodeIntermediary) {
               CommentedConfigurationNodeIntermediary<?> commented = (CommentedConfigurationNodeIntermediary<?>)destination;
               if (data.override()) {
                  commented.comment(translated);
               } else {
                  commented.commentIfAbsent(translated);
               }
            }
         };
      };
   }

   @FunctionalInterface
   public interface AdvancedFactory<A extends Annotation, T> {
      Processor<T> make(A data, Type value, AnnotatedElement container);
   }

   @FunctionalInterface
   public interface Factory<A extends Annotation, T> extends Processor.AdvancedFactory<A, T> {
      Processor<T> make(A data, Type value);

      @Override
      default Processor<T> make(A data, Type value, AnnotatedElement element) {
         return this.make(data, value);
      }
   }
}
