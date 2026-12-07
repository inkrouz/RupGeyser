package org.geysermc.geyser.util;

import org.checkerframework.checker.nullness.qual.Nullable;
import org.geysermc.geyser.api.util.Identifier;
import org.geysermc.geyser.impl.IdentifierImpl;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.key.Key;
import org.intellij.lang.annotations.Subst;

public final class MinecraftKey {
   public static Key key(@Subst("empty") String s) {
      return Key.key(s);
   }

   @Nullable
   public static Key nullableKey(@Subst("empty") @Nullable String s) {
      return s == null ? null : Key.key(s);
   }

   public static Key key(@Subst("empty") String namespace, @Subst("empty") String value) {
      return Key.key(namespace, value);
   }

   @Nullable
   public static Key identifierToKey(@Nullable Identifier identifier) {
      if (identifier == null) {
         return null;
      } else {
         Key var6;
         if (identifier instanceof IdentifierImpl var2) {
            IdentifierImpl var10000 = var2;

            try {
               var6 = var10000.identifier();
            } catch (Throwable var4) {
               throw new MatchException(var4.toString(), var4);
            }

            Key var3 = var6;
            var6 = var3;
         } else {
            var6 = key(identifier.namespace(), identifier.path());
         }

         return var6;
      }
   }

   @Nullable
   public static Identifier keyToIdentifier(@Nullable Key key) {
      return key == null ? null : new IdentifierImpl(key);
   }

   public static String getNamespace(String identifier) {
      int i = identifier.indexOf(58);
      return i >= 0 ? identifier.substring(0, i) : "minecraft";
   }

   public static boolean isVanilla(String identifier) {
      return getNamespace(identifier).equals("minecraft");
   }
}
