package org.geysermc.geyser.translator.protocol.bedrock;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedList;
import java.util.List;
import org.cloudburstmc.protocol.bedrock.packet.BookEditPacket;
import org.cloudburstmc.protocol.bedrock.packet.BookEditPacket.Action;
import org.geysermc.geyser.inventory.GeyserItemStack;
import org.geysermc.geyser.session.GeyserSession;
import org.geysermc.geyser.translator.protocol.PacketTranslator;
import org.geysermc.geyser.translator.protocol.Translator;
import org.geysermc.geyser.translator.text.MessageTranslator;
import org.geysermc.mcprotocollib.protocol.data.game.item.ItemStack;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponentTypes;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.DataComponents;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.Filterable;
import org.geysermc.mcprotocollib.protocol.data.game.item.component.WritableBookContent;
import org.geysermc.mcprotocollib.protocol.packet.ingame.serverbound.inventory.ServerboundEditBookPacket;

@Translator(
   packet = BookEditPacket.class
)
public class BedrockBookEditTranslator extends PacketTranslator<BookEditPacket> {
   public void translate(GeyserSession session, BookEditPacket packet) {
      if (packet.getText() != null && !packet.getText().isEmpty() && packet.getText().length() > 1024) {
         session.getGeyser().getLogger().warning("Page length greater than server allowed!");
      } else {
         GeyserItemStack itemStack = session.getPlayerInventory().getItemInHand();
         if (itemStack != null) {
            DataComponents components = itemStack.getOrCreateComponents();
            ItemStack bookItem = new ItemStack(itemStack.getJavaId(), itemStack.getAmount(), components);
            List<String> pages = new LinkedList<>();
            WritableBookContent writableBookContent = components.get(DataComponentTypes.WRITABLE_BOOK_CONTENT);
            if (writableBookContent != null) {
               for (Filterable<String> page : writableBookContent.getPages()) {
                  pages.add(page.getRaw());
               }
            }

            int page = packet.getPageNumber();
            if (page < 0 || 100 <= page) {
               session.getGeyser().getLogger().warning("Edited page is out of acceptable bounds!");
               return;
            }

            switch (packet.getAction()) {
               case ADD_PAGE:
                  for (int i = pages.size(); i < page; i++) {
                     pages.add(i, "");
                  }

                  pages.add(page, MessageTranslator.convertIncomingToPlainText(packet.getText()));
                  break;
               case REPLACE_PAGE:
                  if (page < pages.size()) {
                     pages.set(page, MessageTranslator.convertIncomingToPlainText(packet.getText()));
                  } else {
                     for (int i = pages.size(); i < page; i++) {
                        pages.add(i, "");
                     }

                     pages.add(page, MessageTranslator.convertIncomingToPlainText(packet.getText()));
                  }
                  break;
               case DELETE_PAGE:
                  if (page < pages.size()) {
                     pages.remove(page);
                  }
                  break;
               case SWAP_PAGES:
                  int page2 = packet.getSecondaryPageNumber();
                  if (page < pages.size() && page2 < pages.size()) {
                     Collections.swap(pages, page, page2);
                  }
               case SIGN_BOOK:
                  break;
               default:
                  return;
            }

            while (true) {
               if (!pages.isEmpty()) {
                  String currentPage = pages.getLast();
                  if (currentPage.isEmpty()) {
                     pages.removeLast();
                     continue;
                  }
               }

               List<Filterable<String>> filterablePages = new ArrayList<>(pages.size());

               for (String raw : pages) {
                  filterablePages.add(new Filterable<>(raw, null));
               }

               components.put(DataComponentTypes.WRITABLE_BOOK_CONTENT, new WritableBookContent(filterablePages));
               session.getPlayerInventory().setItem(36 + session.getPlayerInventory().getHeldItemSlot(), GeyserItemStack.from(session, bookItem), session);
               session.getPlayerInventoryHolder().updateInventory();
               String title;
               if (packet.getAction() == Action.SIGN_BOOK) {
                  title = MessageTranslator.convertIncomingToPlainText(packet.getTitle());
                  if (title.length() > 16) {
                     session.getGeyser().getLogger().warning("Book title larger than server allows!");
                     return;
                  }
               } else {
                  title = null;
               }

               session.getBookEditCache().setPacket(new ServerboundEditBookPacket(session.getPlayerInventory().getHeldItemSlot(), pages, title));
               if (packet.getAction() == Action.SIGN_BOOK) {
                  session.getBookEditCache().checkForSend();
               }
               break;
            }
         }
      }
   }
}
