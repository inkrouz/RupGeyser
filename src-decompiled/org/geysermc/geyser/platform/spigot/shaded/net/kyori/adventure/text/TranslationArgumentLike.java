package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text;

@FunctionalInterface
public interface TranslationArgumentLike extends ComponentLike {
   TranslationArgument asTranslationArgument();

   @Override
   default Component asComponent() {
      return this.asTranslationArgument().asComponent();
   }
}
