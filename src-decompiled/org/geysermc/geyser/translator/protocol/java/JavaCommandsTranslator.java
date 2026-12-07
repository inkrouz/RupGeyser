package org.geysermc.geyser.translator.protocol.java;

import com.google.common.base.Suppliers;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Supplier;
import lombok.Generated;
import org.checkerframework.checker.nullness.qual.MonotonicNonNull;
import org.cloudburstmc.protocol.bedrock.data.command.CommandData;
import org.cloudburstmc.protocol.bedrock.data.command.CommandEnumConstraint;
import org.cloudburstmc.protocol.bedrock.data.command.CommandEnumData;
import org.cloudburstmc.protocol.bedrock.data.command.CommandOverloadData;
import org.cloudburstmc.protocol.bedrock.data.command.CommandParam;
import org.cloudburstmc.protocol.bedrock.data.command.CommandParamData;
import org.cloudburstmc.protocol.bedrock.data.command.CommandPermission;
import org.cloudburstmc.protocol.bedrock.data.command.CommandData.Flag;
import org.cloudburstmc.protocol.bedrock.packet.AvailableCommandsPacket;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.event.java.ServerDefineCommandsEvent;
import org.geysermc.geyser.api.util.PlatformType;
import org.geysermc.geyser.command.CommandRegistry;
import org.geysermc.geyser.command.SubcommandProvider;
import org.geysermc.geyser.event.GeyserEventBus;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.Hash;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntSet;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.NamedTextColor;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.util.EntityUtils;
import org.geysermc.mcprotocollib.protocol.data.game.command.CommandNode;
import org.geysermc.mcprotocollib.protocol.data.game.command.CommandParser;
import org.geysermc.mcprotocollib.protocol.data.game.command.properties.ResourceProperties;
import org.geysermc.mcprotocollib.protocol.data.game.entity.attribute.AttributeType.Builtin;
import org.geysermc.mcprotocollib.protocol.packet.ingame.clientbound.ClientboundCommandsPacket;

@Translator(
   packet = ClientboundCommandsPacket.class
)
public class JavaCommandsTranslator extends PacketTranslator<ClientboundCommandsPacket> {
   private static final Supplier<String[]> ALL_BLOCK_NAMES = Suppliers.memoize(
      () -> BlockRegistries.JAVA_BLOCKS.get().stream().map(block -> block.javaIdentifier().toString()).toArray(String[]::new)
   );
   private static final String[] ALL_EFFECT_IDENTIFIERS = EntityUtils.getAllEffectIdentifiers();
   private static final String[] ATTRIBUTES = Builtin.BUILTIN.values().stream().map(type -> type.getIdentifier().asString()).toList().toArray(new String[0]);
   private static final String[] ENUM_BOOLEAN = new String[]{"true", "false"};
   private static final String[] VALID_COLORS = NamedTextColor.NAMES.keys().toArray(new String[0]);
   private static final String[] VALID_SCOREBOARD_SLOTS;
   private static final Hash.Strategy<JavaCommandsTranslator.BedrockCommandInfo> PARAM_STRATEGY = new Hash.Strategy<JavaCommandsTranslator.BedrockCommandInfo>() {
      public int hashCode(JavaCommandsTranslator.BedrockCommandInfo o) {
         int paramHash = Arrays.deepHashCode(o.paramData());
         if ("help".equals(o.name())) {
            paramHash = 31 * paramHash + 1;
         }

         return 31 * paramHash + o.description().hashCode();
      }

      public boolean equals(JavaCommandsTranslator.BedrockCommandInfo a, JavaCommandsTranslator.BedrockCommandInfo b) {
         if (a == b) {
            return true;
         } else if (a != null && b != null) {
            if ("help".equals(a.name()) && !"help".equals(b.name())) {
               return false;
            } else if (!a.description().equals(b.description())) {
               return false;
            } else if (a.paramData().length != b.paramData().length) {
               return false;
            } else {
               for (int i = 0; i < a.paramData().length; i++) {
                  CommandParamData[] a1 = a.paramData()[i].getOverloads();
                  CommandParamData[] b1 = b.paramData()[i].getOverloads();
                  if (a1.length != b1.length) {
                     return false;
                  }

                  for (int j = 0; j < a1.length; j++) {
                     if (!a1[j].equals(b1[j])) {
                        return false;
                     }
                  }
               }

               return true;
            }
         } else {
            return false;
         }
      }
   };

   public void translate(GeyserSession session, ClientboundCommandsPacket packet) {
      session.setLastCommandsPacket(packet);
      this.sendCommands(session, packet);
      SubcommandProvider provider = session.getGeyser().getBootstrap().getSubcommandProvider();
      if (provider != null && session.getGeyser().config().gameplay().commandSuggestions() && session.getGeyser().config().gameplay().subcommandSuggestions()) {
         provider.refresh(session, () -> session.ensureInEventLoop(() -> {
               if (!session.isClosed() && session.getLastCommandsPacket() == packet) {
                  this.sendCommands(session, packet);
               }
            }));
      }
   }

   private void sendCommands(GeyserSession session, ClientboundCommandsPacket packet) {
      if (!session.getGeyser().config().gameplay().commandSuggestions()) {
         session.getGeyser().getLogger().debug("Not sending translated command suggestions as they are disabled.");
         AvailableCommandsPacket emptyPacket = new AvailableCommandsPacket();
         emptyPacket.getCommands().add(this.createFakeHelpCommand());
         session.sendUpstreamPacket(emptyPacket);
      } else {
         CommandRegistry registry = session.getGeyser().commandRegistry();
         CommandNode[] nodes = packet.getNodes();
         List<CommandData> commandData = new ArrayList<>();
         IntSet commandNodes = new IntOpenHashSet();
         Set<String> knownAliases = new HashSet<>();
         Map<JavaCommandsTranslator.BedrockCommandInfo, Set<String>> commands = new Object2ObjectOpenCustomHashMap<>(PARAM_STRATEGY);
         Int2ObjectMap<List<CommandNode>> commandArgs = new Int2ObjectOpenHashMap<>();
         CommandNode rootNode = nodes[packet.getFirstNodeIndex()];
         List<String> knownCommands = new ArrayList<>();
         List<String> restrictedCommands = new ArrayList<>();

         for (int nodeIndex : rootNode.getChildIndices()) {
            CommandNode node = nodes[nodeIndex];
            if (commandNodes.add(nodeIndex) && knownAliases.add(node.getName().toLowerCase(Locale.ROOT))) {
               if (node.getChildIndices().length >= 1) {
                  for (int childIndex : node.getChildIndices()) {
                     commandArgs.computeIfAbsent(nodeIndex, $ -> new ArrayList<>()).add(nodes[childIndex]);
                  }
               }

               CommandOverloadData[] params = getParams(session, nodes[nodeIndex], nodes);
               params = addPluginSubcommands(session, nodes, nodes[nodeIndex], node.getName().toLowerCase(Locale.ROOT), params);
               String name = node.getName().toLowerCase(Locale.ROOT);
               String description = registry.description(name, session.locale());
               JavaCommandsTranslator.BedrockCommandInfo info = new JavaCommandsTranslator.BedrockCommandInfo(name, description, params);
               commands.computeIfAbsent(info, $ -> new HashSet<>()).add(name);
               knownCommands.add(name);
               if (node.isAllowsRestricted()) {
                  restrictedCommands.add(name);
               }
            }
         }

         session.setKnownCommands(knownCommands);
         session.setRestrictedCommands(restrictedCommands);
         GeyserEventBus eventBus = session.getGeyser().eventBus();
         ServerDefineCommandsEvent event = new ServerDefineCommandsEvent(session, commands.keySet());
         eventBus.fire(event);
         if (!event.isCancelled()) {
            org.geysermc.geyser.api.event.downstream.ServerDefineCommandsEvent oldEvent = new org.geysermc.geyser.api.event.downstream.ServerDefineCommandsEvent(
               session, commands.keySet()
            );
            eventBus.fire(oldEvent);
            if (!oldEvent.isCancelled()) {
               Set<Flag> flags = Set.of(Flag.NOT_CHEAT);
               boolean helpAdded = false;

               for (Entry<JavaCommandsTranslator.BedrockCommandInfo, Set<String>> entry : commands.entrySet()) {
                  String commandName = entry.getValue().iterator().next();
                  LinkedHashMap<String, Set<CommandEnumConstraint>> values = new LinkedHashMap<>();

                  for (String s : entry.getValue()) {
                     values.put(s, EnumSet.of(CommandEnumConstraint.ALLOW_ALIASES));
                  }

                  CommandEnumData aliases = new CommandEnumData(commandName + "Aliases", values, false);
                  String description = entry.getKey().description();
                  int lineBreak = description.indexOf(10);
                  if (lineBreak >= 0) {
                     description = description.substring(0, lineBreak);
                  }

                  if (description.length() > 950) {
                     description = description.substring(0, 947) + "...";
                  }

                  CommandData data = new CommandData(
                     commandName, description, flags, CommandPermission.ANY, aliases, Collections.emptyList(), entry.getKey().paramData()
                  );
                  commandData.add(data);
                  if (commandName.equals("help")) {
                     helpAdded = true;
                  }
               }

               if (!helpAdded) {
                  commandData.add(this.createFakeHelpCommand());
               }

               if (session.getGeyser().platformType() == PlatformType.STANDALONE) {
                  session.getGeyser().commandRegistry().export(session, commandData, knownAliases);
               }

               AvailableCommandsPacket availableCommandsPacket = new AvailableCommandsPacket();
               availableCommandsPacket.getCommands().addAll(commandData);
               session.getGeyser().getLogger().debug("Sending command packet of " + commandData.size() + " commands");
               session.sendUpstreamPacket(availableCommandsPacket);
            }
         }
      }
   }

   private static CommandOverloadData[] getParams(GeyserSession session, CommandNode commandNode, CommandNode[] allNodes) {
      if (commandNode.getRedirectIndex().isPresent()) {
         int redirectIndex = commandNode.getRedirectIndex().getAsInt();
         GeyserImpl.getInstance().getLogger().debug("Redirecting command " + commandNode.getName() + " to " + allNodes[redirectIndex].getName());
         commandNode = allNodes[redirectIndex];
      }

      if (commandNode.getChildIndices().length >= 1) {
         JavaCommandsTranslator.ParamInfo rootParam = new JavaCommandsTranslator.ParamInfo(commandNode, null);
         rootParam.buildChildren(new JavaCommandsTranslator.CommandBuilderContext(session), allNodes);
         List<CommandOverloadData> treeData = rootParam.getTree();
         return treeData.toArray(new CommandOverloadData[0]);
      } else {
         return new CommandOverloadData[0];
      }
   }

   private static CommandOverloadData[] addPluginSubcommands(
      GeyserSession session, CommandNode[] nodes, CommandNode node, String name, CommandOverloadData[] params
   ) {
      SubcommandProvider provider = session.getGeyser().getBootstrap().getSubcommandProvider();
      if (provider != null && session.getGeyser().config().gameplay().subcommandSuggestions()) {
         CommandNode target = node.getRedirectIndex().isPresent() ? nodes[node.getRedirectIndex().getAsInt()] : node;

         for (int childIndex : target.getChildIndices()) {
            if (nodes[childIndex].getParser() == null) {
               return params;
            }
         }

         List<String> subcommands = provider.getCached(session, name);
         if (subcommands.isEmpty()) {
            return params;
         } else {
            LinkedHashMap<String, Set<CommandEnumConstraint>> values = new LinkedHashMap<>();

            for (String subcommand : subcommands) {
               values.put(subcommand, Set.of());
            }

            CommandParamData subcommandParam = new CommandParamData();
            subcommandParam.setName("подкоманда");
            subcommandParam.setOptional(true);
            subcommandParam.setEnumData(new CommandEnumData("geyser_sub_" + name, values, false));
            CommandParamData restParam = new CommandParamData();
            restParam.setName("аргументы");
            restParam.setOptional(true);
            restParam.setType(CommandParam.MESSAGE);
            CommandOverloadData[] result = Arrays.copyOf(params, params.length + 1);
            result[params.length] = new CommandOverloadData(false, new CommandParamData[]{subcommandParam, restParam});
            return result;
         }
      } else {
         return params;
      }
   }

   private static Object mapCommandType(JavaCommandsTranslator.CommandBuilderContext context, CommandNode node) {
      CommandParser parser = node.getParser();
      if (parser == null) {
         return CommandParam.STRING;
      } else {
         return switch (parser) {
            case FLOAT, ROTATION, DOUBLE -> CommandParam.FLOAT;
            case INTEGER, LONG -> CommandParam.INT;
            case ENTITY, GAME_PROFILE -> CommandParam.TARGET;
            case BLOCK_POS -> CommandParam.BLOCK_POSITION;
            case COLUMN_POS, VEC3 -> CommandParam.POSITION;
            case MESSAGE -> CommandParam.MESSAGE;
            case NBT_COMPOUND_TAG, NBT_TAG, NBT_PATH -> CommandParam.JSON;
            case RESOURCE_LOCATION, FUNCTION -> CommandParam.FILE_PATH;
            case BOOL -> ENUM_BOOLEAN;
            case OPERATION -> CommandParam.OPERATOR;
            case BLOCK_STATE -> (String[])ALL_BLOCK_NAMES.get();
            case ITEM_STACK -> context.getItemNames();
            case TEAM_COLOR -> VALID_COLORS;
            case SCOREBOARD_SLOT -> VALID_SCOREBOARD_SLOTS;
            case RESOURCE -> handleResource(context, ((ResourceProperties)node.getProperties()).getRegistryKey(), false);
            case RESOURCE_OR_TAG -> handleResource(context, ((ResourceProperties)node.getProperties()).getRegistryKey(), true);
            case DIMENSION -> context.session.getLevels();
            case TEAM -> context.getTeams();
            default -> CommandParam.STRING;
         };
      }
   }

   private static Object handleResource(JavaCommandsTranslator.CommandBuilderContext context, Key resource, boolean tags) {
      String var3 = resource.asString();

      return switch (var3) {
         case "minecraft:attribute" -> ATTRIBUTES;
         case "minecraft:enchantment" -> context.getEnchantments();
         case "minecraft:entity_type" -> context.getEntityTypes();
         case "minecraft:mob_effect" -> ALL_EFFECT_IDENTIFIERS;
         case "minecraft:worldgen/biome" -> tags ? context.getBiomesWithTags() : context.getBiomes();
         default -> CommandParam.STRING;
      };
   }

   private CommandData createFakeHelpCommand() {
      CommandEnumData aliases = new CommandEnumData("helpAliases", Map.of("help", EnumSet.of(CommandEnumConstraint.ALLOW_ALIASES)), false);
      return new CommandData("help", "", Set.of(Flag.NOT_CHEAT), CommandPermission.ANY, aliases, Collections.emptyList(), new CommandOverloadData[0]);
   }

   static {
      List<String> teamOptions = new ArrayList<>(Arrays.asList("list", "sidebar", "belowName"));

      for (String color : NamedTextColor.NAMES.keys()) {
         teamOptions.add("sidebar.team." + color);
      }

      VALID_SCOREBOARD_SLOTS = teamOptions.toArray(new String[0]);
   }

   private static record BedrockCommandInfo(String name, String description, CommandOverloadData[] paramData)
      implements org.geysermc.geyser.api.event.downstream.ServerDefineCommandsEvent.CommandInfo,
      ServerDefineCommandsEvent.CommandInfo {
   }

   @MonotonicNonNull
   private static class CommandBuilderContext {
      private final GeyserSession session;
      private Object biomesWithTags;
      private Object biomesNoTags;
      private String[] enchantments;
      private String[] entityTypes;
      private String[] itemNames;
      private CommandEnumData teams;

      CommandBuilderContext(GeyserSession session) {
         this.session = session;
      }

      private Object getBiomes() {
         if (this.biomesNoTags != null) {
            return this.biomesNoTags;
         } else {
            String[] identifiers = this.session.getGeyser().getWorldManager().getBiomeIdentifiers(false);
            return this.biomesNoTags = identifiers != null ? identifiers : CommandParam.STRING;
         }
      }

      private Object getBiomesWithTags() {
         if (this.biomesWithTags != null) {
            return this.biomesWithTags;
         } else {
            String[] identifiers = this.session.getGeyser().getWorldManager().getBiomeIdentifiers(true);
            return this.biomesWithTags = identifiers != null ? identifiers : CommandParam.STRING;
         }
      }

      private String[] getEnchantments() {
         return this.enchantments != null
            ? this.enchantments
            : (
               this.enchantments = this.session
                  .getRegistryCache()
                  .registry(JavaRegistries.ENCHANTMENT)
                  .keys()
                  .stream()
                  .map(Key::asString)
                  .toArray(String[]::new)
            );
      }

      private String[] getEntityTypes() {
         return this.entityTypes != null ? this.entityTypes : (this.entityTypes = Registries.JAVA_ENTITY_IDENTIFIERS.get().keySet().toArray(new String[0]));
      }

      public String[] getItemNames() {
         return this.itemNames != null ? this.itemNames : (this.itemNames = Registries.JAVA_ITEM_IDENTIFIERS.get().keySet().toArray(new String[0]));
      }

      private CommandEnumData getTeams() {
         return this.teams != null
            ? this.teams
            : (this.teams = new CommandEnumData("Geyser_Teams", this.session.getWorldCache().getScoreboard().getTeamNames(), true));
      }
   }

   private static class ParamInfo {
      private final CommandNode paramNode;
      private final CommandParamData paramData;
      private final List<JavaCommandsTranslator.ParamInfo> children;

      public ParamInfo(CommandNode paramNode, CommandParamData paramData) {
         this.paramNode = paramNode;
         this.paramData = paramData;
         this.children = new ArrayList<>();
      }

      public void buildChildren(JavaCommandsTranslator.CommandBuilderContext context, CommandNode[] allNodes) {
         for (int paramID : this.paramNode.getChildIndices()) {
            CommandNode paramNode = allNodes[paramID];
            if (paramNode != this.paramNode) {
               if (paramNode.getParser() == null) {
                  boolean foundCompatible = false;

                  for (int i = 0; i < this.children.size(); i++) {
                     JavaCommandsTranslator.ParamInfo enumParamInfo = this.children.get(i);
                     if (this.isCompatible(allNodes, enumParamInfo.getParamNode(), paramNode)) {
                        foundCompatible = true;
                        Map<String, Set<CommandEnumConstraint>> values = new LinkedHashMap<>(enumParamInfo.getParamData().getEnumData().getValues());
                        values.put(paramNode.getName(), Set.of());
                        CommandEnumData enumData = new CommandEnumData(enumParamInfo.getParamData().getEnumData().getName(), values, false);
                        CommandParamData commandParamData = new CommandParamData();
                        commandParamData.setName(enumParamInfo.getParamData().getName());
                        commandParamData.setOptional(this.paramNode.isExecutable());
                        commandParamData.setEnumData(enumData);
                        this.children.set(i, new JavaCommandsTranslator.ParamInfo(enumParamInfo.getParamNode(), commandParamData));
                        break;
                     }
                  }

                  if (!foundCompatible) {
                     LinkedHashMap<String, Set<CommandEnumConstraint>> map = new LinkedHashMap<>();
                     map.put(paramNode.getName(), Set.of());
                     CommandEnumData enumData = new CommandEnumData(paramNode.getName(), map, false);
                     CommandParamData commandParamData = new CommandParamData();
                     commandParamData.setName(paramNode.getName());
                     commandParamData.setOptional(this.paramNode.isExecutable());
                     commandParamData.setEnumData(enumData);
                     this.children.add(new JavaCommandsTranslator.ParamInfo(paramNode, commandParamData));
                  }
               } else {
                  Object mappedType = JavaCommandsTranslator.mapCommandType(context, paramNode);
                  CommandEnumData enumData = null;
                  CommandParam type = null;
                  boolean optional = this.paramNode.isExecutable();
                  if (mappedType instanceof CommandEnumData) {
                     enumData = (CommandEnumData)mappedType;
                  } else if (mappedType instanceof String[]) {
                     LinkedHashMap<String, Set<CommandEnumConstraint>> map = new LinkedHashMap<>();

                     for (String s : (String[])mappedType) {
                        map.put(s, Set.of());
                     }

                     enumData = new CommandEnumData(getEnumDataName(paramNode).toLowerCase(Locale.ROOT), map, false);
                  } else {
                     type = (CommandParam)mappedType;
                     if (optional
                        && type == CommandParam.MESSAGE
                        && this.paramData != null
                        && (this.paramData.getType() == CommandParam.STRING || this.paramData.getType() == CommandParam.TARGET)) {
                        optional = false;
                     }
                  }

                  CommandParamData commandParamData = new CommandParamData();
                  commandParamData.setName(paramNode.getName());
                  commandParamData.setOptional(optional);
                  commandParamData.setEnumData(enumData);
                  commandParamData.setType(type);
                  this.children.add(new JavaCommandsTranslator.ParamInfo(paramNode, commandParamData));
               }
            }
         }

         for (JavaCommandsTranslator.ParamInfo child : this.children) {
            child.buildChildren(context, allNodes);
         }
      }

      private static String getEnumDataName(CommandNode node) {
         if (node.getProperties() instanceof ResourceProperties properties) {
            Key registryKey = properties.getRegistryKey();
            return registryKey.value();
         } else {
            return node.getParser().name();
         }
      }

      private boolean isCompatible(CommandNode[] allNodes, CommandNode a, CommandNode b) {
         if (a == b) {
            return true;
         } else if (a.getParser() != b.getParser()) {
            return false;
         } else if (a.getChildIndices().length != b.getChildIndices().length) {
            return false;
         } else {
            for (int i = 0; i < a.getChildIndices().length; i++) {
               boolean hasSimilarity = false;
               CommandNode a1 = allNodes[a.getChildIndices()[i]];

               for (int j = 0; j < b.getChildIndices().length; j++) {
                  if (this.isCompatible(allNodes, a1, allNodes[b.getChildIndices()[j]])) {
                     hasSimilarity = true;
                     break;
                  }
               }

               if (!hasSimilarity) {
                  return false;
               }
            }

            return true;
         }
      }

      public List<CommandOverloadData> getTree() {
         List<CommandOverloadData> treeParamData = new ArrayList<>();

         for (JavaCommandsTranslator.ParamInfo child : this.children) {
            List<CommandOverloadData> childTree = child.getTree();

            for (CommandOverloadData subChildData : childTree) {
               CommandParamData[] subChild = subChildData.getOverloads();
               CommandParamData[] tmpTree = new CommandParamData[subChild.length + 1];
               tmpTree[0] = child.getParamData();
               System.arraycopy(subChild, 0, tmpTree, 1, subChild.length);
               treeParamData.add(new CommandOverloadData(false, tmpTree));
            }

            if (childTree.size() == 0) {
               treeParamData.add(new CommandOverloadData(false, new CommandParamData[]{child.getParamData()}));
            }
         }

         return treeParamData;
      }

      @Generated
      public CommandNode getParamNode() {
         return this.paramNode;
      }

      @Generated
      public CommandParamData getParamData() {
         return this.paramData;
      }

      @Generated
      public List<JavaCommandsTranslator.ParamInfo> getChildren() {
         return this.children;
      }

      @Generated
      @Override
      public String toString() {
         return "JavaCommandsTranslator.ParamInfo(paramNode="
            + this.getParamNode()
            + ", paramData="
            + this.getParamData()
            + ", children="
            + this.getChildren()
            + ")";
      }
   }
}
