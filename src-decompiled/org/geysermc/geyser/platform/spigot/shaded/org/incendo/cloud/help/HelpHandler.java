package org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.help;

import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.help.result.HelpQueryResult;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.help.result.IndexCommandResult;

@API(
   status = Status.STABLE
)
public interface HelpHandler<C> {
   @NonNull
   HelpQueryResult<C> query(@NonNull HelpQuery<C> query);

   @NonNull
   default IndexCommandResult<C> queryRootIndex(@NonNull final C sender) {
      return (IndexCommandResult<C>)this.query(HelpQuery.of(sender, ""));
   }
}
