# Our History — Minecraft story mod

**Minecraft Java:** 1.20.1 · **Forge:** 47.x · **Java:** 17 · **Mod ID:** `ourhistory`

A story mod about Эвелина and Толя. The target is a complete campaign with a school, NPCs, quests, relationship progression, smartphone, chats and minigames.

## Implemented in the current source

- Forge mod entry point and item registration.
- **Story Journal** item: right-click advances through five story chapters; sneak + right-click replays the current chapter.
- **Smartphone** item: displays an in-game phone/status panel in chat as an early interaction prototype.
- Player-persistent story chapter, trust score and hug counter data.
- The five known story scenes are represented in code, from the first remembered school interaction to the 12 December confession.
- Russian and English item names and item models.
- GitHub Actions build workflow.

## Important status

This is a playable **early prototype**, not yet the complete mod requested. It currently does not contain the finished school map, animated character NPCs, dialogue GUI, full smartphone GUI, actual minigames, hug interaction between NPCs, custom models/textures, or a tested release JAR. Those are the next implementation milestones. The story intentionally stops at the known confession; it does not invent an in-person meeting or phone call afterwards.

## Story details encoded

- First remembered interaction: around three days before Толя transferred into fifth grade; Эвелина said something to Матвей and Толя replied.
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

## Roadmap

1. Build and verify the current source against Forge 1.20.1.
2. Add the explorable school layout and school-day events.
3. Add Эвелина, Толя and Матвей NPCs with dialogue and quest triggers.
4. Add an actual dialogue UI and branching choices.
5. Add a graphical smartphone with Telegram/MAX-style fictional chats, gallery, notifications and original minigames.
6. Connect NPC interactions, hugs, trust and story chapter progression.
7. Add custom skins/models, sounds, textures, and package a tested JAR.

No real private messages, photos or voice recordings are included in this repository.
