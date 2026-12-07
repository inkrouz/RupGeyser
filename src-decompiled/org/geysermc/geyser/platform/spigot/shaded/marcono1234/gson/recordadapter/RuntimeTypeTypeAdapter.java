package org.geysermc.geyser.platform.spigot.shaded.marcono1234.gson.recordadapter;

import com.google.gson.Gson;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import java.io.IOException;

class RuntimeTypeTypeAdapter<T> extends TypeAdapter<T> {
   private final Gson gson;
   private final TypeAdapter<T> delegate;

   RuntimeTypeTypeAdapter(Gson gson, TypeAdapter<T> delegate) {
      this.gson = gson;
      this.delegate = delegate;
   }

   public void write(JsonWriter out, T value) throws IOException {
      if (value == null) {
         this.delegate.write(out, null);
      } else {
         TypeAdapter<T> adapter = this.gson.getAdapter(TypeToken.get(value.getClass()));
         adapter.write(out, value);
      }
   }

   public T read(JsonReader in) throws IOException {
      return (T)this.delegate.read(in);
   }
}
