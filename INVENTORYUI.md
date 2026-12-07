# Открытие окна через невидимую сущность (без фейк-блока)

Патч к Geyser: большой сундук (54 слота) с Java-сервера открывается через невидимую сущность `inventoryui:inventoryui`
вместо блока над головой. Включается только для окон, название которых начинается с маркера из трёх невидимых
символов U+200B U+200C U+200B. Все остальные окна работают как раньше.

Применить к исходникам Geyser: `git apply inventoryui-entity.patch`
или скопировать файлы из `patched/` поверх исходников.

Нужен ресурспак InventoryUI (tedo0627, MIT) в папке packs Geyser, чтобы окно получило правильный размер.
Файлы патча: util/InventoryEntityHolder.java (новый), translator/inventory/chest/DoubleChestInventoryTranslator.java, session/GeyserSession.java.
