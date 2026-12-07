package org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.parser;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandContext;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandInput;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.parser.standard.EitherParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.suggestion.SuggestionProvider;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.suggestion.SuggestionProviderHolder;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.type.Either;

@FunctionalInterface
@API(
   status = Status.STABLE
)
public interface ArgumentParser<C, T> extends SuggestionProviderHolder<C> {
   @NonNull
   ArgumentParseResult<T> parse(@NonNull CommandContext<C> commandContext, @NonNull CommandInput commandInput);

   @API(
      status = Status.STABLE
   )
   @NonNull
   default CompletableFuture<ArgumentParseResult<T>> parseFuture(@NonNull CommandContext<C> commandContext, @NonNull CommandInput commandInput) {
      return CompletableFuture.completedFuture(this.parse(commandContext, commandInput));
   }

   @API(
      status = Status.STABLE
   )
   @NonNull
   default <O> ArgumentParser.FutureArgumentParser<C, O> flatMap(final MappedArgumentParser.Mapper<C, T, O> mapper) {
      return new MappedArgumentParserImpl<>(this, Objects.requireNonNull(mapper, "mapper"));
   }

   @API(
      status = Status.STABLE
   )
   @NonNull
   default <O> ArgumentParser.FutureArgumentParser<C, O> flatMapSuccess(
      @NonNull final BiFunction<CommandContext<C>, T, CompletableFuture<ArgumentParseResult<O>>> mapper
   ) {
      Objects.requireNonNull(mapper, "mapper");
      return this.flatMap((ctx, result) -> result.flatMapSuccessFuture(value -> mapper.apply(ctx, value)));
   }

   @API(
      status = Status.STABLE
   )
   @NonNull
   default <O> ArgumentParser.FutureArgumentParser<C, O> mapSuccess(@NonNull final BiFunction<CommandContext<C>, T, CompletableFuture<O>> mapper) {
      Objects.requireNonNull(mapper, "mapper");
      return this.flatMap((ctx, result) -> result.mapSuccessFuture(value -> mapper.apply(ctx, value)));
   }

   @NonNull
   @Override
   default SuggestionProvider<C> suggestionProvider() {
      return this instanceof SuggestionProvider ? (SuggestionProvider)this : SuggestionProvider.noSuggestions();
   }

   @NonNull
   static <C, U, V> ParserDescriptor<C, Either<U, V>> firstOf(@NonNull final ParserDescriptor<C, U> primary, @NonNull final ParserDescriptor<C, V> fallback) {
      return EitherParser.eitherParser(primary, fallback);
   }

   @FunctionalInterface
   @API(
      status = Status.STABLE
   )
   public interface FutureArgumentParser<C, T> extends ArgumentParser<C, T> {
      @NonNull
      @Override
      default ArgumentParseResult<T> parse(@NonNull CommandContext<C> commandContext, @NonNull CommandInput commandInput) {
         throw new UnsupportedOperationException("parse should not be called on a FutureArgumentParser. Call parseFuture instead.");
      }

      @NonNull
      @Override
      CompletableFuture<ArgumentParseResult<T>> parseFuture(@NonNull CommandContext<C> commandContext, @NonNull CommandInput commandInput);
   }
}
