package org.geysermc.geyser.util;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.function.Function;
import java.util.stream.Stream;
import org.geysermc.geyser.GeyserBootstrap;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.ConfigurationNode;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.yaml.YamlConfigurationLoader;

public final class FileUtils {
   public static <T> T loadConfig(File src, Class<T> valueType) throws IOException {
      YamlConfigurationLoader loader = YamlConfigurationLoader.builder().file(src).build();
      ConfigurationNode node = loader.load();
      return node.get(valueType);
   }

   public static <T> T loadJson(InputStream src, Class<T> valueType) {
      return (T)GeyserImpl.GSON.fromJson(new InputStreamReader(src, StandardCharsets.UTF_8), valueType);
   }

   public static File fileOrCopiedFromResource(File file, String name, Function<String, String> format, GeyserBootstrap bootstrap) throws IOException {
      if (!file.exists()) {
         file.createNewFile();

         try (
            FileOutputStream fos = new FileOutputStream(file);
            InputStream input = bootstrap.getResourceOrThrow(name);
         ) {
            byte[] bytes = new byte[input.available()];
            input.read(bytes);

            for (char c : format.apply(new String(bytes)).toCharArray()) {
               fos.write(c);
            }

            fos.flush();
         }
      }

      return file;
   }

   public static File fileOrCopiedFromResource(File file, String name, GeyserBootstrap bootstrap) throws IOException {
      return fileOrCopiedFromResource(file, name, Function.identity(), bootstrap);
   }

   public static void writeFile(File file, char[] data) throws IOException {
      if (!file.exists()) {
         file.createNewFile();
      }

      try (FileOutputStream fos = new FileOutputStream(file)) {
         for (char c : data) {
            fos.write(c);
         }

         fos.flush();
      }
   }

   public static void writeFile(String name, char[] data) throws IOException {
      writeFile(new File(name), data);
   }

   public static byte[] calculateSHA256(Path path) {
      try {
         return MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(path));
      } catch (Exception var3) {
         throw new RuntimeException("Could not calculate pack hash", var3);
      }
   }

   public static byte[] calculateSHA1(Path path) {
      try {
         return MessageDigest.getInstance("SHA-1").digest(Files.readAllBytes(path));
      } catch (Exception var3) {
         throw new RuntimeException("Could not calculate pack hash", var3);
      }
   }

   public static byte[] readAllBytes(String resource) {
      try {
         byte[] var2;
         try (InputStream stream = GeyserImpl.getInstance().getBootstrap().getResourceOrThrow(resource)) {
            var2 = stream.readAllBytes();
         }

         return var2;
      } catch (IOException var6) {
         throw new RuntimeException("Error while trying to read internal input stream!", var6);
      }
   }

   public static String readToString(String resource) {
      return new String(readAllBytes(resource), StandardCharsets.UTF_8);
   }

   public static Stream<String> readAllLines(Path path) {
      try {
         return new BufferedReader(new InputStreamReader(Files.newInputStream(path))).lines();
      } catch (IOException var2) {
         throw new RuntimeException("Error while trying to read file!", var2);
      }
   }

   private FileUtils() {
   }
}
