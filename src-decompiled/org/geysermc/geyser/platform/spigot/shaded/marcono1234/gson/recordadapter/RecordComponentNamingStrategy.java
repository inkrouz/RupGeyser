package org.geysermc.geyser.platform.spigot.shaded.marcono1234.gson.recordadapter;

import com.google.gson.FieldNamingPolicy;
import java.lang.reflect.RecordComponent;
import java.util.Locale;

public interface RecordComponentNamingStrategy {
   RecordComponentNamingStrategy IDENTITY = new RecordComponentNamingStrategy() {
      @Override
      public String translateName(RecordComponent component) {
         return component.getName();
      }

      @Override
      public String toString() {
         return "IDENTITY";
      }
   };
   RecordComponentNamingStrategy UPPER_CAMEL_CASE = new RecordComponentNamingStrategy() {
      @Override
      public String translateName(RecordComponent component) {
         return RecordComponentNamingStrategy.uppercaseFirstLetter(component.getName());
      }

      @Override
      public String toString() {
         return "UPPER_CAMEL_CASE";
      }
   };
   RecordComponentNamingStrategy UPPER_CAMEL_CASE_WITH_SPACES = new RecordComponentNamingStrategy() {
      @Override
      public String translateName(RecordComponent component) {
         return RecordComponentNamingStrategy.uppercaseFirstLetter(RecordComponentNamingStrategy.separateCamelCase(component.getName(), ' '));
      }

      @Override
      public String toString() {
         return "UPPER_CAMEL_CASE_WITH_SPACES";
      }
   };
   RecordComponentNamingStrategy UPPER_CASE_WITH_UNDERSCORES = new RecordComponentNamingStrategy() {
      @Override
      public String translateName(RecordComponent component) {
         return RecordComponentNamingStrategy.uppercase(RecordComponentNamingStrategy.separateCamelCase(component.getName(), '_'));
      }

      @Override
      public String toString() {
         return "UPPER_CASE_WITH_UNDERSCORES";
      }
   };
   RecordComponentNamingStrategy LOWER_CASE_WITH_UNDERSCORES = new RecordComponentNamingStrategy() {
      @Override
      public String translateName(RecordComponent component) {
         return RecordComponentNamingStrategy.lowercase(RecordComponentNamingStrategy.separateCamelCase(component.getName(), '_'));
      }

      @Override
      public String toString() {
         return "LOWER_CASE_WITH_UNDERSCORES";
      }
   };
   RecordComponentNamingStrategy LOWER_CASE_WITH_DASHES = new RecordComponentNamingStrategy() {
      @Override
      public String translateName(RecordComponent component) {
         return RecordComponentNamingStrategy.lowercase(RecordComponentNamingStrategy.separateCamelCase(component.getName(), '-'));
      }

      @Override
      public String toString() {
         return "LOWER_CASE_WITH_DASHES";
      }
   };
   RecordComponentNamingStrategy LOWER_CASE_WITH_DOTS = new RecordComponentNamingStrategy() {
      @Override
      public String translateName(RecordComponent component) {
         return RecordComponentNamingStrategy.lowercase(RecordComponentNamingStrategy.separateCamelCase(component.getName(), '.'));
      }

      @Override
      public String toString() {
         return "LOWER_CASE_WITH_DOTS";
      }
   };

   private static String uppercaseFirstLetter(String s) {
      int length = s.length();

      for (int i = 0; i < length; i++) {
         char c = s.charAt(i);
         if (Character.isLetter(c)) {
            if (Character.isUpperCase(c)) {
               return s;
            }

            char uppercased = Character.toUpperCase(c);
            if (i == 0) {
               return uppercased + s.substring(1);
            }

            return s.substring(0, i) + uppercased + s.substring(i + 1);
         }
      }

      return s;
   }

   private static String separateCamelCase(String s, char separator) {
      StringBuilder sb = new StringBuilder();
      int length = s.length();
      int nextSectionIndex = 0;

      for (int i = 1; i < length; i++) {
         if (Character.isUpperCase(s.charAt(i))) {
            sb.append(s, nextSectionIndex, i);
            sb.append(separator);
            nextSectionIndex = i;
         }
      }

      if (nextSectionIndex == 0) {
         return s;
      } else {
         sb.append(s.substring(nextSectionIndex));
         return sb.toString();
      }
   }

   private static String uppercase(String s) {
      return s.toUpperCase(Locale.ENGLISH);
   }

   private static String lowercase(String s) {
      return s.toLowerCase(Locale.ENGLISH);
   }

   static RecordComponentNamingStrategy fromFieldNamingPolicy(FieldNamingPolicy policy) throws IllegalArgumentException {
      return switch (policy) {
         case IDENTITY -> IDENTITY;
         case UPPER_CAMEL_CASE -> UPPER_CAMEL_CASE;
         case UPPER_CAMEL_CASE_WITH_SPACES -> UPPER_CAMEL_CASE_WITH_SPACES;
         case LOWER_CASE_WITH_UNDERSCORES -> LOWER_CASE_WITH_UNDERSCORES;
         case LOWER_CASE_WITH_DASHES -> LOWER_CASE_WITH_DASHES;
         case LOWER_CASE_WITH_DOTS -> LOWER_CASE_WITH_DOTS;
         case UPPER_CASE_WITH_UNDERSCORES -> UPPER_CASE_WITH_UNDERSCORES;
         default -> throw new IllegalArgumentException("Unsupported field naming policy " + policy);
      };
   }

   String translateName(RecordComponent var1);
}
