
# IPCE: The Ecpium Chronicles

![IPCE Logo](assets/ipce_titlescreen.png)

A Java-based RPG inspired by ECPI University's *Epic Final Project*, demonstrating advanced object-oriented programming and narrative-driven gameplay centered on the evolution of consciousness.


## Requirements

- Java Development Kit (JDK)
- Git
- Java-compatible IDE (optional)

Verify your Java installation:

```bash
java -version
javac -version
```

## Installation

Clone the repository:

```bash
git clone https://github.com/<username>/IpceEcpiumChronicles.git
cd IpceEcpiumChronicles
```

## Build & Run

The following commands assume Java source files reside in `src/` and the application entry point is `Main.java` in the default package.

### Compile

```bash
javac -d out src/*.java
```

### Run

```bash
java -cp out Main
```

### Clean

Remove compiled class files:

**Windows (PowerShell):**

```powershell
Remove-Item -Recurse -Force out
```

**Linux/macOS:**

```bash
rm -rf out
```

> Build commands may change as the project's package structure and dependencies evolve.

## Features

- Object-oriented entity and character systems
- RPG attributes and character progression
- NPC interactions and dialogue
- Modular architecture for future expansion
- Narrative-driven gameplay

## Documentation

- [Origins](docs/ORIGINS.md) — Project background and inspiration
- [Story](docs/STORY.md) — Narrative development and worldbuilding

## Development Status

**Early Development** — Initial architecture and core gameplay systems are under development.

## Acknowledgments

Inspired by ECPI University's *Epic Final Project*. Developed as an independent, educational, and creative project.

## License

MIT

---

<sub>**Artwork Attribution:** Visual artwork featured in this project was created with generative AI assistance under human creative direction. AI-generated imagery is used for illustrative and promotional purposes.</sub>

