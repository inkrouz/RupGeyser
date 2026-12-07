package org.geysermc.geyser.translator.sound;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface SoundTranslator {
   String[] blocks() default {};

   String[] items() default {};

   boolean ignoreSneakingWhileHolding() default false;
}
