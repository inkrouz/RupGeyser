package org.geysermc.geyser.registry.populator;

import com.google.common.collect.ImmutableMap;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import org.geysermc.geyser.GeyserBootstrap;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.item.components.resolvable.ResolvableComponent;
import org.geysermc.geyser.item.components.resolvable.ResolvableHolderComponent;
import org.geysermc.geyser.item.components.resolvable.ResolvableHolderReferenceComponent;
import org.geysermc.geyser.item.components.resolvable.ResolvableHolderSetComponent;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.util.MinecraftKey;
import org.geysermc.mcprotocollib.protocol.codec.MinecraftTypes;
import org.geysermc.mcprotocollib.protocol.data.game.Holder;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponent;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentType;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.HolderSet;

public final class DataComponentRegistryPopulator {
   public static void load() {
      GeyserBootstrap bootstrap = GeyserImpl.getInstance().getBootstrap();

      List<DataComponents> defaultComponents;
      try (InputStream stream = bootstrap.getResourceOrThrow("mappings/item_data_components.json")) {
         JsonElement rootElement = new JsonParser().parse(new InputStreamReader(stream));
         JsonArray jsonArray = rootElement.getAsJsonArray();
         defaultComponents = new ObjectArrayList<>(jsonArray.size());

         for (JsonElement element : jsonArray) {
            JsonObject entryObject = element.getAsJsonObject();
            JsonObject components = entryObject.getAsJsonObject("components");
            Map<DataComponentType<?>, DataComponent<?, ?>> map = new HashMap<>();

            for (Entry<String, JsonElement> componentEntry : components.entrySet()) {
               String encodedValue = componentEntry.getValue().getAsString();
               byte[] bytes = Base64.getDecoder().decode(encodedValue);
               ByteBuf buf = Unpooled.wrappedBuffer(bytes);
               int varInt = MinecraftTypes.readVarInt(buf);
               DataComponentType<?> dataComponentType = DataComponentTypes.from(varInt);
               DataComponent<?, ?> dataComponent = dataComponentType.readDataComponent(buf);
               map.put(dataComponentType, dataComponent);
            }

            defaultComponents.add(new DataComponents(ImmutableMap.copyOf(map)));
         }
      } catch (Exception var23) {
         throw new AssertionError("Unable to load or parse components", var23);
      }

      List<List<ResolvableComponent<?>>> resolvableComponents;
      try (InputStream stream = bootstrap.getResourceOrThrow("mappings/resolvable_item_data_components.json")) {
         JsonElement rootElement = new JsonParser().parse(new InputStreamReader(stream));
         JsonArray items = rootElement.getAsJsonObject().get("value").getAsJsonArray();
         resolvableComponents = new ObjectArrayList<>(items.size());

         for (JsonElement item : items) {
            JsonArray itemComponentArray = item.getAsJsonArray();
            List<ResolvableComponent<?>> itemComponents = new ObjectArrayList<>(itemComponentArray.size());

            for (JsonElement component : itemComponentArray) {
               itemComponents.add(parseComponent(component.getAsJsonObject()));
            }

            resolvableComponents.add(itemComponents);
         }
      } catch (Exception var21) {
         throw new AssertionError("Unable to load or parse resolvable components", var21);
      }

      Registries.DEFAULT_DATA_COMPONENTS.set(defaultComponents);
      Registries.RESOLVABLE_DEFAULT_DATA_COMPONENTS.set(resolvableComponents);
   }

   private static ResolvableComponent<?> parseComponent(JsonObject object) {
      String type = object.get("type").getAsString();
      DataComponentType<?> component = DataComponentTypes.fromKey(MinecraftKey.key(object.get("component").getAsString()));

      return (ResolvableComponent<?>)(switch (type) {
         case "holder" -> {
            boolean allowsDirectOverNetwork = object.get("allows_direct_over_network").getAsBoolean();
            yield allowsDirectOverNetwork
               ? ResolvableHolderComponent.parse((DataComponentType<Holder<?>>)component, object)
               : ResolvableHolderReferenceComponent.parse((DataComponentType<Integer>)component, object);
         }
         case "holder_set" -> ResolvableHolderSetComponent.parse((DataComponentType<HolderSet>)component, object);
         default -> throw new IllegalStateException("Don't know how to parse resolvable component of type " + type);
      });
   }
}
