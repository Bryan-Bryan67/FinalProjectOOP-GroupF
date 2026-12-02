# Notes for connecting Max's part

Main can't compile yet because some classes are missing, so for now run with:

    gradlew lwjgl3:run -PskipWip

(this skips the `objects` and `systems` folders)

Folders:
- `waves` - waves, difficulty, bosses, extraction
- `map` - map and collisions
- `states` - menus and gameplay
- `hud` - points and materials
- `world` - interfaces for Player and enemies
- `demo` - temporary player and enemies, delete later

Everything is connected in `PlayState`.

**Bryan**
- `Enemy` implements `WaveEnemy`
- make an `EnemyFactory` to replace `DemoEnemyFactory`, multiply the stats by `Difficulty`
- move with `world.getMap().directionToPlayer()` and `move()`, hitbox under 32 so it fits between buildings
- Guards and King use `world.summon(type, x, y)`
- Guards and King also implement `Boss` so the HUD shows their health bar

**Rifano**
- `Player` implements `PlayerActor`, replaces `DemoPlayer`
- move with `map.move()`
- `addScore` calls `PointsCounter.add`, kill points only come from there
- bullets: `map.isSolidAt(x, y)` for walls, use `map.getWidth()` and `map.getHeight()` in `BulletManager.update`

**Alia**
- update `MaterialsCounter` from the inventory
- open the crafting menu in `PlayState.openCrafting()`
- top left of the screen is free for the bars

Map can be edited in Tiled. Object types: `player_spawn`, `zombie_spawn`, `crafting_bench`, `extraction`, `light`,
`prop` (name = sprite in `sprites/world.atlas`, rectangle = the part that blocks, `solid=false` to walk through).

Buildings in the map have `sign`, `sign_color`, `sign_style` (tin, light, cloth, wood), `note`, `note_style` (strip, paper, hang, box, paint) and `note_x`.
Notes are capital letters only. `enterable=true` means the player can go in.
Time speed and starting hour are at the top of `GameClock`.
