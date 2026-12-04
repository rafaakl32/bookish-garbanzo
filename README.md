# Lumen Visuals 2.1

Визуальный клиентский мод для Minecraft **1.21.4 (Fabric)**. Меню — **Right Shift**.

## Что внутри (48 модулей)

**Визуал:** Hit Color, Hit Bubble, Hit Particles, Hit Sound, Block Overlay (с переливом), Hitbox Customizer
(полный/уголки), Target ESP (кольцо, призраки, орбиты, маркер), Custom Hand, Animations (камера, чат),
Zoom (C), Freelook (Left Alt), Render Tweaks, Fluid, Time Changer, World Customizer, World Particles,
Aspect Ratio, Self Nametag, Fullbright, Damage Numbers, Kill Effect,
Armor Durability (броня игроков краснеет/желтеет/зеленеет по прочности).

**Косметика:** China Hat, Jump Circles, Trails, Nimbus, Wings.

**HUD:** Watermark, Armor HUD, Effects HUD, Cooldowns HUD, Target HUD, Hot Keys, Info HUD,
Inventory HUD, Pickup Log, Custom Hotbar, Crosshair, Notifications.

**ПвП:** Item Highlighter, Totem Tracker, Predictions, ElytraSwap, Lock Slot, PvP Save.

**Клиент:** Interface (палитры, шрифт, размытие, масштаб меню), Stream Mode, Sound Controller.

## Меню

- ЛКМ по карточке — включить/выключить
- ПКМ или «⋯» на карточке — настройки модуля
- СКМ (колёсико) по карточке — назначить клавишу (Esc — убрать)
- Окно двигается за верхнюю часть, поиск — просто начните печатать
- «Редактор HUD» в боковой панели — перетаскивание элементов HUD

## Сборка

GitHub Actions (`.github/workflows/build.yml`) или вручную: Java 21 + Gradle 8.14, `gradle build`.
Готовый мод — `build/libs/lumen-visuals-2.1.0.jar`. Нужен **Fabric API** для 1.21.4.

Шрифт Inter (папка `src/main/resources/assets/lumen/font`) распространяется по лицензии SIL OFL 1.1 (файл OFL.txt).
Если файлов шрифта нет, мод использует стандартный шрифт игры.
