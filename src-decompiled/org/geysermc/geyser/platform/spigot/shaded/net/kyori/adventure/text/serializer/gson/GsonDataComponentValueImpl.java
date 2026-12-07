package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.serializer.gson;

import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import java.util.Objects;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.event.DataComponentValue;
import org.jspecify.annotations.Nullable;

sealed class GsonDataComponentValueImpl implements GsonDataComponentValue permits GsonDataComponentValueImpl.RemovedGsonComponentValueImpl {
   private final JsonElement element;

   GsonDataComponentValueImpl(final JsonElement element) {
      this.element = element;
   }

   @Override
   public JsonElement element() {
      return this.element;
   }

   @Override
   public String toString() {
      return "GsonDataComponentValueImpl{element=" + this.element + "}";
   }

   @Override
   public boolean equals(@Nullable final Object other) {
      if (this == other) {
         return true;
      } else {
         return other instanceof GsonDataComponentValueImpl that ? Objects.equals(this.element, that.element) : false;
      }
   }

   @Override
   public int hashCode() {
      return Objects.hashCode(this.element);
   }

   static final class RemovedGsonComponentValueImpl extends GsonDataComponentValueImpl implements DataComponentValue.Removed {
      static final GsonDataComponentValueImpl.RemovedGsonComponentValueImpl INSTANCE = new GsonDataComponentValueImpl.RemovedGsonComponentValueImpl();

      private RemovedGsonComponentValueImpl() {
         super(JsonNull.INSTANCE);
      }
   }
}
