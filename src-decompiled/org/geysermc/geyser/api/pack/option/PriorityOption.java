package org.geysermc.geyser.api.pack.option;

import org.geysermc.geyser.api.GeyserApi;

public interface PriorityOption extends ResourcePackOption<Integer> {
   PriorityOption HIGHEST = priority(100);
   PriorityOption HIGH = priority(50);
   PriorityOption NORMAL = priority(0);
   PriorityOption LOW = priority(-50);
   PriorityOption LOWEST = priority(-100);

   static PriorityOption priority(int priority) {
      if (priority >= -100 && priority <= 100) {
         return GeyserApi.api().provider(PriorityOption.class, priority);
      } else {
         throw new IllegalArgumentException("Priority must be between -100 and 100 inclusive!");
      }
   }
}
