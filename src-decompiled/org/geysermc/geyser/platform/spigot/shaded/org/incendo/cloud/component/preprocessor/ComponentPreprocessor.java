package org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.component.preprocessor;

import java.util.function.BiFunction;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandContext;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandInput;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.parser.ArgumentParseResult;

@API(
   status = Status.STABLE
)
@FunctionalInterface
public interface ComponentPreprocessor<C> {
   @NonNull
   static <C> ComponentPreprocessor<C> wrap(@NonNull final BiFunction<CommandContext<C>, CommandInput, ArgumentParseResult<Boolean>> function) {
      return function::apply;
   }

   @NonNull
   ArgumentParseResult<Boolean> preprocess(@NonNull CommandContext<C> context, @NonNull CommandInput commandInput);
}
