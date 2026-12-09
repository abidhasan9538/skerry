# Skerry — UML Class Diagrams

Class diagrams for all 47 classes in `src/`, across 10 packages
(`main`, `inputs`, `gamestates`, `entities`, `levels`, `objects`, `effects`, `ui`, `audio`, `utils`).

| # | Diagram | What it shows |
|---|---------|---------------|
| 1 | [Architecture overview](1-overview.png) | How the major classes fit together (no members) |
| 2 | [Game loop, input & state machine](2-core-and-states.png) | `Game`, the Swing window/panel, input listeners, and the `State` pattern |
| 3 | [Gameplay](3-gameplay.png) | Entity and enemy hierarchy, levels, game objects, managers, effects |
| 4 | [UI & audio](4-ui-and-audio.png) | Buttons, overlays, audio options, `AudioPlayer` |
| 0 | [Complete diagram](0-full-class-diagram.png) | Every class, grouped by package (large, best opened as [SVG](0-full-class-diagram.svg)) |

## Architecture overview

![Architecture overview](1-overview.png)

## Game loop, input & state machine

![Game loop, input and state machine](2-core-and-states.png)

## Gameplay: entities, levels & objects

![Gameplay](3-gameplay.png)

## UI & audio

![UI and audio](4-ui-and-audio.png)

## Notation

| Symbol | Meaning |
|--------|---------|
| `+` / `-` / `#` | public / private / protected |
| underlined | static |
| hollow triangle, solid line | inheritance (`extends`) |
| hollow triangle, dashed line | interface realization (`implements`) |
| filled diamond | composition (the owner creates and holds it) |
| hollow diamond | aggregation |
| solid arrow | association (holds a reference) |
| dashed arrow | dependency (creates / uses) |

Members shown are the ones that matter for the design; layout constants and trivial getters/setters are left out.
`Constants`, `HelpMethods` and `LoadSave` are static utility classes used throughout, so only their main users are linked.

## Editing

Each diagram's source is the matching `.mmd` file (Mermaid). Edit it and re-render at
[mermaid.live](https://mermaid.live), or paste it into a ```` ```mermaid ```` block in any Markdown file on GitHub.
