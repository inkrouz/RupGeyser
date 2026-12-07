package org.geysermc.geyser.entity.type.living.monster.raid;

import org.cloudburstmc.protocol.bedrock.data.entity.EntityDataTypes;
import org.cloudburstmc.protocol.bedrock.data.entity.EntityFlag;
import org.geysermc.geyser.entity.VanillaEntities;
import org.geysermc.geyser.entity.spawn.EntitySpawnContext;
import org.geysermc.mcprotocollib.protocol.data.game.entity.metadata.type.ByteEntityMetadata;

public class SpellcasterIllagerEntity extends AbstractIllagerEntity {
   private static final int SUMMON_VEX_PARTICLE_COLOR = 11776972;
   private static final int ATTACK_PARTICLE_COLOR = 6704473;
   private static final int WOLOLO_PARTICLE_COLOR = 11763763;

   public SpellcasterIllagerEntity(EntitySpawnContext context) {
      super(context);
      this.setFlag(EntityFlag.BRIBED, this.javaDefinition == VanillaEntities.ILLUSIONER);
   }

   public void setSpellType(ByteEntityMetadata entityMetadata) {
      int spellType = entityMetadata.getPrimitiveValue();
      this.setFlag(EntityFlag.CASTING, spellType == 1 || spellType == 2 || spellType == 3);

      int rgbData = switch (spellType) {
         case 1 -> 11776972;
         case 2 -> 6704473;
         case 3 -> 11763763;
         default -> 0;
      };
      this.metadata.put(EntityDataTypes.EVOKER_SPELL_CASTING_COLOR, rgbData);
   }
}
