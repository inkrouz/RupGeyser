package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.gson;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import java.util.Objects;
import java.util.Optional;
import java.util.ServiceLoader;
import java.util.function.Consumer;
import java.util.function.UnaryOperator;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.json.JSONOptions;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.json.LegacyHoverEventSerializer;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.util.Services;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.option.OptionState;
import org.jspecify.annotations.Nullable;

final class GsonComponentSerializerImpl implements GsonComponentSerializer {
   private static final Optional<GsonComponentSerializer.Provider> SERVICE = Services.service(
      ServiceLoader.load(GsonComponentSerializer.Provider.class, GsonComponentSerializer.Provider.class.getClassLoader()),
      GsonComponentSerializer.Provider.class
   );
   static final Consumer<GsonComponentSerializer.Builder> BUILDER = SERVICE.map(GsonComponentSerializer.Provider::builder).orElseGet(() -> builder -> {
      });
   private final Gson serializer;
   private final UnaryOperator<GsonBuilder> populator;
   @Nullable
   private final LegacyHoverEventSerializer legacyHoverSerializer;
   private final OptionState flags;

   GsonComponentSerializerImpl(final OptionState flags, @Nullable final LegacyHoverEventSerializer legacyHoverSerializer) {
      this.flags = flags;
      this.legacyHoverSerializer = legacyHoverSerializer;
      this.populator = builder -> {
         builder.registerTypeAdapterFactory(new SerializerFactory(flags, legacyHoverSerializer));
         return builder;
      };
      this.serializer = this.populator.apply(new GsonBuilder().disableHtmlEscaping()).create();
   }

   @Override
   public Gson serializer() {
      return this.serializer;
   }

   @Override
   public UnaryOperator<GsonBuilder> populator() {
      return this.populator;
   }

   public Component deserialize(final String string) {
      return (Component)("null".equals(string) ? Component.text("null") : (Component)this.serializer().fromJson(string, Component.class));
   }

   @Nullable
   public Component deserializeOr(@Nullable final String input, @Nullable final Component fallback) {
      return input == null ? fallback : (Component)this.serializer().fromJson(input, Component.class);
   }

   public String serialize(final Component component) {
      return this.serializer().toJson(component);
   }

   @Override
   public Component deserializeFromTree(final JsonElement input) {
      return (Component)this.serializer().fromJson(input, Component.class);
   }

   @Override
   public JsonElement serializeToTree(final Component component) {
      return this.serializer().toJsonTree(component);
   }

   @Override
   public GsonComponentSerializer.Builder toBuilder() {
      return new GsonComponentSerializerImpl.BuilderImpl(this);
   }

   static final class BuilderImpl implements GsonComponentSerializer.Builder {
      private OptionState flags = JSONOptions.byDataVersion();
      @Nullable
      private LegacyHoverEventSerializer legacyHoverSerializer;

      BuilderImpl() {
         GsonComponentSerializerImpl.BUILDER.accept(this);
      }

      BuilderImpl(final GsonComponentSerializerImpl serializer) {
         this();
         this.flags = serializer.flags;
         this.legacyHoverSerializer = serializer.legacyHoverSerializer;
      }

      @Override
      public GsonComponentSerializer.Builder options(final OptionState flags) {
         this.flags = Objects.requireNonNull(flags, "flags");
         return this;
      }

      @Override
      public GsonComponentSerializer.Builder editOptions(final Consumer<OptionState.Builder> optionEditor) {
         OptionState.Builder builder = JSONOptions.schema().stateBuilder().values(this.flags);
         Objects.requireNonNull(optionEditor, "flagEditor").accept(builder);
         this.flags = builder.build();
         return this;
      }

      @Override
      public GsonComponentSerializer.Builder legacyHoverEventSerializer(@Nullable final LegacyHoverEventSerializer serializer) {
         this.legacyHoverSerializer = serializer;
         return this;
      }

      @Override
      public GsonComponentSerializer build() {
         return new GsonComponentSerializerImpl(this.flags, this.legacyHoverSerializer);
      }
   }

   static final class Instances {
      static final GsonComponentSerializer INSTANCE = GsonComponentSerializerImpl.SERVICE
         .map(GsonComponentSerializer.Provider::gson)
         .orElseGet(() -> new GsonComponentSerializerImpl(JSONOptions.byDataVersion(), null));
      static final GsonComponentSerializer LEGACY_INSTANCE = GsonComponentSerializerImpl.SERVICE
         .map(GsonComponentSerializer.Provider::gsonLegacy)
         .orElseGet(() -> new GsonComponentSerializerImpl(JSONOptions.byDataVersion().at(2525), null));
   }
}
