# Agents

Tectonics is a puzzle platformer game centered around a noise mechanic.

It's implemented in libGDX, Ashley, Box2D, and Java 25 with desktop (lwjgl3) and web (teavm) backends. These additional libraries are available as needed:

- GDX AI
- Box2D
- Box2D lights
- Cringe (noise library)
- Shape Drawer

Useful commands:

```bash
./gradlew build
```

## Documentation

Required reading:

- [docs/mechanics.md](docs/mechanics.md) contains a description of all Tectonic's main gameplay mechanics.

## Additional instructions

This is a primarily human-authored project, not a vibe-coded one.

- Do not make changes beyond those directly requested by the user.
- Syncronously ask the user before making any architecture, design, or gameplay decisions.
- Do not include agent decisions in generated documentation to avoid contingent behavior or design from ossifying.
- You may suggest improvements to the codebase as you encounter flaws.
- If an existing library would solve a problem you have, instead of re-implementing the features, ask the user for permission to import the library

## Maintaining this document

The initial draft of AGENTS.md is bare-bones. Please suggest improvements of orientation information or additional instructions learned from interaction witht he user.

Do not use this document as a dumping ground for documentation or useful notes; that kind of information belongs either as in-code JavaDoc (preferred) or in `docs/`.
