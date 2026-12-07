package org.geysermc.geyser.platform.spigot.shaded.marcono1234.gson.recordadapter;

import java.lang.reflect.Constructor;
import java.lang.reflect.InaccessibleObjectException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.Optional;

public interface JsonAdapterCreator {
   JsonAdapterCreator DEFAULT_CONSTRUCTOR_INVOKER = new JsonAdapterCreator() {
      @Override
      public Optional<Object> create(Class<?> c) throws JsonAdapterCreator.AdapterCreationException {
         int modifiers = c.getModifiers();
         if (!Modifier.isAbstract(modifiers) && Modifier.isStatic(modifiers)) {
            Constructor<?> constructor;
            try {
               constructor = c.getConstructor();
            } catch (NoSuchMethodException var8) {
               return Optional.empty();
            }

            try {
               constructor.setAccessible(true);
               return Optional.of(constructor.newInstance());
            } catch (IllegalAccessException | InaccessibleObjectException var5) {
               throw new JsonAdapterCreator.AdapterCreationException(
                  "Default constructor of " + c + " is not accessible; open it to this library or register a custom JsonAdapterCreator", var5
               );
            } catch (InstantiationException var6) {
               throw new JsonAdapterCreator.AdapterCreationException("Failed invoking default constructor for " + c, var6);
            } catch (InvocationTargetException var7) {
               throw new JsonAdapterCreator.AdapterCreationException("Failed invoking default constructor for " + c, var7.getCause());
            }
         } else {
            return Optional.empty();
         }
      }

      @Override
      public String toString() {
         return "DEFAULT_CONSTRUCTOR_INVOKER";
      }
   };

   Optional<Object> create(Class<?> var1) throws JsonAdapterCreator.AdapterCreationException;

   public static class AdapterCreationException extends Exception {
      private static final long serialVersionUID = 1L;

      public AdapterCreationException(String message) {
         super(message);
      }

      public AdapterCreationException(String message, Throwable cause) {
         super(message, cause);
      }
   }
}
