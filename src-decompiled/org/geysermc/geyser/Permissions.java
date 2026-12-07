package org.geysermc.geyser;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import org.geysermc.geyser.api.event.lifecycle.GeyserRegisterPermissionsEvent;
import org.geysermc.geyser.api.util.TriState;

public final class Permissions {
   private static final Map<String, TriState> PERMISSIONS = new HashMap<>();
   public static final String CHECK_UPDATE = register("geyser.update");
   public static final String SERVER_SETTINGS = register("geyser.settings.server");

   private Permissions() {
   }

   private static String register(String permission) {
      return register(permission, TriState.NOT_SET);
   }

   private static String register(String permission, TriState permissionDefault) {
      PERMISSIONS.put(permission, permissionDefault);
      return permission;
   }

   public static void register(GeyserRegisterPermissionsEvent event) {
      for (Entry<String, TriState> permission : PERMISSIONS.entrySet()) {
         event.register(permission.getKey(), permission.getValue());
      }
   }
}
