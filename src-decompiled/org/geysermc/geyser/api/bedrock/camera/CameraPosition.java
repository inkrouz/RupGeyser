package org.geysermc.geyser.api.bedrock.camera;

import org.checkerframework.common.value.qual.IntRange;
import org.cloudburstmc.math.vector.Vector3f;
import org.geysermc.geyser.api.GeyserApi;
import org.jspecify.annotations.Nullable;

public interface CameraPosition {
   Vector3f position();

   @Nullable
   CameraEaseType easeType();

   @Nullable
   CameraFade cameraFade();

   float easeSeconds();

   @IntRange(
      from = -90L,
      to = 90L
   )
   int rotationX();

   int rotationY();

   @Nullable
   Vector3f facingPosition();

   boolean renderPlayerEffects();

   boolean playerPositionForAudio();

   static CameraPosition.Builder builder() {
      return GeyserApi.api().provider(CameraPosition.Builder.class);
   }

   public interface Builder {
      CameraPosition.Builder cameraFade(@Nullable CameraFade cameraFade);

      CameraPosition.Builder renderPlayerEffects(boolean renderPlayerEffects);

      CameraPosition.Builder playerPositionForAudio(boolean playerPositionForAudio);

      CameraPosition.Builder easeType(@Nullable CameraEaseType easeType);

      CameraPosition.Builder easeSeconds(float easeSeconds);

      CameraPosition.Builder position(Vector3f position);

      CameraPosition.Builder rotationX(@IntRange(from = -90L,to = 90L) int rotationX);

      CameraPosition.Builder rotationY(int rotationY);

      CameraPosition.Builder facingPosition(@Nullable Vector3f facingPosition);

      CameraPosition build();
   }
}
