package org.geysermc.geyser.translator.text;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.protocol.bedrock.packet.TextPacket;
import org.cloudburstmc.protocol.bedrock.packet.TextPacket.Type;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.JoinConfiguration;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.TranslatableComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.TranslationArgument;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.flattener.ComponentFlattener;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.NamedTextColor;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.Style;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.TextColor;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.TextDecoration;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.renderer.TranslatableComponentRenderer;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.gson.GsonComponentSerializer;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.legacy.CharacterAndFormat;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.text.ChatDecoration;
import org.geysermc.geyser.text.DummyLegacyHoverEventSerializer;
import org.geysermc.geyser.text.GeyserLocale;
import org.geysermc.geyser.text.MinecraftTranslationRegistry;
import org.geysermc.mcprotocollib.protocol.data.DefaultComponentSerializer;
import org.geysermc.mcprotocollib.protocol.data.game.Holder;
import org.geysermc.mcprotocollib.protocol.data.game.chat.ChatType;
import org.geysermc.mcprotocollib.protocol.data.game.chat.ChatTypeDecoration;
import org.geysermc.mcprotocollib.protocol.data.game.chat.ChatTypeDecoration.Parameter;

public class MessageTranslator {
   private static final TranslatableComponentRenderer<String> RENDERER = new MinecraftTranslationRegistry();
   private static final GsonComponentSerializer GSON_SERIALIZER = DefaultComponentSerializer.get()
      .toBuilder()
      .legacyHoverEventSerializer(new DummyLegacyHoverEventSerializer())
      .build();
   private static final LegacyComponentSerializer BEDROCK_SERIALIZER;
   private static final String BEDROCK_COLORS;
   private static final String BEDROCK_DECORATIONS;
   private static final String BASE = "§";
   private static final String RESET = "§r";
   private static final Pattern LOCALIZATION_PATTERN = Pattern.compile("%(?:(\\d+)\\$)?s");

   public static String convertMessage(Component message, String locale) {
      return convertMessage(message, locale, true);
   }

   public static String convertMessageForTooltip(Component message, String locale) {
      return "§r§7" + convertMessageRaw(message, locale);
   }

   public static String convertMessageRaw(Component message, String locale) {
      return convertMessage(message, locale, false);
   }

   private static String convertMessage(Component message, String locale, boolean addLeadingResetFormat) {
      try {
         message = RENDERER.render(message, locale);
         String legacy = BEDROCK_SERIALIZER.serialize(message);
         int legacyLength = legacy.length();
         StringBuilder finalLegacy = new StringBuilder(legacyLength + (addLeadingResetFormat ? 2 : 0));
         if (addLeadingResetFormat) {
            finalLegacy.append("§r");
         }

         int appliedFormatting = 0;
         boolean lastFormatReset = addLeadingResetFormat;

         for (int i = 0; i < legacyLength; i++) {
            char legacyChar = legacy.charAt(i);
            if (legacyChar == 167 && i != legacyLength - 1) {
               char next = legacy.charAt(++i);
               if (!lastFormatReset || next != 'r') {
                  if (!lastFormatReset && BEDROCK_COLORS.indexOf(next) != -1 && appliedFormatting != 0) {
                     finalLegacy.append("§r");
                  }

                  finalLegacy.append("§").append(next);
                  lastFormatReset = next == 'r';
                  appliedFormatting = setFormattingFlag(appliedFormatting, next);
               }
            } else {
               finalLegacy.append(legacyChar);
               lastFormatReset = false;
               if (legacyChar == '\n' && appliedFormatting != 0) {
                  applyFormattingFlags(appliedFormatting, finalLegacy);
               }
            }
         }

         int tailRemove = 0;
         if (endsWith(finalLegacy, "§")) {
            tailRemove += "§".length();
         }

         if (endsWith(finalLegacy, "§r")) {
            tailRemove += "§r".length();
         }

         return tailRemove > 0 ? finalLegacy.substring(0, finalLegacy.length() - tailRemove) : finalLegacy.toString();
      } catch (Exception var11) {
         GeyserImpl.getInstance().getLogger().debug(GSON_SERIALIZER.serialize(message));
         GeyserImpl.getInstance().getLogger().error("Failed to parse message", var11);
         return "";
      }
   }

   private static int setFormattingFlag(int flags, char format) {
      if (format == 'r') {
         return 0;
      } else {
         int index = BEDROCK_COLORS.indexOf(format);
         if (index == -1) {
            index = BEDROCK_DECORATIONS.indexOf(format);
            return index == -1 ? flags : flags | 1 << BEDROCK_COLORS.length() + index;
         } else {
            return 1 << index;
         }
      }
   }

   private static void applyFormattingFlags(int flags, StringBuilder builder) {
      int colorCount = BEDROCK_COLORS.length();

      for (int i = 0; i < colorCount; i++) {
         if ((flags >> i & 1) == 1) {
            builder.append("§").append(BEDROCK_COLORS.charAt(i));
         }
      }

      for (int ix = 0; ix < BEDROCK_DECORATIONS.length(); ix++) {
         if ((flags >> ix + colorCount & 1) == 1) {
            builder.append("§").append(BEDROCK_DECORATIONS.charAt(ix));
         }
      }
   }

   public static String convertJsonMessage(String message, String locale) {
      return convertMessage(GSON_SERIALIZER.deserialize(message), locale);
   }

   public static String convertMessage(GeyserSession session, Component message) {
      return convertMessage(message, session.locale());
   }

   public static String convertMessage(Component message) {
      return convertMessage(message, GeyserLocale.getDefaultLocale());
   }

   public static String convertMessageLenient(String message, String locale) {
      if (message == null) {
         return "";
      } else if (message.isBlank()) {
         return message;
      } else {
         try {
            return convertJsonMessage(message, locale);
         } catch (Exception var4) {
            String convertedMessage = convertMessage(LegacyComponentSerializer.legacySection().deserialize(message), locale);
            if (message.startsWith("§r") && !convertedMessage.startsWith("§r")) {
               convertedMessage = "§r" + convertedMessage;
            }

            return convertedMessage;
         }
      }
   }

   public static String convertMessageLenient(String message) {
      return convertMessageLenient(message, GeyserLocale.getDefaultLocale());
   }

   public static String convertToPlainText(Component message, String locale) {
      return message == null ? "" : PlainTextComponentSerializer.plainText().serialize(RENDERER.render(message, locale));
   }

   public static String convertIncomingToPlainText(String message) {
      GeyserImpl instance = GeyserImpl.getInstance();
      if (instance != null && !instance.config().gameplay().blockLegacyCodes()) {
         return message;
      } else {
         char[] input = message.toCharArray();
         char[] output = new char[input.length];
         int outputSize = 0;
         int i = 0;

         for (int inputLength = input.length; i < inputLength; i++) {
            char c = input[i];
            if (c == 167) {
               i++;
            } else {
               output[outputSize++] = c;
            }
         }

         return new String(output, 0, outputSize);
      }
   }

   public static String convertToPlainTextLenient(String message, String locale) {
      if (message == null) {
         return "";
      } else {
         Component messageComponent = null;
         if (message.startsWith("{") && message.endsWith("}")) {
            try {
               messageComponent = GSON_SERIALIZER.deserialize(message);
               messageComponent = RENDERER.render(messageComponent, locale);
            } catch (Exception var4) {
            }
         }

         if (messageComponent == null) {
            messageComponent = LegacyComponentSerializer.legacySection().deserialize(message);
         }

         return PlainTextComponentSerializer.plainText().serialize(messageComponent);
      }
   }

   public static void handleChatPacket(
      GeyserSession session, Component message, Holder<ChatType> chatTypeHolder, Component targetName, Component sender, @Nullable UUID senderUuid
   ) {
      TextPacket textPacket = new TextPacket();
      textPacket.setPlatformChatId("");
      textPacket.setSourceName("");
      if (senderUuid == null) {
         textPacket.setXuid(session.getAuthData().xuid());
      } else {
         String xuid = "";
         GeyserSession playerSession = GeyserImpl.getInstance().connectionByUuid(senderUuid);
         if (playerSession != null) {
            xuid = playerSession.getAuthData().xuid();
         } else if (senderUuid.version() == 0) {
            xuid = Long.toString(senderUuid.getLeastSignificantBits());
         }

         textPacket.setXuid(xuid);
      }

      textPacket.setType(Type.CHAT);
      textPacket.setNeedsTranslation(false);
      ChatType chatType = chatTypeHolder.getOrCompute(session.getRegistryCache().registry(JavaRegistries.CHAT_TYPE)::byId);
      if (chatType != null && chatType.chat() != null) {
         ChatTypeDecoration chat = chatType.chat();
         TranslatableComponent.Builder withDecoration = Component.translatable().key(chat.translationKey()).style(ChatDecoration.getStyle(chat));
         List<Parameter> parameters = chat.parameters();
         List<Component> args = new ArrayList<>(3);
         if (parameters.contains(Parameter.TARGET)) {
            args.add(targetName);
         }

         if (parameters.contains(Parameter.SENDER)) {
            args.add(sender);
         }

         if (parameters.contains(Parameter.CONTENT)) {
            args.add(message);
         }

         withDecoration.arguments(args);
         textPacket.setMessage(convertMessage(withDecoration.build(), session.locale()));
      } else {
         session.getGeyser().getLogger().debug("Likely illegal chat type detection found.");
         if (session.getGeyser().config().debugMode()) {
            Thread.dumpStack();
         }

         textPacket.setMessage(convertMessage(message, session.locale()));
      }

      session.sendUpstreamPacket(textPacket);
   }

   public static boolean isTooLong(String message, GeyserSession session) {
      if (message.length() > 256) {
         session.sendMessage(GeyserLocale.getPlayerLocaleString("geyser.chat.too_long", session.locale(), message.length()));
         return true;
      } else {
         return false;
      }
   }

   public static String normalizeSpace(String string) {
      if (string != null && !string.isEmpty()) {
         int size = string.length();
         char[] newChars = new char[size];
         int count = 0;
         int whitespacesCount = 0;
         boolean startWhitespaces = true;

         for (int i = 0; i < size; i++) {
            char actualChar = string.charAt(i);
            boolean isWhitespace = Character.isWhitespace(actualChar);
            if (isWhitespace) {
               if (whitespacesCount == 0 && !startWhitespaces) {
                  newChars[count++] = ' ';
               }

               whitespacesCount++;
            } else {
               startWhitespaces = false;
               newChars[count++] = actualChar == 160 ? 32 : actualChar;
               whitespacesCount = 0;
            }
         }

         return startWhitespaces ? "" : new String(newChars, 0, count - (whitespacesCount > 0 ? 1 : 0)).trim();
      } else {
         return string;
      }
   }

   public static String deserializeDescription(GeyserSession session, NbtMap tag) {
      Object description = tag.get("description");
      Component parsed = componentFromNbtTag(description);
      return convertMessage(session, parsed);
   }

   public static String deserializeDescriptionForTooltip(GeyserSession session, NbtMap tag) {
      Object description = tag.get("description");
      Component parsed = componentFromNbtTag(description);
      return convertMessageForTooltip(parsed, session.locale());
   }

   @Nullable
   public static String convertFromNullableNbtTag(Optional<GeyserSession> session, @Nullable Object nbtTag) {
      return nbtTag == null ? null : session.<String>map(present -> convertMessage(present, componentFromNbtTag(nbtTag))).orElse("MISSING GEYSER SESSION");
   }

   public static Component componentFromNbtTag(Object nbtTag) {
      return componentFromNbtTag(nbtTag, Style.empty());
   }

   public static List<String> signTextFromNbtTag(GeyserSession session, List<?> nbtTag) {
      List<Component> components = componentsFromNbtList(nbtTag, Style.empty());
      List<String> messages = new ArrayList<>();

      for (Component component : components) {
         messages.add(convertMessageRaw(component, session.locale()));
      }

      return messages;
   }

   private static Component componentFromNbtTag(Object nbtTag, Style style) {
      if (nbtTag instanceof String literal) {
         return Component.text(literal).style(style);
      } else if (nbtTag instanceof List<?> list) {
         return Component.join(JoinConfiguration.noSeparators(), componentsFromNbtList(list, style));
      } else {
         if (nbtTag instanceof NbtMap map) {
            Component component = null;
            String text = map.getString("text", map.getString("", null));
            if (text != null) {
               component = Component.text(text);
            } else {
               String translateKey = map.getString("translate", null);
               if (translateKey != null) {
                  String fallback = map.getString("fallback", null);
                  List<Component> args = new ArrayList<>();
                  Object with = map.get("with");
                  if (with instanceof List<?> list) {
                     args = componentsFromNbtList(list, style);
                  } else if (with != null) {
                     args.add(componentFromNbtTag(with, style));
                  }

                  component = Component.translatable(translateKey, fallback, args);
               }
            }

            if (component != null) {
               Style newStyle = getStyleFromNbtMap(map, style);
               component = component.style(newStyle);
               Object extra = map.get("extra");
               if (extra != null) {
                  component = component.append(componentFromNbtTag(extra, newStyle));
               }

               return component;
            }
         }

         GeyserImpl.getInstance()
            .getLogger()
            .error("Expected tag to be a literal string, a list of components, or a component object with a text/translate key: " + nbtTag);
         return Component.empty();
      }
   }

   private static List<Component> componentsFromNbtList(List<?> list, Style style) {
      List<Component> components = new ArrayList<>();

      for (Object entry : list) {
         components.add(componentFromNbtTag(entry, style));
      }

      return components;
   }

   public static Style getStyleFromNbtMap(NbtMap map) {
      Style.Builder style = Style.style();
      String colorString = map.getString("color", null);
      if (colorString != null && !colorString.isEmpty()) {
         if (colorString.charAt(0) == '#') {
            style.color(TextColor.fromHexString(colorString));
         } else {
            style.color(NamedTextColor.NAMES.value(colorString));
         }
      }

      map.listenForBoolean("bold", value -> style.decoration(TextDecoration.BOLD, value));
      map.listenForBoolean("italic", value -> style.decoration(TextDecoration.ITALIC, value));
      map.listenForBoolean("underlined", value -> style.decoration(TextDecoration.UNDERLINED, value));
      map.listenForBoolean("strikethrough", value -> style.decoration(TextDecoration.STRIKETHROUGH, value));
      map.listenForBoolean("obfuscated", value -> style.decoration(TextDecoration.OBFUSCATED, value));
      return style.build();
   }

   public static Style getStyleFromNbtMap(NbtMap map, Style base) {
      return base.merge(getStyleFromNbtMap(map));
   }

   private static boolean endsWith(StringBuilder builder, String suffix) {
      return builder.length() < suffix.length() ? false : builder.indexOf(suffix, builder.length() - suffix.length()) != -1;
   }

   public static void init() {
   }

   static {
      DefaultComponentSerializer.set(GSON_SERIALIZER);
      List<CharacterAndFormat> formats = new ArrayList<>(CharacterAndFormat.defaults());
      formats.remove(CharacterAndFormat.STRIKETHROUGH);
      formats.remove(CharacterAndFormat.UNDERLINED);
      formats.add(CharacterAndFormat.characterAndFormat('g', TextColor.color(221, 214, 5)));
      formats.add(CharacterAndFormat.characterAndFormat('h', TextColor.color(227, 212, 209)));
      formats.add(CharacterAndFormat.characterAndFormat('i', TextColor.color(206, 202, 202)));
      formats.add(CharacterAndFormat.characterAndFormat('j', TextColor.color(68, 58, 59)));
      formats.add(CharacterAndFormat.characterAndFormat('m', TextColor.color(151, 22, 7)));
      formats.add(CharacterAndFormat.characterAndFormat('n', TextColor.color(180, 104, 77)));
      formats.add(CharacterAndFormat.characterAndFormat('p', TextColor.color(222, 177, 45)));
      formats.add(CharacterAndFormat.characterAndFormat('q', TextColor.color(17, 160, 54)));
      formats.add(CharacterAndFormat.characterAndFormat('s', TextColor.color(44, 186, 168)));
      formats.add(CharacterAndFormat.characterAndFormat('t', TextColor.color(33, 73, 123)));
      formats.add(CharacterAndFormat.characterAndFormat('u', TextColor.color(154, 92, 198)));
      formats.add(CharacterAndFormat.characterAndFormat('v', TextColor.color(235, 114, 20)));
      ComponentFlattener flattener = ComponentFlattener.basic()
         .toBuilder()
         .nestingLimit(30)
         .complexMapper(TranslatableComponent.class, (translatable, consumer) -> {
            String translated = translatable.key();
            Matcher matcher = LOCALIZATION_PATTERN.matcher(translated);
            List<TranslationArgument> args = translatable.arguments();
            int argPosition = 0;
            int lastIdx = 0;

            while (matcher.find()) {
               if (lastIdx < matcher.start()) {
                  consumer.accept(Component.text(translated.substring(lastIdx, matcher.start())));
               }

               lastIdx = matcher.end();
               String argIdx = matcher.group(1);
               if (argIdx != null) {
                  try {
                     int idx = Integer.parseInt(argIdx) - 1;
                     if (idx < args.size()) {
                        consumer.accept(args.get(idx).asComponent());
                     }
                  } catch (NumberFormatException var9) {
                  }
               } else {
                  int idx = argPosition++;
                  if (idx < args.size()) {
                     consumer.accept(args.get(idx).asComponent());
                  }
               }
            }

            if (lastIdx < translated.length()) {
               consumer.accept(Component.text(translated.substring(lastIdx)));
            }
         })
         .build();
      BEDROCK_SERIALIZER = LegacyComponentSerializer.legacySection().toBuilder().formats(formats).flattener(flattener).build();
      StringBuilder colorBuilder = new StringBuilder();
      StringBuilder decorationBuilder = new StringBuilder();

      for (CharacterAndFormat format : formats) {
         if (format.format() instanceof TextColor) {
            colorBuilder.append(format.character());
         }

         if (format.format() instanceof TextDecoration) {
            decorationBuilder.append(format.character());
         }
      }

      BEDROCK_COLORS = colorBuilder.toString();
      BEDROCK_DECORATIONS = decorationBuilder.toString();
      if (BEDROCK_COLORS.length() + BEDROCK_DECORATIONS.length() > 32) {
         throw new AssertionError("Cannot exceed 32 characters due to int-limit on formatting flags");
      }
   }
}
