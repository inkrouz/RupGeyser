package org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.meta;

import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.key.CloudKeyContainer;

@API(
   status = Status.STABLE
)
public abstract class CommandMeta implements CloudKeyContainer {
   @NonNull
   public static CommandMetaBuilder builder() {
      return new CommandMetaBuilder();
   }

   @API(
      status = Status.STABLE
   )
   @NonNull
   public static CommandMeta empty() {
      return builder().build();
   }

   @NonNull
   @Override
   public final String toString() {
      return "";
   }
}
