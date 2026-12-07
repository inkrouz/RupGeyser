package org.geysermc.geyser.api.bedrock.camera;

import java.util.Set;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public interface CameraData {
   void sendCameraFade(CameraFade fade);

   void sendCameraPosition(CameraPosition position);

   void clearCameraInstructions();

   void forceCameraPerspective(CameraPerspective perspective);

   @Nullable
   CameraPerspective forcedCameraPerspective();

   void shakeCamera(float intensity, float duration, CameraShake type);

   void stopCameraShake();

   void sendFog(String... fogNameSpaces);

   void removeFog(String... fogNameSpaces);

   Set<String> fogEffects();

   boolean lockCamera(boolean lock, UUID owner);

   boolean isCameraLocked();

   void hideElement(GuiElement... element);

   void resetElement(@Nullable GuiElement... element);

   boolean isHudElementHidden(GuiElement element);

   Set<GuiElement> hiddenElements();
}
