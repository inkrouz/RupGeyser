package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text;

record TranslationArgumentImpl(Object value) implements TranslationArgument {
   private static final Component TRUE = Component.text("true");
   private static final Component FALSE = Component.text("false");

   @Override
   public Component asComponent() {
      Object var3 = this.value;
      if (var3 instanceof Component) {
         return (Component)var3;
      } else if (this.value instanceof Boolean bool) {
         return bool ? TRUE : FALSE;
      } else {
         return Component.text(String.valueOf(this.value));
      }
   }
}
