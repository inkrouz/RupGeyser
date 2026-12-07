package org.geysermc.geyser.translator.entity;

import java.util.function.BiConsumer;
import org.geysermc.geyser.entity.type.Entity;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.EntityMetadata;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.MetadataType;

public record EntityMetadataTranslator<E extends Entity, T, EM extends EntityMetadata<T, ? extends MetadataType<T>>>(
   MetadataType<T> acceptedType, BiConsumer<E, EM> translateFunction
) {
   public void translate(E entity, EM metadata) {
      this.translateFunction.accept(entity, metadata);
   }
}
