package org.geysermc.geyser.item.exception;

public class InvalidCustomMappingsFileException extends Exception {
   private static final long serialVersionUID = 1L;

   public InvalidCustomMappingsFileException(String message) {
      super(message);
   }

   public InvalidCustomMappingsFileException(String task, String error, String... context) {
      this("While " + task + " in " + String.join(" in ", context) + ": " + error);
   }
}
