package org.geysermc.geyser.registry.type;

public record SoundMapping(String java, String bedrock, String playsound, int extraData, String identifier, boolean levelEvent, float pitchAdjust) {
   public SoundMapping(String java, String bedrock, String playsound, int extraData, String identifier, boolean levelEvent, float pitchAdjust) {
      this.java = java;
      this.bedrock = bedrock != null && !bedrock.isEmpty() ? bedrock : null;
      this.playsound = playsound != null && !playsound.isEmpty() ? playsound : null;
      this.extraData = extraData;
      this.identifier = identifier != null && !identifier.isEmpty() ? identifier : ":";
      this.levelEvent = levelEvent;
      this.pitchAdjust = pitchAdjust;
   }
}
