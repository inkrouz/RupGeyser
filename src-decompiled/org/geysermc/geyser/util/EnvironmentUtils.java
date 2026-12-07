package org.geysermc.geyser.util;

public final class EnvironmentUtils {
   public static final boolean IS_UNIT_TESTING = isUnitTesting();

   private EnvironmentUtils() {
   }

   private static boolean isUnitTesting() {
      for (StackTraceElement element : Thread.currentThread().getStackTrace()) {
         if (element.getClassName().startsWith("org.junit.")) {
            return true;
         }
      }

      return false;
   }
}
