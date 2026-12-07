package org.geysermc.geyser.api.extension.exception;

public class InvalidExtensionException extends Exception {
   private static final long serialVersionUID = 1L;

   public InvalidExtensionException(Throwable cause) {
      super(cause);
   }

   public InvalidExtensionException(String message) {
      super(message);
   }

   public InvalidExtensionException(String message, Throwable cause) {
      super(message, cause);
   }
}
