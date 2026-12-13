# Our History — Minecraft story adventure

**Minecraft Java:** 1.20.1 · **Forge:** 47.x · **Java:** 17 · **Mod ID:** `ourhistory`

An original story adventure inspired by the scale and presentation of episodic Minecraft series. It follows the real milestones shared by Эвелина and Толя; gameplay challenges are fictional recreations, not claims about events that happened in real life.

## Current playable systems

- Story journal with five chapters, from the first remembered school interaction to the 12 December confession.
- Persistent player data for chapter, trust and hug count.
- Three summonable story NPCs: Эвелина, Толя and Матвей. They use vanilla villager visuals for now and have cycling dialogue.
- Timed dialogue cutscene playback through `/ohscene`, or `/ohscene 1` through `/ohscene 5`.
- A milestone quest chain with seven stages, triggered by talking to Матвей, talking to Эвелина, opening the phone, revisiting dialogue, a hug interaction and completing the confession chapter.
- New players are moved into the city centre automatically on first join; `/ohcity` returns to the central square; `/ohquest` displays the current objective; `/ohquest restart` restarts only the objective chain.
- The overworld is procedurally converted into a persistent city as chunks are first explored. The planned urban footprint is approximately 38×38 km (about 1,440 km², comparable in area to Saint Petersburg); chunks outside the city boundary remain normal Minecraft terrain.
- The city is generated on demand rather than preloaded all at once, and a compact saved bitset prevents already-generated chunks from being rebuilt when revisited.
- Major city features include a street grid, arterial avenues, curving canals, parks, residential blocks, a central square, a cafe district, a shopping arcade and a school quarter.
- The city contains a school district, apartment blocks, a cafe, shopping arcade, park, fountain, benches, street grid, sidewalks and streetlights. Four landmark blocks trigger one-time exploration discoveries.
- The optional `/ohschool` generator remains available for a separate, more detailed school campus.
- A school-wing construction item and a basic arithmetic arcade challenge.
- Smartphone item with story status text.
- GitHub Actions compiles the Forge mod and uploads a JAR artifact.

## Honest development status

This is still an **early playable foundation**, not yet a production-scale story mod. The dialogue scenes are timed text, not cinematic camera sequences. NPCs currently use vanilla villager models. The phone is not yet a graphical smartphone interface. The procedural city establishes a large urban footprint, but its buildings are currently simple block-built shells and repeating districts, not detailed hand-crafted replicas of Saint Petersburg. Interiors, NPC schedules, vehicles, bridges and transit still need substantial work. The arcade challenge is a simple command-based prototype, not a collection of polished mini-games.

Next major milestones:
1. Deepen the generated city districts with complete interiors, recognizable landmarks, bridges, embankments, transport and explorable buildings.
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
