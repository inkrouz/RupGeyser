package org.geysermc.geyser.item.hashing;

import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import org.geysermc.geyser.item.hashing.data.NbtComponentType;
import org.geysermc.geyser.item.hashing.data.ObjectContentsType;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.ComponentLike;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.KeybindComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.NBTComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.ObjectComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.ScoreComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.SelectorComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.TextComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.TranslatableComponent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.TranslationArgument;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.event.ClickEvent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.event.HoverEvent;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.NamedTextColor;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.ShadowColor;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.Style;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.StyleGetter;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.TextColor;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.format.TextDecoration;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.object.PlayerHeadObjectContents;

public interface ComponentHasher {
   MinecraftHasher<Component> COMPONENT = MinecraftHasher.lazyInitialize(new Supplier<MinecraftHasher<Component>>() {
      public MinecraftHasher<Component> get() {
         return ComponentHasher.ACTUAL_COMPONENT;
      }
   });
   MinecraftHasher<ComponentLike> COMPONENT_LIKE = COMPONENT.cast(ComponentLike::asComponent);
   MinecraftHasher<PlayerHeadObjectContents.ProfileProperty> PROFILE_PROPERTY = MinecraftHasher.mapBuilder(
      builder -> builder.accept("name", MinecraftHasher.STRING, PlayerHeadObjectContents.ProfileProperty::name)
            .accept("value", MinecraftHasher.STRING, PlayerHeadObjectContents.ProfileProperty::value)
            .accept("signature", MinecraftHasher.STRING, PlayerHeadObjectContents.ProfileProperty::signature)
   );
   MinecraftHasher<PlayerHeadObjectContents> RESOLVABLE_PROFILE = MinecraftHasher.mapBuilder(
      builder -> builder.optionalNullable("name", MinecraftHasher.STRING, PlayerHeadObjectContents::name)
            .optionalNullable("id", MinecraftHasher.UUID, PlayerHeadObjectContents::id)
            .optionalList("properties", PROFILE_PROPERTY, PlayerHeadObjectContents::profileProperties)
            .optionalNullable("texture", MinecraftHasher.KEY, PlayerHeadObjectContents::texture)
   );
   MinecraftHasher<NamedTextColor> NAMED_COLOR = MinecraftHasher.STRING.cast(NamedTextColor::toString);
   MinecraftHasher<TextColor> DIRECT_COLOR = MinecraftHasher.STRING.cast(TextColor::asHexString);
   MinecraftHasher<TextColor> COLOR = (value, encoder) -> value instanceof NamedTextColor named
         ? NAMED_COLOR.hash(named, encoder)
         : DIRECT_COLOR.hash(value, encoder);
   MinecraftHasher<TextDecoration.State> DECORATION_STATE = MinecraftHasher.BOOL.cast(state -> {
      return switch (state) {
         case NOT_SET -> null;
         case FALSE -> false;
         case TRUE -> true;
      };
   });
   MinecraftHasher<ClickEvent.Action<?>> CLICK_EVENT_ACTION = MinecraftHasher.STRING.cast(ClickEvent.Action::name);
   MinecraftHasher<ClickEvent.Payload.Text> CLICK_EVENT_TEXT_PAYLOAD = MinecraftHasher.STRING.cast(ClickEvent.Payload.Text::value);
   MinecraftHasher<ClickEvent.Payload.Int> CLICK_EVENT_INT_PAYLOAD = MinecraftHasher.INT.cast(ClickEvent.Payload.Int::integer);
   MinecraftHasher<ClickEvent<?>> CLICK_EVENT = CLICK_EVENT_ACTION.dispatch(
      "action",
      ClickEvent::action,
      action -> {
         Objects.requireNonNull(action);

         return switch (action) {
            case ClickEvent.Action.OpenUrl ignored -> builder -> builder.accept(
               "url", CLICK_EVENT_TEXT_PAYLOAD, event -> (ClickEvent.Payload.Text)event.payload()
            );
            case ClickEvent.Action.OpenFile ignoredx -> builder -> builder.accept(
               "path", CLICK_EVENT_TEXT_PAYLOAD, event -> (ClickEvent.Payload.Text)event.payload()
            );
            case ClickEvent.Action.RunCommand ignoredxx -> builder -> builder.accept(
               "command", CLICK_EVENT_TEXT_PAYLOAD, event -> (ClickEvent.Payload.Text)event.payload()
            );
            case ClickEvent.Action.SuggestCommand ignoredxxx -> builder -> builder.accept(
               "command", CLICK_EVENT_TEXT_PAYLOAD, event -> (ClickEvent.Payload.Text)event.payload()
            );
            case ClickEvent.Action.ChangePage ignoredxxxx -> builder -> builder.accept(
               "page", CLICK_EVENT_INT_PAYLOAD, event -> (ClickEvent.Payload.Int)event.payload()
            );
            case ClickEvent.Action.CopyToClipboard ignoredxxxxx -> builder -> builder.accept(
               "value", CLICK_EVENT_TEXT_PAYLOAD, event -> (ClickEvent.Payload.Text)event.payload()
            );
            case ClickEvent.Action.ShowDialog ignoredxxxxxx -> MapBuilder.unit();
            case ClickEvent.Action.Custom ignoredxxxxxxx -> MapBuilder.unit();
            default -> throw new MatchException(null, null);
         };
      }
   );
   MinecraftHasher<HoverEvent.Action<?>> HOVER_EVENT_ACTION = MinecraftHasher.STRING.cast(HoverEvent.Action::toString);
   MinecraftHasher<HoverEvent<?>> HOVER_EVENT = HOVER_EVENT_ACTION.dispatch(
      "action",
      HoverEvent::action,
      action -> {
         if (action == HoverEvent.Action.SHOW_TEXT) {
            return builder -> builder.accept("value", COMPONENT, event -> (Component)event.value());
         } else {
            return action == HoverEvent.Action.SHOW_ITEM
               ? builder -> builder.accept("id", MinecraftHasher.KEY, event -> ((HoverEvent.ShowItem)event.value()).item())
                     .accept("count", MinecraftHasher.INT, event -> ((HoverEvent.ShowItem)event.value()).count())
               : builder -> builder.accept("id", MinecraftHasher.KEY, event -> ((HoverEvent.ShowEntity)event.value()).type())
                     .accept("uuid", MinecraftHasher.UUID, event -> ((HoverEvent.ShowEntity)event.value()).id())
                     .optionalNullable("name", COMPONENT, event -> ((HoverEvent.ShowEntity)event.value()).name());
         }
      }
   );
   MapBuilder<Style> STYLE = builder -> builder.optionalNullable("color", COLOR, Style::color)
         .optionalNullable("shadow_color", MinecraftHasher.INT.cast(ShadowColor::value), StyleGetter::shadowColor)
         .optional("bold", DECORATION_STATE, style -> style.decoration(TextDecoration.BOLD), TextDecoration.State.NOT_SET)
         .optional("italic", DECORATION_STATE, style -> style.decoration(TextDecoration.ITALIC), TextDecoration.State.NOT_SET)
         .optional("underlined", DECORATION_STATE, style -> style.decoration(TextDecoration.UNDERLINED), TextDecoration.State.NOT_SET)
         .optional("strikethrough", DECORATION_STATE, style -> style.decoration(TextDecoration.STRIKETHROUGH), TextDecoration.State.NOT_SET)
         .optional("obfuscated", DECORATION_STATE, style -> style.decoration(TextDecoration.OBFUSCATED), TextDecoration.State.NOT_SET)
         .optionalNullable("click_event", CLICK_EVENT, Style::clickEvent)
         .optionalNullable("hover_event", HOVER_EVENT, Style::hoverEvent)
         .optionalNullable("insertion", MinecraftHasher.STRING, Style::insertion)
         .optionalNullable("font", MinecraftHasher.KEY, Style::font);
   MinecraftHasher<TextComponent> SIMPLE_TEXT_COMPONENT = MinecraftHasher.STRING.cast(TextComponent::content);
   MinecraftHasher<TextComponent> FULL_TEXT_COMPONENT = component(builder -> builder.accept("text", MinecraftHasher.STRING, TextComponent::content));
   MinecraftHasher<TextComponent> TEXT_COMPONENT = MinecraftHasher.dispatch(
      component -> component.children().isEmpty() && component.style().isEmpty() ? SIMPLE_TEXT_COMPONENT : FULL_TEXT_COMPONENT
   );
   MinecraftHasher<TranslatableComponent> TRANSLATABLE_COMPONENT = component(
      builder -> builder.accept("translate", MinecraftHasher.STRING, TranslatableComponent::key)
            .optionalNullable("fallback", MinecraftHasher.STRING, TranslatableComponent::fallback)
            .optionalList("with", COMPONENT_LIKE.cast(TranslationArgument::asTranslationArgument), TranslatableComponent::arguments)
   );
   MinecraftHasher<KeybindComponent> KEYBIND_COMPONENT = component(
      builder -> builder.accept("keybind", MinecraftHasher.STRING, component -> component.keybind())
   );
   MinecraftHasher<ScoreComponent> SCORE_COMPONENT = component(
      builder -> builder.accept(
            "score",
            Function.identity(),
            childBuilder -> childBuilder.accept("name", MinecraftHasher.STRING, ScoreComponent::name)
                  .accept("objective", MinecraftHasher.STRING, ScoreComponent::objective)
         )
   );
   MinecraftHasher<SelectorComponent> SELECTOR_COMPONENT = component(
      builder -> builder.accept("selector", MinecraftHasher.STRING, SelectorComponent::pattern)
            .optionalNullable("separator", COMPONENT, SelectorComponent::separator)
   );
   MinecraftHasher<NBTComponent<?>> NBT_COMPONENT = component(
      builder -> builder.accept("nbt", MinecraftHasher.STRING, NBTComponent::nbtPath)
            .optional("interpret", MinecraftHasher.BOOL, NBTComponent::interpret, false)
            .optionalNullable("separator", COMPONENT, NBTComponent::separator)
            .accept(NbtComponentType.NBT_COMPONENT_SOURCE_MAP_BUILDER, Function.identity())
   );
   MinecraftHasher<ObjectComponent> OBJECT_COMPONENT = component(
      builder -> builder.accept(ObjectContentsType.OBJECT_CONTENTS_MAP_BUILDER, ObjectComponent::contents)
   );
   MinecraftHasher<Component> ACTUAL_COMPONENT = (component, encoder) -> {
      if (component instanceof TextComponent text) {
         return TEXT_COMPONENT.hash(text, encoder);
      } else if (component instanceof TranslatableComponent translatable) {
         return TRANSLATABLE_COMPONENT.hash(translatable, encoder);
      } else if (component instanceof KeybindComponent keybind) {
         return KEYBIND_COMPONENT.hash(keybind, encoder);
      } else if (component instanceof ScoreComponent score) {
         return SCORE_COMPONENT.hash(score, encoder);
      } else if (component instanceof SelectorComponent selector) {
         return SELECTOR_COMPONENT.hash(selector, encoder);
      } else if (component instanceof NBTComponent<?> nbt) {
         return NBT_COMPONENT.hash(nbt, encoder);
      } else if (component instanceof ObjectComponent object) {
         return OBJECT_COMPONENT.hash(object, encoder);
      } else {
         throw new UnsupportedOperationException("Unimplemented component hasher: " + component);
      }
   };

   private static <T extends Component> MinecraftHasher<T> component(MapBuilder<T> componentBuilder) {
      return MinecraftHasher.mapBuilder(
         builder -> builder.accept(componentBuilder).accept(STYLE, Component::style).optionalList("extra", COMPONENT, Component::children)
      );
   }
}
