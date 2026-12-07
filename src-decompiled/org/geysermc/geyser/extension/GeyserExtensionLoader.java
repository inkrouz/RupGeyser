package org.geysermc.geyser.extension;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.api.util.ApiVersion.Compatibility;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.GeyserLogger;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.event.ExtensionEventBus;
import org.geysermc.geyser.api.extension.Extension;
import org.geysermc.geyser.api.extension.ExtensionDescription;
import org.geysermc.geyser.api.extension.ExtensionLoader;
import org.geysermc.geyser.api.extension.ExtensionLogger;
import org.geysermc.geyser.api.extension.ExtensionManager;
import org.geysermc.geyser.api.extension.exception.InvalidDescriptionException;
import org.geysermc.geyser.api.extension.exception.InvalidExtensionException;
import org.geysermc.geyser.extension.event.GeyserExtensionEventBus;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.util.ThrowingBiConsumer;

public class GeyserExtensionLoader extends ExtensionLoader {
   private static final Pattern EXTENSION_FILTER = Pattern.compile("^.+\\.jar$");
   private final Object2ObjectMap<String, Class<?>> classes = new Object2ObjectOpenHashMap<>();
   private final Map<String, GeyserExtensionClassLoader> classLoaders = new HashMap<>();
   private final Map<Extension, GeyserExtensionContainer> extensionContainers = new HashMap<>();
   private final Path extensionsDirectory = GeyserImpl.getInstance().getBootstrap().getConfigFolder().resolve("extensions");

   public GeyserExtensionContainer loadExtension(Path path, GeyserExtensionDescription description) throws Throwable {
      if (path == null) {
         throw new InvalidExtensionException("Path is null");
      } else if (Files.notExists(path)) {
         throw new InvalidExtensionException(new NoSuchFileException(path.toString()) + " does not exist");
      } else {
         Path parentFile = path.getParent();
         Path oldDataFolder = parentFile.resolve(description.name());
         Path dataFolder = parentFile.resolve(description.id());
         if (Files.exists(oldDataFolder) && Files.isDirectory(oldDataFolder) && !oldDataFolder.equals(dataFolder)) {
            try {
               Files.move(oldDataFolder, dataFolder, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException var10) {
               throw new InvalidExtensionException("Failed to move data folder for extension " + description.name(), var10);
            }
         }

         if (Files.exists(dataFolder) && !Files.isDirectory(dataFolder)) {
            throw new InvalidExtensionException(
               "The folder " + dataFolder + " is not a directory and is the data folder for the extension " + description.name() + "!"
            );
         } else {
            GeyserExtensionClassLoader loader;
            try {
               loader = new GeyserExtensionClassLoader(this, this.getClass().getClassLoader(), path, description);
            } catch (Throwable var9) {
               throw new InvalidExtensionException(var9);
            }

            this.classLoaders.put(description.id(), loader);

            try {
               Extension extension = loader.load();
               return this.setup(extension, description, dataFolder, new GeyserExtensionEventBus(GeyserImpl.getInstance().eventBus(), extension));
            } catch (Throwable var8) {
               this.classLoaders.remove(description.id()).close();
               throw var8;
            }
         }
      }
   }

   private GeyserExtensionContainer setup(Extension extension, GeyserExtensionDescription description, Path dataFolder, ExtensionEventBus eventBus) {
      GeyserExtensionLogger logger = new GeyserExtensionLogger(GeyserImpl.getInstance().getLogger(), description.id());
      return new GeyserExtensionContainer(extension, dataFolder, description, this, logger, eventBus);
   }

   public GeyserExtensionDescription extensionDescription(Path path) throws InvalidDescriptionException {
      Map<String, String> environment = new HashMap<>();

      try {
         GeyserExtensionDescription var6;
         try (FileSystem fileSystem = FileSystems.newFileSystem(path, environment, null)) {
            Path extensionYml = fileSystem.getPath("extension.yml");

            try (Reader reader = Files.newBufferedReader(extensionYml)) {
               var6 = GeyserExtensionDescription.fromYaml(reader);
            }
         }

         return var6;
      } catch (IOException var12) {
         throw new InvalidDescriptionException("Failed to load extension description for " + path, var12);
      }
   }

   public Pattern extensionFilter() {
      return EXTENSION_FILTER;
   }

   public Class<?> classByName(final String name) throws ClassNotFoundException {
      Class<?> clazz = this.classes.get(name);
      if (clazz != null) {
         return clazz;
      } else {
         for (GeyserExtensionClassLoader loader : this.classLoaders.values()) {
            clazz = loader.findClass(name, false);
            if (clazz != null) {
               break;
            }
         }

         return clazz;
      }
   }

   void setClass(String name, final Class<?> clazz) {
      this.classes.putIfAbsent(name, clazz);
   }

   @Override
   protected void loadAllExtensions(@NonNull ExtensionManager extensionManager) {
      GeyserLogger logger = GeyserImpl.getInstance().getLogger();

      try {
         if (Files.notExists(this.extensionsDirectory)) {
            Files.createDirectory(this.extensionsDirectory);
         }

         Map<String, Path> extensions = new LinkedHashMap<>();
         Map<String, GeyserExtensionContainer> loadedExtensions = new LinkedHashMap<>();
         Map<String, GeyserExtensionDescription> descriptions = new LinkedHashMap<>();
         Map<String, Path> extensionPaths = new LinkedHashMap<>();
         Path updateDirectory = this.extensionsDirectory.resolve("update");
         if (Files.isDirectory(updateDirectory)) {
            Map<String, List<Path>> extensionFiles = new HashMap<>();
            this.processExtensionsFolder(
               this.extensionsDirectory,
               (pathx, descriptionx) -> extensionFiles.computeIfAbsent(descriptionx.id(), k -> new ArrayList<>()).add(pathx),
               (pathx, exx) -> {
               }
            );
            this.processExtensionsFolder(updateDirectory, (pathx, descriptionx) -> {
               List<Path> oldExtensionFiles = extensionFiles.get(descriptionx.id());
               if (oldExtensionFiles != null) {
                  for (Path oldExtensionFile : oldExtensionFiles) {
                     Files.delete(oldExtensionFile);
                  }
               }

               Files.move(pathx, this.extensionsDirectory.resolve(pathx.getFileName()), StandardCopyOption.REPLACE_EXISTING);
            }, (pathx, exx) -> logger.error(GeyserLocale.getLocaleStringLog("geyser.extensions.update.failed", pathx.getFileName()), exx));
         }

         this.processExtensionsFolder(
            this.extensionsDirectory,
            (pathx, descriptionx) -> {
               String id = descriptionx.id();
               descriptions.put(id, descriptionx);
               extensionPaths.put(id, pathx);
            },
            (pathx, exx) -> logger.error(
                  GeyserLocale.getLocaleStringLog("geyser.extensions.load.failed_with_name", pathx.getFileName(), pathx.toAbsolutePath()), exx
               )
         );
         Map<String, List<String>> loadOrderGraph = new HashMap<>();

         for (String id : descriptions.keySet()) {
            loadOrderGraph.putIfAbsent(id, new ArrayList<>());
         }

         for (GeyserExtensionDescription description : descriptions.values()) {
            for (Entry<String, GeyserExtensionDescription.Dependency> dependency : description.dependencies().entrySet()) {
               String from = null;
               String to = null;
               if (!descriptions.containsKey(dependency.getKey())) {
                  if (dependency.getValue().isRequired()) {
                     logger.error(GeyserLocale.getLocaleStringLog("geyser.extensions.load.failed_dependency_missing", description.id(), dependency.getKey()));
                     descriptions.remove(description.id());
                  }
               } else if (description.humanApiVersion() >= 2 && description.majorApiVersion() >= 9 && description.minorApiVersion() >= 0) {
                  switch (dependency.getValue().getLoad()) {
                     case BEFORE:
                        from = dependency.getKey();
                        to = description.id();
                        break;
                     case AFTER:
                        from = description.id();
                        to = dependency.getKey();
                  }

                  loadOrderGraph.get(from).add(to);
               } else {
                  logger.error(
                     GeyserLocale.getLocaleStringLog("geyser.extensions.load.failed_cannot_use_dependencies", description.id(), description.apiVersion())
                  );
                  descriptions.remove(description.id());
               }
            }
         }

         Set<String> visited = new HashSet<>();
         List<String> visiting = new ArrayList<>();
         List<String> loadOrder = new ArrayList<>();
         AtomicReference<Consumer<String>> sortMethod = new AtomicReference<>();
         sortMethod.set(
            node -> {
               if (visiting.contains(node)) {
                  logger.error(
                     GeyserLocale.getLocaleStringLog("geyser.extensions.load.failed_cyclical_dependencies", node, visiting.get(visiting.indexOf(node) - 1))
                  );
                  visiting.remove(node);
               } else if (!visited.contains(node)) {
                  visiting.add(node);

                  for (String neighbor : loadOrderGraph.get(node)) {
                     sortMethod.get().accept(neighbor);
                  }

                  visiting.remove(node);
                  visited.add(node);
                  loadOrder.add(node);
               }
            }
         );

         for (String ext : descriptions.keySet()) {
            if (!visited.contains(ext)) {
               sortMethod.get().accept(ext);
            }
         }

         Collections.reverse(loadOrder);

         for (String id : loadOrder) {
            Path path = extensionPaths.get(id);
            GeyserExtensionDescription description = descriptions.get(id);
            String name = description.name();
            if (extensions.containsKey(id) || extensionManager.extension(id) != null) {
               logger.warning(GeyserLocale.getLocaleStringLog("geyser.extensions.load.duplicate", name, path.toString()));
               return;
            }

            Compatibility compatibility = GeyserApi.api()
               .geyserApiVersion()
               .supportsRequestedVersion(description.humanApiVersion(), description.majorApiVersion(), description.minorApiVersion());
            if (compatibility != Compatibility.COMPATIBLE) {
               if (compatibility != Compatibility.HUMAN_DIFFER || description.humanApiVersion() != 1) {
                  logger.error(GeyserLocale.getLocaleStringLog("geyser.extensions.load.failed_api_version", name, description.apiVersion()));
                  return;
               }

               logger.warning(
                  "The extension %s requested the Base API version %s, which is deprecated in favor of specifying the Geyser API version. Please update the extension, or contact its developer."
                     .formatted(name, description.apiVersion())
               );
            }

            try {
               GeyserExtensionContainer container = this.loadExtension(path, description);
               extensions.put(id, path);
               loadedExtensions.put(id, container);
            } catch (Throwable var20) {
               logger.error(GeyserLocale.getLocaleStringLog("geyser.extensions.load.failed_with_name", path.getFileName(), path.toAbsolutePath()), var20);
            }
         }

         for (GeyserExtensionContainer container : loadedExtensions.values()) {
            this.extensionContainers.put(container.extension(), container);
            this.register(container.extension(), extensionManager);
         }
      } catch (IOException var21) {
         logger.error("Unable to read extensions.", var21);
      }
   }

   private void processExtensionsFolder(Path directory, ThrowingBiConsumer<Path, GeyserExtensionDescription> accept, BiConsumer<Path, Throwable> reject) throws IOException {
      List<Path> extensionPaths = Files.list(directory).toList();
      Pattern extensionFilter = this.extensionFilter();
      extensionPaths.forEach(path -> {
         if (!Files.isDirectory(path)) {
            if (extensionFilter.matcher(path.getFileName().toString()).matches()) {
               try {
                  GeyserExtensionDescription description = this.extensionDescription(path);
                  accept.acceptThrows(path, description);
               } catch (Throwable var6) {
                  reject.accept(path, var6);
               }
            }
         }
      });
   }

   @Override
   protected boolean isEnabled(@NonNull Extension extension) {
      return this.extensionContainers.get(extension).enabled;
   }

   @Override
   protected void setEnabled(@NonNull Extension extension, boolean enabled) {
      this.extensionContainers.get(extension).enabled = enabled;
   }

   @NonNull
   @Override
   protected Path dataFolder(@NonNull Extension extension) {
      return this.extensionContainers.get(extension).dataFolder();
   }

   @NonNull
   @Override
   protected ExtensionDescription description(@NonNull Extension extension) {
      return this.extensionContainers.get(extension).description();
   }

   @NonNull
   @Override
   protected ExtensionEventBus eventBus(@NonNull Extension extension) {
      return this.extensionContainers.get(extension).eventBus();
   }

   @NonNull
   @Override
   protected ExtensionLogger logger(@NonNull Extension extension) {
      return this.extensionContainers.get(extension).logger();
   }
}
