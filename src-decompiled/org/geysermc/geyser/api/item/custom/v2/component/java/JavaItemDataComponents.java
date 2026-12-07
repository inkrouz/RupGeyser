package org.geysermc.geyser.api.item.custom.v2.component.java;

import java.util.function.Predicate;
import org.geysermc.geyser.api.GeyserApi;
import org.geysermc.geyser.api.item.custom.v2.component.ItemDataComponent;
import org.geysermc.geyser.api.util.Identifier;

public interface JavaItemDataComponents {
   ItemDataComponent<JavaConsumable> CONSUMABLE = create("consumable");
   ItemDataComponent<JavaEquippable> EQUIPPABLE = create("equippable");
   ItemDataComponent<JavaFoodProperties> FOOD = create("food");
   ItemDataComponent<Integer> MAX_DAMAGE = create("max_damage", i -> i >= 0);
   ItemDataComponent<Integer> MAX_STACK_SIZE = create("max_stack_size", i -> i >= 1 && i <= 99);
   ItemDataComponent<JavaUseCooldown> USE_COOLDOWN = create("use_cooldown");
   ItemDataComponent<Integer> ENCHANTABLE = create("enchantable", i -> i >= 0);
   ItemDataComponent<JavaTool> TOOL = create("tool");
   ItemDataComponent<JavaRepairable> REPAIRABLE = create("repairable");
   ItemDataComponent<Boolean> ENCHANTMENT_GLINT_OVERRIDE = create("enchantment_glint_override");
   ItemDataComponent<JavaAttackRange> ATTACK_RANGE = create("attack_range");
   ItemDataComponent<JavaKineticWeapon> KINETIC_WEAPON = create("kinetic_weapon");
   ItemDataComponent<JavaPiercingWeapon> PIERCING_WEAPON = create("piercing_weapon");
   ItemDataComponent<JavaSwingAnimation> SWING_ANIMATION = create("swing_animation");
   ItemDataComponent<JavaUseEffects> USE_EFFECTS = create("use_effects");

   private static <T> ItemDataComponent<T> create(String id) {
      return create(id, t -> true);
   }

   private static <T> ItemDataComponent<T> create(String id, Predicate<T> consumer) {
      return GeyserApi.api().provider(ItemDataComponent.class, Identifier.of(id), consumer, true);
   }
}
