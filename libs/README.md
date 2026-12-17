# libs

These jars are local build / development-runtime dependencies and are **not**
shaded into the Xiang mod jar. They are included so the project can be built
and run offline against the exact versions it was tested with.

| File | Purpose | Upstream |
| --- | --- | --- |
| `jei-1.21.1-neoforge-19.51.0.418.jar` | JEI API at compile time, plus local `runClient` | Just Enough Items (MIT) |
| `appliedenergistics2-19.2.17.jar` | Local `runClient` / `runServer` only | Applied Energistics 2 (LGPL-3.0) |
| `guideme-21.1.17.jar` | AE2 runtime dependency for local runs | GuideME (LGPL-3.0) |

The built `xiang-1.0.0.jar` declares AE2 and JEI as required mod dependencies
in `META-INF/neoforge.mods.toml`; install those mods separately in the game.
