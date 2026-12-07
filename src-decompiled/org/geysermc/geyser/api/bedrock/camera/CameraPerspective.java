package org.geysermc.geyser.api.bedrock.camera;

public enum CameraPerspective {
   FIRST_PERSON("minecraft:first_person"),
   FREE("minecraft:free"),
   THIRD_PERSON("minecraft:third_person"),
   THIRD_PERSON_FRONT("minecraft:third_person_front");

   private final String id;

   private CameraPerspective(String id) {
      this.id = id;
   }

   public String id() {
      return this.id;
   }
}
