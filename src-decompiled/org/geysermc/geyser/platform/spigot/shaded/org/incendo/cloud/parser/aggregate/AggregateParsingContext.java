package org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.parser.aggregate;

import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.key.MutableCloudKeyContainer;

@API(
   status = Status.STABLE
)
public interface AggregateParsingContext<C> extends MutableCloudKeyContainer {
   @NonNull
   static <C> AggregateParsingContext<C> argumentContext(@NonNull final AggregateParser<C, ?> parser) {
      return new AggregateParsingContextImpl<>(parser);
   }
}
