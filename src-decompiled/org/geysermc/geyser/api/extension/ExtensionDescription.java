package org.geysermc.geyser.api.extension;

import java.util.List;

public interface ExtensionDescription {
   String id();

   String name();

   String main();

   int humanApiVersion();

   int majorApiVersion();

   int minorApiVersion();

   @Deprecated(
      forRemoval = true
   )
   default int patchApiVersion() {
      return this.minorApiVersion();
   }

   default String apiVersion() {
      return this.humanApiVersion() + "." + this.majorApiVersion() + "." + this.minorApiVersion();
   }

   String version();

   List<String> authors();
}
