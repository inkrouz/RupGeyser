package org.geysermc.geyser.session.dialog.input;

import lombok.Generated;

public class DialogInputParseException extends Exception {
   private final Object partial;
   private final Object[] values;

   public DialogInputParseException(String message, Object partial, Object... values) {
      super(message);
      this.partial = partial;
      this.values = values;
   }

   @Generated
   public Object getPartial() {
      return this.partial;
   }

   @Generated
   public Object[] getValues() {
      return this.values;
   }
}
