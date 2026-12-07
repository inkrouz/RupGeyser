package org.geysermc.geyser.translator.collision;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface CollisionRemapper {
   String regex();

   boolean usesParams() default false;

   boolean passDefaultBoxes() default false;
}
