package org.geysermc.geyser.util;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.annotation.Annotation;
import java.util.Set;
import java.util.stream.Collectors;
import org.geysermc.geyser.GeyserImpl;

public class AnnotationUtils {
   public static boolean hasAnnotationRecursive(Class<?> clazz, Class<? extends Annotation> annotation) {
      if (clazz.isAnnotationPresent(annotation)) {
         return true;
      } else {
         for (Class<?> iface : clazz.getInterfaces()) {
            if (hasAnnotationRecursive(iface, annotation)) {
               return true;
            }
         }

         Class<?> superClass = clazz.getSuperclass();
         return superClass != null && superClass != Object.class ? hasAnnotationRecursive(superClass, annotation) : false;
      }
   }

   public static Set<Class<?>> getGeneratedClassesForAnnotation(Class<? extends Annotation> annotationClass) {
      return getGeneratedClassesForAnnotation(annotationClass.getName());
   }

   public static Set<Class<?>> getGeneratedClassesForAnnotation(String input) {
      try {
         Set var3;
         try (
            InputStream annotatedClass = GeyserImpl.getInstance().getBootstrap().getResourceOrThrow(input);
            BufferedReader reader = new BufferedReader(new InputStreamReader(annotatedClass));
         ) {
            var3 = reader.lines().map(className -> {
               try {
                  return Class.forName(className);
               } catch (ClassNotFoundException var2x) {
                  GeyserImpl.getInstance().getLogger().error("Failed to find class " + className, var2x);
                  throw new RuntimeException(var2x);
               }
            }).collect(Collectors.toSet());
         }

         return var3;
      } catch (IOException var9) {
         throw new RuntimeException(var9);
      }
   }
}
