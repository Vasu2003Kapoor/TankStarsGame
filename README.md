# 🎮 Tank Stars

A 2D artillery combat game built in **Java** using **libGDX**, inspired by the classic Tank Wars. Features physics-based projectile combat, destructible terrain, AI opponents, and a modular architecture demonstrating advanced OOP and low-level system design principles.

![Java](https://img.shields.io/badge/Java-17+-orange?logo=java)
![libGDX](https://img.shields.io/badge/libGDX-1.12.1-red)
![Patterns](https://img.shields.io/badge/Design%20Patterns-7-blue)
![License](https://img.shields.io/badge/License-MIT-green)

---

## 🎯 Features

### Gameplay
- **3 Tank Types** — Abrams (high HP), Helios (energy shield), Toxic (poison AoE) with unique stats
- **4 Weapon Types** — Missile, Shotgun, Cluster Bomb, Laser with distinct damage falloff curves
- **Destructible Terrain** — Terrain deforms on projectile impact using vertex displacement
- **Wind System** — Randomized per-turn wind affecting projectile trajectories
- **Fuel-Based Movement** — Limited movement per turn with visual fuel bar
- **AI Opponent** — Heuristic-based AI with angle/power estimation and configurable accuracy
- **Trajectory Preview** — Dotted arc showing projected path during aiming phase
- **Distance-Based Damage** — Linear/quadratic falloff from blast center, not binary hit/miss
- **Turn Timer** — 30-second countdown with auto-fire on expiry
- **Save/Load** — Full game state serialization to JSON
- **Explosion Effects** — Expanding colored circles with alpha fade

### UI/UX
- **Full HUD** — Color-coded health bars, fuel bar, power/angle display, wind indicator, turn indicator, notification system
- **Settings Screen** — Master, SFX, and music volume sliders
- **Pause Menu** — Resume, save, and exit options
- **Game Over Screen** — Winner announcement with scores and replay option
- **Tank Selection** — Visual selector with stat comparison for both players

---

## 🏗️ Architecture

### Package Structure (43 source files, 10 packages)

```
com.tankstars.game
├── TankStars.java                  # Entry point, screen manager
├── GameConfig.java                 # All constants (zero magic numbers)
│
├── model/                          # Game state (Model layer)
│   ├── GameModel.java              # Central game state container
│   ├── GamePhase.java              # MOVEMENT → AIMING → FIRING → RESOLUTION → TURN_SWITCH
│   ├── Tank.java                   # Physics body + stats + weapon loadout
│   ├── TankType.java               # Enum: ABRAMS, HELIOS, TOXIC
│   ├── TankFactory.java            # Factory pattern for tank creation
│   ├── Projectile.java             # Physics-driven projectile with wind
│   ├── Terrain.java                # Destructible heightmap terrain
│   ├── Health.java / Fuel.java     # Value-object components
│   ├── Wind.java                   # Per-turn wind generation
│   └── Player.java                 # Player identity + score tracking
│
├── weapons/                        # Strategy pattern
│   ├── WeaponType.java             # Enum with display metadata
│   ├── WeaponStrategy.java         # Interface: damage(), blastRadius(), etc.
│   ├── MissileWeapon.java          # Linear falloff, medium radius
│   ├── ShotgunWeapon.java          # Spread pattern, small radius
│   ├── ClusterBombWeapon.java      # Two-tier blast zone
│   └── LaserWeapon.java            # Quadratic falloff, large radius
│
├── events/                         # Observer pattern
│   ├── EventBus.java               # Singleton pub/sub system
│   ├── GameEvent.java              # DamageEvent, TurnEndEvent, GameOverEvent
│   └── EventListener.java          # Subscriber interface
│
├── commands/                       # Command pattern
│   ├── Command.java                # Interface: execute(), undo()
│   ├── MoveCommand.java            # Reversible tank movement
│   ├── ShootCommand.java           # Fire action
│   └── CommandHistory.java         # Undo/redo stack
│
├── ai/
│   └── AIController.java           # Heuristic targeting + movement
│
├── screens/                        # Controller + View layer
│   ├── MenuScreen.java             # Title screen
│   ├── HomeScreen.java             # Main menu (PvP, vs AI, Load, Settings)
│   ├── SelectScreen.java           # Tank selection for both players
│   ├── GameScreen.java             # Core game loop (~500 lines)
│   ├── SettingsScreen.java         # Volume controls
│   ├── GameOverScreen.java         # Results display
│   └── ContactHandler.java         # Box2D collision callback
│
├── ui/                             # View components
│   ├── HUD.java                    # Composite HUD manager
│   ├── HealthBar.java              # Color-coded (green → red)
│   ├── FuelBar.java                # Cyan fill bar
│   ├── PowerBar.java               # Orange power indicator
│   └── WindIndicator.java          # Directional arrow + speed
│
├── save/                           # Persistence
│   ├── SaveManager.java            # JSON serialization via libGDX
│   └── GameSaveData.java           # Serializable state snapshot
│
├── utils/                          # Pure functions
│   ├── TrajectoryCalculator.java   # Parametric arc with wind
│   └── DamageCalculator.java       # Delegates to WeaponStrategy
│
└── assets/
    └── Assets.java                 # Singleton texture/sound manager
```

### Design Patterns

| Pattern | Implementation | Purpose |
|---------|---------------|---------|
| **Strategy** | `WeaponStrategy` → 4 weapon classes | Interchangeable damage algorithms |
| **Factory** | `TankFactory.create(TankType)` | Encapsulated tank construction with preset configs |
| **Observer** | `EventBus.subscribe()` / `post()` | Decoupled damage/turn/gameover notifications |
| **Command** | `MoveCommand`, `ShootCommand`, `CommandHistory` | Undoable actions, replay capability |
| **State** | `GamePhase` enum driving phase transitions | Clean turn-based game loop |
| **Singleton** | `Assets`, `EventBus` | Shared resource management |
| **MVC** | `GameModel` / `GameScreen` / `HUD` | Separation of concerns |

### SOLID Principles Applied

- **S** — Each class has one responsibility (e.g., `DamageCalculator` only calculates damage)
- **O** — New weapons added by implementing `WeaponStrategy`, no existing code modified
- **L** — All `WeaponStrategy` implementations are interchangeable
- **I** — Small interfaces (`EventListener`, `Command`, `WeaponStrategy`)
- **D** — `GameScreen` depends on `WeaponStrategy` abstraction, not concrete weapon classes

---

## 🚀 Getting Started

### Prerequisites
- **JDK 17+**
- **Gradle 7+** (wrapper included)

### Build & Run

```bash
cd tank/TankStarsGame

# Build
./gradlew build

# Run desktop version
./gradlew desktop:run
```

### Controls

| Key | Action |
|-----|--------|
| `A` / `D` | Move tank left/right (consumes fuel) |
| `W` / `S` | Adjust aim angle |
| `Q` / `E` | Adjust power |
| `1-4` | Select weapon |
| `Space` | Fire |
| `Z` | Undo last move |
| `Escape` | Pause menu |

---

## 📸 Game Flow

```
MenuScreen → HomeScreen → SelectScreen → GameScreen → GameOverScreen
                ↑              ↓                           ↓
            SettingsScreen   (both players          (Play Again loops
             (volume)        select tanks)           back to Select)
```

### Turn Phases
```
MOVEMENT (A/D + fuel) → AIMING (W/S/Q/E + preview) → FIRING (Space) → RESOLUTION (damage + terrain destruction) → TURN_SWITCH
```

---

## 🧪 Technical Highlights

- **Single Box2D World** — All physics bodies coexist for proper collision detection
- **Collision Filtering** — Category bits separate tanks, projectiles, and terrain
- **Terrain Destruction** — Vertex heights lowered in blast radius, physics chain rebuilt per impact
- **Wind Physics** — Applied as continuous force on projectile bodies during flight
- **AI Targeting** — Calculates optimal angle via `atan2`, estimates power from distance, adds Gaussian noise for difficulty tuning
- **Memory Management** — Singleton `Assets` class with `dispose()` chains; no texture leaks
- **Zero Magic Numbers** — All constants in `GameConfig.java`
- **JSON Save System** — Serializes tank positions, health, fuel, terrain state, scores, turn, and wind

---

## 📁 Asset Requirements

Place the following in `core/assets/`:

```
backgrounds/
  menu_bg.png, home_bg.png, select_bg.png, game_bg.png, settings_bg.png, gameover_bg.png
tanks/
  abrams.png, helios.png, toxic.png, abrams_turret.png, helios_turret.png, toxic_turret.png
weapons/
  missile.png, shotgun.png, cluster.png, laser.png
ui/
  health_bar_bg.png, fuel_bar_bg.png
audio/
  menu_music.mp3, game_music.mp3, explosion.wav, shoot.wav, click.wav, victory.wav
```

> **Note:** The game uses ShapeRenderer fallbacks for most visuals, so missing assets won't crash — they'll render as colored shapes.

---

## 📄 License

MIT License — see [LICENSE](LICENSE) for details.
