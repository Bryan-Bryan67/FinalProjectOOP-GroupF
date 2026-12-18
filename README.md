Welcome to Project MargUndead

<img width="224" height="224" alt="welcome_brother" src="https://github.com/user-attachments/assets/ff31a522-7e74-4204-8fe5-d1f3865483f1" />

A top down wave based survival shooter, inspired by Call of Duty Zombies' wave PvE aspect and Project Zomboid's crafting and collecting mechanics.
This game was made by Group F and as a final project for Object Oriented Programming course



## **Team Contribution**
- Alia
1. Inventory System
    - Developing a storage system for player materials and items.
    - Managing materials (Metal, Wood, Cloth, Gunpowder) and items (Medkits, Armor Plates, etc.).
    - Implementing `addMaterial()`, `hasMaterial()`, and `consumeMaterial()` methods.
    - Ensuring the inventory persists while the player is alive, in accordance with the Game Design Document (GDD).
    - Handling the addition and deduction of materials when the player acquires or uses them.

2. Health, Stamina, and Armor System
    - Managing the player's Health, Stamina, and Armor status via the `PlayerStats` class.
    - Implementing a damage system for when the player is attacked by enemies.
    - Configuring damage distribution: 70% absorbed by Armor and 30% deducted from Health.
    - Managing Stamina consumption and recovery through `drainStamina()` and `regenStamina()`.
    - Applying the Observer Pattern so that changes to player status automatically update the UI.
    - Connecting `PlayerStats` (as the Subject) to `StatBarUI` (as the Observer) via `StatObserver`.

3. Crafting System
    - Creating a `CraftingFactory` to manage crafting recipes based on the GDD.
    - Defining recipes for weapons and items, such as the Baseball Bat, Katana, Pistol, AK-47, Medkit, and Bomb.
    - Developing a `Recipe` system that specifies required materials and the resulting crafted items.
    - Setting up a `CraftingMenu` that opens when the player presses the 'F' key near a crafting bench.
    - Implementing a check to verify that the player has sufficient materials before crafting.
    - Deducting materials from the inventory if the required quantities are met.
    - Generating the crafted item and adding it to the player's inventory or weapon list.
    - Applying the Factory Pattern to manage the item creation process.

4. Integration
    - Linking the inventory with the Zombie Drop System so that materials dropped by zombies are added to the player's inventory.
    - Connecting `PlayerStats` with the Enemy System to process incoming damage.
    - Linking `PlayerStats` with `StatBarUI` to ensure status bars update automatically.
    - Integrating the `CraftingMenu`, `CraftingFactory`, and inventory to enable the crafting process.

- Max
1. Wave / round system (waves/ package)
    - 10 waves total, each one harder than the last. Difficulty scales zombie HP, speed and count per wave (Difficulty.java)
    - Wave 5 has the Guards mini boss, wave 10 (the last one) has the King. There's a boss health bar at the top of the screen
    - 10 second break between waves
    - WaveManager handles spawning, counts the zombies left, and tells the HUD through WaveListener (Observer)
    - WaveFactory builds each wave, GameEnemyFactory creates the enemies (Factory)
    - EnemyAdapter / BossAdapter connect Bryan's enemies to my wave system (Adapter): movement follows the pathfinding, hitting barricades, shooting (Mutated), summoning (Guards/King), and sprites for each direction
    - After wave 10 a bus shows up, hold E at the bus to escape = win (EscapeBus)

2. Depok Margonda map (map/ + world/ packages)
    - Tiled map (.tmx) of Jl. Margonda: roads, sidewalks, shops, the terminal, a campus, the KRL train line, etc. 2.5D style, buildings are depth sorted so the player can walk behind them
    - Some buildings have interiors, the roof turns see-through when the player walks in
    - Wall/building collisions, zombie spawn points, the crafting bench area and the extraction area are all read from the map's object layer
    - Zombie pathfinding uses a FlowField (Dijkstra), so zombies path around obstacles and don't get stuck in walls
    - Barricades: every door/gap starts empty. Hold E to board it up (max 5 planks). Zombies can break the planks, repairing a broken plank gives +10 points each. Has animations for placing, breaking and shaking
    - Day/night: the in-game clock runs, it gets dark at night, street lights and shop lights turn on (Lighting uses a lightmap)

3. Game states + menus (states/ package, State pattern through GameStateManager)
    - Main menu (Play, Account, Leaderboard, Controls, Options, Quit), Pause, Game Over, Win
    - Controls screen + custom keybinds, you can rebind your own keys (input/: Command pattern + InputHandler)
    - Options: resolution, windowed/fullscreen/borderless, VSync, FPS limit, light quality, brightness, font choice, crosshair on/off
    - Custom in-game crosshair

4. HUD
    - Points + Materials counters (Observer: PointsListener, MaterialsListener), material icons use the materials.png sprites
    - Wave panel, clock, key prompts (e.g. "Hold E board up")
    - Best score saved locally, shows "new best!" on the win/game over screen

5. Other stuff
    - Map sprites, props, UI and fonts (OFL fonts, credited in CREDITS.md)
    - Integrated everyone's parts so the game runs straight from main without the demo (PR #7), then fixed the knife not doing damage, the drop/bullet sprites, and a few crashes (PR #8)
    - Unit tests (JUnit): waves, difficulty, barricades, flowfield, counters, keybinds, settings, combat, plus a performance benchmark
    - Test results: all tests pass, the game was tested through all 10 waves up to the win, ~500 fps (hardware dependent so benchmark may vary), no memory growth

- Rifano
1. Player, Movement system
2. Weapons & Shooting strategy
3. Projectiles & Loot Drops
4. Input, Observers, Audio & UI
5. Backend & Leaderboard Integration

- Bryan
1. Enemy behaviours ("enemies" package in frontend)
     - Created the enemy behaviors for each type of enemy such as Slasher, Bastion, Mutated, Guard, and King
2. Sprites (inside "assets [main]" package in frontend)
    - Created the sprites for the player, zombie types, and items such as "PlayerWeapons1.png", "BossAndMiniBoss.png", and "WeaponsDropped.png"
3. Movement system for enemies ("patterns.entityStrategy" package)
     - Created the movement pattern for the zombies
4. Others
    - Recycled "AssetManager" class, libGDX initialzation, and SpringBoot initialization 

