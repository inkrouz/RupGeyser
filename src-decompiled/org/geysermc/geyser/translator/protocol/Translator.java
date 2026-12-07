package org.geysermc.geyser.translator.protocol;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

@Retention(RetentionPolicy.RUNTIME)
public @interface Translator {
   Class<?> packet();
}
