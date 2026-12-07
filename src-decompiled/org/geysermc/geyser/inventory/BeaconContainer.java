package org.geysermc.geyser.inventory;

import lombok.Generated;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.mcprotocollib.protocol.data.game.inventory.ContainerType;

public class BeaconContainer extends Container {
   private int primaryId;
   private int secondaryId;
   private int levels;

   public BeaconContainer(GeyserSession session, String title, int id, int size, ContainerType containerType) {
      super(session, title, id, size, containerType);
   }

   @Generated
   public int getPrimaryId() {
      return this.primaryId;
   }

   @Generated
   public int getSecondaryId() {
      return this.secondaryId;
   }

   @Generated
   public int getLevels() {
      return this.levels;
   }

   @Generated
   public void setPrimaryId(final int primaryId) {
      this.primaryId = primaryId;
   }

   @Generated
   public void setSecondaryId(final int secondaryId) {
      this.secondaryId = secondaryId;
   }

   @Generated
   public void setLevels(final int levels) {
      this.levels = levels;
   }
}
