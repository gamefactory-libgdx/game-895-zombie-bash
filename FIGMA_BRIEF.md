# Figma AI Design Brief — Zombie Bash

---

## 1. Art Style & Color Palette

**Style:** Gothic cartoon — chunky ink outlines, hand-painted textures, exaggerated proportions. Think Tim Burton meets Saturday-morning cartoons: spooky but playful, never truly frightening. Environments use cracked stone, dead trees, and phosphorescent mist. Zombies are round-headed and goofy; friendly ghosts are translucent and soft-edged.

**Primary Palette:**
- `#1A0A2E` — Deep Crypt Purple (sky, backgrounds)
- `#2D5016` — Rotting Moss Green (ground, grave mounds)
- `#8B2500` — Dried Blood Red (accents, danger UI)
- `#C8A838` — Grave-Lamp Gold (highlights, score, coins)

**Accent:**
- `#7DFFD4` — Ghost Teal (friendly ghosts, life indicators, safe UI)
- `#FF6B1A` — Shovel Strike Orange (combo flash, hit effects)

**Font Mood:** Chunky slab-serif or distressed wood-cut lettering. Titles use a cracked-stone or rotting-wood texture treatment. Body copy uses a clean rounded font for legibility at small sizes. Think *Skeleboom* or *ReturnOfGanon* for headers; *DPComic* or *OrangeKid* for body.

---

## 2. App Icon — `icon_512.png` (512×512px)

**Background:** Radial gradient from `#2D1A4A` at center to `#0D0618` at edges — a deep twilight graveyard atmosphere. Subtle cracked-stone texture overlaid at low opacity across the full canvas.

**Central Symbol:** A worn wooden shovel centered and slightly angled (15° clockwise), its blade striking downward. The blade is mid-impact, surrounded by a burst of `#FF6B1A` sparks and dirt clods flying outward. A cartoonish zombie hand — grey-green, three stubby fingers — claws up from the bottom-center, just beneath the shovel blade.

**Glow & Shadow:** The shovel handle casts a long diagonal drop shadow toward the lower-left in `#0D0618` at 60% opacity. The spark burst radiates a warm `#FF6B1A` outer glow. A thin `#7DFFD4` rim light traces the left edge of the shovel, suggesting a ghost lurking just off-canvas.

**Mood:** Urgent, punchy, darkly comedic. The icon reads clearly at 48×48px — silhouette is shovel + clawing hand.

---

## 3. UI Screens (480×854 portrait)

---

### MainMenuScreen

**A) BACKGROUND IMAGE**
Full-canvas night graveyard panorama at dusk: layered parallax silhouettes of crooked headstones and leafless oak trees against a `#1A0A2E` sky with a large, hazy full moon in the upper-center casting `#C8A838` ambient light. Ground layer is `#2D5016` with cracked earth lines and tufts of dead grass. Three faint graveyard holes glow with a dim `#7DFFD4` mist rising from them in the mid-ground. A large decorative carved-stone banner frame sits center-screen — empty interior, ornate skull-and-vine border — sized ~340×90px, positioned vertically centered around Y=320px. A second smaller stone plaque frame, ~280×60px, sits below at ~Y=440px. Bats silhouetted near the moon. No text, no buttons.

**B) BUTTON LAYOUT**
```
ZOMBIE BASH (title label)   | top-Y=180px | x=centered          | size=380x90
PLAY                        | top-Y=310px | x=centered          | size=280x64
GRAVEYARD SELECT            | top-Y=394px | x=centered          | size=280x56
LEADERBOARD                 | top-Y=462px | x=centered          | size=280x56
SETTINGS                    | top-Y=530px | x=centered          | size=280x56
BOSS GUIDE                  | top-Y=598px | x=centered          | size=280x56
```

---

### GraveyardSelectScreen

**A) BACKGROUND IMAGE**
Wide stone archway frames the screen, its keystone carved with a grinning skull — arch spans full canvas width. Behind the arch, a foggy `#1A0A2E` night sky. Three distinct graveyard vignette zones arranged horizontally across the mid-screen (Y=300–580px): left zone has mossy village-style headstones with a weathervane silhouette (Village Cemetery); center zone has wrought-iron mansion gates with gargoyle finials (Haunted Mansion Grounds); right zone shows descending stone steps into darkness with Egyptian-style hieroglyph carvings (Ancient Crypt). Each zone is framed by a decorative arch-shaped stone panel, empty interior, `#C8A838` torch-light glow emanating from within. Ground has cracked flagstone texture in `#2D5016`. Ambient `#7DFFD4` mist drifts low across the floor. No text, no buttons.

**B) BUTTON LAYOUT**
```
SELECT GRAVEYARD (label)    | top-Y=80px  | x=centered          | size=360x60
VILLAGE CEMETERY            | top-Y=290px | x=centered          | size=260x160
HAUNTED MANSION             | top-Y=290px | x=left@110px        | size=260x160
ANCIENT CRYPT               | top-Y=290px | x=right@110px       | size=260x160
BACK                        | top-Y=20px  | x=left@20px         | size=120x44
LOCK OVERLAY (Mansion)      | top-Y=360px | x=left@175px        | size=50x50
LOCK OVERLAY (Crypt)        | top-Y=360px | x=right@175px       | size=50x50
```

---

### VillageScreen (gameplay bg — Village Cemetery)

**A) BACKGROUND IMAGE**
Daytime-to-dusk gradient sky: `#3D1F5E` upper half fading to `#8B2500` near the horizon, suggesting perpetual Halloween twilight. Ground plane is dark `#2D5016` soil with cracked-earth texture and patches of dead grass. Seven graveyard holes arranged in a 3-2-2 grid pattern across the mid-ground — each hole is a dark oval pit with subtle `#7DFFD4` glow. Mossy stone headstones of varying heights stand between holes, some tilted at angles. Background has silhouettes of a village church spire and bare willows. A low `#7DFFD4` ground mist layer at 40% opacity drifts across the soil. No UI, no zombies, no characters — purely environmental background art.

**B) BUTTON LAYOUT**
```
SCORE (label)               | top-Y=20px  | x=centered          | size=200x44
LIVES (heart row)           | top-Y=20px  | x=left@20px         | size=120x40
PAUSE                       | top-Y=20px  | x=right@20px        | size=44x44
ROUND INDICATOR             | top-Y=72px  | x=centered          | size=180x36
```

---

### MansionScreen (gameplay bg — Haunted Mansion Grounds)

**A) BACKGROUND IMAGE**
Stormy night sky in deep `#0D0618` with rolling purple-grey clouds lit from within by green lightning (`#7DFFD4` tint). The silhouette of a Victorian mansion looms in the upper background — jagged roofline, lit attic window. Ground is cracked flagstone courtyard with ornate wrought-iron fence posts framing the sides. Seven graveyard holes arranged in a denser 3-2-2 grid, each with a more angular stone surround and claw-mark scratches. Dead rose bushes and stone gargoyle pedestals decorate the mid-ground. Ground mist is heavier here — `#7DFFD4` at 60% opacity. Colour palette skews darker with more `#1A0A2E` saturation. No UI elements.

**B) BUTTON LAYOUT**
```
SCORE (label)               | top-Y=20px  | x=centered          | size=200x44
LIVES (heart row)           | top-Y=20px  | x=left@20px         | size=120x40
PAUSE                       | top-Y=20px  | x=right@20px        | size=44x44
ROUND INDICATOR             | top-Y=72px  | x=centered          | size=180x36
```

---

### CryptScreen (gameplay bg — Ancient Crypt)

**A) BACKGROUND IMAGE**
Underground stone chamber: barrel-vaulted ceiling in cracked `#1A0A2E` stone with glowing green rune carvings (`#7DFFD4`) illuminating the space. Walls have Egyptian hieroglyph engravings and wall-mounted torches casting flickering `#FF6B1A` pools of light. Ground is polished dark stone slab with seven graveyard holes cut directly into the floor — each hole has an eerie amber-green glow from below. Carved stone sarcophagi stand against the side walls as decorative props. Ceiling drips with `#7DFFD4` bioluminescent lichen. The atmosphere is claustrophobic and ancient. Colour palette is the darkest of the three: heavy `#1A0A2E` with `#C8A838` torch accents. No UI.

**B) BUTTON LAYOUT**
```
SCORE (label)               | top-Y=20px  | x=centered          | size=200x44
LIVES (heart row)           | top-Y=20px  | x=left@20px         | size=120x40
PAUSE                       | top-Y=20px  | x=right@20px        | size=44x44
ROUND INDICATOR             | top-Y=72px  | x=centered          | size=180x36
```

---

### GameOverScreen

**A) BACKGROUND IMAGE**
Cracked stone slab fills the canvas — heavy diagonal fracture line across the upper third, dust particles floating. Background colour is a dark radial vignette from `#2D1A4A` center to `#0D0618` edges. A large decorative tombstone silhouette dominates the upper-center — ornate gothic arch top, mossy surface — entirely blank interior, styled with skull-relief carvings on the arch surround. Below it, a wide ornate stone panel frame (~340×100px) sits at Y=440–540px, empty inside, chiseled border with crossbone motif. Scattered zombie hands claw up from the bottom corners as decorative border elements. Colour accents: `#8B2500` crack-glow, `#C8A838` dusty highlights.

**B) BUTTON LAYOUT**
```
GAME OVER (label)           | top-Y=160px | x=centered          | size=340x80
SCORE (label)               | top-Y=270px | x=centered          | size=260x50
HIGH SCORE (label)          | top-Y=330px | x=centered          | size=260x44
PLAY AGAIN                  | top-Y=460px | x=centered          | size=280x64
MAIN MENU                   | top-Y=544px | x=centered          | size=280x56
LEADERBOARD                 | top-Y=612px | x=centered          | size=280x56
```

---

### LeaderboardScreen

**A) BACKGROUND IMAGE**
Gothic hall of records: stone wall background in `#1A0A2E` with carved relief columns flanking both sides. Upper canvas has a large decorative carved-stone arch spanning the full width — empty keystone panel at top-center. The main area (Y=140–720px) features five horizontally stacked stone tablet frames, each ~420×80px, evenly spaced — all completely blank inside, with chiseled number-column divider lines suggesting rank, name, and score columns (purely decorative grooves, no text). Each tablet alternates subtle depth: odd rows slightly inset, even rows slightly raised. Gold `#C8A838` candle-flame accents flicker in the upper corners. Ground has a mosaic tile pattern. No text, no scores.

**B) BUTTON LAYOUT**
```
LEADERBOARD (label)         | top-Y=50px  | x=centered          | size=360x60
RANK # (labels ×5)          | top-Y=148px | x=left@30px         | size=40x72  (repeat +88px each)
PLAYER NAME (labels ×5)     | top-Y=148px | x=left@90px         | size=200x72 (repeat +88px each)
SCORE (labels ×5)           | top-Y=148px | x=right@30px        | size=120x72 (repeat +88px each)
BACK                        | top-Y=20px  | x=left@20px         | size=120x44
```

---

### BossGuideScreen

**A) BACKGROUND IMAGE**
Dark dramatic spotlight: radial vignette with `#0D0618` outer darkness bleeding to a central `#2D1A4A` pool of dim light. Center-canvas: a large empty circular stone platform (diameter ~280px, Y-center ~400px) with cracked stone texture and three glowing red rune circles around its perimeter — this is the boss arena platform, purely decorative. Upper section has a wide decorative banner frame (~380×90px at Y=120px), empty inside, draped with tattered purple cloth. A crack-pattern border frames the outer canvas edges. Red `#8B2500` lightning crackles in the upper corners. No characters, no text.

**B) BUTTON LAYOUT**
```
BOSS GUIDE (label)          | top-Y=60px  | x=centered          | size=360x70
HIT 1 / HIT 2 / HIT 3      | top-Y=220px | x=centered          | size=380x180
BOSS DESCRIPTION (label)    | top-Y=420px | x=centered          | size=380x120
WARNING TEXT (label)        | top-Y=560px | x=centered          | size=360x60
BACK                        | top-Y=20px  | x=left@20px         | size=120x44
START GAME                  | top-Y=650px | x=centered          | size=280x64
```

---

### SettingsScreen

**A) BACKGROUND IMAGE**
Warm candlelit stone study: `#1A0A2E` stone wall with warm `#C8A838` candlelight casting from below. A large wooden notice-board panel occupies the center canvas (Y=120–720px, width=420px), weathered dark wood with aged parchment texture, decorative nail-head corners — entirely blank interior. The board has three decorative horizontal divider rails creating three blank row zones (~130px height each) for settings rows (no text, just the visual groove dividers). Ivy climbs the stone wall flanking both sides. Floating dust motes in the warm light. Canvas corners have cobweb silhouettes.

**B) BUTTON LAYOUT**
```
SETTINGS (label)            | top-Y=55px  | x=centered          | size=320x60
MUSIC (label + toggle)      | top-Y=148px | x=centered          | size=380x100
SFX (label + toggle)        | top-Y=270px | x=centered          | size=380x100
VIBRATION (label + toggle)  | top-Y=392px | x=centered          | size=380x100
BACK                        | top-Y=20px  | x=left@20px         | size=120x44
```

---

### TutorialScreen

**A) BACKGROUND IMAGE**
Bright illustration style against the Village Cemetery daytime backdrop (lighter than gameplay — `#3D1F5E` sky with more `#C8A838` sunlight). Three sequential visual instruction zones stacked vertically, each in a parchment-scroll shaped decorative frame (~400×170px), with torn scroll-edge ornaments on top and bottom — all interior areas blank. Left side of each scroll zone has a circular cameo frame (~110px diameter), empty inside, for character illustrations to be drawn in code. Decorative arrows between scroll zones point downward. Canvas background has softened graveyard silhouettes at 30% opacity. Hand-drawn doodle border around canvas edge.

**B) BUTTON LAYOUT**
```
HOW TO PLAY (label)         | top-Y=40px  | x=centered          | size=360x60
ZOMBIE ILLUSTRATION (image) | top-Y=120px | x=left@30px         | size=110x110
TAP ZOMBIE = POINTS (label) | top-Y=140px | x=left@160px        | size=250x70
GHOST ILLUSTRATION (image)  | top-Y=310px | x=left@30px         | size=110x110
TAP GHOST = LOSE LIFE(label)| top-Y=330px | x=left@160px        | size=250x70
BOSS ILLUSTRATION (image)   | top-Y=500px | x=left@30px         | size=110x110
BOSS NEEDS 3 HITS (label)   | top-Y=520px | x=left@160px        | size=250x70
GOT IT!                     | top-Y=700px | x=centered          | size=280x64
```

---

## 4. Export Checklist

```
- icon_512.png (512x512)
- ui/main_menu.png (480x854)
- ui/graveyard_select.png (480x854)
- ui/village.png (480x854)
- ui/mansion.png (480x854)
- ui/crypt.png (480x854)
- ui/game_over.png (480x854)
- ui/leaderboard.png (480x854)
- ui/boss_guide.png (480x854)
- ui/settings.png (480x854)
- ui/tutorial.png (480x854)
- feature_banner.png (1024x500)
```

---

## 5. Feature Banner — `feature_banner.png` (1024×500 landscape)

**Scene:** A sweeping wide-angle view of the Village Cemetery at dusk, full-bleed with no device frame. Sky gradient from deep `#1A0A2E` at top-left bleeding to `#8B2500` at the horizon center — storm clouds lit internally with `#7DFFD4` ghost-light. Ground is `#2D5016` cracked earth stretching into a fog-filled mid-ground.

**Foreground:** A cartoonish hero character (shovel raised mid-swing, action blur trailing `#FF6B1A` sparks) is positioned left-of-center at full height. Three goofy zombies are mid-pop from their holes in a V-formation — the leftmost already getting struck, dirt and `#C8A838` coin stars flying. One semi-transparent teal ghost (`#7DFFD4`) floats in the right-mid-ground as a warning element.

**Title Treatment:** "ZOMBIE BASH" rendered in large cracked-stone slab lettering, centered-right of the canvas (roughly X=520–950px, Y=140–340px). Letters have `#C8A838` gold outline, `#8B2500` inner shadow, and micro-crack texture. A drip of green slime hangs from the "B" in "BASH". Sub-tagline below in smaller wood-cut font: *"Smash the horde. Spare the ghosts."* in `#7DFFD4`.

**Mood:** High-energy, darkly comedic, instantly communicates the tap-to-smash mechanic and Halloween theme. Full saturation, no white bars, no letterboxing.