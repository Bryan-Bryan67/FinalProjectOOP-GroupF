# Notes for connecting Max's part

Main can't compile yet, the only error left is `ItemType` in `objects/enemies/Enemy.java` (Bryan). Until then run with:

    gradlew lwjgl3:run -PskipWip

(this skips the `objects` and `systems` folders)

Folders:
- `waves` - waves, difficulty, bosses, the bus escape
- `map` - map, collisions, barricades
- `states` - menus and gameplay
- `hud` - points and materials
- `world` - interfaces for Player and enemies, lighting, the bus
- `input` - keybinds and the Command pattern
- `demo` - temporary player and enemies, delete later

Everything is connected in `PlayState`.

**Bryan**
- `Enemy` implements `WaveEnemy`
- make an `EnemyFactory` to replace `DemoEnemyFactory`, multiply the stats by `Difficulty`
- move with `world.getMap().directionToPlayer()` and `move()`, hitbox under 32 so it fits between buildings
- Guards and King use `world.summon(type, x, y)`
- Guards and King also implement `Boss` so the HUD shows their health bar
- when a zombie cant move, ask `world.barricadeAhead(hitbox, direction)` and call `hit()` on it every 1.5s or so (see `DemoEnemy`)

**Rifano**
- `Player` implements `PlayerActor`, replaces `DemoPlayer`
- read keys thru `assets.keybinds.isDown(Action.X)`, not `Gdx.input` directly, so rebinding in Controls works
- one-press stuff (weapon swap, heal, throw) can be bound in `PlayState` with `input.bind(Action.X, command)`
- move with `map.move()`
- `addScore` calls `PointsCounter.add`, kill points only come from there
- bullets: `map.isSolidAt(x, y)` for walls, use `map.getWidth()` and `map.getHeight()` in `BulletManager.update`

**Alia**
- update `MaterialsCounter` from the inventory
- open the crafting menu in `PlayState.openCrafting()`
- top left of the screen is free for the bars

Map can be edited in Tiled. Object types: `player_spawn`, `zombie_spawn`, `crafting_bench`, `extraction`, `light`,
`prop` (name = sprite in `sprites/world.atlas`, rectangle = the part that blocks, `solid=false` to walk through),
`barricade` (1 tile, name shows up in the "is down" message), `bus` (the escape bus, `extraction` is its door).

Buildings in the map have `sign`, `sign_color`, `sign_style` (tin, light, cloth, wood), `note`, `note_style` (strip, paper, hang, box, paint) and `note_x`.
Notes are capital letters only. `enterable=true` means the player can go in.
Time speed and starting hour are at the top of `GameClock`.

Windows build for itch.io: `gradlew lwjgl3:packageExe`, then zip `lwjgl3/build/exe/MargUndead` and upload it. No downloads needed.
Barricades all start empty (`kind` = front, back or alley in the map). Only planks zombies broke give points when rebuilt.
Options (resolution, display, vsync, fps, lights, brightness, font, crosshair) save in `GraphicsSettings`.
