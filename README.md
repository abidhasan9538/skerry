# Skerry

A 2D pirate action-platformer built from scratch in pure Java (Swing/AWT) with zero external dependencies.

## Features

- **Custom 2D Engine** — Smooth 120 FPS rendering / 200 UPS game loop.
- **Action Combat** — Melee attacks, dash power-attacks, potions, and breakable barrels/crates.
- **5 Handcrafted Levels** — Patrol & charge enemies (Crabby, Pinkstar, Shark), cannon traps, spikes, parallax skies, and dynamic rain.
- **Built-in Audio & Menus** — Music, sound effects, volume sliders, pause/options screens, and credits.

## Controls

| Key | Action |
| :--- | :--- |
| `A` / `D` | Move left / right |
| `Space` | Jump |
| `Left Click` | Attack |
| `Right Click` | Power dash |
| `Esc` | Pause / Menu |

## Run Locally

Requires **Java 17+**.

```bash
git clone https://github.com/abidhasan9538/skerry.git
cd skerry
javac -d out $(find src -name "*.java")
java -cp out:resources main.MainClass
```

*(On Windows, use `-cp "out;resources"`. In an IDE, mark `src` as Sources and `resources` as Resources, then run `main.MainClass`.)*

## Credits

- **Created by:** Abid Hasan Utsha & Fahad Mahbub
- **Art & Audio:** [Pixel Frog](https://pixelfrog-assets.itch.io/), [SVL](https://svl.itch.io/), [Freesound](https://freesound.org/)
