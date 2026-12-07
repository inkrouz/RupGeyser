package org.geysermc.geyser.registry.mappings.versions.item;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.nio.file.Path;
import java.util.Set;
import java.util.function.BiConsumer;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.item.custom.CustomItemData;
import org.geysermc.geyser.api.item.custom.CustomItemOptions;
import org.geysermc.geyser.api.item.custom.CustomRenderOffsets;
import org.geysermc.geyser.api.item.custom.v2.CustomItemDefinition;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.item.GeyserCustomItemData;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import org.geysermc.geyser.registry.mappings.MappingsReader;

@Deprecated
public class ItemMappingsReader_v1 implements MappingsReader<Identifier, CustomItemDefinition> {
   @Override
   public void read(Path file, JsonObject mappings, BiConsumer<Identifier, CustomItemDefinition> consumer) {
      mappings.entrySet().forEach(entry -> {
         if (entry.getValue() instanceof JsonArray array) {
            array.forEach(data -> {
               try {
                  Identifier vanillaItemIdentifier = Identifier.of((String)entry.getKey());
                  CustomItemDefinition customItemData = this.readItemMappingEntry(vanillaItemIdentifier, data);
                  consumer.accept(vanillaItemIdentifier, customItemData);
               } catch (InvalidCustomMappingsFileException var7) {
                  GeyserImpl.getInstance().getLogger().error("Error in registering items for custom mapping file: " + file.toString(), var7);
               }
            });
         }
      });
   }

   private CustomItemDefinition readItemMappingEntry(Identifier identifier, JsonElement element) throws InvalidCustomMappingsFileException {
      if (element != null && element.isJsonObject()) {
         JsonObject object = element.getAsJsonObject();
         JsonElement name = object.get("name");
         if (name != null && name.isJsonPrimitive() && !name.getAsString().isEmpty()) {
            CustomItemData.Builder customItemData = CustomItemData.builder().name(name.getAsString()).customItemOptions(this.readItemCustomItemOptions(object));
            if (object.has("display_name")) {
               customItemData.displayName(object.get("display_name").getAsString());
            }

            if (object.has("icon")) {
               customItemData.icon(object.get("icon").getAsString());
            }

            if (object.has("creative_category")) {
               customItemData.creativeCategory(object.get("creative_category").getAsInt());
            }

            if (object.has("creative_group")) {
               customItemData.creativeGroup(object.get("creative_group").getAsString());
            }

            if (object.has("allow_offhand")) {
               customItemData.allowOffhand(object.get("allow_offhand").getAsBoolean());
            }

            if (object.has("display_handheld")) {
               customItemData.displayHandheld(object.get("display_handheld").getAsBoolean());
            }

            if (object.has("texture_size")) {
               customItemData.textureSize(object.get("texture_size").getAsInt());
            }

            if (object.has("render_offsets")) {
               JsonObject tmpNode = object.getAsJsonObject("render_offsets");
               customItemData.renderOffsets(this.fromJsonObject(tmpNode));
            }

            if (object.get("tags") instanceof JsonArray tags) {
               Set<String> tagsSet = new ObjectOpenHashSet<>();
               tags.forEach(tag -> tagsSet.add(tag.getAsString()));
               customItemData.tags(tagsSet);
            }

            return ((GeyserCustomItemData)customItemData.build()).toDefinition(identifier).build();
         } else {
            throw new InvalidCustomMappingsFileException("An item entry has no name");
         }
      } else {
         throw new InvalidCustomMappingsFileException("Invalid item mappings entry");
      }
   }

   private CustomItemOptions readItemCustomItemOptions(JsonObject node) {
      CustomItemOptions.Builder customItemOptions = CustomItemOptions.builder();
      JsonElement customModelData = node.get("custom_model_data");
      if (customModelData != null && customModelData.isJsonPrimitive()) {
         customItemOptions.customModelData(customModelData.getAsInt());
      }

      JsonElement damagePredicate = node.get("damage_predicate");
      if (damagePredicate != null && damagePredicate.isJsonPrimitive()) {
         customItemOptions.damagePredicate(damagePredicate.getAsInt());
      }

      JsonElement unbreakable = node.get("unbreakable");
      if (unbreakable != null && unbreakable.isJsonPrimitive()) {
         customItemOptions.unbreakable(unbreakable.getAsBoolean());
      }

      JsonElement defaultItem = node.get("default");
      if (defaultItem != null && defaultItem.isJsonPrimitive()) {
         customItemOptions.defaultItem(defaultItem.getAsBoolean());
      }

      return customItemOptions.build();
   }

   @Nullable
   private CustomRenderOffsets fromJsonObject(JsonObject node) {
      return node == null ? null : new CustomRenderOffsets(this.getHandOffsets(node, "main_hand"), this.getHandOffsets(node, "off_hand"));
   }

   @Nullable
   private CustomRenderOffsets.Hand getHandOffsets(JsonObject node, String hand) {
      return node.get(hand) instanceof JsonObject tmpNode
         ? new CustomRenderOffsets.Hand(this.getPerspectiveOffsets(tmpNode, "first_person"), this.getPerspectiveOffsets(tmpNode, "third_person"))
         : null;
   }

   @Nullable
   private CustomRenderOffsets.Offset getPerspectiveOffsets(JsonObject node, String perspective) {
      return node.get(perspective) instanceof JsonObject tmpNode
         ? new CustomRenderOffsets.Offset(this.getOffsetXYZ(tmpNode, "position"), this.getOffsetXYZ(tmpNode, "rotation"), this.getOffsetXYZ(tmpNode, "scale"))
         : null;
   }

   @Nullable
   private CustomRenderOffsets.OffsetXYZ getOffsetXYZ(JsonObject node, String offsetType) {
      if (node.get(offsetType) instanceof JsonObject tmpNode) {
         return tmpNode.has("x") && tmpNode.has("y") && tmpNode.has("z")
            ? new CustomRenderOffsets.OffsetXYZ(tmpNode.get("x").getAsFloat(), tmpNode.get("y").getAsFloat(), tmpNode.get("z").getAsFloat())
            : null;
      } else {
         return null;
      }
   }
}
