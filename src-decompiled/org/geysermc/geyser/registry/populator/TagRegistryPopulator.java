package org.geysermc.geyser.registry.populator;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import org.cloudburstmc.protocol.bedrock.codec.v1001.Bedrock_v1001;
import org.cloudburstmc.protocol.bedrock.codec.v2168.Bedrock_v2168;
import org.cloudburstmc.protocol.bedrock.codec.v2193.Bedrock_v2193;
import org.cloudburstmc.protocol.bedrock.codec.v786.Bedrock_v786;
import org.cloudburstmc.protocol.bedrock.codec.v800.Bedrock_v800;
import org.cloudburstmc.protocol.bedrock.codec.v818.Bedrock_v818;
import org.cloudburstmc.protocol.bedrock.codec.v819.Bedrock_v819;
import org.cloudburstmc.protocol.bedrock.codec.v827.Bedrock_v827;
import org.cloudburstmc.protocol.bedrock.codec.v844.Bedrock_v844;
import org.cloudburstmc.protocol.bedrock.codec.v859.Bedrock_v859;
import org.cloudburstmc.protocol.bedrock.codec.v860.Bedrock_v860;
import org.cloudburstmc.protocol.bedrock.codec.v898.Bedrock_v898;
import org.cloudburstmc.protocol.bedrock.codec.v924.Bedrock_v924;
import org.cloudburstmc.protocol.bedrock.codec.v944.Bedrock_v944;
import org.cloudburstmc.protocol.bedrock.codec.v975.Bedrock_v975;
import org.geysermc.geyser.GeyserBootstrap;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.Hash;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntArrayList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectIntPair;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.registry.type.ItemMappings;

public final class TagRegistryPopulator {
   private static final Gson GSON = new GsonBuilder().create();

   public static void populate() {
      Hash.Strategy<int[]> hashStrategy = new Hash.Strategy<int[]>() {
         public int hashCode(int[] o) {
            return Arrays.hashCode(o);
         }

         public boolean equals(int[] a, int[] b) {
            return Arrays.equals(a, b);
         }
      };
      List<ObjectIntPair<String>> paletteVersions = List.of(
         ObjectIntPair.of("1_21_70", Bedrock_v786.CODEC.getProtocolVersion()),
         ObjectIntPair.of("1_21_70", Bedrock_v800.CODEC.getProtocolVersion()),
         ObjectIntPair.of("1_21_90", Bedrock_v818.CODEC.getProtocolVersion()),
         ObjectIntPair.of("1_21_90", Bedrock_v819.CODEC.getProtocolVersion()),
         ObjectIntPair.of("1_21_100", Bedrock_v827.CODEC.getProtocolVersion()),
         ObjectIntPair.of("1_21_110", Bedrock_v844.CODEC.getProtocolVersion()),
         ObjectIntPair.of("1_21_120", Bedrock_v859.CODEC.getProtocolVersion()),
         ObjectIntPair.of("1_21_120", Bedrock_v860.CODEC.getProtocolVersion()),
         ObjectIntPair.of("1_21_130", Bedrock_v898.CODEC.getProtocolVersion()),
         ObjectIntPair.of("26_0", Bedrock_v924.CODEC.getProtocolVersion()),
         ObjectIntPair.of("26_10", Bedrock_v944.CODEC.getProtocolVersion()),
         ObjectIntPair.of("26_20", Bedrock_v975.CODEC.getProtocolVersion()),
         ObjectIntPair.of("26_30", Bedrock_v1001.CODEC.getProtocolVersion()),
         ObjectIntPair.of("26_30", Bedrock_v2168.CODEC.getProtocolVersion()),
         ObjectIntPair.of("26_30", Bedrock_v2193.CODEC.getProtocolVersion())
      );
      Type type = (new TypeToken<Map<String, List<String>>>() {
      }).getType();
      GeyserBootstrap bootstrap = GeyserImpl.getInstance().getBootstrap();

      for (ObjectIntPair<String> palette : paletteVersions) {
         ItemMappings mappings = Registries.ITEMS.forVersion(palette.rightInt());

         Map<String, List<String>> bedrockTags;
         try (InputStream stream = bootstrap.getResourceOrThrow(String.format("bedrock/item_tags.%s.json", palette.left()))) {
            bedrockTags = (Map<String, List<String>>)GSON.fromJson(new InputStreamReader(stream), type);
         } catch (Exception var22) {
            throw new AssertionError("Unable to load Bedrock runtime item IDs", var22);
         }

         Object2ObjectOpenCustomHashMap<int[], String> javaItemsToBedrockTag = new Object2ObjectOpenCustomHashMap<>(hashStrategy);

         for (Entry<String, List<String>> entry : bedrockTags.entrySet()) {
            List<String> value = entry.getValue();
            if (!value.isEmpty() && value.size() != 1) {
               IntList javaNetworkIds = new IntArrayList(value.size());

               for (int i = 0; i < value.size(); i++) {
                  String bedrockIdentifier = value.get(i);
                  Item javaItem = Registries.JAVA_ITEM_IDENTIFIERS.get(bedrockIdentifier);
                  if (javaItem == null) {
                     for (ItemMapping mapping : mappings.getItems()) {
                        if (mapping.getBedrockIdentifier().equals(bedrockIdentifier)) {
                           javaItem = mapping.getJavaItem();
                           break;
                        }
                     }
                  }

                  if (javaItem != null) {
                     javaNetworkIds.add(javaItem.javaId());
                  }
               }

               int[] javaNetworkIdArray = javaNetworkIds.toIntArray();
               Arrays.sort(javaNetworkIdArray);
               javaItemsToBedrockTag.put(javaNetworkIdArray, entry.getKey());
            }
         }

         javaItemsToBedrockTag.trim();
         Registries.TAGS.register(Integer.valueOf(palette.rightInt()), javaItemsToBedrockTag);
      }
   }
}
