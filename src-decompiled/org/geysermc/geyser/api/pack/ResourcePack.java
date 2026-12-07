package org.geysermc.geyser.api.pack;

import java.util.UUID;
import org.checkerframework.common.returnsreceiver.qual.This;

public interface ResourcePack {
   PackCodec codec();

   ResourcePackManifest manifest();

   String contentKey();

   default UUID uuid() {
      return this.manifest().header().uuid();
   }

   static ResourcePack create(PackCodec codec) {
      return codec.create();
   }

   static ResourcePack.Builder builder(PackCodec codec) {
      return codec.createBuilder();
   }

   public interface Builder {
      ResourcePackManifest manifest();

      PackCodec codec();

      String contentKey();

      @This
      ResourcePack.Builder contentKey(String contentKey);

      ResourcePack build();
   }
}
