package org.geysermc.geyser.registry.loader;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.TypeAdapter;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import java.awt.Color;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.Map;
import org.cloudburstmc.protocol.bedrock.data.biome.BiomeDefinitionData;
import org.cloudburstmc.protocol.bedrock.data.biome.BiomeDefinitions;
import org.geysermc.geyser.GeyserImpl;

public class BiomeLoader implements RegistryLoader<String, BiomeDefinitions> {
   private final Gson GSON = new GsonBuilder().registerTypeAdapter(Color.class, new BiomeLoader.ColorTypeAdapter()).create();

   public BiomeDefinitions load(String input) {
      Type type = (new TypeToken<Map<String, BiomeDefinitionData>>() {
      }).getType();

      Map<String, BiomeDefinitionData> biomes;
      try (InputStream stream = GeyserImpl.getInstance().getBootstrap().getResourceOrThrow(input)) {
         biomes = (Map<String, BiomeDefinitionData>)this.GSON.fromJson(new InputStreamReader(stream), type);
      } catch (Exception var9) {
         throw new AssertionError("Unable to load Bedrock biomes!", var9);
      }

      return new BiomeDefinitions(biomes);
   }

   public static class ColorTypeAdapter extends TypeAdapter<Color> {
      public void write(JsonWriter out, Color color) throws IOException {
         if (color == null) {
            out.nullValue();
         } else {
            out.beginObject();
            out.name("r").value((long)color.getRed());
            out.name("g").value((long)color.getGreen());
            out.name("b").value((long)color.getBlue());
            out.name("a").value((long)color.getAlpha());
            out.endObject();
         }
      }

      public Color read(JsonReader in) throws IOException {
         if (in.peek() == JsonToken.NULL) {
            in.nextNull();
            return null;
         } else {
            int r = 0;
            int g = 0;
            int b = 0;
            int a = 255;
            in.beginObject();

            while (in.hasNext()) {
               String var6 = in.nextName();
               switch (var6) {
                  case "r":
                     r = in.nextInt();
                     break;
                  case "g":
                     g = in.nextInt();
                     break;
                  case "b":
                     b = in.nextInt();
                     break;
                  case "a":
                     a = in.nextInt();
                     break;
                  default:
                     in.skipValue();
               }
            }

            in.endObject();
            return new Color(r, g, b, a);
         }
      }
   }
}
