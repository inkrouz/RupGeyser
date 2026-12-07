package org.geysermc.geyser.registry.type;

import lombok.Generated;

public class PaletteItem {
   String name;
   int id;
   int version;
   boolean componentBased;

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public int getId() {
      return this.id;
   }

   @Generated
   public int getVersion() {
      return this.version;
   }

   @Generated
   public boolean isComponentBased() {
      return this.componentBased;
   }

   @Generated
   public void setName(final String name) {
      this.name = name;
   }

   @Generated
   public void setId(final int id) {
      this.id = id;
   }

   @Generated
   public void setVersion(final int version) {
      this.version = version;
   }

   @Generated
   public void setComponentBased(final boolean componentBased) {
      this.componentBased = componentBased;
   }

   @Generated
   @Override
   public boolean equals(final Object o) {
      if (o == this) {
         return true;
      } else if (!(o instanceof PaletteItem other)) {
         return false;
      } else if (!other.canEqual(this)) {
         return false;
      } else if (this.getId() != other.getId()) {
         return false;
      } else if (this.getVersion() != other.getVersion()) {
         return false;
      } else if (this.isComponentBased() != other.isComponentBased()) {
         return false;
      } else {
         Object this$name = this.getName();
         Object other$name = other.getName();
         return this$name == null ? other$name == null : this$name.equals(other$name);
      }
   }

   @Generated
   protected boolean canEqual(final Object other) {
      return other instanceof PaletteItem;
   }

   @Generated
   @Override
   public int hashCode() {
      int PRIME = 59;
      int result = 1;
      result = result * 59 + this.getId();
      result = result * 59 + this.getVersion();
      result = result * 59 + (this.isComponentBased() ? 79 : 97);
      Object $name = this.getName();
      return result * 59 + ($name == null ? 43 : $name.hashCode());
   }

   @Generated
   @Override
   public String toString() {
      return "PaletteItem(name="
         + this.getName()
         + ", id="
         + this.getId()
         + ", version="
         + this.getVersion()
         + ", componentBased="
         + this.isComponentBased()
         + ")";
   }
}
