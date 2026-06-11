# Duke's Byte Dodge 🎮

**A constraint-engineered Java game starring Duke, the Java mascot.**

## Official Size

| Artifact | Size |
|---|---|
| `target/classes/DukeGame.class` | **6,951 bytes** |
| Runtime asset files | **0 bytes** |
| **TOTAL** | **6,951 bytes** |

Zero asset files — Duke and all game elements are rendered entirely from AWT/Swing primitives.

## Gameplay

Duke stands guard at the bottom of a cyberpunk grid. Corrupt bytes (hex glyphs) rain down from the network. Move Duke left and right to dodge them. Each byte that passes earns a point. Three lives. Every 10 points raises the difficulty level (up to level 8).

**Controls:**
- `←` / `→` — Move Duke
- `SPACE` — Start / Retry

## Build & Run

Requires JDK 21+.

**With Maven:**
```bash
mvn compile
java -cp target/classes DukeGame
```

**Without Maven (from project root):**
```bash
javac -d target/classes src/main/java/DukeGame.java
java -cp target/classes DukeGame
```

## Engineering Decisions

### Why 6,951 bytes?

Every architectural choice was measured against its bytecode cost:

**1. Single class, no inner classes**
Inner classes generate `$1.class` files. Lambdas in the game loop would add anonymous class files. Everything is top-level — one `.java` → one `.class`.

**2. Flat `int[]` for enemy state**
`bt[N*4]` holds `[x, y, speed, glyph]` for all 8 bytes. Using 8 `ByteEnemy` objects would cost ~300+ bytes in object headers, field references, and constructor bytecode.

**3. Palette as `int[]` with lazy `Color c(int i)`**
Nine `static final Color` fields would bloat the constant pool with 9 `getstatic` references and 9 `<clinit>` entries. The `int[]` + factory method costs one `getstatic` for the array + one `iaload` + one `new Color(int)` per call — cheaper in aggregate.

**4. `drawChars()` instead of `String.valueOf(char)`**
`g.drawChars(HEX, index, 1, x, y)` avoids allocating a temporary `String` wrapper per byte glyph per frame.

**5. No asset files**
Duke is rendered from `fillOval`, `fillRoundRect`, `fillRect`, and `drawLine` calls. The Unicode star `★` (U+2605) provides the badge detail. Zero bytes in asset files.

**6. Inline `new Font(...)` beats `static final Font` fields**
Counterintuitively, 8 `static final Font` fields increase size because `<clinit>` bytecode must initialize each one. At this call count, inline `new Font(...)` in the paint path costs less total bytecode than the static initializer overhead.

**7. `int`-typed constants packs into single bytecodes**
Values ≤127 use `bipush` (2 bytes); `ldc` would be needed for larger values. All layout constants (width, height, speeds) were chosen to fit in `bipush` range where possible.

## What "Duke" Means Here

Duke is the protagonist — the player character. His winking eye animation, red hat, orange body, and star badge are faithful to the original Java mascot design, rendered from primitives. Duke's presence is central: you play as Duke, the screen titles him, his life icons guard the HUD.
