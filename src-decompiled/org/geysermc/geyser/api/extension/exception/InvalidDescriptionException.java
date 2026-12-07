package org.geysermc.geyser.api.extension.exception;

public class InvalidDescriptionException extends Exception {
   private static final long serialVersionUID = 1L;

   public InvalidDescriptionException(Throwable cause) {
      super(cause);
   }

   public InvalidDescriptionException(String message) {
      super(message);
   }

   public InvalidDescriptionException(String message, Throwable cause) {
      super(message, cause);
   }
}
