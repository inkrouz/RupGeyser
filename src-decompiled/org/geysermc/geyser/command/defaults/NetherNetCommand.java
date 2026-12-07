package org.geysermc.geyser.command.defaults;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Map;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.netty.signaling.ProviderClient;
import org.cloudburstmc.netty.signaling.ServerStatus;
import org.cloudburstmc.netty.signaling.admission.NativeAdmissionServerChannel;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.util.TriState;
import org.geysermc.geyser.command.GeyserCommand;
import org.geysermc.geyser.command.GeyserCommandSource;
import org.geysermc.geyser.network.bedrock.nethernet.NetherNetServer;
import org.geysermc.geyser.network.bedrock.nethernet.signaling.provider.WardenClaimAdapter;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.CommandManager;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandContext;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.parser.standard.StringParser;

public class NetherNetCommand extends GeyserCommand {
   private static final String ARGUMENTS = "arguments";
   private final GeyserImpl geyser;

   public NetherNetCommand(GeyserImpl geyser, String name, String description, String permission) {
      super(name, description, permission, TriState.NOT_SET);
      this.geyser = geyser;
   }

   @Override
   public void register(CommandManager<GeyserCommandSource> manager) {
      manager.command(this.baseBuilder(manager).handler(this::execute));
      manager.command(this.baseBuilder(manager).literal("status").optional("arguments", StringParser.greedyStringParser()).handler(this::status));
      manager.command(this.baseBuilder(manager).literal("claim").handler(this::claim));
      manager.command(this.baseBuilder(manager).literal("diagnostics").handler(this::diagnostics));
   }

   @Override
   public void execute(CommandContext<GeyserCommandSource> context) {
      context.sender().sendMessage("Usage: " + this.rootCommand() + " " + this.name() + " <status | claim | diagnostics>");
   }

   private void status(CommandContext<GeyserCommandSource> context) {
      GeyserCommandSource source = context.sender();
      NetherNetServer server = this.server(source);
      if (server != null) {
         String[] args = context.<String>optional("arguments").map(value -> value.trim().split("\\s+")).orElse(new String[0]);

         try {
            if (args.length == 0) {
               source.sendMessage(GeyserImpl.GSON.toJson(server.serverStatus()));
            } else if (args.length == 1 && args[0].equals("automatic")) {
               server.restoreAutomaticServerStatus();
               source.sendMessage("Automatic Geyser status restored.");
            } else if (args.length == 2 && args[0].equals("set") && args[1].length() <= 4096) {
               String json = new String(Base64.getUrlDecoder().decode(args[1]), StandardCharsets.UTF_8);
               server.setServerStatus((ServerStatus)GeyserImpl.GSON.fromJson(json, ServerStatus.class));
               source.sendMessage("Complete provider status queued.");
            } else {
               source.sendMessage("Usage: " + this.rootCommand() + " " + this.name() + " status [automatic | set <base64url JSON snapshot>]");
            }
         } catch (RuntimeException var6) {
            source.sendMessage("Invalid complete server status snapshot.");
         }
      }
   }

   private void claim(CommandContext<GeyserCommandSource> context) {
      GeyserCommandSource source = context.sender();
      NetherNetServer server = this.server(source);
      if (server != null) {
         WardenClaimAdapter claim = server.wardenClaim();
         if (claim == null) {
            source.sendMessage("Provider is not running.");
         } else {
            claim.refresh()
               .whenComplete(
                  (action, failure) -> source.sendMessage(
                        failure == null
                           ? action.map(WardenClaimAdapter.Action::message).orElse("This provider has no available Warden ownership action.")
                           : "Ownership action unavailable: " + NetherNetServer.providerFailure(failure)
                     )
               );
         }
      }
   }

   private void diagnostics(CommandContext<GeyserCommandSource> context) {
      GeyserCommandSource source = context.sender();
      NetherNetServer server = this.server(source);
      if (server != null) {
         ProviderClient client = server.providerClient();
         if (client == null) {
            source.sendMessage("Provider is not running.");
         } else {
            if (server.providerChannel() instanceof NativeAdmissionServerChannel nativeChannel && nativeChannel.isActive()) {
               source.sendMessage(
                  GeyserImpl.GSON
                     .toJson(
                        Map.of(
                           "nativeCreationAttempts",
                           nativeChannel.creationAttempts(),
                           "admission",
                           nativeChannel.admissionStats(),
                           "native",
                           nativeChannel.nativeStats(),
                           "bind",
                           nativeChannel.localAddress().toString()
                        )
                     )
               );
            }

            source.sendMessage(GeyserImpl.GSON.toJson(Map.of("droppedGameOutcomeEvents", server.gameOutcomes().droppedEvents())));
            client.readiness()
               .whenComplete((ready, failure) -> source.sendMessage(failure == null ? ready.toString() : NetherNetServer.providerFailure(failure)));
         }
      }
   }

   @Nullable
   private NetherNetServer server(GeyserCommandSource source) {
      if (!source.isConsole()) {
         source.sendMessage("This operation requires the server console.");
         return null;
      } else {
         NetherNetServer server = this.geyser.getNetherNetServer();
         if (server == null) {
            source.sendMessage("NetherNet is not running.");
         }

         return server;
      }
   }
}
