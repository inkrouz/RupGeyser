package org.geysermc.geyser.command.defaults;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.util.TriState;
import org.geysermc.geyser.command.GeyserCommand;
import org.geysermc.geyser.command.GeyserCommandSource;
import org.geysermc.geyser.configuration.GeyserConfig;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.CommandManager;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.context.CommandContext;
import org.geysermc.geyser.platform.spigot.shaded.org.incendo.cloud.parser.standard.StringParser;
import org.geysermc.geyser.util.WebUtils;

public class ConnectionTestCommand extends GeyserCommand {
   public static String CONNECTION_TEST_MOTD = null;
   private static final String ADDRESS = "address";
   private final GeyserImpl geyser;
   private final Random random = new Random();

   public ConnectionTestCommand(GeyserImpl geyser, String name, String description, String permission) {
      super(name, description, permission, TriState.NOT_SET);
      this.geyser = geyser;
   }

   @Override
   public void register(CommandManager<GeyserCommandSource> manager) {
      manager.command(this.baseBuilder(manager).required("address", StringParser.greedyStringParser()).handler(this::execute));
   }

   @Override
   public void execute(CommandContext<GeyserCommandSource> context) {
      GeyserCommandSource source = context.sender();
      String[] arguments = context.<String>get("address").trim().split("\\s+");
      if (arguments.length > 2) {
         source.sendMessage("Please specify only an address, optionally followed by a port.");
      } else {
         Integer portArgument = null;
         if (arguments.length == 2) {
            try {
               portArgument = Integer.parseInt(arguments[1]);
            } catch (NumberFormatException var9) {
               source.sendMessage("The port you specified is invalid! Please specify a valid port.");
               return;
            }
         }

         String ipArgument = arguments[0].replace("<", "").replace(">", "");
         if (ipArgument.startsWith("[") && ipArgument.endsWith("]")) {
            ipArgument = ipArgument.substring(1, ipArgument.length() - 1);
         }

         String ip = ipArgument;
         int port = portArgument != null ? portArgument : this.geyser.config().advanced().bedrock().broadcastPort();
         if (ip.equals("ip")) {
            source.sendMessage(ip + " is not a valid IP, and instead a placeholder. Please specify the IP to check.");
         } else if (ip.equals("0.0.0.0")) {
            source.sendMessage("Please specify the IP that you would connect with. 0.0.0.0 in the config tells Geyser to the listen on the server's IPv4.");
         } else if (ip.equals("localhost") || ip.equals("::1") || ip.startsWith("127.") || ip.startsWith("10.") || ip.startsWith("192.168.")) {
            source.sendMessage("This tool checks if connections from other networks are possible, so you cannot check a local IP.");
         } else if (port > 0 && port < 65535) {
            GeyserConfig config = this.geyser.config();
            if (config.advanced().bedrock().broadcastPort() == config.bedrock().port()) {
               if (portArgument != null && portArgument != config.bedrock().port()) {
                  source.sendMessage(
                     "The port you are testing with (" + port + ") is not the same as you set in your Geyser configuration (" + config.bedrock().port() + ")"
                  );
                  source.sendMessage("Re-run the command with the port in the config, or change the `bedrock` `port` in the config.");
                  if (config.bedrock().cloneRemotePort()) {
                     source.sendMessage(
                        "You have `clone-remote-port` enabled. This option ignores the `bedrock` `port` in the config, and uses the Java server port instead."
                     );
                  }
               }
            } else if (config.advanced().bedrock().broadcastPort() != port) {
               source.sendMessage(
                  "The port you are testing with ("
                     + port
                     + ") is not the same as the broadcast port set in your Geyser configuration ("
                     + config.advanced().bedrock().broadcastPort()
                     + "). "
               );
               source.sendMessage("You ONLY need to change the broadcast port if clients connects with a port different from the port Geyser is running on.");
               source.sendMessage("Re-run the command with the port in the config, or change the `bedrock` `broadcast-port` in the config.");
            }

            if (!config.bedrock().address().equals("0.0.0.0")) {
               source.sendMessage(
                  "The address specified in `bedrock` `address` is not \"0.0.0.0\" - this may cause issues unless this is deliberate and intentional."
               );
            }

            if (config.advanced().bedrock().useHaproxyProtocol()) {
               source.sendMessage(
                  "You have the `use-haproxy-protocol` setting enabled. Unless you're deliberately using additional software that REQUIRES this setting, you may not need it enabled."
               );
            }

            CompletableFuture.runAsync(
               () -> {
                  try {
                     String[] record = WebUtils.findSrvRecord(this.geyser, ip);
                     if (record != null && !ip.equals(record[3]) && !record[2].equals(String.valueOf(port))) {
                        source.sendMessage(
                           "Bedrock Edition does not support SRV records. Try connecting to your server using the address "
                              + record[3]
                              + " and the port "
                              + record[2]
                              + ". If that fails, re-run this command with that address and port."
                        );
                        return;
                     }

                     byte[] randomBytes = new byte[2];
                     this.random.nextBytes(randomBytes);
                     StringBuilder randomStr = new StringBuilder();

                     for (byte b : randomBytes) {
                        randomStr.append(Integer.toHexString(b));
                     }

                     String connectionTestMotd = "Geyser Connection Test " + randomStr;
                     CONNECTION_TEST_MOTD = connectionTestMotd;
                     source.sendMessage("Testing server connection to " + ip + " with port: " + port + " now. Please wait...");

                     JsonObject output;
                     try {
                        String hostname = URLEncoder.encode(ip, StandardCharsets.UTF_8);
                        output = WebUtils.getJson("https://checker.geysermc.org/ping?hostname=" + hostname + "&port=" + port);
                     } finally {
                        CONNECTION_TEST_MOTD = null;
                     }

                     if (output.get("success").getAsBoolean()) {
                        JsonObject cache = output.getAsJsonObject("cache");
                        String when;
                        if (cache.get("fromCache").isJsonPrimitive()) {
                           when = cache.get("secondsSince").getAsInt() + " seconds ago";
                        } else {
                           when = "now";
                        }

                        JsonObject ping = output.getAsJsonObject("ping");
                        JsonObject pong = ping.getAsJsonObject("pong");
                        String remoteMotd = pong.get("motd").getAsString();
                        if (!connectionTestMotd.equals(remoteMotd)) {
                           source.sendMessage(
                              "The MOTD did not match when we pinged the server (we got '"
                                 + remoteMotd
                                 + "'). Did you supply the correct IP and port of your server?"
                           );
                           this.sendLinks(source);
                           return;
                        }

                        if (ping.get("tcpFirst").getAsBoolean()) {
                           source.sendMessage(
                              "Your server hardware likely has some sort of firewall preventing people from joining easily. See https://geysermc.link/ovh-firewall for more information."
                           );
                           this.sendLinks(source);
                           return;
                        }

                        source.sendMessage("Your server is likely online and working as of " + when + "!");
                        this.sendLinks(source);
                        return;
                     }

                     source.sendMessage("Your server is likely unreachable from outside the network!");
                     JsonElement message = output.get("message");
                     if (message != null && !message.getAsString().isEmpty()) {
                        source.sendMessage("Got the error message: " + message.getAsString());
                     }

                     this.sendLinks(source);
                  } catch (Exception var17) {
                     source.sendMessage("An error occurred while trying to check your connection! Check the console for more information.");
                     this.geyser.getLogger().error("Error while trying to check your connection!", var17);
                  }
               }
            );
         } else {
            source.sendMessage("The port you specified is invalid! Please specify a valid port.");
         }
      }
   }

   private void sendLinks(GeyserCommandSource sender) {
      sender.sendMessage("If you still face issues, check the setup guide for instructions: https://wiki.geysermc.org/geyser/setup/");
      sender.sendMessage(
         "If that does not work, see https://wiki.geysermc.org/geyser/fixing-unable-to-connect-to-world/, or contact us on Discord: https://discord.gg/geysermc"
      );
   }
}
