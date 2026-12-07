package org.geysermc.geyser.command.standalone;

import java.util.Collections;
import java.util.Set;
import lombok.Generated;
import org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.objectmapping.ConfigSerializable;

@ConfigSerializable
public class PermissionConfiguration {
   private Set<String> defaultPermissions = Collections.emptySet();
   private Set<String> defaultDeniedPermissions = Collections.emptySet();

   @Generated
   public Set<String> getDefaultPermissions() {
      return this.defaultPermissions;
   }

   @Generated
   public Set<String> getDefaultDeniedPermissions() {
      return this.defaultDeniedPermissions;
   }
}
