# 📺 Minecraft TV Mod — Forge 1.16.5

> Поставь телевизор и компьютер в свой дом и управляй экраном!

---

## 🧱 Блоки

| Блок | Описание |
|------|----------|
| **Телевизор** | Вешается на стену, отображает изображения |
| **Компьютер** | ПК для управления телевизором |

---

## 🚀 Как использовать

### 1. Поставь блоки
- Поставь **Телевизор** на стену (смотрит в нужную сторону)
- Поставь **Компьютер** рядом

### 2. Открой компьютер (ПКМ)
- Введи **название** телевизора (например: `living_room`)
- Нажми **Подключить**

### 3. Выбери режим
- **📷 Фото** — показывает одно изображение
- **🎞 Слайд-шоу** — до 10 фото по очереди

### 4. Укажи путь к изображению
- Локальный файл: `C:\Users\you\Pictures\photo.png`
- URL из интернета: `https://example.com/image.jpg`

---

## 💬 Команды чата

```
/tv <название> on     — включить телевизор
/tv <название> off    — выключить телевизор  
/tv <название> dale   — следующий кадр в слайд-шоу
```

**Пример:**
```
/tv living_room on
/tv living_room dale
/tv living_room off
```

---

## 📦 Установка

1. Установи **Forge 1.16.5** (версия 36.2.39+)
2. Скопируй `tvmod-1.0.0.jar` в папку `mods/`
3. Запусти Minecraft

---

## 🔨 Сборка из исходников

```bash
./gradlew build
```
JAR будет в `build/libs/tvmod-1.0.0.jar`

---

## 📁 Структура проекта

```
src/main/java/com/tvmod/
├── TVMod.java                      — главный класс мода
├── blocks/
│   ├── ModBlocks.java              — регистрация блоков
│   ├── TVBlock.java                — блок телевизора
│   └── PCBlock.java                — блок компьютера
├── tileentity/
│   ├── TVTileEntity.java           — данные телевизора (имя, фото, статус)
│   ├── PCTileEntity.java           — данные компьютера
│   └── ModTileEntities.java
├── container/
│   ├── PCContainer.java            — серверный контейнер GUI
│   └── ModContainers.java
├── gui/
│   └── PCScreen.java               — интерфейс компьютера (клиент)
├── network/
│   ├── PacketHandler.java          — регистрация пакетов
│   └── packets/
│       ├── PacketTVCommand.java    — on/off/dale
│       ├── PacketSetImages.java    — передача списка изображений
│       ├── PacketSetTVName.java    — привязка ПК к ТВ
│       └── PacketSyncTV.java       — синхронизация с клиентом
├── commands/
│   └── TVCommands.java             — /tv команды
├── client/
│   ├── ClientSetup.java            — регистрация GUI и рендерера
│   └── renderer/
│       └── TVTileEntityRenderer.java — рендер изображения на экране
└── items/
    └── ModItems.java               — предметы блоков
```
