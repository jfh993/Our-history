# Our History — Minecraft story mod

**Minecraft:** Java Edition 1.20.1 · **Loader:** Forge 47.x · **Java:** 17 · **Mod ID:** `ourhistory`

A story-driven Minecraft mod about Эвелина and Толя. The intended experience is a complete story campaign—not just a phone interface—with school exploration, NPC conversations, quests, relationship progression, and an in-game smartphone with chat-style scenes and minigames.

## Current repository state

This is the initial source scaffold:
- Forge 1.20.1 project structure and Gradle build configuration.
- Registered **Story Journal** item as the first in-game story interaction.
- Initial narrative outline based only on the details provided so far.

**This is not yet the complete playable mod.** The school map, character NPCs, quest engine, relationship persistence, smartphone UI, minigames, models, textures, full campaign, and game testing remain to be implemented.

## Story facts currently represented

- The first remembered interaction happened around three days before Толя transferred into fifth grade.
- Эвелина said something to Матвей; Толя overheard and replied.
- The remembered phrase is: «Шаря взяла ложку».
- They became close friends, exchanged Telegram contacts and later MAX contacts.
- After being reseated at school, they began communicating much more.
- Their friendship gradually became romantic.
- On **12 December**, Эвелина confessed by message at **14:16** and suggested dating. Толя replied «Давай» at **14:17**.
- Толя had planned to confess at **15:30** that day.
- They have not met in person or called each other after the confession. The current story endpoint must respect this.

Unknown future events are intentionally not invented.

## Build

Requirements: JDK 17 and internet access for Gradle dependency resolution.

Windows: `gradlew.bat build`  
Linux/macOS: `./gradlew build`

The built JAR will appear in `build/libs/`.

## Development plan

1. School world/map and classroom interactions.
2. NPCs for Эвелина, Толя, Матвей, with dialogue and story flags.
3. Chapter and quest system for the known friendship story.
4. Relationship values, trust, and hug interactions.
5. Smartphone interface with fictional chat screens, gallery, notifications, and original minigames inspired by the games they play.
6. Story progression ending at the known confession; later chapters only when real events are supplied.
7. Assets, localization, multiplayer checks, and in-game testing.

## License

No license has been selected yet. Do not redistribute personal screenshots/audio or third-party assets without permission.
