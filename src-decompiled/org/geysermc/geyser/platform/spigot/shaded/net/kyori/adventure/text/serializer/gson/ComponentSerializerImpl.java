package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.gson;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.Map.Entry;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.BlockNBTComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.ComponentBuilder;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.EntityNBTComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.KeybindComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.NBTComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.NBTComponentBuilder;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.ObjectComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.ScoreComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.SelectorComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.StorageNBTComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.TextComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.TranslatableComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.TranslationArgument;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.Style;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.object.ObjectContents;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.object.PlayerHeadObjectContents;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.object.SpriteObjectContents;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.json.JSONOptions;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.option.OptionState;
import org.jspecify.annotations.Nullable;

final class ComponentSerializerImpl extends TypeAdapter<Component> {
   static final Type COMPONENT_LIST_TYPE = (new TypeToken<List<Component>>() {
   }).getType();
   static final Type TRANSLATABLE_ARGUMENT_LIST_TYPE = (new TypeToken<List<TranslationArgument>>() {
   }).getType();
   static final Type PROPERTY_LIST_TYPE = (new TypeToken<List<PlayerHeadObjectContents.ProfileProperty>>() {
   }).getType();
   private final boolean emitCompactTextComponent;
   private final Gson gson;

   static TypeAdapter<Component> create(final OptionState features, final Gson gson) {
      return new ComponentSerializerImpl(features.value(JSONOptions.EMIT_COMPACT_TEXT_COMPONENT), gson).nullSafe();
   }

   private ComponentSerializerImpl(final boolean emitCompactTextComponent, final Gson gson) {
      this.emitCompactTextComponent = emitCompactTextComponent;
      this.gson = gson;
   }

   public Component read(final JsonReader in) throws IOException {
      JsonToken token = in.peek();
      if (couldBeRepresentedAsString(token)) {
         return Component.text(GsonHacks.readString(in));
      } else if (token == JsonToken.BEGIN_ARRAY) {
         ComponentBuilder<?, ?> parent = null;
         in.beginArray();

         while (in.hasNext()) {
            Component child = this.read(in);
            if (parent == null) {
               parent = child.toBuilder();
            } else {
               parent.append(child);
            }
         }

         if (parent == null) {
            throw notSureHowToDeserialize(in.getPath());
         } else {
            in.endArray();
            return parent.build();
         }
      } else if (token != JsonToken.BEGIN_OBJECT) {
         throw notSureHowToDeserialize(in.getPath());
      } else {
         JsonObject style = new JsonObject();
         List<Component> extra = List.of();
         String text = null;
         String translate = null;
         String translateFallback = null;
         List<TranslationArgument> translateWith = null;
         String scoreName = null;
         String scoreObjective = null;
         String scoreValue = null;
         String selector = null;
         String keybind = null;
         String nbt = null;
         boolean nbtInterpret = false;
         BlockNBTComponent.Pos nbtBlock = null;
         String nbtEntity = null;
         Key nbtStorage = null;
         boolean nbtPlain = false;
         Component separator = null;
         Key atlas = null;
         Key sprite = null;
         PlayerHeadObjectContents.Builder playerHeadContents = null;
         boolean playerHeadContentsHasProfile = false;
         Component objectFallback = null;
         in.beginObject();

         while (in.hasNext()) {
            String fieldName = in.nextName();
            switch (fieldName) {
               case "text":
                  text = GsonHacks.readString(in);
                  break;
               case "translate":
                  translate = in.nextString();
                  break;
               case "fallback":
                  JsonToken peek = in.peek();
                  if (couldBeRepresentedAsString(peek)) {
                     translateFallback = GsonHacks.readString(in);
                     objectFallback = Component.text(translateFallback);
                  } else {
                     if (peek != JsonToken.BEGIN_OBJECT && peek != JsonToken.BEGIN_ARRAY) {
                        throw notSureHowToDeserialize(in.getPath());
                     }

                     objectFallback = this.read(in);
                  }
                  break;
               case "with":
                  translateWith = (List<TranslationArgument>)this.gson.fromJson(in, TRANSLATABLE_ARGUMENT_LIST_TYPE);
                  break;
               case "score":
                  in.beginObject();

                  while (in.hasNext()) {
                     String scoreFieldName = in.nextName();
                     switch (scoreFieldName) {
                        case "name":
                           scoreName = in.nextString();
                           break;
                        case "objective":
                           scoreObjective = in.nextString();
                           break;
                        case "value":
                           scoreValue = in.nextString();
                           break;
                        default:
                           in.skipValue();
                     }
                  }

                  if (scoreName == null || scoreObjective == null) {
                     throw new JsonParseException("A score component requires a name and objective");
                  }

                  in.endObject();
                  break;
               case "selector":
                  selector = in.nextString();
                  break;
               case "keybind":
                  keybind = in.nextString();
                  break;
               case "nbt":
                  nbt = in.nextString();
                  break;
               case "interpret":
                  nbtInterpret = in.nextBoolean();
                  break;
               case "block":
                  nbtBlock = (BlockNBTComponent.Pos)this.gson.fromJson(in, SerializerFactory.BLOCK_NBT_POS_TYPE);
                  break;
               case "entity":
                  nbtEntity = in.nextString();
                  break;
               case "storage":
                  nbtStorage = (Key)this.gson.fromJson(in, SerializerFactory.KEY_TYPE);
                  break;
               case "plain":
                  nbtPlain = in.nextBoolean();
                  break;
               case "extra":
                  extra = (List<Component>)this.gson.fromJson(in, COMPONENT_LIST_TYPE);
                  break;
               case "separator":
                  separator = this.read(in);
                  break;
               case "atlas":
                  atlas = (Key)this.gson.fromJson(in, SerializerFactory.KEY_TYPE);
                  break;
               case "sprite":
                  sprite = (Key)this.gson.fromJson(in, SerializerFactory.KEY_TYPE);
                  break;
               case "player":
                  if (playerHeadContents == null) {
                     playerHeadContents = ObjectContents.playerHead();
                  }

                  JsonToken playerToken = in.peek();
                  if (playerToken == JsonToken.STRING) {
                     playerHeadContentsHasProfile = true;
                     playerHeadContents.name(in.nextString());
                  } else {
                     if (playerToken != JsonToken.BEGIN_OBJECT) {
                        in.skipValue();
                        break;
                     }

                     playerHeadContentsHasProfile = true;
                     in.beginObject();

                     while (in.hasNext()) {
                        String playerHeadFieldName = in.nextName();
                        switch (playerHeadFieldName) {
                           case "name":
                              playerHeadContents.name(in.nextString());
                              break;
                           case "id":
                              playerHeadContents.id((UUID)this.gson.fromJson(in, SerializerFactory.UUID_TYPE));
                              break;
                           case "properties":
                              JsonToken propertyToken = in.peek();
                              if (propertyToken == JsonToken.BEGIN_ARRAY) {
                                 playerHeadContents.profileProperties(
                                    (Collection<? extends PlayerHeadObjectContents.ProfileProperty>)this.gson.fromJson(in, PROPERTY_LIST_TYPE)
                                 );
                              } else {
                                 if (propertyToken != JsonToken.BEGIN_OBJECT) {
                                    in.skipValue();
                                    continue;
                                 }

                                 in.beginObject();

                                 while (in.hasNext()) {
                                    String propertyName = in.nextName();
                                    in.beginArray();

                                    while (in.hasNext()) {
                                       playerHeadContents.profileProperty(PlayerHeadObjectContents.property(propertyName, in.nextString()));
                                    }

                                    in.endArray();
                                 }

                                 in.endObject();
                              }
                              break;
                           case "texture":
                              playerHeadContents.texture((Key)this.gson.fromJson(in, SerializerFactory.KEY_TYPE));
                              break;
                           default:
                              in.skipValue();
                        }
                     }

                     in.endObject();
                  }
                  break;
               case "hat":
                  if (playerHeadContents == null) {
                     playerHeadContents = ObjectContents.playerHead();
                  }

                  playerHeadContents.hat(in.nextBoolean());
                  break;
               default:
                  style.add(fieldName, (JsonElement)this.gson.fromJson(in, JsonElement.class));
            }
         }

         ComponentBuilder<?, ?> builder;
         if (text != null) {
            builder = Component.text().content(text);
         } else if (translate != null) {
            if (translateWith != null) {
               builder = Component.translatable().key(translate).fallback(translateFallback).arguments(translateWith);
            } else {
               builder = Component.translatable().key(translate).fallback(translateFallback);
            }
         } else if (scoreName != null && scoreObjective != null) {
            if (scoreValue == null) {
               builder = Component.score().name(scoreName).objective(scoreObjective);
            } else {
               builder = Component.score().name(scoreName).objective(scoreObjective).value(scoreValue);
            }
         } else if (selector != null) {
            builder = Component.selector().pattern(selector).separator(separator);
         } else if (keybind != null) {
            builder = Component.keybind().keybind(keybind);
         } else if (nbt != null) {
            if (nbtBlock != null) {
               builder = nbt(Component.blockNBT(), nbt, nbtInterpret, separator, nbtPlain).pos(nbtBlock);
            } else if (nbtEntity != null) {
               builder = nbt(Component.entityNBT(), nbt, nbtInterpret, separator, nbtPlain).selector(nbtEntity);
            } else {
               if (nbtStorage == null) {
                  throw notSureHowToDeserialize(in.getPath());
               }

               builder = nbt(Component.storageNBT(), nbt, nbtInterpret, separator, nbtPlain).storage(nbtStorage);
            }
         } else if (sprite != null) {
            builder = Component.object()
               .contents(ObjectContents.sprite(atlas != null ? atlas : SpriteObjectContents.DEFAULT_ATLAS, sprite))
               .fallback(objectFallback);
         } else {
            if (playerHeadContents == null || !playerHeadContentsHasProfile) {
               throw notSureHowToDeserialize(in.getPath());
            }

            builder = Component.object().contents(playerHeadContents.build()).fallback(objectFallback);
         }

         builder.style((Style)this.gson.fromJson(style, SerializerFactory.STYLE_TYPE)).append(extra);
         in.endObject();
         return builder.build();
      }
   }

   private static <C extends NBTComponent<C>, B extends NBTComponentBuilder<C, B>> B nbt(
      final B builder, final String nbt, final boolean interpret, @Nullable final Component separator, final boolean plain
   ) {
      if (plain && interpret) {
         throw new JsonParseException("Cannot have `plain` and `interpret` set to true at the same time");
      } else {
         return builder.nbtPath(nbt).interpret(interpret).separator(separator).plain(plain);
      }
   }

   public void write(final JsonWriter out, final Component value) throws IOException {
      if (value instanceof TextComponent tc && value.children().isEmpty() && !value.hasStyling() && this.emitCompactTextComponent) {
         out.value(tc.content());
         return;
      }

      out.beginObject();
      if (value.hasStyling()) {
         JsonElement style = this.gson.toJsonTree(value.style(), SerializerFactory.STYLE_TYPE);
         if (style.isJsonObject()) {
            for (Entry<String, JsonElement> entry : style.getAsJsonObject().entrySet()) {
               out.name(entry.getKey());
               this.gson.toJson(entry.getValue(), out);
            }
         }
      }

      if (!value.children().isEmpty()) {
         out.name("extra");
         this.gson.toJson(value.children(), COMPONENT_LIST_TYPE, out);
      }

      Objects.requireNonNull(value);
      label92:
      switch (value) {
         case TextComponent textComponent:
            out.name("text");
            out.value(textComponent.content());
            break;
         case TranslatableComponent translatable:
            out.name("translate");
            out.value(translatable.key());
            String fallback = translatable.fallback();
            if (fallback != null) {
               out.name("fallback");
               out.value(fallback);
            }

            if (!translatable.arguments().isEmpty()) {
               out.name("with");
               this.gson.toJson(translatable.arguments(), TRANSLATABLE_ARGUMENT_LIST_TYPE, out);
            }
            break;
         case ScoreComponent score:
            out.name("score");
            out.beginObject();
            out.name("name");
            out.value(score.name());
            out.name("objective");
            out.value(score.objective());
            if (score.value() != null) {
               out.name("value");
               out.value(score.value());
            }

            out.endObject();
            break;
         case SelectorComponent selector:
            out.name("selector");
            out.value(selector.pattern());
            this.serializeSeparator(out, selector.separator());
            break;
         case KeybindComponent keybindComponent:
            out.name("keybind");
            out.value(keybindComponent.keybind());
            break;
         case NBTComponent nbt:
            out.name("nbt");
            out.value(nbt.nbtPath());
            out.name("interpret");
            out.value(nbt.interpret());
            out.name("plain");
            out.value(nbt.plain());
            this.serializeSeparator(out, nbt.separator());
            Objects.requireNonNull(value);
            switch (value) {
               case BlockNBTComponent blockNBTComponent:
                  out.name("block");
                  this.gson.toJson(blockNBTComponent.pos(), SerializerFactory.BLOCK_NBT_POS_TYPE, out);
                  break label92;
               case EntityNBTComponent entityNBTComponent:
                  out.name("entity");
                  out.value(entityNBTComponent.selector());
                  break label92;
               case StorageNBTComponent storageNBTComponent:
                  out.name("storage");
                  this.gson.toJson(storageNBTComponent.storage(), SerializerFactory.KEY_TYPE, out);
                  break label92;
               default:
                  throw notSureHowToSerialize(value);
            }
         case ObjectComponent objectComponent:
            Component fallbackx = objectComponent.fallback();
            if (fallbackx != null) {
               out.name("fallback");
               this.write(out, fallbackx);
            }

            ObjectContents contents = objectComponent.contents();
            if (contents instanceof SpriteObjectContents spriteContents) {
               if (!spriteContents.atlas().equals(SpriteObjectContents.DEFAULT_ATLAS)) {
                  out.name("atlas");
                  this.gson.toJson(spriteContents.atlas(), SerializerFactory.KEY_TYPE, out);
               }

               out.name("sprite");
               this.gson.toJson(spriteContents.sprite(), SerializerFactory.KEY_TYPE, out);
            } else {
               if (!(contents instanceof PlayerHeadObjectContents playerHeadContents)) {
                  throw notSureHowToSerialize(value);
               }

               out.name("hat");
               out.value(playerHeadContents.hat());
               String playerName = playerHeadContents.name();
               UUID playerId = playerHeadContents.id();
               List<PlayerHeadObjectContents.ProfileProperty> properties = playerHeadContents.profileProperties();
               Key texture = playerHeadContents.texture();
               out.name("player");
               if (playerName != null && playerId == null && properties.isEmpty() && texture == null) {
                  out.value(playerName);
               } else {
                  out.beginObject();
                  if (playerName != null) {
                     out.name("name");
                     out.value(playerName);
                  }

                  if (playerId != null) {
                     out.name("id");
                     this.gson.toJson(playerId, SerializerFactory.UUID_TYPE, out);
                  }

                  if (!properties.isEmpty()) {
                     out.name("properties");
                     this.gson.toJson(properties, PROPERTY_LIST_TYPE, out);
                  }

                  if (texture != null) {
                     out.name("texture");
                     this.gson.toJson(texture, SerializerFactory.KEY_TYPE, out);
                  }

                  out.endObject();
               }
            }
            break;
         default:
            throw notSureHowToSerialize(value);
      }

      out.endObject();
   }

   private void serializeSeparator(final JsonWriter out, @Nullable final Component separator) throws IOException {
      if (separator != null) {
         out.name("separator");
         this.write(out, separator);
      }
   }

   private static boolean couldBeRepresentedAsString(final JsonToken type) {
      return type == JsonToken.STRING || type == JsonToken.NUMBER || type == JsonToken.BOOLEAN;
   }

   static JsonParseException notSureHowToDeserialize(final Object element) {
      return new JsonParseException("Don't know how to turn " + element + " into a Component");
   }

   private static IllegalArgumentException notSureHowToSerialize(final Component component) {
      return new IllegalArgumentException("Don't know how to serialize " + component + " as a Component");
   }
}
