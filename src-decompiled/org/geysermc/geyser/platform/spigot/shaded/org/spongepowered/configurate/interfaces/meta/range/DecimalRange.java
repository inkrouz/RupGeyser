package org.geysermc.geyser.platform.spigot.shaded.org.spongepowered.configurate.interfaces.meta.range;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target({ElementType.METHOD, ElementType.FIELD})
public @interface DecimalRange {
   double from();

   double to();
}
