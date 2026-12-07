package org.geysermc.geyser.session.dialog.input;

import java.util.Optional;
import org.cloudburstmc.nbt.NbtMap;
import org.cloudburstmc.nbt.NbtMapBuilder;
import org.geysermc.cumulus.form.CustomForm.Builder;
import org.geysermc.cumulus.response.CustomFormResponse;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.util.MinecraftKey;

public class NumberRangeInput extends DialogInput<Float> {
   public static final Key TYPE = MinecraftKey.key("number_range");
   private final float start;
   private final float end;
   private final float initial;
   private final float step;

   public NumberRangeInput(Optional<GeyserSession> session, NbtMap map) {
      super(session, map);
      this.start = map.getFloat("start");
      this.end = map.getFloat("end");
      this.initial = map.getFloat("initial", this.start + (this.end - this.start) / 2.0F);
      this.step = map.getFloat("step", 1.0F);
   }

   @Override
   public void addComponent(Builder builder, Optional<Float> restored) {
      builder.slider(this.label, this.start, this.end, this.step, restored.orElse(this.initial));
   }

   public Float read(CustomFormResponse response) throws DialogInputParseException {
      return response.asSlider();
   }

   public String asSubstitution(Float value) {
      int rounded = value.intValue();
      return (float)rounded == value ? Integer.toString(rounded) : Float.toString(value);
   }

   public void addToMap(NbtMapBuilder builder, Float value) {
      builder.putFloat(this.key, value);
   }

   public Float defaultValue() {
      return this.initial;
   }
}
