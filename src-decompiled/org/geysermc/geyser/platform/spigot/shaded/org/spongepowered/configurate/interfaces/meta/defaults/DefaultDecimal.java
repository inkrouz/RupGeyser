package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.defaults;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.FIELD})
public @interface DefaultDecimal {
   double value() default 0.0;
}
