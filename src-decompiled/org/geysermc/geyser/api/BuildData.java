package org.geysermc.geyser.api;

import org.geysermc.api.util.ApiVersion;

class BuildData {
   static final String VERSION = "2.11.3";
   static final ApiVersion API_VERSION;

   static {
      String[] parts = "2.11.3".split("\\.");
      if (parts.length != 3) {
         throw new RuntimeException("Invalid api version: 2.11.3");
      } else {
         try {
            int human = Integer.parseInt(parts[0]);
            int major = Integer.parseInt(parts[1]);
            int minor = Integer.parseInt(parts[2]);
            API_VERSION = new ApiVersion(human, major, minor);
         } catch (Exception var4) {
            throw new RuntimeException("Invalid api version: 2.11.3", var4);
         }
      }
   }
}
