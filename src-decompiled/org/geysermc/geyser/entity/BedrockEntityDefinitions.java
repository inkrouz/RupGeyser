package org.geysermc.geyser.entity;

import org.geysermc.geyser.api.util.Identifier;

public class BedrockEntityDefinitions {
   public static final BedrockEntityDefinition ARMOR_STAND = BedrockEntityDefinition.ofVanilla(Identifier.of("armor_stand"));
   public static final BedrockEntityDefinition ARROW = BedrockEntityDefinition.ofVanilla(Identifier.of("arrow"));
   public static final BedrockEntityDefinition BOAT = BedrockEntityDefinition.ofVanilla(Identifier.of("boat"));
   public static final BedrockEntityDefinition CHEST_BOAT = BedrockEntityDefinition.ofVanilla(Identifier.of("chest_boat"));
   public static final BedrockEntityDefinition EVOCATION_ILLAGER = BedrockEntityDefinition.ofVanilla(Identifier.of("evocation_illager"));
   public static final BedrockEntityDefinition LLAMA = BedrockEntityDefinition.ofVanilla(Identifier.of("llama"));
   public static final BedrockEntityDefinition MINECART = BedrockEntityDefinition.ofVanilla(Identifier.of("minecart"));
   public static final BedrockEntityDefinition SPLASH_POTION = BedrockEntityDefinition.ofVanilla(Identifier.of("splash_potion"));
   public static final BedrockEntityDefinition ZOMBIE = BedrockEntityDefinition.ofVanilla(Identifier.of("zombie"));

   public static void init() {
   }
}
