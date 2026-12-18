AURORA COSMETICS  (Minecraft 1.21.11, Fabric, client-side)

Install: put the built jar + Fabric API in your mods folder.
Open the menu: RIGHT SHIFT (change it in Options > Controls > Aurora Cosmetics).
Press F5 to see yourself while you edit.

Cosmetics (all off by default):
  Crystal Wings, Thorn Crown, Halo, Cat Ears, Gold Coin, Light Orbs,
  Light Spirit, Light Hat, Custom Cape, Aura, Glow Steps
Every cosmetic has Size, Primary color, Secondary color (hue/saturation/brightness
sliders) and 12 color presets. Settings are saved in config/auroracosmetics.json.

They only show on YOUR character (nobody else sees them, it is client-side).

BUILD (GitHub Actions, no local setup):
  1. Put this whole project in a GitHub repo (or use the single-file workflow).
  2. Actions tab > "Build Aurora Cosmetics" > Run workflow.
  3. Download the jar from the Releases page (or the run's Artifacts).

BUILD locally:  ./gradlew build   (needs Java 21)  -> build/libs/auroracosmetics-1.0.0.jar
