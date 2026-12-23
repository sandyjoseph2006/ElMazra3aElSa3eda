# El Mazra3a El Sa3eda

A 2D farming game in Java Swing (OOP course, project 10).

## Run it
Open this folder in IntelliJ and run `src/farm/Main.java`. It needs Java 17 or newer and no libraries.

## Controls
| Key | Action |
|---|---|
| WASD or arrows | Walk |
| 1 to 0, mouse wheel | Choose a hotbar slot (drag slots to move items) |
| Space or left click | Use the item in your hand |
| E | Harvest, enter buildings, open the bin, fish |
| Q | Eat the selected food |
| V | Ride the vehicle |
| I, C, G, H | Backpack, workbench, goals, help |
| Hold F | Fast-forward time |

## Packages
| Package | Responsibility |
|---|---|
| `farm.item` | Everything that fits in an inventory slot |
| `farm.tool` | The four tools and their tiers |
| `farm.crop` | Crops, growth and seasons |
| `farm.world` | Tiles, map, farmer, and `GameWorld`, which joins them |
| `farm.system` | Clock, calendar, selling, blacksmith, recipes, levels, fishing, saving |
| `farm.ui` | Window, screens, menus and drawing |

## Where each OOP idea is
- **Abstraction:** `Item`, `Tool`, `Crop`, `Food`, `Placeable`, `Screen`, `Overlay` and `ListOverlay` are abstract.
- **Inheritance:** `Item > Tool > Hoe`, `Item > Food > Produce`, `Crop > RegrowingCrop`, `Screen > Overlay > ListOverlay > MarketOverlay`.
- **Polymorphism:** `GameWorld.useSelectedItem()` calls `useOn()` without knowing if the item is a hoe, a seed or a scarecrow.
- **Encapsulation:** fields are private. For example, `Tile.till()` decides whether a tile may be tilled.

## Numbers chosen by us, not by the brief
Strawberry sells for 120g, seasons last 14 days, a plant withers after 3 dry days, and fainting costs 10% of
your gold (1000g at most). All summer, autumn and winter crops, level goals and juice prices are also our own.

## Saves and tests
The farm is saved in `saves/farm.txt` every morning, from the Home menu and when the window closes.
Run `test/farm/GameRulesTest.java` to check the rules.
