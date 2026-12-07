package org.geysermc.geyser.api.util;

import org.geysermc.geyser.api.GeyserApi;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

@NonExtendable
public interface Identifier {
   String DEFAULT_NAMESPACE = "minecraft";

   static Identifier of(String namespace, String path) {
      return GeyserApi.api().provider(Identifier.class, namespace, path);
   }

   static Identifier of(String identifier) {
      String[] split = identifier.split(":");
      String namespace;
      String path;
      if (split.length == 1) {
         namespace = "minecraft";
         path = split[0];
      } else {
         if (split.length != 2) {
            throw new IllegalArgumentException("':' in identifier path: " + identifier);
         }

         namespace = split[0];
         path = split[1];
      }

      return of(namespace, path);
   }

   String namespace();

   String path();

   default boolean vanilla() {
      return this.namespace().equals("minecraft");
   }
}
