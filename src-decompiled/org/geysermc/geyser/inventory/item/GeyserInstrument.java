package org.geysermc.geyser.inventory.item;

import java.util.Locale;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.nbt.NbtMap;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.registry.JavaRegistry;
import org.geysermc.geyser.session.cache.registry.RegistryEntryContext;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.geyser.util.SoundUtils;
import org.geysermc.mcprotocollib.protocol.data.game.Holder;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Instrument;
import org.geysermc.mcprotocollib.protocol.data.game.level.sound.BuiltinSound;

public interface GeyserInstrument {
   static GeyserInstrument read(RegistryEntryContext context) {
      NbtMap data = context.data();
      String soundEvent = SoundUtils.readSoundEvent(data, "instrument " + context.id());
      float range = data.getFloat("range");
      GeyserInstrument.BedrockInstrument bedrockInstrument = GeyserInstrument.BedrockInstrument.getByJavaIdentifier(context.id());
      return new GeyserInstrument.Impl(soundEvent, range, context.deserializeDescription(), bedrockInstrument);
   }

   String soundEvent();

   float range();

   String description();

   GeyserInstrument.BedrockInstrument bedrockInstrument();

   default int bedrockId() {
      GeyserInstrument.BedrockInstrument bedrockInstrument = this.bedrockInstrument();
      return bedrockInstrument != null ? bedrockInstrument.ordinal() : -1;
   }

   static int bedrockIdToJava(GeyserSession session, int id) {
      JavaRegistry<GeyserInstrument> instruments = session.getRegistryCache().registry(JavaRegistries.INSTRUMENT);
      GeyserInstrument.BedrockInstrument bedrockInstrument = GeyserInstrument.BedrockInstrument.getByBedrockId(id);
      if (bedrockInstrument != null) {
         for (int i = 0; i < instruments.values().size(); i++) {
            GeyserInstrument instrument = instruments.byId(i);
            if (instrument.bedrockInstrument() == bedrockInstrument) {
               return i;
            }
         }
      }

      return -1;
   }

   static GeyserInstrument fromComponent(GeyserSession session, Holder<Instrument> component) {
      if (component.isCustom()) {
         return new GeyserInstrument.Wrapper(component.custom(), session.locale());
      } else if (component.isId()) {
         return session.getRegistryCache().registry(JavaRegistries.INSTRUMENT).byId(component.id());
      } else {
         throw new IllegalStateException("Instrument must either be custom or have an id");
      }
   }

   public static enum BedrockInstrument {
      PONDER,
      SING,
      SEEK,
      FEEL,
      ADMIRE,
      CALL,
      YEARN,
      DREAM;

      private static final GeyserInstrument.BedrockInstrument[] VALUES = values();
      private final Key javaIdentifier = MinecraftKey.key(this.name().toLowerCase(Locale.ENGLISH) + "_goat_horn");

      @Nullable
      public static GeyserInstrument.BedrockInstrument getByJavaIdentifier(Key javaIdentifier) {
         for (GeyserInstrument.BedrockInstrument instrument : VALUES) {
            if (instrument.javaIdentifier.equals(javaIdentifier)) {
               return instrument;
            }
         }

         return null;
      }

      @Nullable
      public static GeyserInstrument.BedrockInstrument getByBedrockId(int bedrockId) {
         return bedrockId >= 0 && bedrockId < VALUES.length ? VALUES[bedrockId] : null;
      }
   }

   public static record Impl(String soundEvent, float range, String description, @Nullable GeyserInstrument.BedrockInstrument bedrockInstrument)
      implements GeyserInstrument {
   }

   public static record Wrapper(Instrument instrument, String locale) implements GeyserInstrument {
      @Override
      public String soundEvent() {
         return this.instrument.soundEvent().getName();
      }

      @Override
      public float range() {
         return this.instrument.range();
      }

      @Override
      public String description() {
         return MessageTranslator.convertMessageForTooltip(this.instrument.description(), this.locale);
      }

      @Override
      public GeyserInstrument.BedrockInstrument bedrockInstrument() {
         return this.instrument.soundEvent() instanceof BuiltinSound
            ? GeyserInstrument.BedrockInstrument.getByJavaIdentifier(MinecraftKey.key(this.instrument.soundEvent().getName()))
            : null;
      }
   }
}
