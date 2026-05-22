# World of Zuul: Uncertain Fate

A Maven-based Java text adventure that expands **World of Zuul** into a narrative puzzle RPG about understanding rules, resisting loops, and eventually gaining the right to write new chapters.

The player explores rooms, reads clues, solves puzzles, plays mini-games, collects materials, crafts `soul_bell`, weakens the Zuul Overlord, defeats him, and then faces a dynamic Fate Core choice screen. The number of final choices depends on how many anti-cycle key items the player earned.

---

## 1. Core Experience

```text
enter area → observe clues → solve puzzle → play mini-game
→ gain item or world flag → weaken boss → defeat boss
→ choose fate based on earned anti-cycle authority
```

Gameplay layers:

| Layer | Goal | System |
| --- | --- | --- |
| Exploration | Move through connected rooms | `Room`, `WorldMap` |
| Puzzle | Unlock mechanisms and gates | `PuzzleEngine` |
| Resource | Collect and craft | `Inventory`, `CraftingSystem` |
| Fate | Mini-games, boss, endings | `MiniGameBridge`, `BattleSystem`, `zuul.ending` |
| Creator | Load custom JSON chapters | `zuul.custom` |
| Persistence | Save and load runtime snapshots | `zuul.save` |

---

## 2. Story Arc

The Zuul world was stabilized by the Fate Core, formed from Memory, Order, and Soul. The Zuul Overlord corrupted it with fate dice, trapping the world in a loop.

The player's growth path is:

```text
challenger → puzzle solver → rebel → cycle breaker → chapter writer
```

The true final theme:

```text
You do not sit on the throne.
You do not destroy the world.
You end the loop and begin writing your own chapter.
```

---

## 3. Architecture

```text
zuul
├── core
├── event
├── puzzle
├── minigame
├── ending
├── custom
├── story
├── save
├── world
├── player
├── item
├── battle
└── state
```

Design rule:

```text
Core controls flow.
Puzzles handle logic gates.
Mini-games return standardized results.
Events convert results into world flags, rewards, damage, and boss weaknesses.
Final choices are generated from key items.
Custom chapters reuse existing world/event/minigame systems.
```

---

## 4. Main Map

```text
                 [Memory Library] -- [Broken Shelf]
                         |
[Alchemy Workshop] -- [Fate Hall] -- [Mirror Corridor] -- [Broken Mirror Room]
        |                |
[Triple Seal Gate]  [Rune Floor]
        |                |
 [Zuul Throne]      [Order Altar]
                         |
                  [Soul Garden]
                    /        \
        [Material Storage]  [Whisper Pool]
```

---

## 5. Anti-Cycle Key Items

| Item ID | Name | Source |
| --- | --- | --- |
| `blank_dice` | Blank Dice | Broken Shelf truth line |
| `savebreaker_key` | Savebreaker Key | Mirror great success or Broken Mirror Room |
| `nameless_badge` | Nameless Badge | Triple Seal Gate |
| `pure_seed` | Pure Seed | Soul Garden great success |
| `throne_fragment` | Throne Fragment | Defeat Zuul Overlord |

These items determine the final choices shown after the boss.

---

## 6. Final Choice System

After the Zuul Overlord is defeated, the game does not immediately end. It opens the Fate Core final-choice state.

Use:

```text
choices
choose <number>
choose <choice_id>
```

Choice unlock table:

| Key Item Count | New Choice |
| --- | --- |
| 0 | `sit_on_throne` |
| 1 | `question_core` |
| 2 | `refuse_throne` |
| 3 | `break_core` |
| 4 | `call_uncertain_self` |
| 5 | `write_own_chapter` |

Choosing `write_own_chapter` sets `cycle_broken = true` and `creator_mode_unlocked = true`.

---

## 7. Commands

```text
go north/south/east/west/up/down
look
inspect <object>
read <object>
answer <content>
use <item>
status
inventory
bag
clues
flags
craft soul_bell
choices
choose <number|choice_id>
custom list
custom info <chapter_id>
custom validate <chapter_id>
custom play <chapter_id>
archive list
archive info <boss_id>
archive select <boss_id> [boss_id...]
archive delete <boss_id>
save <id>
load <id>
saves
menu
reset
help
quit
```

`custom play` is locked until Creator Mode is unlocked.

---

## 8. Basic Walkthrough

One route to unlock all final choices:

```text
go north
go west
go east
go south
go east
answer 21
6
5
5
5
go west
go south
answer south north east west
go south
roll
go south
match
match
match
go west
go east
go north
go north
go north
go west
craft soul_bell
use soul_bell
go south
answer open
go south
choices
choose write_own_chapter
custom list
custom play my_first_chapter
```

Dice results are random, but this route can still open the Triple Seal Gate through `soul_bell`.

---

## 9. Creator Mode

Creator Mode loads JSON files from:

```text
custom-chapters/
```

Current supported custom event types:

| Type | Behavior |
| --- | --- |
| `story` | Shows text |
| `reward` | Gives an item |
| `minigame` | Starts an existing mini-game |
| `battle` | Starts a custom or legacy boss battle |
| `puzzle` | Starts a custom answer-based puzzle with onSolved/onFailed events |
| `setFlag` | Sets a custom world flag |
| `ending` | Ends the custom chapter |

Sample chapter:

```text
custom-chapters/my-first-chapter.json
```

Legacy boss trial:

```text
custom-chapters/legacy-trial.json
```

Validation checks include missing IDs, invalid exits, unsupported event types, and unregistered mini-game IDs.

---

## 10. Legacy Boss

If the player chooses `sit_on_throne`, the game saves a legacy boss archive:

```text
legacy-boss.json
```

Custom chapters can reference that saved boss:

```json
{
  "type": "battle",
  "enemy": {
    "source": "legacy_boss"
  },
  "rewardItemId": "legacy_sigil"
}
```

The archive preserves derived boss stats, inherited items, and traits such as `mirror_memory`, `bell_rage`, `corrupted_fate`, and `stolen_seed`.

---

## 11. Legacy Boss Archive

The 1.0 release includes an in-game archive UI.

```text
archive list
archive info legacy_boss
archive select legacy_boss
archive select mirror_king ash_librarian
archive delete mirror_king
back
```

Selecting multiple bosses starts a simple gauntlet: each victory restores a small amount of HP and advances to the next archived boss.

---

## 12. Visual Chapter Editor

A browser-based visual editor is available at:

```text
custom-chapters/editor.html
```

Open it in a browser to:

- Import an existing JSON chapter file.
- Edit chapter metadata.
- Add rooms and exits.
- Configure story, reward, mini-game, battle, puzzle, setFlag, and ending events.
- Configure `legacy_boss` battle events.
- Validate JSON parse errors, missing chapter IDs, invalid exits, unregistered mini-games, puzzle fields, and missing battle enemies.
- Preview and download generated JSON.

Save downloaded JSON files into `custom-chapters/`, then run:

```text
custom validate <chapter_id>
custom play <chapter_id>
```

---

## 13. Build and Run

Requirements:

- Java 21 or later
- Maven 3.8 or later

```bash
mvn test
mvn package
java -jar target/world-of-zuul-uncertain-fate-1.0.0.jar
```

The packaged jar is shaded, so Jackson is included for custom chapter JSON loading.

---

## 14. Testing and CI

Current tests cover:

- Command parser aliases
- Puzzle solving
- Crafting formula
- Mini-game bridge lifecycle
- Event result resolver behavior
- Boss weakening through `WorldState`
- Final choice availability and resolution
- Creator Mode unlock flags
- Custom chapter JSON loading and validation
- Legacy boss archive save/load
- Legacy boss battle event validation
- Save/load persistence
- Item, puzzle, and world-map registries/connections
- Duplicate reward guard behavior
- Main menu, profile-backed Creator Mode unlock, and Continue flow
- Custom puzzle event validation/runtime
- Interactive custom battle and archive battle flow
- Browser editor import and validation support

GitHub Actions runs:

```bash
mvn -B test package
```

---

## 15. 1.0 Release Status

The 1.0 release completes the previously unfinished systems:

- Main menu with New Game, Continue, Custom Chapter, Legacy Boss Archive, and Quit.
- Profile persistence in `saves/profile.json` for Creator Mode and cycle-broken state.
- Save schema versioning and active custom battle snapshot fields.
- Interactive custom battle commands: `attack`, `defend`, `roll`, `use <item>`, `status`, `flee`.
- Legacy Boss Archive list/info/delete/select and multi-boss gauntlets.
- Custom JSON puzzle events with `answer`, `maxAttempts`, `onSolved`, `onFailed`, and optional `skip`.
- Exportable story text resources under `src/main/resources/story/en/story-text.properties`.
- Visual editor JSON import and browser-side validation using Java-aligned error codes.

---

## 16. Extension Points

- Add a mini-game by implementing `MiniGameModule` and `MiniGameSession`.
- Add a puzzle by implementing `Puzzle` and registering it in `PuzzleEngine`.
- Add a final ending by extending `FinalChoiceType` and `FinalChoiceResolver`.
- Add custom chapter features by expanding `CustomEventConfig` and `CustomChapterService`.
- Add new items by registering them in `ItemRegistry.defaults()`.

---

## 17. Save / Load

The game supports JSON save files under:

```text
saves/
```

Commands:

```text
save <id>
load <id>
saves
reset
```

The save snapshot includes:

- Current room ID
- Player HP
- Inventory
- Player statuses
- World flags and counters
- Current `GamePhase`
- Active custom battle enemy and HP
- Permanent profile unlocks in `profile.json`

---

## 18. Implemented Infrastructure Checklist

Implemented support modules:

- `GamePhase`: `MAIN_MENU`, `EXPLORE`, `CUSTOM`, `CUSTOM_PUZZLE`, `MINIGAME`, `BATTLE`, `CUSTOM_BATTLE`, `FINAL_CHOICE`, `LEGACY_BOSS_ARCHIVE`, `GAME_OVER`.
- `FlagRegistry`: central constants for important world-state flags.
- `ItemRegistry`: central item catalog for key items, materials, clues, and rewards.
- `CraftingRecipe`: recipe model used by `CraftingSystem`.
- `PuzzleRegistry`: duplicate-safe puzzle registration.
- `SaveService`: JSON save/load/list/reset.
- Contextual help for mini-game and final-choice states.
- Inventory duplicate guard to avoid repeated key-item rewards.
