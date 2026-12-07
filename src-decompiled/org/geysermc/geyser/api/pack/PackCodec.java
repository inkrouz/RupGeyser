package org.geysermc.geyser.api.pack;

import java.io.IOException;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.Path;
import org.geysermc.geyser.api.GeyserApi;

public abstract class PackCodec {
   public abstract byte[] sha256();

   public abstract long size();

   @Deprecated
   public SeekableByteChannel serialize(ResourcePack resourcePack) throws IOException {
      return this.serialize();
   }

   public abstract SeekableByteChannel serialize() throws IOException;

   protected abstract ResourcePack create();

   protected abstract ResourcePack.Builder createBuilder();

   public static PackCodec path(Path path) {
      return GeyserApi.api().provider(PathPackCodec.class, path);
   }

   public static PackCodec url(String url) {
      return GeyserApi.api().provider(UrlPackCodec.class, url);
   }
}
