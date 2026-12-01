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

**Rifano**
- `Player` implements `PlayerActor`, replaces `DemoPlayer`
- move with `map.move()`
- `addScore` calls `PointsCounter.add`, kill points only come from there
- bullets: `map.isSolidAt(x, y)` for walls, use `map.getWidth()` and `map.getHeight()` in `BulletManager.update`

**Alia**
- update `MaterialsCounter` from the inventory
- open the crafting menu in `PlayState.openCrafting()`
- top left of the screen is free for the bars

Map can be edited in Tiled. `solid=true` on a tile makes it a wall. Object types: `player_spawn`, `zombie_spawn`,
`crafting_bench`, `extraction`, `label`.
