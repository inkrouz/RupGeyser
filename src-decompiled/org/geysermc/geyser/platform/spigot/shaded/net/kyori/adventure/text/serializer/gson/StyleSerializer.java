package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.gson;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import com.google.gson.TypeAdapter;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.nbt.api.BinaryTagHolder;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.event.ClickEvent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.event.HoverEvent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.ShadowColor;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.Style;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.TextColor;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.TextDecoration;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.json.JSONOptions;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.json.LegacyHoverEventSerializer;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.util.ARGBLike;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.util.Codec;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.option.OptionState;
import org.jspecify.annotations.Nullable;

final class StyleSerializer extends TypeAdapter<Style> {
   private static final TextDecoration[] DECORATIONS = new TextDecoration[]{
      TextDecoration.BOLD, TextDecoration.ITALIC, TextDecoration.UNDERLINED, TextDecoration.STRIKETHROUGH, TextDecoration.OBFUSCATED
   };
   private static final String FALLBACK_URL_PROTOCOL = "https://";
   @Nullable
   private final LegacyHoverEventSerializer legacyHover;
   private final boolean emitValueFieldHover;
   private final boolean emitCamelCaseHover;
   private final boolean emitSnakeCaseHover;
   private final boolean emitCamelCaseClick;
   private final boolean emitSnakeCaseClick;
   private final boolean strictEventValues;
   private final boolean emitShadowColor;
   private final boolean emitStringPage;
   private final boolean emitClickUrlHttps;
   private final Gson gson;

   static TypeAdapter<Style> create(@Nullable final LegacyHoverEventSerializer legacyHover, final OptionState features, final Gson gson) {
      JSONOptions.HoverEventValueMode hoverMode = features.value(JSONOptions.EMIT_HOVER_EVENT_TYPE);
      JSONOptions.ClickEventValueMode clickMode = features.value(JSONOptions.EMIT_CLICK_EVENT_TYPE);
      return new StyleSerializer(
            legacyHover,
            hoverMode == JSONOptions.HoverEventValueMode.VALUE_FIELD || hoverMode == JSONOptions.HoverEventValueMode.ALL,
            hoverMode == JSONOptions.HoverEventValueMode.CAMEL_CASE || hoverMode == JSONOptions.HoverEventValueMode.ALL,
            hoverMode == JSONOptions.HoverEventValueMode.SNAKE_CASE || hoverMode == JSONOptions.HoverEventValueMode.ALL,
            clickMode == JSONOptions.ClickEventValueMode.CAMEL_CASE || clickMode == JSONOptions.ClickEventValueMode.BOTH,
            clickMode == JSONOptions.ClickEventValueMode.SNAKE_CASE || clickMode == JSONOptions.ClickEventValueMode.BOTH,
            features.value(JSONOptions.VALIDATE_STRICT_EVENTS),
            features.value(JSONOptions.SHADOW_COLOR_MODE) != JSONOptions.ShadowColorEmitMode.NONE,
            features.value(JSONOptions.EMIT_CHANGE_PAGE_CLICK_EVENT_PAGE_AS_STRING),
            features.value(JSONOptions.EMIT_CLICK_URL_HTTPS),
            gson
         )
         .nullSafe();
   }

   private StyleSerializer(
      @Nullable final LegacyHoverEventSerializer legacyHover,
      final boolean emitValueFieldHover,
      final boolean emitCamelCaseHover,
      final boolean emitSnakeCaseHover,
      final boolean emitCamelCaseClick,
      final boolean emitSnakeCaseClick,
      final boolean strictEventValues,
      final boolean emitShadowColor,
      final boolean emitStringPage,
      final boolean emitClickUrlHttps,
      final Gson gson
   ) {
      this.legacyHover = legacyHover;
      this.emitValueFieldHover = emitValueFieldHover;
      this.emitCamelCaseHover = emitCamelCaseHover;
      this.emitSnakeCaseHover = emitSnakeCaseHover;
      this.emitCamelCaseClick = emitCamelCaseClick;
      this.emitSnakeCaseClick = emitSnakeCaseClick;
      this.strictEventValues = strictEventValues;
      this.emitShadowColor = emitShadowColor;
      this.emitStringPage = emitStringPage;
      this.emitClickUrlHttps = emitClickUrlHttps;
      this.gson = gson;
   }

   public Style read(final JsonReader in) throws IOException {
      in.beginObject();
      Style.Builder style = Style.style();

      while (in.hasNext()) {
         String fieldName = in.nextName();
         if (fieldName.equals("font")) {
            style.font((Key)this.gson.fromJson(in, SerializerFactory.KEY_TYPE));
         } else if (fieldName.equals("color")) {
            TextColorWrapper color = (TextColorWrapper)this.gson.fromJson(in, SerializerFactory.COLOR_WRAPPER_TYPE);
            if (color.color != null) {
               style.color(color.color);
            } else if (color.decoration != null) {
               style.decoration(color.decoration, TextDecoration.State.TRUE);
            }
         } else if (fieldName.equals("shadow_color")) {
            style.shadowColor((ARGBLike)this.gson.fromJson(in, SerializerFactory.SHADOW_COLOR_TYPE));
         } else if (TextDecoration.NAMES.keys().contains(fieldName)) {
            style.decoration(TextDecoration.NAMES.value(fieldName), GsonHacks.readBoolean(in));
         } else if (fieldName.equals("insertion")) {
            style.insertion(in.nextString());
         } else if (!fieldName.equals("click_event") && !fieldName.equals("clickEvent")) {
            if (!fieldName.equals("hover_event") && !fieldName.equals("hoverEvent")) {
               in.skipValue();
            } else {
               JsonObject hoverEventObject = (JsonObject)this.gson.fromJson(in, JsonObject.class);
               if (hoverEventObject != null) {
                  JsonPrimitive serializedAction = hoverEventObject.getAsJsonPrimitive("action");
                  if (serializedAction != null) {
                     HoverEvent.Action<Object> action = (HoverEvent.Action<Object>)this.gson.fromJson(serializedAction, SerializerFactory.HOVER_ACTION_TYPE);
                     if (action.readable()) {
                        Class<?> actionType = action.type();
                        Object value;
                        if (hoverEventObject.has("contents")) {
                           JsonElement rawValue = hoverEventObject.get("contents");
                           if (GsonHacks.isNullOrEmpty(rawValue)) {
                              if (this.strictEventValues) {
                                 throw ComponentSerializerImpl.notSureHowToDeserialize(rawValue);
                              }

                              value = null;
                           } else if (SerializerFactory.COMPONENT_TYPE.isAssignableFrom(actionType)) {
                              value = this.gson.fromJson(rawValue, SerializerFactory.COMPONENT_TYPE);
                           } else if (SerializerFactory.SHOW_ITEM_TYPE.isAssignableFrom(actionType)) {
                              value = this.gson.fromJson(rawValue, SerializerFactory.SHOW_ITEM_TYPE);
                           } else if (SerializerFactory.SHOW_ENTITY_TYPE.isAssignableFrom(actionType)) {
                              value = this.gson.fromJson(rawValue, SerializerFactory.SHOW_ENTITY_TYPE);
                           } else {
                              value = null;
                           }
                        } else if (hoverEventObject.has("value")) {
                           JsonElement element = hoverEventObject.get("value");
                           if (GsonHacks.isNullOrEmpty(element)) {
                              if (this.strictEventValues) {
                                 throw ComponentSerializerImpl.notSureHowToDeserialize(element);
                              }

                              value = null;
                           } else if (SerializerFactory.COMPONENT_TYPE.isAssignableFrom(actionType)) {
                              Component rawValue = (Component)this.gson.fromJson(element, SerializerFactory.COMPONENT_TYPE);
                              value = this.legacyHoverEventContents(action, rawValue);
                           } else if (SerializerFactory.STRING_TYPE.isAssignableFrom(actionType)) {
                              value = this.gson.fromJson(element, SerializerFactory.STRING_TYPE);
                           } else {
                              value = null;
                           }
                        } else if (SerializerFactory.SHOW_ITEM_TYPE.isAssignableFrom(actionType)) {
                           value = this.gson.fromJson(hoverEventObject, SerializerFactory.SHOW_ITEM_TYPE);
                        } else if (SerializerFactory.SHOW_ENTITY_TYPE.isAssignableFrom(actionType)) {
                           value = this.gson.fromJson(hoverEventObject, SerializerFactory.SHOW_ENTITY_TYPE);
                        } else {
                           if (this.strictEventValues) {
                              throw ComponentSerializerImpl.notSureHowToDeserialize(hoverEventObject);
                           }

                           value = null;
                        }

                        if (value != null) {
                           style.hoverEvent(HoverEvent.hoverEvent(action, value));
                        }
                     }
                  }
               }
            }
         } else {
            in.beginObject();
            ClickEvent.Action<?> action = null;
            String valuex = null;
            Key key = null;
            Integer page = null;

            while (in.hasNext()) {
               String clickEventField = in.nextName();
               switch (clickEventField) {
                  case "action":
                     action = (ClickEvent.Action<?>)this.gson.fromJson(in, SerializerFactory.CLICK_ACTION_TYPE);
                     break;
                  case "page":
                     if (in.peek() == JsonToken.NUMBER) {
                        page = in.nextInt();
                     } else if (in.peek() == JsonToken.STRING) {
                        page = Integer.parseInt(in.nextString());
                     } else {
                        if (in.peek() == JsonToken.NULL) {
                           throw ComponentSerializerImpl.notSureHowToDeserialize(clickEventField);
                        }

                        in.skipValue();
                     }
                     break;
                  case "value":
                  case "url":
                  case "path":
                  case "command":
                  case "payload":
                     if (in.peek() == JsonToken.NULL) {
                        if (this.strictEventValues) {
                           throw ComponentSerializerImpl.notSureHowToDeserialize(clickEventField);
                        }

                        in.nextNull();
                     } else {
                        valuex = in.nextString();
                     }
                     break;
                  case "id":
                     key = Key.key(in.nextString());
                     break;
                  default:
                     in.skipValue();
               }
            }

            if (action != null && action.readable()) {
               Objects.requireNonNull(action);
               switch (action) {
                  case ClickEvent.Action.OpenUrl ignored:
                     if (valuex != null) {
                        style.clickEvent(ClickEvent.openUrl(valuex));
                     }
                     break;
                  case ClickEvent.Action.RunCommand ignoredx:
                     if (valuex != null) {
                        style.clickEvent(ClickEvent.runCommand(valuex));
                     }
                     break;
                  case ClickEvent.Action.SuggestCommand ignoredxx:
                     if (valuex != null) {
                        style.clickEvent(ClickEvent.suggestCommand(valuex));
                     }
                     break;
                  case ClickEvent.Action.ChangePage ignoredxxx:
                     if (page != null) {
                        style.clickEvent(ClickEvent.changePage(page));
                     }
                     break;
                  case ClickEvent.Action.CopyToClipboard ignoredxxxx:
                     if (valuex != null) {
                        style.clickEvent(ClickEvent.copyToClipboard(valuex));
                     }
                     break;
                  case ClickEvent.Action.Custom ignoredxxxxx:
                     if (key != null) {
                        style.clickEvent(ClickEvent.custom(key, valuex == null ? null : BinaryTagHolder.binaryTagHolder(valuex)));
                     }
                     break;
                  case ClickEvent.Action.ShowDialog ignoredxxxxxx:
                     break;
                  case ClickEvent.Action.OpenFile var17:
                     break;
                  default:
                     throw new MatchException(null, null);
               }
            }

            in.endObject();
         }
      }

      in.endObject();
      return style.build();
   }

   private Object legacyHoverEventContents(final HoverEvent.Action<?> action, final Component rawValue) {
      if (action == HoverEvent.Action.SHOW_TEXT) {
         return rawValue;
      } else {
         try {
            if (action == HoverEvent.Action.SHOW_ENTITY) {
               return this.legacyHover.deserializeShowEntity(rawValue, this.decoder());
            }

            if (action == HoverEvent.Action.SHOW_ITEM) {
               return this.legacyHover.deserializeShowItem(rawValue);
            }
         } catch (IOException var4) {
            throw new JsonParseException(var4);
         }

         throw new UnsupportedOperationException();
      }
   }

   private Codec.Decoder<Component, String, JsonParseException> decoder() {
      return string -> (Component)this.gson.fromJson(string, SerializerFactory.COMPONENT_TYPE);
   }

   private Codec.Encoder<Component, String, JsonParseException> encoder() {
      return component -> this.gson.toJson(component, SerializerFactory.COMPONENT_TYPE);
   }

   private void writeClickEvent(final ClickEvent<?> clickEvent, final JsonWriter out, final boolean useLegacyTextPayloadValue) throws IOException {
      ClickEvent.Action<?> action = clickEvent.action();
      out.beginObject();
      out.name("action");
      this.gson.toJson(action, SerializerFactory.CLICK_ACTION_TYPE, out);
      if (action.readable()) {
         ClickEvent.Payload payload = clickEvent.payload();
         Objects.requireNonNull(payload);
         switch (payload) {
            case ClickEvent.Payload.Text text:
               if (useLegacyTextPayloadValue) {
                  out.name("value");
               } else {
                  Objects.requireNonNull(action);
                  switch (action) {
                     case ClickEvent.Action.OpenUrl ignored:
                        out.name("url");
                        break;
                     case ClickEvent.Action.RunCommand ignoredx:
                        out.name("command");
                        break;
                     case ClickEvent.Action.SuggestCommand ignoredxx:
                        out.name("command");
                        break;
                     case ClickEvent.Action.CopyToClipboard ignoredxxx:
                        out.name("value");
                        break;
                  }
               }

               String payloadValue = text.value();
               if (action == ClickEvent.Action.OPEN_URL && this.emitClickUrlHttps && !isValidUrlScheme(payloadValue)) {
                  payloadValue = "https://" + payloadValue;
               }

               out.value(payloadValue);
               break;
            case ClickEvent.Payload.Custom customPayload:
               out.name("id");
               this.gson.toJson(customPayload.key(), SerializerFactory.KEY_TYPE, out);
               BinaryTagHolder nbt = customPayload.nbt();
               if (nbt != null) {
                  out.name("payload");
                  out.value(nbt.string());
               }
               break;
            case ClickEvent.Payload.Int intPayload:
               label30: {
                  if (useLegacyTextPayloadValue) {
                     out.name("value");
                  } else {
                     out.name("page");
                  }

                  if (this.emitStringPage) {
                     out.value(String.valueOf(intPayload.integer()));
                  } else {
                     out.value((long)intPayload.integer());
                  }
                  break label30;
               }
         }
      }

      out.endObject();
   }

   public void write(final JsonWriter out, final Style value) throws IOException {
      out.beginObject();

      for (TextDecoration decoration : DECORATIONS) {
         TextDecoration.State state = value.decoration(decoration);
         if (state != TextDecoration.State.NOT_SET) {
            String name = TextDecoration.NAMES.key(decoration);

            assert name != null;

            out.name(name);
            out.value(state == TextDecoration.State.TRUE);
         }
      }

      TextColor color = value.color();
      if (color != null) {
         out.name("color");
         this.gson.toJson(color, SerializerFactory.COLOR_TYPE, out);
      }

      ShadowColor shadowColor = value.shadowColor();
      if (shadowColor != null && this.emitShadowColor) {
         out.name("shadow_color");
         this.gson.toJson(shadowColor, SerializerFactory.SHADOW_COLOR_TYPE, out);
      }

      String insertion = value.insertion();
      if (insertion != null) {
         out.name("insertion");
         out.value(insertion);
      }

      ClickEvent<?> clickEvent = value.clickEvent();
      if (clickEvent != null) {
         if (this.emitSnakeCaseClick) {
            out.name("click_event");
            this.writeClickEvent(clickEvent, out, false);
         }

         if (this.emitCamelCaseClick) {
            out.name("clickEvent");
            this.writeClickEvent(clickEvent, out, true);
         }
      }

      HoverEvent<?> hoverEvent = value.hoverEvent();
      if (hoverEvent != null
         && ((this.emitSnakeCaseHover || this.emitCamelCaseHover) && hoverEvent.action() != HoverEvent.Action.SHOW_ACHIEVEMENT || this.emitValueFieldHover)) {
         HoverEvent.Action<?> action = hoverEvent.action();
         if (this.emitSnakeCaseHover && action != HoverEvent.Action.SHOW_ACHIEVEMENT) {
            out.name("hover_event");
            out.beginObject();
            out.name("action");
            this.gson.toJson(action, SerializerFactory.HOVER_ACTION_TYPE, out);
            if (action == HoverEvent.Action.SHOW_ITEM) {
               for (Entry<String, JsonElement> entry : this.gson.toJsonTree(hoverEvent.value(), SerializerFactory.SHOW_ITEM_TYPE).getAsJsonObject().entrySet()) {
                  out.name(entry.getKey());
                  this.gson.toJson(entry.getValue(), out);
               }
            } else if (action == HoverEvent.Action.SHOW_ENTITY) {
               for (Entry<String, JsonElement> entry : this.gson
                  .toJsonTree(hoverEvent.value(), SerializerFactory.SHOW_ENTITY_TYPE)
                  .getAsJsonObject()
                  .entrySet()) {
                  out.name(entry.getKey());
                  this.gson.toJson(entry.getValue(), out);
               }
            } else {
               if (action != HoverEvent.Action.SHOW_TEXT) {
                  throw new JsonParseException("Don't know how to serialize " + hoverEvent.value());
               }

               out.name("value");
               this.gson.toJson(hoverEvent.value(), SerializerFactory.COMPONENT_TYPE, out);
            }

            out.endObject();
         }

         if (this.emitCamelCaseHover || this.emitValueFieldHover) {
            out.name("hoverEvent");
            out.beginObject();
            out.name("action");
            this.gson.toJson(action, SerializerFactory.HOVER_ACTION_TYPE, out);
            if (this.emitCamelCaseHover && action != HoverEvent.Action.SHOW_ACHIEVEMENT) {
               out.name("contents");
               if (action == HoverEvent.Action.SHOW_ITEM) {
                  this.gson.toJson(hoverEvent.value(), SerializerFactory.SHOW_ITEM_TYPE, out);
               } else if (action == HoverEvent.Action.SHOW_ENTITY) {
                  this.gson.toJson(hoverEvent.value(), SerializerFactory.SHOW_ENTITY_TYPE, out);
               } else {
                  if (action != HoverEvent.Action.SHOW_TEXT) {
                     throw new JsonParseException("Don't know how to serialize " + hoverEvent.value());
                  }

                  this.gson.toJson(hoverEvent.value(), SerializerFactory.COMPONENT_TYPE, out);
               }
            }

            if (this.emitValueFieldHover) {
               out.name("value");
               this.serializeLegacyHoverEvent(hoverEvent, out);
            }

            out.endObject();
         }
      }

      Key font = value.font();
      if (font != null) {
         out.name("font");
         this.gson.toJson(font, SerializerFactory.KEY_TYPE, out);
      }

      out.endObject();
   }

   private void serializeLegacyHoverEvent(final HoverEvent<?> hoverEvent, final JsonWriter out) throws IOException {
      if (hoverEvent.action() == HoverEvent.Action.SHOW_TEXT) {
         this.gson.toJson(hoverEvent.value(), SerializerFactory.COMPONENT_TYPE, out);
      } else if (hoverEvent.action() == HoverEvent.Action.SHOW_ACHIEVEMENT) {
         this.gson.toJson(hoverEvent.value(), String.class, out);
      } else if (this.legacyHover != null) {
         Component serialized = null;

         try {
            if (hoverEvent.action() == HoverEvent.Action.SHOW_ENTITY) {
               serialized = this.legacyHover.serializeShowEntity((HoverEvent.ShowEntity)hoverEvent.value(), this.encoder());
            } else if (hoverEvent.action() == HoverEvent.Action.SHOW_ITEM) {
               serialized = this.legacyHover.serializeShowItem((HoverEvent.ShowItem)hoverEvent.value());
            }
         } catch (IOException var5) {
            throw new JsonSyntaxException(var5);
         }

         if (serialized != null) {
            this.gson.toJson(serialized, SerializerFactory.COMPONENT_TYPE, out);
         } else {
            out.nullValue();
         }
      } else {
         out.nullValue();
      }
   }

   private static boolean isValidUrlScheme(final String url) {
      return url.startsWith("http://") || url.startsWith("https://");
   }

   static {
      Set<TextDecoration> knownDecorations = EnumSet.allOf(TextDecoration.class);

      for (TextDecoration decoration : DECORATIONS) {
         knownDecorations.remove(decoration);
      }

      if (!knownDecorations.isEmpty()) {
         throw new IllegalStateException("Gson serializer is missing some text decorations: " + knownDecorations);
      }
   }
}
