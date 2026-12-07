package org.geysermc.geyser.command;

import java.lang.reflect.Type;
import java.util.function.BiConsumer;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.GeyserLogger;
import org.geysermc.geyser.platform.spigot.shaded.io.leangen.geantyref.GenericTypeReflector;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.CommandManager;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandContext;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.exception.ArgumentParseException;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.exception.CommandExecutionException;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.exception.InvalidCommandSenderException;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.exception.InvalidSyntaxException;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.exception.NoPermissionException;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.exception.NoSuchCommandException;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.exception.handling.ExceptionController;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.text.MinecraftLocale;

final class ExceptionHandlers {
   static final String PERMISSION_FAIL_LANG_KEY = "geyser.command.permission_fail";
   private final ExceptionController<GeyserCommandSource> controller;

   private ExceptionHandlers(ExceptionController<GeyserCommandSource> controller) {
      this.controller = controller;
   }

   static void register(CommandManager<GeyserCommandSource> manager) {
      new ExceptionHandlers(manager.exceptionController()).register();
   }

   private void register() {
      this.controller.clearHandlers();
      this.registerExceptionHandler(InvalidSyntaxException.class, (ctx, e) -> ctx.sender().sendLocaleString("geyser.command.invalid_syntax", e.correctSyntax()));
      this.registerExceptionHandler(InvalidCommandSenderException.class, (ctx, e) -> {
         Type type = e.requiredSenderTypes().iterator().next();
         String typeString = GenericTypeReflector.getTypeName(type);
         ctx.sender().sendLocaleString("geyser.command.invalid_sender", e.commandSender().getClass().getSimpleName(), typeString);
      });
      this.registerExceptionHandler(NoPermissionException.class, ExceptionHandlers::handleNoPermission);
      this.registerExceptionHandler(NoSuchCommandException.class, (ctx, e) -> {
         if (CommandRegistry.STANDALONE_COMMAND_MANAGER && ctx.sender() instanceof GeyserSession session) {
            session.sendCommandPacket(ctx.rawInput().input());
         } else {
            ctx.sender().sendLocaleString("geyser.command.not_found");
         }
      });
      this.registerExceptionHandler(
         ArgumentParseException.class, (ctx, e) -> ctx.sender().sendLocaleString("geyser.command.invalid_argument", e.getCause().getMessage())
      );
      this.registerExceptionHandler(CommandExecutionException.class, (ctx, e) -> handleUnexpectedThrowable(ctx.sender(), e.getCause()));
      this.registerExceptionHandler(Throwable.class, (ctx, e) -> handleUnexpectedThrowable(ctx.sender(), e.getCause()));
   }

   private <E extends Throwable> void registerExceptionHandler(Class<E> type, BiConsumer<CommandContext<GeyserCommandSource>, E> handler) {
      this.controller.registerHandler(type, context -> handler.accept(context.context(), (E)context.exception()));
   }

   private static void handleNoPermission(CommandContext<GeyserCommandSource> context, NoPermissionException exception) {
      GeyserCommandSource source = context.sender();
      if (CommandRegistry.STANDALONE_COMMAND_MANAGER && source instanceof GeyserSession session) {
         session.sendCommandPacket(context.rawInput().input());
      } else {
         if (exception.permissionResult() instanceof GeyserPermission.Result result) {
            if (result.meta() == GeyserPermission.Result.Meta.NOT_BEDROCK) {
               source.sendMessage("§c" + GeyserLocale.getPlayerLocaleString("geyser.command.bedrock_only", source.locale()));
               return;
            }

            if (result.meta() == GeyserPermission.Result.Meta.NOT_PLAYER) {
               source.sendMessage("§c" + GeyserLocale.getPlayerLocaleString("geyser.command.player_only", source.locale()));
               return;
            }
         } else {
            GeyserLogger logger = GeyserImpl.getInstance().getLogger();
            if (logger.isDebug()) {
               logger.debug(
                  "Expected a GeyserPermission.Result for %s but instead got %s from %s"
                     .formatted(exception.currentChain(), exception.permissionResult(), exception.missingPermission())
               );
            }
         }

         source.sendLocaleString("geyser.command.permission_fail");
      }
   }

   private static void handleUnexpectedThrowable(GeyserCommandSource source, Throwable throwable) {
      source.sendMessage(MinecraftLocale.getLocaleString("command.failed", source.locale()));
      GeyserImpl.getInstance().getLogger().error("Exception while executing command handler", throwable);
   }
}
