# 🎮 MODRINTH: Alex the King

**A voxel-based adventure game featuring Alex the Pixel Sovereign**

![Game Banner](./Untitled.png)

## 🌟 About

Modrinth is a web-based 3D voxel game built with Three.js, featuring **Alex the King** - a powerful creator being who rules over pixels, blocks, code, and the Mod Beyond. Experience god-like powers in a beautiful voxel world where you can manipulate reality itself.

## 👑 About Alex

Alex the King (Pixel Sovereign / Mod Beyond Controller) is the main playable hero with incredible powers:

- **Visual Style**: Minecraft-inspired voxel character with distinctive purple hair, blue hoodie, and signature black microphone
- **Power Level**: ∞ (Infinite) - Stronger than any other entity
- **Special Ability**: Can control and rewrite anything pixel/voxel-based

### Character Design
- Bright purple voxel hair with slanted bangs
- Thick purple eyebrows (worried/sad expression)
- Blue rectangular eyes with tired lids
- Blue hoodie with white drawstrings
- Dark blue pants and matching blue shoes with white soles
- One square red/pink earring
- Black voxel microphone (signature item)
- Purple glow aura (King Mode active)

## ⚡ Powers & Abilities

### Core Powers

#### 1. **8-Bit Dominion** [Key: 1]
Control and rewrite pixel/voxel-based reality
- Freeze, recolor, de-render, or rebuild blocks
- Hard-counter to pixel-based attacks
- Creates purple override field

#### 2. **Castle Drop** [Key: 2]
Instantly summon massive structures from the void
- Spawns a full castle with towers and walls
- Dramatic whitehole sky-rip effect
- Creates instant battlefields

#### 3. **Void Forge** [Key: 3]
Create weapons and items from orbiting blocks
- Pulls blocks into orbit around Alex
- Forges them into powerful weapons
- Creates glowing pixel swords and tools

#### 4. **Bot Summon** [Key: 4]
Generate AI pixel-bots to assist you
- Spawns 5 colorful helper bots
- Multiple behaviors: orbit, patrol, follow, build
- Bots can fuse into compiled forms [Key: F]

#### 5. **Whitehole Crown** [Key: 5]
Dimensional rip - ultimate reality manipulation
- Creates massive whitehole effect
- Pulls blocks and reality into orbit
- Massive explosion finale

### Quick Actions

- **[Q]** - Create Platform: Instantly build a purple platform
- **[E]** - Delete Blocks: Erase voxels in radius
- **[R]** - Recolor Pixels: Change block colors at will
- **[F]** - Fuse Bots: Combine 3 bots into a powerful compiled form

## 🎮 Controls

### Movement
- **W A S D** - Move around
- **SPACE** - Jump / Fly Up
- **SHIFT** - Fly Down (when flying)
- **G** - Toggle Flight Mode
- **MOUSE** - Look around (click to lock pointer)

### Powers
- **1** - Pixel Override
- **2** - Castle Drop
- **3** - Void Forge
- **4** - Summon Bots
- **5** - Whitehole Crown

### Quick Build
- **Q** - Create Platform
- **E** - Delete Blocks
- **R** - Recolor Pixels
- **F** - Fuse Bots

## 🚀 Getting Started

### Prerequisites
- Node.js (v16 or higher)
- npm or yarn

### Installation

```bash
# Install dependencies
npm install

# Run development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview
```

The game will open automatically at `http://localhost:3000`

## 🎯 Game Features

### Voxel World
- Procedurally generated terrain with height variation
- Grass, dirt, and stone block layers
- Dynamic lighting and shadows
- Fog effects for atmosphere

### Visual Effects
- Particle explosions
- Whitehole portals
- Glowing auras and power effects
- Smooth animations and transitions
- Real-time shadows

### AI System
- Smart bot behaviors
- Orbital mechanics
- Patrol and follow patterns
- Automated building

### Building System
- Instant structure creation
- Castle generation
- Platform spawning
- Color manipulation

## 🏗️ Project Structure

```
modrinth/
├── index.html          # Main HTML entry point
├── package.json        # Dependencies and scripts
├── vite.config.js      # Vite configuration
├── Untitled.png        # Alex character reference image
├── src/
│   ├── main.js         # Game initialization and loop
│   ├── entities/
│   │   └── Alex.js     # Alex character class
│   ├── world/
│   │   └── World.js    # World generation and management
│   └── systems/
│       ├── PowerSystem.js      # All power implementations
│       ├── BotManager.js       # AI bot management
│       └── InputController.js  # Keyboard/mouse controls
└── README.md           # This file
```

## 🎨 Technical Details

### Built With
- **Three.js** - 3D rendering engine
- **Vite** - Build tool and dev server
- **JavaScript (ES6+)** - Game logic
- **WebGL** - Hardware-accelerated graphics

### Performance
- Efficient voxel rendering
- Optimized shadow mapping
- Particle system with cleanup
- Smart culling and LOD

## 🌈 Lore

Alex is a creation-and-destruction "king" who rules pixels, blocks, code, and the Mod Beyond. He is canonically stronger than Lica (the only Myloc) because he can override her pixel attacks by controlling the pixels themselves.

His existence is tied to Modrith laws: he represents the "player-creator" force in the universe. He may oppose Mirda or survive her cycles because his control is meta-level, not raw element power.

**Fun Fact**: Alex cannot say "Pup-pup-pup-pup-pup-pupahya" (as shown in his speech bubble).

## 🎮 Gameplay Tips

1. **Start in King Mode** - You begin with flight enabled and infinite power
2. **Experiment with Powers** - Each power has unique visual effects and mechanics
3. **Build Your Kingdom** - Use Castle Drop and platforms to create structures
4. **Command Your Army** - Summon bots to assist you, fuse them for stronger units
5. **Master Reality** - Combine powers for maximum effect

## 📝 Development

### Adding New Powers
Powers are defined in `src/systems/PowerSystem.js`. Each power includes:
- Cooldown system
- Visual effects
- World interaction
- Animation sequences

### Creating New Bots
Bot behaviors are in `src/systems/BotManager.js`. Add new behaviors in the `update()` method.

### World Modifications
Terrain generation and structures are in `src/world/World.js`.

## 🎉 Credits

- **Character Design**: Based on Alex the King concept
- **Engine**: Three.js
- **Build Tool**: Vite
- **Game Design**: Mirda Games: Cthuslone / Modrith Mod

## 📜 License

MIT License - Feel free to use and modify!

## 🐛 Known Issues

- None yet! Report issues if you find any.

## 🚀 Future Features

- [ ] Multiplayer support
- [ ] More enemy types
- [ ] Quest system
- [ ] Advanced building tools
- [ ] Save/load system
- [ ] Achievement system
- [ ] Music and sound effects
- [ ] Mobile controls

---

**Enjoy being the Pixel Sovereign! 👑**

*"In the Mod Beyond, Alex is king of all reality itself."*
