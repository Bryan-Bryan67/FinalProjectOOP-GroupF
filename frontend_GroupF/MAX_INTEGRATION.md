# Max's systems: integration guide

Run while teammates' classes are unfinished (it skips `objects/` and `systems/`):

    gradlew lwjgl3:run -PskipWip

| Package | Contents | Pattern |
|---|---|---|
| `waves` | Rounds, scaling, Guards (5), King (10), extraction | Factory, Observer |
| `map` | `assets/maps/margonda.tmx`, collisions, enemy pathfinding | |
| `states` | Main menu, play, pause, game over, win | State |
| `hud` | Points and Materials counters | Observer |
| `world` | Interfaces between the systems | |
| `demo` | Temporary player and enemies; delete after integration | |

## Connecting the other parts (all wiring is in `PlayState`)

- **Bryan:** make `Enemy` implement `WaveEnemy`, and write an `EnemyFactory` to replace `DemoEnemyFactory`.
  Multiply base stats by `Difficulty`. Chase with `world.getMap().directionToPlayer(...)` and `move(...)`.
  Guards and King call `world.summon(type, x, y)`. Keep movement hitboxes under 32 units so they fit 1-tile gaps.
- **Rifano:** make `Player` implement `PlayerActor` and replace `DemoPlayer`. Move with `map.move(...)`.
  `Player.addScore` should call `PointsCounter.add`; kill points come only from there, so they are not counted twice.
  Stop bullets with `map.isSolidAt(x, y)`, and pass `map.getWidth()` and `map.getHeight()` to `BulletManager.update`.
- **Alia:** write inventory counts to `MaterialsCounter`. Push the crafting menu in `PlayState.openCrafting()`.
  The top-left of the HUD is free for the Health/Stamina/Armor bars.

## Editing the map

Open the `.tmx` in Tiled. A tile with `solid=true` blocks movement. The object types are `player_spawn`,
`zombie_spawn`, `crafting_bench`, `extraction` and `label`.
