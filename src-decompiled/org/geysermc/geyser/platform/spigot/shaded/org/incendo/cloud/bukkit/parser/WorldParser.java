package org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.parser;

import java.util.stream.Collectors;
import org.apiguardian.api.API;
import org.apiguardian.api.API.Status;
import org.bukkit.Bukkit;
import org.bukkit.World;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.bukkit.BukkitCaptionKeys;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.caption.CaptionVariable;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.component.CommandComponent;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandContext;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandInput;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.exception.parsing.ParserException;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.parser.ArgumentParseResult;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.parser.ArgumentParser;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.parser.ParserDescriptor;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.suggestion.BlockingSuggestionProvider;

public final class WorldParser<C> implements ArgumentParser<C, World>, BlockingSuggestionProvider.Strings<C> {
   @API(
      status = Status.STABLE,
      since = "2.0.0"
   )
   @NonNull
   public static <C> ParserDescriptor<C, World> worldParser() {
      return ParserDescriptor.of(new WorldParser<>(), World.class);
   }

   @API(
      status = Status.STABLE,
      since = "2.0.0"
   )
   @NonNull
   public static <C> CommandComponent.Builder<C, World> worldComponent() {
      return CommandComponent.<C, World>builder().parser(worldParser());
   }

   @NonNull
   @Override
   public ArgumentParseResult<World> parse(@NonNull final CommandContext<C> commandContext, @NonNull final CommandInput commandInput) {
      String input = commandInput.readString();
      World world = Bukkit.getWorld(input);
      return world == null ? ArgumentParseResult.failure(new WorldParser.WorldParseException(input, commandContext)) : ArgumentParseResult.success(world);
   }

   @NonNull
   @Override
   public Iterable<String> stringSuggestions(@NonNull final CommandContext<C> commandContext, @NonNull final CommandInput input) {
      return Bukkit.getWorlds().stream().<String>map(World::getName).collect(Collectors.toList());
   }

   public static final class WorldParseException extends ParserException {
      private final String input;

      public WorldParseException(@NonNull final String input, @NonNull final CommandContext<?> context) {
         super(WorldParser.class, context, BukkitCaptionKeys.ARGUMENT_PARSE_FAILURE_WORLD, CaptionVariable.of("input", input));
         this.input = input;
      }

      @NonNull
      public String input() {
         return this.input;
      }
   }
}
