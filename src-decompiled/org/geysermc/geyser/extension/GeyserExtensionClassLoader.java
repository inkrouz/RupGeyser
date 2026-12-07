package org.geysermc.geyser.extension;

import java.lang.reflect.InvocationTargetException;
import java.net.MalformedURLException;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.extension.Extension;
import org.geysermc.geyser.api.extension.exception.InvalidExtensionException;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;

public class GeyserExtensionClassLoader extends URLClassLoader {
   private final GeyserExtensionLoader loader;
   private final GeyserExtensionDescription description;
   private final Object2ObjectMap<String, Class<?>> classes = new Object2ObjectOpenHashMap<>();
   private boolean warnedForExternalClassAccess;

   public GeyserExtensionClassLoader(GeyserExtensionLoader loader, ClassLoader parent, Path path, GeyserExtensionDescription description) throws MalformedURLException {
      super(new URL[]{path.toUri().toURL()}, parent);
      this.loader = loader;
      this.description = description;
   }

   public Extension load() throws InvalidExtensionException {
      try {
         Class<?> jarClass;
         try {
            jarClass = Class.forName(this.description.main(), true, this);
         } catch (ClassNotFoundException var5) {
            throw new InvalidExtensionException("Class " + this.description.main() + " not found, extension cannot be loaded", var5);
         }

         Class<? extends Extension> extensionClass;
         try {
            extensionClass = jarClass.asSubclass(Extension.class);
         } catch (ClassCastException var4) {
            throw new InvalidExtensionException(
               "Main class " + this.description.main() + " should implement Extension, but extends " + jarClass.getSuperclass().getSimpleName(), var4
            );
         }

         return extensionClass.getConstructor().newInstance();
      } catch (InvocationTargetException | NoSuchMethodException | IllegalAccessException var6) {
         throw new InvalidExtensionException("No public constructor", var6);
      } catch (InstantiationException var7) {
         throw new InvalidExtensionException("Abnormal extension type", var7);
      }
   }

   @Override
   protected Class<?> findClass(String name) throws ClassNotFoundException {
      return this.findClass(name, true);
   }

   protected Class<?> findClass(String name, boolean checkGlobal) throws ClassNotFoundException {
      Class<?> result = this.classes.get(name);
      if (result == null) {
         try {
            result = super.findClass(name);
         } catch (ClassNotFoundException var5) {
            if (checkGlobal) {
               if (!this.warnedForExternalClassAccess && this.description.dependencies().isEmpty()) {
                  GeyserImpl.getInstance()
                     .getLogger()
                     .warning(
                        "Extension "
                           + this.description.name()
                           + " loads class "
                           + name
                           + " from an external source. This can change at any time and break the extension, additionally to potentially causing unexpected behaviour!"
                     );
                  this.warnedForExternalClassAccess = true;
               }

               result = this.loader.classByName(name);
            }
         }

         if (result == null) {
            throw new ClassNotFoundException(name);
         }

         this.loader.setClass(name, result);
         this.classes.put(name, result);
      }

      return result;
   }
}
