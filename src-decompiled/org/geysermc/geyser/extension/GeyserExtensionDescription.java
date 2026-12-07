package org.geysermc.geyser.extension;

import java.io.Reader;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import java.util.regex.Pattern;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.api.extension.ExtensionDescription;
import org.geysermc.geyser.api.extension.exception.InvalidDescriptionException;
import org.geysermc.geyser.platform.spigot.shaded.org.yaml.snakeyaml.LoaderOptions;
import org.geysermc.geyser.platform.spigot.shaded.org.yaml.snakeyaml.Yaml;
import org.geysermc.geyser.platform.spigot.shaded.org.yaml.snakeyaml.constructor.CustomClassLoaderConstructor;
import org.geysermc.geyser.text.GeyserLocale;

public record GeyserExtensionDescription(
   @NonNull String id,
   @NonNull String name,
   @NonNull String main,
   int humanApiVersion,
   int majorApiVersion,
   int minorApiVersion,
   @NonNull String version,
   @NonNull List<String> authors,
   @NonNull Map<String, GeyserExtensionDescription.Dependency> dependencies
) implements ExtensionDescription {
   private static final Yaml YAML = new Yaml(new CustomClassLoaderConstructor(GeyserExtensionDescription.Source.class.getClassLoader(), new LoaderOptions()));
   public static final Pattern ID_PATTERN = Pattern.compile("[a-z][a-z0-9-_]{0,63}");
   public static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z_.-]+$");
   public static final Pattern API_VERSION_PATTERN = Pattern.compile("^\\d+\\.\\d+\\.\\d+$");

   @NonNull
   public static GeyserExtensionDescription fromYaml(Reader reader) throws InvalidDescriptionException {
      GeyserExtensionDescription.Source source;
      try {
         source = YAML.loadAs(reader, GeyserExtensionDescription.Source.class);
      } catch (Exception var13) {
         throw new InvalidDescriptionException(var13);
      }

      String id = require(source::getId, "id");
      if (!ID_PATTERN.matcher(id).matches()) {
         throw new InvalidDescriptionException("Invalid extension id, must match: " + ID_PATTERN.pattern());
      } else {
         String name = require(source::getName, "name");
         if (!NAME_PATTERN.matcher(name).matches()) {
            throw new InvalidDescriptionException("Invalid extension name, must match: " + NAME_PATTERN.pattern());
         } else {
            String version = String.valueOf(source.version);
            String main = require(source::getMain, "main");
            String apiVersion = require(source::getApi, "api");
            if (!API_VERSION_PATTERN.matcher(apiVersion).matches()) {
               throw new InvalidDescriptionException(GeyserLocale.getLocaleStringLog("geyser.extensions.load.failed_api_format", name, apiVersion));
            } else {
               String[] api = apiVersion.split("\\.");
               int humanApi = Integer.parseUnsignedInt(api[0]);
               int majorApi = Integer.parseUnsignedInt(api[1]);
               int minorApi = Integer.parseUnsignedInt(api[2]);
               List<String> authors = new ArrayList<>();
               if (source.author != null) {
                  authors.add(source.author);
               }

               if (source.authors != null) {
                  authors.addAll(source.authors);
               }

               Map<String, GeyserExtensionDescription.Dependency> dependencies = new LinkedHashMap<>();
               if (source.dependencies != null) {
                  dependencies.putAll(source.dependencies);
               }

               return new GeyserExtensionDescription(id, name, main, humanApi, majorApi, minorApi, version, authors, dependencies);
            }
         }
      }
   }

   @NonNull
   private static String require(Supplier<String> supplier, String name) throws InvalidDescriptionException {
      String value = supplier.get();
      if (value == null) {
         throw new InvalidDescriptionException("Extension description is missing string property '" + name + "'");
      } else {
         return value;
      }
   }

   public static class Dependency {
      boolean required = true;
      GeyserExtensionDescription.LoadOrder load = GeyserExtensionDescription.LoadOrder.BEFORE;

      @Generated
      public boolean isRequired() {
         return this.required;
      }

      @Generated
      public GeyserExtensionDescription.LoadOrder getLoad() {
         return this.load;
      }

      @Generated
      public void setRequired(final boolean required) {
         this.required = required;
      }

      @Generated
      public void setLoad(final GeyserExtensionDescription.LoadOrder load) {
         this.load = load;
      }
   }

   public static enum LoadOrder {
      BEFORE,
      AFTER;
   }

   public static class Source {
      String id;
      String name;
      String main;
      String api;
      String version;
      String author;
      List<String> authors;
      Map<String, GeyserExtensionDescription.Dependency> dependencies;

      @Generated
      public String getId() {
         return this.id;
      }

      @Generated
      public String getName() {
         return this.name;
      }

      @Generated
      public String getMain() {
         return this.main;
      }

      @Generated
      public String getApi() {
         return this.api;
      }

      @Generated
      public String getVersion() {
         return this.version;
      }

      @Generated
      public String getAuthor() {
         return this.author;
      }

      @Generated
      public List<String> getAuthors() {
         return this.authors;
      }

      @Generated
      public Map<String, GeyserExtensionDescription.Dependency> getDependencies() {
         return this.dependencies;
      }

      @Generated
      public void setId(final String id) {
         this.id = id;
      }

      @Generated
      public void setName(final String name) {
         this.name = name;
      }

      @Generated
      public void setMain(final String main) {
         this.main = main;
      }

      @Generated
      public void setApi(final String api) {
         this.api = api;
      }

      @Generated
      public void setVersion(final String version) {
         this.version = version;
      }

      @Generated
      public void setAuthor(final String author) {
         this.author = author;
      }

      @Generated
      public void setAuthors(final List<String> authors) {
         this.authors = authors;
      }

      @Generated
      public void setDependencies(final Map<String, GeyserExtensionDescription.Dependency> dependencies) {
         this.dependencies = dependencies;
      }
   }
}
