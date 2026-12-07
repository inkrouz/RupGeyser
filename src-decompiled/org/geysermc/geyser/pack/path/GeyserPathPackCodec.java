package org.geysermc.geyser.pack.path;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.pack.PathPackCodec;
import org.geysermc.geyser.api.pack.ResourcePack;
import org.geysermc.geyser.registry.loader.ResourcePackLoader;
import org.geysermc.geyser.util.FileUtils;

public class GeyserPathPackCodec extends PathPackCodec {
   private final Path path;
   private FileTime lastModified;
   private byte[] sha256;
   private long size = -1L;

   @NonNull
   @Override
   public Path path() {
      this.checkLastModified();
      return this.path;
   }

   @NonNull
   @Override
   public byte[] sha256() {
      this.checkLastModified();
      return this.sha256 != null ? this.sha256 : (this.sha256 = FileUtils.calculateSHA256(this.path));
   }

   @Override
   public long size() {
      this.checkLastModified();
      if (this.size != -1L) {
         return this.size;
      } else {
         try {
            return this.size = Files.size(this.path);
         } catch (IOException var2) {
            throw new RuntimeException("Could not get file size of path " + this.path, var2);
         }
      }
   }

   @NonNull
   @Override
   public SeekableByteChannel serialize() throws IOException {
      return FileChannel.open(this.path);
   }

   @NonNull
   @Override
   protected ResourcePack.Builder createBuilder() {
      return ResourcePackLoader.readPack(this.path);
   }

   @NonNull
   @Override
   protected ResourcePack create() {
      return this.createBuilder().build();
   }

   private void checkLastModified() {
      try {
         FileTime lastModified = Files.getLastModifiedTime(this.path);
         if (this.lastModified == null) {
            this.lastModified = lastModified;
         } else {
            if (lastModified.toInstant().isAfter(this.lastModified.toInstant())) {
               GeyserImpl.getInstance()
                  .getLogger()
                  .warning(
                     "Detected a change in the resource pack "
                        + this.path
                        + ". This is likely to cause undefined behavior for new clients joining. It is suggested you restart Geyser."
                  );
               this.lastModified = lastModified;
               this.sha256 = null;
               this.size = -1L;
            }
         }
      } catch (IOException var2) {
         throw new RuntimeException(var2);
      }
   }

   @Generated
   public GeyserPathPackCodec(final Path path) {
      this.path = path;
   }
}
