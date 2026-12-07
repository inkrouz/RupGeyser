package org.geysermc.geyser.util;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.ConnectException;
import java.net.HttpURLConnection;
import java.net.MalformedURLException;
import java.net.SocketTimeoutException;
import java.net.URL;
import java.net.URLEncoder;
import java.net.UnknownHostException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Stream;
import java.util.zip.ZipFile;
import javax.naming.directory.Attribute;
import javax.naming.directory.InitialDirContext;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.GeyserLogger;

public class WebUtils {
   private static final Path REMOTE_PACK_CACHE = GeyserImpl.getInstance().getBootstrap().getConfigFolder().resolve("cache").resolve("remote_packs");

   public static String getBody(String reqURL) throws IOException {
      try {
         URL url = new URL(reqURL);
         HttpURLConnection con = (HttpURLConnection)url.openConnection();
         con.setRequestMethod("GET");
         con.setRequestProperty("User-Agent", getUserAgent());
         con.setConnectTimeout(10000);
         con.setReadTimeout(10000);
         checkResponseCode(con);
         return connectionToString(con);
      } catch (UnknownHostException var3) {
         throw new IllegalStateException("Unable to resolve requested url (%s)! Are you offline?".formatted(reqURL), var3);
      }
   }

   public static JsonObject getJson(String reqURL) throws IOException {
      HttpURLConnection con = (HttpURLConnection)new URL(reqURL).openConnection();
      con.setRequestProperty("User-Agent", getUserAgent());
      con.setConnectTimeout(10000);
      con.setReadTimeout(10000);
      checkResponseCode(con);

      JsonObject var4;
      try (InputStreamReader isr = new InputStreamReader(con.getInputStream())) {
         JsonReader reader = GeyserImpl.GSON.newJsonReader(isr);

         try {
            var4 = new JsonParser().parse(reader).getAsJsonObject();
         } catch (Throwable var8) {
            if (reader != null) {
               try {
                  reader.close();
               } catch (Throwable var7) {
                  var8.addSuppressed(var7);
               }
            }

            throw var8;
         }

         if (reader != null) {
            reader.close();
         }
      }

      return var4;
   }

   public static void downloadFile(String reqURL, String fileLocation) {
      downloadFile(reqURL, Paths.get(fileLocation));
   }

   public static void downloadFile(String reqURL, Path path) {
      try {
         HttpURLConnection con = (HttpURLConnection)new URL(reqURL).openConnection();
         con.setRequestProperty("User-Agent", getUserAgent());
         checkResponseCode(con);
         InputStream in = con.getInputStream();
         Files.copy(in, path, StandardCopyOption.REPLACE_EXISTING);
      } catch (Exception var4) {
         throw new RuntimeException("Unable to download and save file: " + path.toAbsolutePath() + " (" + reqURL + ")", var4);
      }
   }

   @NonNull
   public static Path downloadRemotePack(String url, boolean force) throws IOException {
      GeyserLogger logger = GeyserImpl.getInstance().getLogger();

      try {
         HttpURLConnection con = (HttpURLConnection)new URL(url).openConnection();
         con.setConnectTimeout(10000);
         con.setReadTimeout(10000);
         con.setRequestProperty("User-Agent", "Geyser-" + GeyserImpl.getInstance().platformType().platformName() + "/2.11.3-SNAPSHOT (git-master-916f0fb)");
         con.setInstanceFollowRedirects(true);
         int responseCode = con.getResponseCode();
         if (responseCode >= 400) {
            throw new IllegalStateException(String.format("Invalid response code from remote pack at URL: %s (code: %d)", url, responseCode));
         } else {
            int size = con.getContentLength();
            String type = con.getContentType();
            if (size <= 0) {
               throw new IllegalArgumentException(String.format("Invalid content length received from remote pack at URL: %s (size: %d)", url, size));
            } else if (type != null && type.equals("application/zip")) {
               Files.createDirectories(REMOTE_PACK_CACHE);
               Path packMetadata = REMOTE_PACK_CACHE.resolve(url.hashCode() + ".metadata");
               if (Files.exists(packMetadata) && !force) {
                  try {
                     List<String> metadata = Files.readAllLines(packMetadata, StandardCharsets.UTF_8);
                     int cachedSize = Integer.parseInt(metadata.get(0));
                     String cachedEtag = metadata.get(1);
                     long cachedLastModified = Long.parseLong(metadata.get(2));
                     Path downloadLocation = REMOTE_PACK_CACHE.resolve(metadata.get(3));
                     if (cachedSize == size
                        && cachedEtag.equals(con.getHeaderField("ETag"))
                        && cachedLastModified == con.getLastModified()
                        && downloadLocation.toFile().exists()) {
                        logger.debug("Using cached pack (%s) for %s.".formatted(downloadLocation.getFileName(), url));
                        downloadLocation.toFile().setLastModified(System.currentTimeMillis());
                        packMetadata.toFile().setLastModified(System.currentTimeMillis());
                        return downloadLocation;
                     }

                     logger.debug("Deleting cached pack/metadata (%s) as it appears to have changed!".formatted(url));
                     Files.deleteIfExists(packMetadata);
                     Files.deleteIfExists(downloadLocation);
                  } catch (IOException var27) {
                     GeyserImpl.getInstance().getLogger().error("Failed to read cached pack metadata! " + var27);
                     packMetadata.toFile().deleteOnExit();
                  }
               }

               Path downloadLocation = REMOTE_PACK_CACHE.resolve(url.hashCode() + "_" + System.currentTimeMillis() + ".zip");
               Files.copy(con.getInputStream(), downloadLocation, StandardCopyOption.REPLACE_EXISTING);
               long downloadSize = Files.size(downloadLocation);
               if (downloadSize != (long)size) {
                  Files.delete(downloadLocation);
                  throw new IllegalStateException(
                     "Size mismatch with resource pack at url: %s. Downloaded pack has %s bytes, expected %s bytes!".formatted(url, downloadSize, size)
                  );
               } else {
                  try {
                     boolean shouldDeleteEnclosing = false;
                     Path originalZip = downloadLocation;

                     try (ZipFile zip = new ZipFile(downloadLocation.toFile())) {
                        if (zip.stream().allMatch(name -> name.getName().endsWith(".zip"))) {
                           downloadLocation = REMOTE_PACK_CACHE.resolve(url.hashCode() + "_" + System.currentTimeMillis() + "_unzipped.zip");
                           Files.copy(zip.getInputStream(zip.entries().nextElement()), downloadLocation, StandardCopyOption.REPLACE_EXISTING);
                           shouldDeleteEnclosing = true;
                        }
                     } finally {
                        if (shouldDeleteEnclosing) {
                           Files.delete(originalZip);
                        }
                     }
                  } catch (IOException var30) {
                     throw new IllegalArgumentException("Encountered exception while reading downloaded resource pack at url: %s".formatted(url), var30);
                  }

                  try {
                     Files.write(
                        packMetadata,
                        Arrays.asList(
                           String.valueOf(size), con.getHeaderField("ETag"), String.valueOf(con.getLastModified()), downloadLocation.getFileName().toString()
                        ),
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING
                     );
                     packMetadata.toFile().setLastModified(System.currentTimeMillis());
                  } catch (IOException var26) {
                     Files.delete(packMetadata);
                     Files.delete(downloadLocation);
                     throw new IllegalStateException("Failed to write cached pack metadata: " + var26.getMessage());
                  }

                  downloadLocation.toFile().setLastModified(System.currentTimeMillis());
                  logger.debug("Successfully downloaded remote pack! URL: %s (to: %s )".formatted(url, downloadLocation));
                  return downloadLocation;
               }
            } else {
               throw new IllegalArgumentException(
                  String.format(
                     "Url %s tries to provide a resource pack using the %s content type, which is not supported by Bedrock edition! Bedrock Edition only supports the application/zip content type.",
                     url,
                     type
                  )
               );
            }
         }
      } catch (MalformedURLException var31) {
         throw new IllegalArgumentException("Unable to download resource pack from malformed URL %s".formatted(url));
      } catch (ConnectException | SocketTimeoutException var32) {
         logger.debug(var32);
         throw new IllegalArgumentException("Unable to download pack from url %s due to network error ( %s )".formatted(url, var32.toString()));
      }
   }

   public static String post(String reqURL, String postContent) throws IOException {
      URL url = new URL(reqURL);
      HttpURLConnection con = (HttpURLConnection)url.openConnection();
      con.setRequestMethod("POST");
      con.setRequestProperty("Content-Type", "text/plain");
      con.setRequestProperty("User-Agent", getUserAgent());
      con.setDoOutput(true);
      OutputStream out = con.getOutputStream();
      out.write(postContent.getBytes(StandardCharsets.UTF_8));
      out.close();
      return connectionToString(con);
   }

   private static String connectionToString(HttpURLConnection con) throws IOException {
      checkResponseCode(con);
      return inputStreamToString(con.getInputStream(), con::disconnect);
   }

   private static void checkResponseCode(HttpURLConnection con) throws IOException {
      con.getResponseCode();
      InputStream errorStream = con.getErrorStream();
      if (errorStream != null) {
         throw new IOException(inputStreamToString(errorStream, null));
      }
   }

   private static String inputStreamToString(InputStream stream, @Nullable Runnable onFinish) throws IOException {
      StringBuilder content = new StringBuilder();

      try (BufferedReader in = new BufferedReader(new InputStreamReader(stream))) {
         String inputLine;
         while ((inputLine = in.readLine()) != null) {
            content.append(inputLine);
            content.append("\n");
         }

         if (onFinish != null) {
            onFinish.run();
         }
      }

      return content.toString();
   }

   public static String postForm(String reqURL, Map<String, String> fields) throws IOException {
      URL url = new URL(reqURL);
      HttpURLConnection con = (HttpURLConnection)url.openConnection();
      con.setRequestMethod("POST");
      con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
      con.setRequestProperty("User-Agent", getUserAgent());
      con.setDoOutput(true);

      try (OutputStream out = con.getOutputStream()) {
         for (Entry<String, String> field : fields.entrySet()) {
            out.write((field.getKey() + "=" + URLEncoder.encode(field.getValue(), StandardCharsets.UTF_8) + "&").getBytes(StandardCharsets.UTF_8));
         }
      }

      return connectionToString(con);
   }

   @Nullable
   public static String[] findSrvRecord(GeyserImpl geyser, String remoteAddress) {
      try {
         InitialDirContext ctx = new InitialDirContext();
         Attribute attr = ctx.getAttributes("dns:///_minecraft._tcp." + remoteAddress, new String[]{"SRV"}).get("SRV");
         if (attr != null && attr.size() > 0) {
            return ((String)attr.get(0)).split(" ");
         }
      } catch (NoClassDefFoundError | Exception var4) {
         if (geyser.config().debugMode()) {
            geyser.getLogger().debug("Exception while trying to find an SRV record for the remote host.");
            var4.printStackTrace();
         }
      }

      return null;
   }

   public static Stream<String> getLineStream(String reqURL) {
      try {
         URL url = new URL(reqURL);
         HttpURLConnection con = (HttpURLConnection)url.openConnection();
         con.setRequestMethod("GET");
         con.setRequestProperty("User-Agent", getUserAgent());
         con.setConnectTimeout(10000);
         con.setReadTimeout(10000);
         return connectionToString(con).lines();
      } catch (Exception var3) {
         GeyserImpl.getInstance().getLogger().error("Error while trying to get a stream from " + reqURL, var3);
         return Stream.empty();
      }
   }

   public static String getUserAgent() {
      return "Geyser-" + GeyserImpl.getInstance().platformType().platformName() + "/2.11.3-SNAPSHOT (git-master-916f0fb)";
   }

   public static String toHttps(String url) {
      return url != null && url.startsWith("http://") ? "https://" + url.substring(7) : url;
   }
}
