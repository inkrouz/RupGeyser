package org.geysermc.geyser.inventory.recipe;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.cloudburstmc.protocol.bedrock.data.inventory.ItemData;
import org.cloudburstmc.protocol.bedrock.data.inventory.crafting.recipe.MultiRecipeData;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.DefaultDescriptor;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemDescriptorWithCount;
import org.cloudburstmc.protocol.bedrock.data.inventory.descriptor.ItemTagDescriptor;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.inventory.item.Potion;
import org.geysermc.geyser.item.Items;
import org.geysermc.geyser.item.type.BedrockRequiresTagItem;
import org.geysermc.geyser.item.type.Item;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.Pair;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntComparators;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntList;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntObjectMutablePair;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.ints.IntObjectPair;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.geysermc.geyser.registry.Registries;
import org.geysermc.geyser.registry.type.ItemMapping;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.session.cache.registry.JavaRegistries;
import org.geysermc.geyser.session.cache.tags.Tag;
import org.geysermc.geyser.translator.item.ItemTranslator;
import org.geysermc.geyser.util.InventoryUtils;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.CompositeSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.DyedSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.EmptySlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.ItemSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.ItemStackSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.OnlyWithComponentSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.SlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.TagSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.WithAnyPotionSlotDisplay;
import org.geysermc.mcprotocollib.protocol.data.game.recipe.display.slot.WithRemainderSlotDisplay;

public class RecipeUtil {
   public static final List<MultiRecipeData> CARTOGRAPHY_RECIPES = List.of(
      MultiRecipeData.of(UUID.fromString("8b36268c-1829-483c-a0f1-993b7156a8f2"), ++InventoryUtils.LAST_RECIPE_NET_ID),
      MultiRecipeData.of(UUID.fromString("442d85ed-8272-4543-a6f1-418f90ded05d"), ++InventoryUtils.LAST_RECIPE_NET_ID),
      MultiRecipeData.of(UUID.fromString("98c84b38-1085-46bd-b1ce-dd38c159e6cc"), ++InventoryUtils.LAST_RECIPE_NET_ID),
      MultiRecipeData.of(UUID.fromString("602234e4-cac1-4353-8bb7-b1ebff70024b"), ++InventoryUtils.LAST_RECIPE_NET_ID)
   );
   private static final ThreadLocal<IntObjectPair<Map<int[], List<ItemDescriptorWithCount>>>> TAG_TO_ITEM_DESCRIPTOR_CACHE = ThreadLocal.withInitial(
      () -> IntObjectMutablePair.of(0, new Object2ObjectOpenHashMap<>())
   );

   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   public static List<ItemDescriptorWithCount> translateToInput(GeyserSession session, SlotDisplay slotDisplay) {
      if (slotDisplay instanceof EmptySlotDisplay) {
         return Collections.singletonList(ItemDescriptorWithCount.EMPTY);
      } else {
         Throwable var46;
         if (slotDisplay instanceof CompositeSlotDisplay composite) {
            if (composite.contents().size() == 1) {
               return translateToInput(session, composite.contents().getFirst());
            }

            int[] items = new int[composite.contents().size()];
            List<SlotDisplay> contents = composite.contents();
            int i = 0;

            while (true) {
               if (i >= contents.size()) {
                  Arrays.sort(items);
                  List<ItemDescriptorWithCount> tagDescriptor = lookupBedrockTag(session, items);
                  if (tagDescriptor != null) {
                     return tagDescriptor;
                  }

                  return fallbackCompositeMapping(session, composite);
               }

               SlotDisplay subDisplay = contents.get(i);
               int id;
               if (subDisplay instanceof ItemSlotDisplay var8) {
                  ItemSlotDisplay var10000 = var8;

                  try {
                     var47 = var10000.item();
                  } catch (Throwable var14) {
                     var46 = var14;
                     boolean var10001 = false;
                     break;
                  }

                  int var12 = var47;
                  id = var12;
               } else if (subDisplay instanceof ItemStackSlotDisplay var10) {
                  ItemStackSlotDisplay var48 = var10;

                  try {
                     var49 = var48.itemStack();
                  } catch (Throwable var13) {
                     var46 = var13;
                     boolean var64 = false;
                     break;
                  }

                  ItemStack var45 = var49;
                  if (var45.getAmount() == 1 && var45.getDataComponentsPatch() == null) {
                     id = var45.getId();
                  } else {
                     id = -1;
                  }
               } else {
                  id = -1;
               }

               if (id == -1) {
                  return fallbackCompositeMapping(session, composite);
               }

               items[i] = id;
               i++;
            }
         } else {
            if (slotDisplay instanceof WithRemainderSlotDisplay remainder) {
               return translateToInput(session, remainder.input());
            }

            label171:
            if (slotDisplay instanceof ItemSlotDisplay var23) {
               ItemSlotDisplay var50 = var23;

               try {
                  var51 = var50.item();
               } catch (Throwable var15) {
                  var46 = var15;
                  boolean var65 = false;
                  break label171;
               }

               int var31 = var51;
               return Collections.singletonList(fromItem(session, var31));
            } else {
               label170:
               if (slotDisplay instanceof ItemStackSlotDisplay var24) {
                  ItemStackSlotDisplay var52 = var24;

                  try {
                     var53 = var52.itemStack();
                  } catch (Throwable var16) {
                     var46 = var16;
                     boolean var66 = false;
                     break label170;
                  }

                  ItemStack var32 = var53;
                  ItemData item = ItemTranslator.translateToBedrock(session, var32);
                  return Collections.singletonList(ItemDescriptorWithCount.fromItem(item));
               } else {
                  label169:
                  if (slotDisplay instanceof TagSlotDisplay var25) {
                     TagSlotDisplay var54 = var25;

                     try {
                        var55 = var54.tag();
                     } catch (Throwable var17) {
                        var46 = var17;
                        boolean var67 = false;
                        break label169;
                     }

                     Key var34 = var55;
                     IntList items = session.getTagCache().getRaw(new Tag<>(JavaRegistries.ITEM, var34));
                     if (items != null && !items.isEmpty()) {
                        if (items.size() == 1) {
                           return Collections.singletonList(fromItem(session, items.getInt(0)));
                        }

                        if (TAG_TO_ITEM_DESCRIPTOR_CACHE.get().firstInt() != session.protocolVersion()) {
                           TAG_TO_ITEM_DESCRIPTOR_CACHE.get().first(session.protocolVersion()).second().clear();
                        }

                        return TAG_TO_ITEM_DESCRIPTOR_CACHE.get().second().computeIfAbsent(items.toIntArray(), key -> {
                           List<ItemDescriptorWithCount> tagDescriptor = lookupBedrockTag(session, key);
                           if (tagDescriptor != null) {
                              return tagDescriptor;
                           } else {
                              Set<ItemDescriptorWithCount> itemDescriptorsx = new HashSet<>();

                              for (int item : key) {
                                 itemDescriptorsx.add(fromItem(session, item));
                              }

                              return List.copyOf(itemDescriptorsx);
                           }
                        });
                     }

                     return Collections.singletonList(ItemDescriptorWithCount.EMPTY);
                  } else {
                     label168:
                     if (slotDisplay instanceof OnlyWithComponentSlotDisplay var26) {
                        OnlyWithComponentSlotDisplay var56 = var26;

                        try {
                           var57 = var56.source();
                        } catch (Throwable var19) {
                           var46 = var19;
                           boolean var68 = false;
                           break label168;
                        }

                        SlotDisplay var39 = var57;
                        OnlyWithComponentSlotDisplay var58 = var26;

                        try {
                           var58.component();
                        } catch (Throwable var18) {
                           var46 = var18;
                           boolean var69 = false;
                           break label168;
                        }

                        return translateToInput(session, var39);
                     } else {
                        label167:
                        if (slotDisplay instanceof DyedSlotDisplay var27) {
                           DyedSlotDisplay var59 = var27;

                           try {
                              var59.dye();
                           } catch (Throwable var21) {
                              var46 = var21;
                              boolean var70 = false;
                              break label167;
                           }

                           DyedSlotDisplay var60 = var27;

                           try {
                              var61 = var60.target();
                           } catch (Throwable var20) {
                              var46 = var20;
                              boolean var71 = false;
                              break label167;
                           }

                           SlotDisplay var40 = var61;
                           return translateToInput(session, var40);
                        } else {
                           label187: {
                              if (!(slotDisplay instanceof WithAnyPotionSlotDisplay var28)) {
                                 session.getGeyser().getLogger().warning("Unimplemented slot display type for input: " + slotDisplay);
                                 return null;
                              }

                              WithAnyPotionSlotDisplay var62 = var28;

                              try {
                                 var63 = var62.display();
                              } catch (Throwable var22) {
                                 var46 = var22;
                                 boolean var72 = false;
                                 break label187;
                              }

                              SlotDisplay var36 = var63;
                              GeyserItemStack stack = GeyserItemStack.from(session, var36);
                              List<ItemDescriptorWithCount> itemDescriptors = new ArrayList<>();

                              for (Potion potion : Potion.VALUES) {
                                 stack.getOrCreateComponents().put(DataComponentTypes.POTION_CONTENTS, potion.toComponent());
                                 itemDescriptors.add(ItemDescriptorWithCount.fromItem(ItemTranslator.translateToBedrock(session, stack)));
                              }

                              return Collections.unmodifiableList(itemDescriptors);
                           }
                        }
                     }
                  }
               }
            }
         }

         Throwable var29 = var46;
         throw new MatchException(var29.toString(), var29);
      }
   }

   // $VF: Inserted dummy exception handlers to handle obfuscated exceptions
   @Nullable
   public static Pair<Item, ItemData> translateToOutput(GeyserSession session, SlotDisplay slotDisplay) {
      if (slotDisplay instanceof EmptySlotDisplay) {
         return null;
      } else {
         Throwable var11;
         label46:
         if (slotDisplay instanceof ItemSlotDisplay stack) {
            ItemSlotDisplay var10000 = stack;

            try {
               var12 = var10000.item();
            } catch (Throwable var5) {
               var11 = var5;
               boolean var10001 = false;
               break label46;
            }

            int var4 = var12;
            return Pair.of(Registries.JAVA_ITEMS.get(var4), ItemTranslator.translateToBedrock(session, new ItemStack(var4)));
         } else {
            label51: {
               if (!(slotDisplay instanceof ItemStackSlotDisplay var7)) {
                  if (!(slotDisplay instanceof DyedSlotDisplay)
                     && !(slotDisplay instanceof OnlyWithComponentSlotDisplay)
                     && !(slotDisplay instanceof WithAnyPotionSlotDisplay)) {
                     session.getGeyser().getLogger().warning("Unimplemented slot display type for output: " + slotDisplay);
                     return null;
                  }

                  GeyserItemStack stack = GeyserItemStack.from(session, slotDisplay);
                  return stack.isEmpty() ? null : Pair.of(stack.asItem(), ItemTranslator.translateToBedrock(session, stack));
               }

               ItemStackSlotDisplay var13 = var7;

               try {
                  var14 = var13.itemStack();
               } catch (Throwable var6) {
                  var11 = var6;
                  boolean var15 = false;
                  break label51;
               }

               ItemStack var10 = var14;
               return Pair.of(Registries.JAVA_ITEMS.get(var10.getId()), ItemTranslator.translateToBedrock(session, var10));
            }
         }

         Throwable var8 = var11;
         throw new MatchException(var8.toString(), var8);
      }
   }

   private static ItemDescriptorWithCount fromItem(GeyserSession session, int item) {
      if (item == Items.AIR_ID) {
         return ItemDescriptorWithCount.EMPTY;
      } else {
         ItemMapping mapping = session.getItemMappings().getMapping(item);
         return new ItemDescriptorWithCount(new DefaultDescriptor(mapping.getBedrockDefinition(), mapping.getBedrockData()), 1);
      }
   }

   @Nullable
   private static List<ItemDescriptorWithCount> lookupBedrockTag(GeyserSession session, int[] items) {
      Object2ObjectMap<int[], String> bedrockTags = Registries.TAGS.forVersion(session.getUpstream().getProtocolVersion());
      String bedrockTag = bedrockTags.get(items);
      return bedrockTag != null ? Collections.singletonList(new ItemDescriptorWithCount(new ItemTagDescriptor(bedrockTag), 1)) : null;
   }

   private static List<ItemDescriptorWithCount> fallbackCompositeMapping(GeyserSession session, CompositeSlotDisplay composite) {
      return composite.contents()
         .stream()
         .map(subDisplay -> translateToInput(session, subDisplay))
         .filter(Objects::nonNull)
         .flatMap(Collection::stream)
         .toList();
   }

   public static Pair<List<List<ItemDescriptorWithCount>>, ItemData> combinations(GeyserSession session, SlotDisplay result, List<SlotDisplay> ingredients) {
      Pair<Item, ItemData> pair = translateToOutput(session, result);
      if (pair != null && pair.right().isValid()) {
         ItemData output = pair.right();
         if (!(pair.left() instanceof BedrockRequiresTagItem)) {
            output = output.toBuilder().tag(null).build();
         }

         boolean empty = true;
         boolean complexInputs = false;
         List<List<ItemDescriptorWithCount>> inputs = new ArrayList<>(ingredients.size());

         for (SlotDisplay input : ingredients) {
            List<ItemDescriptorWithCount> translated = translateToInput(session, input);
            if (translated != null) {
               inputs.add(translated);
               if (translated.size() != 1 || translated.getFirst() != ItemDescriptorWithCount.EMPTY) {
                  empty = false;
               }

               complexInputs |= translated.size() > 1;
            }
         }

         if (empty) {
            return null;
         } else {
            if (complexInputs) {
               long size = 1L;

               for (List<ItemDescriptorWithCount> list : inputs) {
                  size *= (long)list.size();
                  if (size > 500L) {
                     complexInputs = false;
                     break;
                  }
               }

               if (complexInputs) {
                  return Pair.of(Lists.cartesianProduct(inputs), output);
               }
            }

            int totalSimpleRecipes = inputs.stream().mapToInt(List::size).max().orElse(1);
            inputs = inputs.stream()
               .map(descriptors -> descriptors.stream().sorted(RecipeUtil.ItemDescriptorWithCountComparator.INSTANCE).collect(Collectors.toList()))
               .collect(Collectors.toList());
            List<List<ItemDescriptorWithCount>> finalRecipes = new ArrayList<>(totalSimpleRecipes);

            for (int i = 0; i < totalSimpleRecipes; i++) {
               int current = i;
               finalRecipes.add(inputs.stream().map(descriptors -> descriptors.size() > current ? descriptors.get(current) : descriptors.getFirst()).toList());
            }

            return Pair.of(finalRecipes, output);
         }
      } else {
         return null;
      }
   }

   private static class ItemDescriptorWithCountComparator implements Comparator<ItemDescriptorWithCount> {
      static RecipeUtil.ItemDescriptorWithCountComparator INSTANCE = new RecipeUtil.ItemDescriptorWithCountComparator();

      public int compare(ItemDescriptorWithCount o1, ItemDescriptorWithCount o2) {
         String tag1 = null;
         String tag2 = null;
         if (o1.getDescriptor() instanceof ItemTagDescriptor itemTagDescriptor) {
            tag1 = itemTagDescriptor.getItemTag();
         }

         if (o2.getDescriptor() instanceof ItemTagDescriptor itemTagDescriptor) {
            tag2 = itemTagDescriptor.getItemTag();
         }

         if (tag1 == null && tag2 == null) {
            if (o1.getDescriptor() instanceof DefaultDescriptor defaultDescriptor1 && o2.getDescriptor() instanceof DefaultDescriptor defaultDescriptor2) {
               return IntComparators.NATURAL_COMPARATOR.compare(defaultDescriptor1.getItemId().getRuntimeId(), defaultDescriptor2.getItemId().getRuntimeId());
            }

            throw new IllegalStateException("Unable to compare unknown item descriptors: " + o1 + " and " + o2);
         } else if (tag1 != null && tag2 != null) {
            return tag1.compareTo(tag2);
         } else {
            return tag1 != null ? -1 : 1;
         }
      }
   }
}
