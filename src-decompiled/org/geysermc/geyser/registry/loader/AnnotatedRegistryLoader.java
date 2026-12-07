package org.geysermc.geyser.registry.loader;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import java.util.function.Function;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.util.AnnotationUtils;

public class AnnotatedRegistryLoader<R, A extends Annotation, V> implements RegistryLoader<String, Map<R, V>> {
   private final Class<A> annotation;
   private final Function<A, R> mapper;

   public AnnotatedRegistryLoader(Class<A> annotation, Function<A, R> mapper) {
      this.annotation = annotation;
      this.mapper = mapper;
   }

   public Map<R, V> load(String input) {
      Map<R, V> entries = new Object2ObjectOpenHashMap<>();

      for (Class<?> clazz : AnnotationUtils.getGeneratedClassesForAnnotation(input)) {
         try {
            entries.put(this.mapper.apply(clazz.getAnnotation(this.annotation)), (V)clazz.getConstructor().newInstance());
         } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException | InstantiationException var6) {
            var6.printStackTrace();
         }
      }

      return entries;
   }
}
