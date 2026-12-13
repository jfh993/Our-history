# Our History — Minecraft story adventure

**Minecraft Java:** 1.20.1 · **Forge:** 47.x · **Java:** 17 · **Mod ID:** `ourhistory`

An original story adventure inspired by the scale and presentation of episodic Minecraft series. It follows the real milestones shared by Эвелина and Толя; gameplay challenges are fictional recreations, not claims about events that happened in real life.

## Current playable systems

- Story journal with five chapters, from the first remembered school interaction to the 12 December confession.
- Persistent player data for chapter, trust and hug count.
- Three summonable story NPCs: Эвелина, Толя and Матвей. They use vanilla villager visuals for now and have cycling dialogue.
- Timed dialogue cutscene playback through `/ohscene`, or `/ohscene 1` through `/ohscene 5`.
- A milestone quest chain with seven stages, triggered by talking to Матвей, talking to Эвелина, opening the phone, revisiting dialogue, a hug interaction and completing the confession chapter.
- `/ohcity` generates the main 129×129 city hub; `/ohquest` displays the current objective; `/ohquest restart` restarts only the objective chain.
- The city contains a school district, apartment blocks, a cafe, shopping arcade, park, fountain, benches, street grid, sidewalks and streetlights. Four landmark blocks trigger one-time exploration discoveries.
- The optional `/ohschool` generator remains available for a separate, more detailed school campus.
- A school-wing construction item and a basic arithmetic arcade challenge.
- Smartphone item with story status text.
- GitHub Actions compiles the Forge mod and uploads a JAR artifact.

## Honest development status

This is still an **early playable foundation**, not yet a production-scale story mod. The dialogue scenes are timed text, not cinematic camera sequences. NPCs currently use vanilla villager models. The phone is not yet a graphical smartphone interface. The city generator is a block-built prototype map, not a hand-crafted production-scale city; building interiors, NPC schedules, vehicles and transit are still being expanded. The arcade challenge is a simple command-based prototype, not a collection of polished mini-games.

Next major milestones:
1. Expand city interiors, add residential streets, more shops, transit and explorable buildings.
2. Replace generic villagers with custom character models, skins, animations and expressive dialogue UI.
3. Add camera/blocking-based cinematic scenes with sound and music cues.
4. Build a real phone GUI with fictional chat threads, gallery, notifications and original mini-games.
5. Expand exploration with quest locations, collectibles, secrets and environmental storytelling.
6. Add polish, accessibility options, localization and repeated clean build tests.

The story intentionally stops at the known confession. It does not invent an in-person meeting or phone call afterwards.

## Story details encoded

- First remembered interaction: around three days before Толя transferred into fifth grade; Эвелина said something to Матвею and Толя replied.
- Remembered phrase: «Шаря взяла ложку».
- They became best friends and exchanged Telegram, then MAX contacts.
- They communicated more after being reseated at school.
- Trust, hugs and sharing personal things brought them closer.
- On 12 December, Эвелина confessed by message at 14:16; Толя replied «Давай» at 14:17.
- Толя had planned to confess at 15:30 that day.
- They have not met in person or called each other after the confession.

## Build locally

Install JDK 17 and Gradle 8.x, then run:

```bash
gradle build
```

On Windows use `gradle.bat build`. The JAR is written to `build/libs/`.

No real private messages, photos or voice recordings are included in this repository.
