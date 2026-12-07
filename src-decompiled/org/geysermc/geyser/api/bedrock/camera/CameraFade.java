package org.geysermc.geyser.api.bedrock.camera;

import java.awt.Color;
import org.checkerframework.common.value.qual.IntRange;
import org.geysermc.geyser.api.GeyserApi;

public interface CameraFade {
   Color color();

   float fadeInSeconds();

   float fadeHoldSeconds();

   float fadeOutSeconds();

   static CameraFade.Builder builder() {
      return GeyserApi.api().provider(CameraFade.Builder.class);
   }

   public interface Builder {
      CameraFade.Builder color(Color color);

      CameraFade.Builder fadeInSeconds(@IntRange(from = 0L,to = 10L) float fadeInSeconds);

      CameraFade.Builder fadeHoldSeconds(@IntRange(from = 0L,to = 10L) float fadeHoldSeconds);

      CameraFade.Builder fadeOutSeconds(@IntRange(from = 0L,to = 10L) float fadeOutSeconds);

      CameraFade build();
   }
}
