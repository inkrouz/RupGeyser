package org.geysermc.geyser.entity.type.living.animal;

public interface VariantIntHolder extends VariantHolder<VariantIntHolder.BuiltIn> {
   default void setBedrockVariant(VariantIntHolder.BuiltIn variant) {
      this.setBedrockVariantId(variant.ordinal());
   }

   void setBedrockVariantId(int bedrockId);

   public interface BuiltIn extends VariantHolder.BuiltIn {
      int ordinal();
   }
}
