package org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.chat;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Arrays;
import java.util.Objects;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.identity.Identity;
import org.geysermc.geyser.platform.spigot.shaded.net.kyori.adventure.text.Component;
import org.jspecify.annotations.Nullable;

record SignedMessageImpl(String message, Component unsignedContent, Instant timestamp, long salt) implements SignedMessage {
   static final SecureRandom RANDOM = new SecureRandom();

   SignedMessageImpl(final String message, final Component unsignedContent) {
      this(message, unsignedContent, Instant.now(), RANDOM.nextLong());
   }

   @Nullable
   @Override
   public SignedMessage.Signature signature() {
      return null;
   }

   @Override
   public Identity identity() {
      return Identity.nil();
   }

   static record SignatureImpl(byte[] bytes) implements SignedMessage.Signature {
      @Override
      public boolean equals(final Object o) {
         if (o instanceof SignedMessageImpl.SignatureImpl var3) {
            SignedMessageImpl.SignatureImpl var10000 = var3;

            try {
               var6 = var10000.bytes();
            } catch (Throwable var5) {
               throw new MatchException(var5.toString(), var5);
            }

            byte[] var4 = var6;
            return Objects.deepEquals(this.bytes, var4);
         } else {
            return false;
         }
      }

      @Override
      public int hashCode() {
         return Arrays.hashCode(this.bytes);
      }

      @Override
      public String toString() {
         return "SignatureImpl{bytes=" + Arrays.toString(this.bytes) + "}";
      }
   }
}
