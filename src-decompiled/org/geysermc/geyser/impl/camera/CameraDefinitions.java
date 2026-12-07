package org.geysermc.geyser.impl.camera;

import java.util.List;
import org.cloudburstmc.protocol.bedrock.data.camera.CameraAudioListener;
import org.cloudburstmc.protocol.bedrock.data.camera.CameraPreset;
import org.cloudburstmc.protocol.common.DefinitionRegistry;
import org.cloudburstmc.protocol.common.NamedDefinition;
import org.cloudburstmc.protocol.common.SimpleDefinitionRegistry;
import org.cloudburstmc.protocol.common.SimpleDefinitionRegistry.Builder;
import org.cloudburstmc.protocol.common.util.OptionalBoolean;
import org.geysermc.geyser.api.bedrock.camera.CameraPerspective;

public class CameraDefinitions {
   public static final DefinitionRegistry<NamedDefinition> CAMERA_DEFINITIONS;
   public static final List<CameraPreset> CAMERA_PRESETS = List.of(
      CameraPreset.builder().identifier(CameraPerspective.FIRST_PERSON.id()).build(),
      CameraPreset.builder().identifier(CameraPerspective.FREE.id()).build(),
      CameraPreset.builder().identifier(CameraPerspective.THIRD_PERSON.id()).build(),
      CameraPreset.builder().identifier(CameraPerspective.THIRD_PERSON_FRONT.id()).build(),
      CameraPreset.builder()
         .identifier("geyser:free_audio")
         .parentPreset(CameraPerspective.FREE.id())
         .listener(CameraAudioListener.PLAYER)
         .playEffect(OptionalBoolean.of(false))
         .build(),
      CameraPreset.builder()
         .identifier("geyser:free_effects")
         .parentPreset(CameraPerspective.FREE.id())
         .listener(CameraAudioListener.CAMERA)
         .playEffect(OptionalBoolean.of(true))
         .build(),
      CameraPreset.builder()
         .identifier("geyser:free_audio_effects")
         .parentPreset(CameraPerspective.FREE.id())
         .listener(CameraAudioListener.PLAYER)
         .playEffect(OptionalBoolean.of(true))
         .build()
   );

   public static NamedDefinition getById(int id) {
      return CAMERA_DEFINITIONS.getDefinition(id);
   }

   public static NamedDefinition getByFunctionality(boolean audio, boolean effects) {
      if (!audio && !effects) {
         return getById(1);
      } else if (audio) {
         return effects ? getById(6) : getById(4);
      } else {
         return getById(5);
      }
   }

   static {
      Builder<NamedDefinition> builder = SimpleDefinitionRegistry.builder();

      for (int i = 0; i < CAMERA_PRESETS.size(); i++) {
         builder.add(CameraDefinitions.CameraDefinition.of(CAMERA_PRESETS.get(i).getIdentifier(), i));
      }

      CAMERA_DEFINITIONS = builder.build();
   }

   public static record CameraDefinition(String identifier, int runtimeId) implements NamedDefinition {
      @Override
      public String getIdentifier() {
         return this.identifier;
      }

      @Override
      public int getRuntimeId() {
         return this.runtimeId;
      }

      public static CameraDefinitions.CameraDefinition of(String identifier, int runtimeId) {
         return new CameraDefinitions.CameraDefinition(identifier, runtimeId);
      }
   }
}
