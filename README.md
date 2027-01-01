# Engineer the ultimate digital breach.

Dive into a deep, programmable automation sandbox where you design intricate networks to intercept and manipulate data. Build and route automated production lines through direct world wiring, a visual node editor, or live Java scripts, optimizing the flow of information across your hardware clusters. Harvest raw traffic, filter out the trash, and set up complex conversion chains to extract metadata, compile scripts, and forge malware. Featuring custom logic injection, composable routing, and a precise 60-tick-per-second simulation, you must engineer highly efficient, automated systems to crack sealed identities and uncover decrypted minds. Build, code, and automate your path to total system control.

## Play without scripts

Press **X** on a selected tile — or **Right-click** any tile — to search available actions. Use the arrow keys and **Enter**, or click an action; **Esc** closes the menu. Press **B** or click **Build** for the full construction menu, or use quick-build keys **1–7** on the bottom bar (Drill, CPU, Router, Relay, Jammer, Repair, Radar). Hover a building to compare its price with core stock, or select a locked building to open its research topic. Both menus accept search terms like **energy**, **generator**, **power**, **electricity**, and **bigminer**.

1. Select a **RAW_TRAFFIC** deposit. Build a **Drill** (**1**) and choose **Mine and distribute** (or deploy a **2×2** / **3×3 Big miner** from **B** to cover multiple ore tiles at once).
2. Build a **CPU** (**2**) on a free tile and choose **Store inputs and distribute products**. Select the CPU, click **Choose recipe** (or open **Configure node → PROCESSOR → Conversion**), and set **PARSE_RAW_TRAFFIC**.
3. Select the drill and **Shift-click** the CPU to create a one-way link (`Drill → CPU`). Select the CPU and **Shift-click** the central core. The processor keeps incoming traffic and sends metadata and scrap to the core.
4. For defense, build a **Radar** (**7**) and a **Jammer** (**5**) using their first options. Wire `Radar → Jammer` and connect the pair to a power source so the jammer tracks the nearest reported target. Feed each from a production line, or link each to the core and enable **Refill requests from connected core** in its settings.

### Progression guide

The collapsible progression guide in the side panel tracks three milestones across your world — **First solar array**, **Perimeter defense**, and **First regional outpost** — with **`<` / `>`** controls to browse between them. Click **Find scrap deposit** to focus a free deposit near the core, click a material to explore its recipes, or click a technology to open the tech tree.

To complete **First solar array**:

1. Press **1** on a scrap deposit and choose **Mine and distribute**. Press **2** on a free tile and choose **Store inputs and distribute products**.
2. Wire `Drill → CPU → Core` with **Shift-click**. Use **Choose recipe** to run **DRAW_WIRE** until the core has 69 wire, then **PRESS_PLATES** until it has 42 plates.
3. Open **Tech tree** and start **Solar energy**. Over 15 seconds the lab consumes 45 wire and 30 plates. The guide reduces the remaining targets as research progresses.
4. Select a free tile, press **B**, and choose **Solar array** under **Energy** to spend the remaining 24 wire and 12 plates. Select the array and **Shift-click** the core.

### Wiring and custom routes

- **One-way links**: select a source structure and **Shift-click** a target to toggle a directed link (`source → target`). Holding **Shift** previews the path, direction arrow, and connect/disconnect action.
- **Bidirectional links**: hold **Ctrl+Shift** and click a target to toggle a two-way connection (`A ↔ B`).
- **Custom wire bends**: hover any wire segment or 90° corner in the world and **drag** to reroute it across tile centers. **Ctrl+drag** a segment to insert a jog, **double-click** (or press **Delete** / **Backspace** while hovered) to reset to the default path, and press **Esc** to cancel a drag.
- **Visual node editor**: open **Network edit menu** from the **X** / right-click menu to inspect and rewire directed **In** / **Out** pins, view live conversion and mining rates, hover or click **Configure node**, and press **C** to recenter.

### Production statistics, overlays and tactical map

Press **G** (or click **Stats [G]**) for per-minute production, spending, net rates and core stock. Rates cover up to 60 complete simulation seconds since starting or loading the world. Mining and CPU output count as production; spending includes processing, operating supplies, research, construction, upgrades and project costs. Moving resources between inventories does not affect rates. Select a CPU on the **Processors** tab to locate it. Workload comes from `WorkloadProvider` and covers the last completed second.

Press **O** (or click **[O] Overlays**) to cycle through **Power**, **CPU load**, **Logistics** (queued shipments), **Links** (wire counts and grid membership), **Emission**, and **Off**. You can also search **overlay** in the **X** menu. **R** toggles range circles independently.

The **tactical map** in the top-right corner shows terrain, ore deposits, enemy spawners, your structures, your player position, active hostiles, and the four district boundaries (blue when offline, green when online). Hover tiles for details, or click and drag to move the camera.

### First research line

1. Mine **Hardware Scrap** and feed a basic CPU running **DRAW_WIRE**. Wire the CPU to the core. Keep the traffic parser running for metadata.
2. Click **Tech tree** (or search **Technology** in **X**) and select **Electronics**. The core lab draws 15 kW while active and spends 2 wire and 5 metadata per second for 15 seconds. Missing supplies pause progress without spending partial batches; you can pause or switch topics and keep completed seconds.
3. Press scrap into plates. Combine plates, wire and metadata in **ETCH_BOARD** for circuit boards. Wind coils from wire and plates. These parts pay for machine upgrades, processor modules and electrical equipment.
4. Research **Advanced logic** to compile scripts and fabricate logic chips. **Industrial automation** unlocks efficient bulk recipes. **Quantum computing** unlocks quantum cores and decrypted minds. Finish **Collective intelligence** to unlock Project Ascension.

### Electricity

Every wire carries power, and disconnected networks balance their own supplies independently. The core produces **80 kW** (and its lab draws **15 kW** while researching). A standard drill draws **8 kW** (**2×2 Big miner**: **16 kW**, **3×3 Big miner**: **24 kW**), a CPU **12 kW**, each defense (radar, jammer, portable jammer, repair) **10 kW**, and an outpost **15 kW**. Enabled machines draw their rated load even while idle — disable idle machines in their settings to free capacity. The lab, outposts and defenses take priority over production.

Select a free tile and open **Power** (from the **Base** tab, **X → Power grid / electricity**, or **B → Energy**) to build electrical equipment after researching it. Shift-click to connect it. Keep production links in place because power equipment carries electricity only and does not forward goods.

| Equipment | Output or capacity |
| --- | --- |
| Solar array | 90 kW during daylight (60 s), then 30% (27 kW) at night (60 s) |
| Battery bank | 3,600 kJ, enough for a 60 kW load for 60 s |
| Fusion reactor | 300 kW continuously |

An amber bolt marks machines waiting for electricity. Select a machine to inspect its local grid. An interrupted CPU resumes its current batch when power returns. Freeze mode previews wiring changes without advancing research, batteries or daylight.

### Network emission, defense and repair

Active machines generate **network emission** scaled by their current workload. The side panel displays your live **Emission** bar (`current / limit`), and the **Emission** overlay highlights per-node output. When total emission reaches the limit (starting at **150** and rising by **+75** after each wave), an enemy wave triggers in 4 bursts — scaling spawner count, enemy types, health and damage over the first 5 waves.

Damaged structures can be repaired in two ways:

- **Direct repair**: spend Hardware scrap from the core (**100 HP per scrap**) using **Repair** on a selected structure, or **Repair all damaged** from the **Base** tab or **X** menu.
- **Automated repair**: deploy **Repair** structures (**6**) supplied with repair patches to heal nearby structures continuously.

### Regional outposts

Click **Progression** in the side panel (or open **Project Ascension / districts** in **X**, or click a district square on the tactical map) to center on a district. The starting area has scrap and traffic. **West Exchange** has rich traffic deposits, **North Garrison** has executable code, **East Vault** has crypto hashes, and **South Archive** has sealed identities.

1. Select a free tile inside a dashed district boundary and build an **Outpost** for 250 Hardware scrap. Each district supports one outpost.
2. Click **Link outpost to core** (or wire it directly to the core). A healthy, powered and enabled outpost with a direct core link turns its boundary green and doubles the yield of local drills mining that district's specialty.
3. Wire drills to the outpost. It forwards supplies to requesting neighbors and sends surplus to the core. Protect the outpost with jammers and repair structures.

### Project Ascension

Deliver materials to the core and spend them in **Progression** to build the mainframe, link the districts, assemble the quantum array and reconstruct the collective. The network stage requires two online outposts; the quantum array and subsequent stages require all four.

Launch the upload when defenses are ready. Six additional waves attack over two minutes. Each second the core spends 100 raw traffic, 30 executable code, 12 crypto hashes and 4 sealed identities. Stockpile supplies or keep production running. Losing an outpost or missing a payment resets the upload; completed construction survives, and spent supplies stay spent. Victory leaves the world open for continued play.

### Find supplies

Open **Resources & recipes** from the **X** / right-click menu, explore any ore deposit tile, or click any resource name in the side panel. Search by resource, recipe or CPU module. Select a resource to inspect its production tree, expand ingredients or toggle **Show levels** to trace sources (each route rounds up to whole cycles independently), and use **Back** to navigate history.

Select a defense or CPU to compare its current stock with the next cycle. A defense consumes one complete set of operating supplies per cycle.

### Configure node

Select a structure and click (or briefly hover) **Configure node** in the side panel or node editor, or choose it from the **X** / right-click menu. Changes apply immediately. Tabs include **Settings**, **Inventory** (with per-resource deletion and **Clear all**), **Log**, **Packet handlers**, a structure-specific tab (**MINER** / **PROCESSOR**, featuring the searchable **Conversion** picker and **Workload plot**), and **CopyPaste buffer**.

- **Shared settings**: click **Link settings to another node...** to keep network data and packet handlers synchronized across a group of structures, or **Unlink settings** to detach an independent copy.
- **Node data & quick actions**: inline settings control options like **Refill requests from connected core**, **Request threshold per resource** (0 permits unlimited incoming deliveries and disables core refills), and **Minimum shipment** (buffers stock until ready to ship). Use **+ Pub-Sub**, **+ Resource filter**, **+ Batch size**, or **+ Custom data...** to attach data, and **Copy** / **Paste** to transfer individual settings between nodes.
- **Requested supplies**: open the **Requested** tab and use **Operating supplies** or **Recipe inputs** to replace the filter list. Changing a CPU recipe updates its requested inputs automatically.
- **Built-in routers**: choose from **Supply requested resources, then core** (prefers requesting neighbors, forwards via a connected router/relay, or sends surplus to the core), **Send only to requesting ports**, **Route to requesting nodes (multi-hop)**, **Round robin**, **Split equally**, **Split by resource and port share** (per-resource port fractions in the **Balancing** tab), **Send to connected core**, or **Store locally**.
- **Composable routing (`UseRouter`)**: build custom per-node routing pipelines without code using **Predicates** (AND/OR), **Target selectors** (AND/OR — including *From list*, *By structure type*, *Healthy*, *Enabled*, *Requesting*, *Fair demand*, *By channel*, and *Matching channel*), and **Routing observers** (*Record dispatch history*).
- **Pub-Sub bus (`UseRouter`)**: publish and subscribe to named channels with subscriber priorities (**Overflow -10**, **Normal 0**, **Buffer 10**, **High 50**, **Critical 100**) and live publisher/subscriber counts.
- **Packet handlers**: handlers run top to bottom; drag names to change priority, toggle **Is enabled**, or add built-in and custom scripted handlers.

## Scripting (Java Scripts & VS Code bridge)

Press **F4** or click **Scripts [F4]** in the side panel to open the built-in **Java Scripts** editor. Scripts autosave to `~/.freq-wars/scripts` and run against the live session via JShell hot-swap.

- **Templates**: start from **Starter**, **Behavior**, **PacketHandler**, **RoutingPredicate**, or **TargetSelector**.
- **Editor shortcuts**: **Ctrl+S** saves, **Ctrl+Enter** or **F5** compiles and runs, and **Ctrl+Space** opens code completion (**Tab** / **Enter** to insert). Hover symbols for API documentation.
- **Auto-registration**: compiling concrete classes implementing `Behavior`, `PacketHandler`, `PacketRoutingPredicate`, `RoutingTargetSelector`, or `RoutingObserver` automatically registers them in the build and node configuration menus.
- **External IDE bridge**: the game hosts a local HTTP/WebSocket bridge on `127.0.0.1:8080` (configurable via `-Dfreqwars.port`, falling back to an ephemeral port) for the VS Code extension in `vscode-plugin/freq-wars-console`.

## Controls, player and appearance

- **Camera & selection**: **Right-drag** or **Middle-drag** to pan, **Scroll wheel** to zoom, **Arrow keys** to move selection (**Ctrl+Arrows** moves 10 tiles), and **Home** to center on the core.
- **Freeze & menus**: press **P** or click **Freeze [P]** to pause simulation while building, wiring, and configuring structures (construction still spends scrap). **Esc** opens the pause menu (Save, Load, Settings, New game, Exit) and preserves the freeze setting when you return.
- **Player movement & combat**: move with **WASD** (physical key layout), press **Space** while moving to dash two tiles (costs 20 energy; recovers 10/s), and press **F** to attack. The build bar displays player **HP** and **Dash %**. The player starts beside the core and respawns at the core if defeated.
- **Inventory transfers**: hover any structure within 5 tiles of the player for a quick transfer popup, or press **I** to open **Inventory / transfer resources** for the selected tile.
- **Recipe modules & recovery actions**: selecting a recipe that requires another module offers **Install `<Module>` module & set**, charging the standard installation cost and applying the recipe. Notifications can offer one-click fixes such as **Add balancing data** for balancing senders.
- **UI themes**: open **Esc → Settings** to switch between 7 themes (**Cyber**, **Amber Terminal**, **Phosphor Green**, **Nordic Slate**, **Crimson Ops**, **Midnight Violet**, and **Paper Light**) with live preview, saved automatically to `settings.json`.

## Screenshots

![Select resource processor conversion](screenshots/1.png)
![Node configuration](screenshots/2.png)
![Game field](screenshots/3.png)
![Game field & node editor](screenshots/4.png)
![Enemies attacking](screenshots/6.png)
![2 Jammers focusing one enemy, receiving enemy position from radar](screenshots/7.png)

## Running from source

Requires **JDK 28** (Gradle passes `--enable-preview` automatically).

```bash
./gradlew :lwjgl3:run
./gradlew test
```

## Extending the simulation

The desktop game and headless tests both use `internal.logic.core.Simulation`. To run one second without a window, create a session on the simulation thread and advance it once per tick:

```java
try (var simulation = new Simulation(new Engine(), (_, _, _, _) -> {}, null)) {
    simulation.reset(42);
    var built = simulation.events.subscribe(GameEvent.StructureBuilt.class, System.out::println);
    for (int i = 0; i < GameConstants.TICKS_PER_SECOND; i++) simulation.tick();
    built.close();
}
```

- **Features** — Group related systems into `SimulationFeature` modules (`EconomyFeature`, `NetworkFeature`, `CombatFeature`, `ProductionFeature`) installed by `Simulation`.
- **Structures** — Add built-in definitions to `StructureDefinition`, which indexes the public `StructureType` enum and behavior choices. Append new public enum values to preserve existing save ordinals, reuse `StructurePrice` and `Technology` tables, use the assembler for stateful components, and use `attachCapabilities` for values derived on load.
- **Power** — Compose `PowerComponent.Generator`, `PowerComponent.Consumer`, or both. `PowerSystem` reads these capabilities across connected grids; battery charge is persisted separately.
- **Events** — Subscribe to a concrete `GameEvent` value record. Handlers run synchronously on the simulation thread. Close subscriptions when their owners detach. A world reset preserves session subscriptions and clears metric history.
- **Metrics** — Accumulate values with `RollingMetric.add`, then call `commit` once per interval, including idle intervals. History is oldest first and uses zero padding on the left.
- **Objectives** — Declare ordered milestones in `Objectives` (`Objectives.PROGRESSION`). The final milestone defines completion; earlier steps pass an empty `hint` (`""`) to skip guidance when already satisfied. `OpeningGuide` resolves `Objective.Destination` values into UI actions.
