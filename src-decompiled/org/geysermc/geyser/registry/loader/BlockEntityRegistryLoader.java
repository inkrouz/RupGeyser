package org.geysermc.geyser.registry.loader;

import java.lang.reflect.InvocationTargetException;
import java.util.Map;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectMap;
import org.geysermc.geyser.platform.spigot.shaded.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.geysermc.geyser.translator.level.block.entity.BlockEntity;
import org.geysermc.geyser.translator.level.block.entity.BlockEntityTranslator;
import org.geysermc.geyser.translator.level.block.entity.EmptyBlockEntityTranslator;
import org.geysermc.geyser.util.AnnotationUtils;
import org.geysermc.mcprotocollib.protocol.data.game.level.block.BlockEntityType;

public class BlockEntityRegistryLoader implements RegistryLoader<String, Map<BlockEntityType, BlockEntityTranslator>> {
   public Map<BlockEntityType, BlockEntityTranslator> load(String input) {
      Object2ObjectMap<BlockEntityType, BlockEntityTranslator> entries = new Object2ObjectOpenHashMap<>();
      entries.defaultReturnValue(new EmptyBlockEntityTranslator());

      for (Class<?> clazz : AnnotationUtils.getGeneratedClassesForAnnotation(input)) {
         try {
            BlockEntity annotation = clazz.getAnnotation(BlockEntity.class);
            BlockEntityTranslator translator = (BlockEntityTranslator)clazz.getConstructor().newInstance();

            for (BlockEntityType type : annotation.type()) {
               entries.put(type, translator);
            }
         } catch (IllegalAccessException | NoSuchMethodException | InvocationTargetException | InstantiationException var11) {
            var11.printStackTrace();
         }
      }

      return entries;
   }
}
