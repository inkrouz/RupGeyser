package org.geysermc.geyser.registry.mappings.versions.block;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.GeyserImpl;
import org.geysermc.geyser.api.block.custom.CustomBlockData;
import org.geysermc.geyser.api.block.custom.CustomBlockPermutation;
import org.geysermc.geyser.api.block.custom.CustomBlockState;
import org.geysermc.geyser.api.block.custom.component.BoxComponent;
import org.geysermc.geyser.api.block.custom.component.CustomBlockComponents;
import org.geysermc.geyser.api.block.custom.component.GeometryComponent;
import org.geysermc.geyser.api.block.custom.component.MaterialInstance;
import org.geysermc.geyser.api.block.custom.component.PlacementConditions;
import org.geysermc.geyser.api.block.custom.component.TransformationComponent;
import org.geysermc.geyser.api.util.CreativeCategory;
import org.geysermc.geyser.item.exception.InvalidCustomMappingsFileException;
import org.geysermc.geyser.level.block.GeyserCustomBlockComponents;
import org.geysermc.geyser.level.block.GeyserCustomBlockData;
import org.geysermc.geyser.level.block.GeyserGeometryComponent;
import org.geysermc.geyser.level.block.GeyserMaterialInstance;
import org.geysermc.geyser.level.physics.BoundingBox;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import org.geysermc.geyser.registry.BlockRegistries;
import org.geysermc.geyser.registry.mappings.MappingsReader;
import org.geysermc.geyser.registry.mappings.util.CustomBlockMapping;
import org.geysermc.geyser.translator.collision.BlockCollision;
import org.geysermc.geyser.util.BlockUtils;
import org.geysermc.geyser.util.MathUtils;
import org.geysermc.geyser.util.MinecraftKey;

public class BlockMappingsReader_v1 implements MappingsReader<String, CustomBlockMapping> {
   @Override
   public void read(Path file, JsonObject mappings, BiConsumer<String, CustomBlockMapping> consumer) {
      mappings.entrySet().forEach(entry -> {
         if (entry.getValue() instanceof JsonObject jsonObject) {
            try {
               String identifier = MinecraftKey.key((String)entry.getKey()).asString();
               CustomBlockMapping customBlockMapping = this.readBlockMappingEntry(identifier, jsonObject);
               consumer.accept(identifier, customBlockMapping);
            } catch (Exception var7) {
               GeyserImpl.getInstance().getLogger().error("Error in registering blocks for custom mapping file: " + file.toString());
               GeyserImpl.getInstance().getLogger().error("due to entry: " + entry, var7);
            }
         }
      });
   }

   private CustomBlockMapping readBlockMappingEntry(String identifier, JsonElement element) throws InvalidCustomMappingsFileException {
      if (element != null && element.isJsonObject()) {
         JsonObject object = element.getAsJsonObject();
         String name = object.get("name").getAsString();
         if (name != null && !name.isEmpty()) {
            boolean includedInCreativeInventory = object.has("included_in_creative_inventory") && object.get("included_in_creative_inventory").getAsBoolean();
            CreativeCategory creativeCategory = CreativeCategory.NONE;
            if (object.has("creative_category")) {
               String categoryName = object.get("creative_category").getAsString();

               try {
                  creativeCategory = CreativeCategory.valueOf(categoryName.toUpperCase());
               } catch (IllegalArgumentException var15) {
                  throw new InvalidCustomMappingsFileException("Invalid creative category \"" + categoryName + "\" for block \"" + name + "\"");
               }
            }

            String creativeGroup = "";
            if (object.has("creative_group")) {
               creativeGroup = object.get("creative_group").getAsString();
            }

            boolean onlyOverrideStates = object.has("only_override_states") && object.get("only_override_states").getAsBoolean();
            CustomBlockData.Builder customBlockDataBuilder = new GeyserCustomBlockData.Builder()
               .name(name)
               .includedInCreativeInventory(includedInCreativeInventory)
               .creativeCategory(creativeCategory)
               .creativeGroup(creativeGroup);
            if (BlockRegistries.JAVA_BLOCK_STATE_IDENTIFIER_TO_ID.get().containsKey(identifier)) {
               CustomBlockComponents componentsMapping = this.createCustomBlockComponentsMapping(object, identifier, name);
               CustomBlockData blockData = customBlockDataBuilder.components(componentsMapping).build();
               return new CustomBlockMapping(blockData, Map.of(identifier, blockData.defaultBlockState()), identifier, !onlyOverrideStates);
            } else {
               Map<String, CustomBlockComponents> componentsMap = new LinkedHashMap<>();
               if (object.get("state_overrides") instanceof JsonObject stateOverrides) {
                  for (Entry<String, JsonElement> overrideEntry : stateOverrides.entrySet()) {
                     String state = identifier + "[" + overrideEntry.getKey() + "]";
                     if (!BlockRegistries.JAVA_BLOCK_STATE_IDENTIFIER_TO_ID.get().containsKey(state)) {
                        throw new InvalidCustomMappingsFileException("Unknown Java block state: " + state + " for state_overrides.");
                     }

                     componentsMap.put(state, this.createCustomBlockComponentsMapping(overrideEntry.getValue(), state, name));
                  }
               }

               if (componentsMap.isEmpty() && onlyOverrideStates) {
                  throw new InvalidCustomMappingsFileException(
                     "Block entry for " + identifier + " has only_override_states set to true, but has no state_overrides."
                  );
               } else {
                  if (!onlyOverrideStates) {
                     BlockRegistries.JAVA_BLOCK_STATE_IDENTIFIER_TO_ID
                        .get()
                        .keySet()
                        .stream()
                        .filter(s -> s.startsWith(identifier + "["))
                        .filter(Predicate.not(componentsMap::containsKey))
                        .forEach(statex -> componentsMap.put(statex, this.createCustomBlockComponentsMapping(object, statex, name)));
                  }

                  if (componentsMap.isEmpty()) {
                     throw new InvalidCustomMappingsFileException("Unknown Java block: " + identifier);
                  } else {
                     String firstState = componentsMap.keySet().iterator().next();
                     customBlockDataBuilder.components(this.createCustomBlockComponentsMapping(object, firstState, name));
                     return this.createCustomBlockMapping(customBlockDataBuilder, componentsMap, identifier, !onlyOverrideStates);
                  }
               }
            }
         } else {
            throw new InvalidCustomMappingsFileException("A block entry has no name");
         }
      } else {
         throw new InvalidCustomMappingsFileException("Invalid block mappings entry:" + element);
      }
   }

   private CustomBlockMapping createCustomBlockMapping(
      CustomBlockData.Builder customBlockDataBuilder, Map<String, CustomBlockComponents> componentsMap, String identifier, boolean overrideItem
   ) {
      Map<String, LinkedHashSet<String>> valuesMap = new Object2ObjectOpenHashMap<>();
      List<CustomBlockPermutation> permutations = new ArrayList<>();
      Map<String, Function<CustomBlockState.Builder, CustomBlockState>> blockStateBuilders = new Object2ObjectOpenHashMap<>();

      for (Entry<String, CustomBlockComponents> entry : componentsMap.entrySet()) {
         String state = entry.getKey();
         String[] pairs = this.splitStateString(state);
         String[] conditions = new String[pairs.length];
         Function<CustomBlockState.Builder, CustomBlockState.Builder> blockStateBuilder = Function.identity();

         for (int i = 0; i < pairs.length; i++) {
            String[] parts = pairs[i].split("=");
            String property = parts[0];
            String value = parts[1];
            valuesMap.computeIfAbsent(property, k -> new LinkedHashSet<>()).add(value);
            conditions[i] = String.format("q.block_property('%s') == '%s'", property, value);
            blockStateBuilder = blockStateBuilder.andThen(builder -> builder.stringProperty(property, value));
         }

         permutations.add(new CustomBlockPermutation(entry.getValue(), String.join(" && ", conditions)));
         blockStateBuilders.put(state, blockStateBuilder.andThen(CustomBlockState.Builder::build));
      }

      valuesMap.forEach((key, valuex) -> customBlockDataBuilder.stringProperty(key, new ArrayList<>(valuex)));
      CustomBlockData customBlockData = customBlockDataBuilder.permutations(permutations).build();
      Map<String, CustomBlockState> states = blockStateBuilders.entrySet()
         .stream()
         .collect(Collectors.toMap(Entry::getKey, e -> e.getValue().apply(customBlockData.blockStateBuilder())));
      return new CustomBlockMapping(customBlockData, states, identifier, overrideItem);
   }

   private CustomBlockComponents createCustomBlockComponentsMapping(JsonElement element, String stateKey, String name) {
      int id = BlockRegistries.JAVA_BLOCK_STATE_IDENTIFIER_TO_ID.getOrDefault(stateKey, Integer.valueOf(-1));
      Set<BoxComponent> collisionBoxes = this.createCollisionBoxes(id);
      CustomBlockComponents.Builder builder = new GeyserCustomBlockComponents.Builder()
         .collisionBoxes(collisionBoxes)
         .selectionBox(this.createSelectionBox(id));
      if (element instanceof JsonObject node) {
         BoxComponent selectionBox = this.readBoxComponent(node.get("selection_box"));
         if (selectionBox != null) {
            builder.selectionBox(selectionBox);
         }

         Set<BoxComponent> customCollisionBoxes = this.createBoxComponents(node.get("collision_box"));
         if (customCollisionBoxes != null) {
            collisionBoxes = customCollisionBoxes;
            builder.collisionBoxes(customCollisionBoxes);
         }

         BoxComponent extendedCollisionBox = this.readBoxComponent(node.get("extended_collision_box"));
         if (extendedCollisionBox != null) {
            GeyserImpl.getInstance()
               .getLogger()
               .warning(
                  "Extended collision boxes are deprecated and will be removed in a future version. Please increase the height using collision boxes instead."
               );
            float mappedOriginY = extendedCollisionBox.originY() + 16.0F;
            float mappedSizeY = extendedCollisionBox.sizeY();
            if (mappedOriginY >= 24.0F) {
               mappedOriginY = 16.0F;
               mappedSizeY = 8.0F;
            } else if (mappedOriginY + mappedSizeY > 24.0F) {
               mappedSizeY = Math.min(mappedSizeY, 24.0F - mappedOriginY);
            }

            BoxComponent mapped = new BoxComponent(
               extendedCollisionBox.originX(),
               mappedOriginY,
               extendedCollisionBox.originZ(),
               extendedCollisionBox.sizeX(),
               mappedSizeY,
               extendedCollisionBox.sizeZ()
            );
            collisionBoxes.add(mapped);
            builder.collisionBoxes(collisionBoxes);
         }

         float destructibleByMining = Float.MAX_VALUE;
         if (node.has("destructible_by_mining")) {
            destructibleByMining = node.get("destructible_by_mining").getAsFloat();
         }

         builder.destructibleByMining(destructibleByMining);
         if (node.has("geometry")) {
            if (node.get("geometry").isJsonPrimitive()) {
               builder.geometry(new GeyserGeometryComponent.Builder().identifier(node.get("geometry").getAsString()).build());
            } else {
               JsonObject geometry = node.getAsJsonObject("geometry");
               GeometryComponent.Builder geometryBuilder = new GeyserGeometryComponent.Builder();
               if (geometry.has("identifier")) {
                  geometryBuilder.identifier(geometry.get("identifier").getAsString());
               }

               if (geometry.has("bone_visibility") && geometry.get("bone_visibility") instanceof JsonObject boneVisibility) {
                  Map<String, String> boneVisibilityMap = new Object2ObjectOpenHashMap<>();
                  boneVisibility.entrySet().forEach(entry -> {
                     String key;
                     String var10000;
                     label15: {
                        key = (String)entry.getKey();
                        if (entry.getValue() instanceof JsonPrimitive primitive && primitive.isBoolean()) {
                           var10000 = ((JsonElement)entry.getValue()).getAsBoolean() ? "1" : "0";
                           break label15;
                        }

                        var10000 = ((JsonElement)entry.getValue()).getAsString();
                     }

                     String value = var10000;
                     boneVisibilityMap.put(key, value);
                  });
                  geometryBuilder.boneVisibility(boneVisibilityMap);
               }

               builder.geometry(geometryBuilder.build());
            }
         }

         String displayName = name;
         if (node.has("display_name")) {
            displayName = node.get("display_name").getAsString();
         }

         builder.displayName(displayName);
         if (node.has("friction")) {
            builder.friction(node.get("friction").getAsFloat());
         }

         if (node.has("light_emission")) {
            builder.lightEmission(node.get("light_emission").getAsInt());
         }

         if (node.has("light_dampening")) {
            builder.lightDampening(node.get("light_dampening").getAsInt());
         }

         boolean placeAir = true;
         if (node.has("place_air")) {
            placeAir = node.get("place_air").getAsBoolean();
         }

         builder.placeAir(placeAir);
         if (node.has("transformation")) {
            JsonObject transformation = node.getAsJsonObject("transformation");
            int rotationX = 0;
            int rotationY = 0;
            int rotationZ = 0;
            float scaleX = 1.0F;
            float scaleY = 1.0F;
            float scaleZ = 1.0F;
            float transformX = 0.0F;
            float transformY = 0.0F;
            float transformZ = 0.0F;
            if (transformation.has("rotation")) {
               JsonArray rotation = transformation.getAsJsonArray("rotation");
               rotationX = rotation.get(0).getAsInt();
               rotationY = rotation.get(1).getAsInt();
               rotationZ = rotation.get(2).getAsInt();
            }

            if (transformation.has("scale")) {
               JsonArray scale = transformation.getAsJsonArray("scale");
               scaleX = scale.get(0).getAsFloat();
               scaleY = scale.get(1).getAsFloat();
               scaleZ = scale.get(2).getAsFloat();
            }

            if (transformation.has("translation")) {
               JsonArray translation = transformation.getAsJsonArray("translation");
               transformX = translation.get(0).getAsFloat();
               transformY = translation.get(1).getAsFloat();
               transformZ = translation.get(2).getAsFloat();
            }

            builder.transformation(new TransformationComponent(rotationX, rotationY, rotationZ, scaleX, scaleY, scaleZ, transformX, transformY, transformZ));
         }

         if (node.has("unit_cube")) {
            builder.geometry(GeometryComponent.builder().identifier("minecraft:geometry.full_block").build());
         }

         if (node.has("material_instances") && node.get("material_instances") instanceof JsonObject materialInstances) {
            materialInstances.entrySet().forEach(entry -> {
               String key = (String)entry.getKey();
               if (entry.getValue() instanceof JsonObject value) {
                  MaterialInstance materialInstance = this.createMaterialInstanceComponent(value);
                  builder.materialInstance(key, materialInstance);
               }
            });
         }

         if (node.get("placement_filter") instanceof JsonObject placementFilter && placementFilter.get("conditions") instanceof JsonArray conditions) {
            List<PlacementConditions> filter = this.createPlacementFilterComponent(conditions);
            builder.placementFilter(filter);
         }

         if (node.get("tags") instanceof JsonArray tags) {
            Set<String> tagsSet = new ObjectOpenHashSet<>();
            tags.forEach(tag -> tagsSet.add(tag.getAsString()));
            builder.tags(tagsSet);
         }

         return builder.build();
      } else {
         return builder.build();
      }
   }

   private BoxComponent createSelectionBox(int javaId) {
      BoundingBox[] shapes = BlockRegistries.SHAPES.get(javaId);
      if (shapes != null && shapes.length != 0) {
         float minX = 5.0F;
         float minY = 5.0F;
         float minZ = 5.0F;
         float maxX = -5.0F;
         float maxY = -5.0F;
         float maxZ = -5.0F;

         for (BoundingBox boundingBox : shapes) {
            double offsetX = boundingBox.getSizeX() * 0.5;
            double offsetY = boundingBox.getSizeY() * 0.5;
            double offsetZ = boundingBox.getSizeZ() * 0.5;
            minX = Math.min(minX, (float)(boundingBox.getMiddleX() - offsetX));
            minY = Math.min(minY, (float)(boundingBox.getMiddleY() - offsetY));
            minZ = Math.min(minZ, (float)(boundingBox.getMiddleZ() - offsetZ));
            maxX = Math.max(maxX, (float)(boundingBox.getMiddleX() + offsetX));
            maxY = Math.max(maxY, (float)(boundingBox.getMiddleY() + offsetY));
            maxZ = Math.max(maxZ, (float)(boundingBox.getMiddleZ() + offsetZ));
         }

         minX = MathUtils.clamp(minX, 0.0F, 1.0F);
         minY = MathUtils.clamp(minY, 0.0F, 1.0F);
         minZ = MathUtils.clamp(minZ, 0.0F, 1.0F);
         maxX = MathUtils.clamp(maxX, 0.0F, 1.0F);
         maxY = MathUtils.clamp(maxY, 0.0F, 1.0F);
         maxZ = MathUtils.clamp(maxZ, 0.0F, 1.0F);
         return new BoxComponent(
            16.0F * (1.0F - maxX) - 8.0F, 16.0F * minY, 16.0F * minZ - 8.0F, 16.0F * (maxX - minX), 16.0F * (maxY - minY), 16.0F * (maxZ - minZ)
         );
      } else {
         return BoxComponent.emptyBox();
      }
   }

   private Set<BoxComponent> createCollisionBoxes(int javaId) {
      BlockCollision blockCollision = BlockUtils.getCollision(javaId);
      if (blockCollision == null) {
         HashSet<BoxComponent> boxes = new HashSet<>(1);
         boxes.add(BoxComponent.emptyBox());
         return boxes;
      } else {
         BoundingBox[] boundingBoxes = blockCollision.getBoundingBoxes();
         HashSet<BoxComponent> boxes = new HashSet<>(boundingBoxes != null && boundingBoxes.length != 0 ? boundingBoxes.length : 1);
         if (boundingBoxes != null && boundingBoxes.length != 0) {
            for (BoundingBox boundingBox : boundingBoxes) {
               double offsetX = boundingBox.getSizeX() * 0.5;
               double offsetY = boundingBox.getSizeY() * 0.5;
               double offsetZ = boundingBox.getSizeZ() * 0.5;
               float minX = MathUtils.clamp((float)(boundingBox.getMiddleX() - offsetX), 0.0F, 1.0F);
               float minY = MathUtils.clamp((float)(boundingBox.getMiddleY() - offsetY), 0.0F, 1.0F);
               float minZ = MathUtils.clamp((float)(boundingBox.getMiddleZ() - offsetZ), 0.0F, 1.0F);
               float maxX = MathUtils.clamp((float)(boundingBox.getMiddleX() + offsetX), 0.0F, 1.0F);
               float maxY = MathUtils.clamp((float)(boundingBox.getMiddleY() + offsetY), 0.0F, 1.5F);
               float maxZ = MathUtils.clamp((float)(boundingBox.getMiddleZ() + offsetZ), 0.0F, 1.0F);
               boxes.add(
                  new BoxComponent(
                     16.0F * (1.0F - maxX) - 8.0F, 16.0F * minY, 16.0F * minZ - 8.0F, 16.0F * (maxX - minX), 16.0F * (maxY - minY), 16.0F * (maxZ - minZ)
                  )
               );
            }

            return boxes;
         } else {
            boxes.add(BoxComponent.emptyBox());
            return boxes;
         }
      }
   }

   @Nullable
   private Set<BoxComponent> createBoxComponents(JsonElement element) {
      if (element instanceof JsonArray array) {
         Set<BoxComponent> components = new HashSet<>();

         for (JsonElement box : array) {
            BoxComponent boxComponent = this.readBoxComponent(box);
            if (boxComponent != null) {
               components.add(boxComponent);
            }
         }

         return components.isEmpty() ? null : components;
      } else if (element instanceof JsonObject) {
         Set<BoxComponent> components = new HashSet<>();
         BoxComponent component = this.readBoxComponent(element);
         if (component != null) {
            components.add(component);
            return components;
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   @Nullable
   private BoxComponent readBoxComponent(JsonElement element) {
      if (element instanceof JsonObject node && node.has("origin") && node.has("size")) {
         JsonArray origin = node.getAsJsonArray("origin");
         float originX = origin.get(0).getAsFloat();
         float originY = origin.get(1).getAsFloat();
         float originZ = origin.get(2).getAsFloat();
         JsonArray size = node.getAsJsonArray("size");
         float sizeX = size.get(0).getAsFloat();
         float sizeY = size.get(1).getAsFloat();
         float sizeZ = size.get(2).getAsFloat();
         return new BoxComponent(originX, originY, originZ, sizeX, sizeY, sizeZ);
      }

      return null;
   }

   private MaterialInstance createMaterialInstanceComponent(JsonObject node) {
      String texture = null;
      if (node.has("texture")) {
         texture = node.get("texture").getAsString();
      }

      String renderMethod = "opaque";
      if (node.has("render_method")) {
         renderMethod = node.get("render_method").getAsString();
      }

      boolean faceDimming = true;
      if (node.has("face_dimming")) {
         faceDimming = node.get("face_dimming").getAsBoolean();
      }

      float ambientOcclusion = 1.0F;
      if (node.has("ambient_occlusion")) {
         JsonPrimitive value = node.get("ambient_occlusion").getAsJsonPrimitive();
         ambientOcclusion = value.isBoolean() ? (value.getAsBoolean() ? 1.0F : 0.0F) : value.getAsFloat();
      }

      return new GeyserMaterialInstance.Builder()
         .texture(texture)
         .renderMethod(renderMethod)
         .faceDimming(faceDimming)
         .ambientOcclusionExponent(ambientOcclusion)
         .build();
   }

   private List<PlacementConditions> createPlacementFilterComponent(JsonArray node) {
      List<PlacementConditions> conditions = new ArrayList<>();
      node.forEach(json -> {
         if (json instanceof JsonObject condition) {
            EnumSet faces = EnumSet.noneOf(PlacementConditions.Face.class);
            if (condition.has("allowed_faces") && condition.get("allowed_faces") instanceof JsonArray allowedFaces) {
               allowedFaces.forEach(face -> faces.add(PlacementConditions.Face.valueOf(face.getAsString().toUpperCase())));
            }

            LinkedHashMap<String, PlacementConditions.BlockFilterType> blockFilters = new LinkedHashMap<>();
            if (condition.has("block_filter") && condition.get("block_filter") instanceof JsonArray blockFilter) {
               blockFilter.forEach(filter -> {
                  if (filter instanceof JsonObject jsonObject) {
                     if (jsonObject.has("tags")) {
                        JsonElement tags = jsonObject.get("tags");
                        blockFilters.put(tags.getAsString(), PlacementConditions.BlockFilterType.TAG);
                     }
                  } else if (filter instanceof JsonPrimitive primitive && primitive.isString()) {
                     blockFilters.put(filter.getAsString(), PlacementConditions.BlockFilterType.BLOCK);
                  }
               });
            }

            conditions.add(new PlacementConditions(faces, blockFilters));
         }
      });
      return conditions;
   }

   private String[] splitStateString(String state) {
      int openBracketIndex = state.indexOf("[");
      String states = state.substring(openBracketIndex + 1, state.length() - 1);
      return states.split(",");
   }
}
