# Engineer the ultimate digital breach.

Dive into a deep, programmable automation sandbox where you design intricate networks to intercept and manipulate data. Build and route automated production lines through a dynamic visual node editor, optimizing the flow of information across your hardware clusters. Harvest raw traffic, filter out the trash, and set up complex conversion chains to extract metadata, compile scripts, and forge malware. Featuring custom logic injection and a precise 60-tick-per-second simulation, you must engineer highly efficient, automated systems to crack sealed identities and uncover decrypted minds. Build, code, and automate your path to total system control.

## Play without scripts

Press **X** on a selected tile to search available actions. Use the arrow keys and **Enter**, or click an action. **Esc** closes the menu. Press **B** or click **Build** for the full construction menu. Hover a building to compare its price with core stock. Select a locked building to inspect its research topic. Both menus accept **energy**, **generator**, **power** and **electricity**. Select a free tile to build, or an existing node to configure it.

1. Select a RAW_TRAFFIC deposit. Build a **Drill** and choose **Mine and distribute**.
2. Build a **CPU** on a free tile and choose **Store inputs and distribute products**. Select the CPU, open **Configure node → PROCESSOR → Set conversion**, and choose **PARSE_RAW_TRAFFIC**.
3. Select the drill and Shift-click the CPU to wire them together. Select the CPU and Shift-click the central core. The processor keeps incoming traffic and sends metadata and scrap to the core.
4. For defense, build a radar and a jammer using their first options. Wire them together and connect the pair to a power source so the jammer tracks the nearest reported target. Feed each from a production line, or link each directly to the core and enable **Refill requests from connected core** in its settings.

### First solar array

The collapsible **First solar array** guide tracks your current world. Click **Find scrap deposit** to focus a free deposit near the core. Click a material to explore its recipes, or **Solar energy** to open research.

1. Press **1** on a scrap deposit and choose **Mine and distribute**. Press **2** on a free tile and choose **Store inputs and distribute products**.
2. Select the drill and Shift-click the CPU. Select the CPU and Shift-click the core. Use **Choose recipe** to run **DRAW_WIRE** until the core has 69 wire, then **PRESS_PLATES** until it has 42 plates.
3. Start **Solar energy**. Over 15 seconds the lab consumes 45 wire and 30 plates. The guide reduces the remaining targets as research progresses.
4. Select a free tile and press **B**. Choose **Solar array** under **Energy** to spend the remaining 24 wire and 12 plates. Select the array and Shift-click the core.

### Production statistics and overlays

Press **G** for per-minute production, spending, net rates and core stock. Rates use up to 60 complete simulation seconds since starting or loading the world. Mining and CPU output count as production. Spending includes processing, operating supplies, research, construction, upgrades and project costs. Moving resources between inventories does not affect rates. Select a CPU on the **Processors** tab to locate it. Workload comes from the existing WorkloadProvider and covers the last completed second.

Press **O** to cycle through grid power, CPU workload, queued shipments, wire counts and off. You can also search **overlay** in the **X** menu. **R** toggles range circles independently.

### First research line

1. Mine **Hardware Scrap** and feed a basic CPU running **DRAW_WIRE**. Wire the CPU to the core. Keep the traffic parser running for metadata.
2. Open **Technology** and select **Electronics**. The core lab uses 15 kW and spends 2 wire and 5 metadata per second for 15 seconds. Missing supplies stop progress without spending partial batches. You can pause or switch topics and keep completed seconds.
3. Press scrap into plates. Combine plates, wire and metadata in **ETCH_BOARD** for circuit boards. Wind coils from wire and plates. These parts pay for machine upgrades, processor modules and electrical equipment.
4. Research **Advanced logic** to compile scripts and fabricate logic chips. **Industrial automation** unlocks efficient bulk recipes. **Quantum computing** unlocks quantum cores and decrypted minds. Finish **Collective intelligence** to start Project Ascension.

### Electricity

Every wire carries power. Separate networks balance their own supplies. The core produces 80 kW. A drill draws 8 kW, a CPU 12 kW, a defense 10 kW and an outpost 15 kW. Enabled machines draw their rated load even while idle. Disable idle machines in their settings to free capacity. The lab, outposts and defenses take priority over production.

Select a free tile and open **Power** to build equipment after researching it. Shift-click to connect it. Power equipment can relay routed packets. Ordinary production still needs a delivery path.

| Equipment | Output or capacity |
| --- | --- |
| Solar array | 90 kW for 60 seconds of daylight, then 60 seconds off |
| Battery bank | 3,600 kJ, enough for a 60 kW load all night |
| Fusion reactor | 300 kW continuously |

An amber bolt marks machines waiting for electricity. Select a machine to inspect its local grid. An interrupted CPU resumes its current batch when power returns. Freeze mode previews wiring changes without advancing research, batteries or daylight.

### Regional outposts

Open **Project Ascension** and choose a district to center the camera. The starting area has scrap and traffic. West Exchange has rich traffic deposits, North Garrison has executable code, East Vault has crypto hashes, and South Archive has sealed identities.

1. Select a free tile inside a dashed boundary. Click **Outpost** to spend 250 scrap. Each district supports one outpost.
2. Click **Link outpost to core**. A healthy, powered and enabled outpost with a direct core link turns its boundary green and doubles the yield of local drills mining that district’s specialty.
3. Wire drills to the outpost. It forwards supplies to requesting neighbors and sends surplus to the core. Protect the outpost with jammers and healers.

### Project Ascension

Deliver materials to the core and spend them in the project panel to build the mainframe, connect the districts, assemble the quantum array and reconstruct the collective. The network stage needs two online outposts. The array and subsequent stages need all four.

Start the upload when defenses are ready. Six additional waves attack over two minutes. Each second the core spends 100 raw traffic, 30 executable code, 12 crypto hashes and 4 sealed identities. Stockpile supplies or keep production running. Losing a site or missing a payment resets the upload. Completed construction survives, and spent supplies stay spent. Victory leaves the world open for continued play.

### Find supplies

Open **Resources & recipes** on the build bar. Search by resource, recipe or CPU module. Select a resource to see its production tree. Use **Show levels** or expand individual ingredients to trace their sources. Each route rounds up to whole cycles independently. Select a recipe for module requirements, cycle time and all outputs. **Back** returns to the previous page.

Select a defense or CPU to compare its stock with the next cycle. Click a resource name to explore it. A defense consumes one complete set per cycle.

### Configure node

Select a structure and click **Configure node**. Changes in **Settings** apply immediately. Expand **Requested supplies** and choose **Operating supplies** to replace the request list. CPUs can restore **Recipe inputs**. Changing a processor recipe replaces its requested inputs. Other structures can advertise demand through **Add custom data → RESOURCE**.

- **Output ports** selects destinations. **Minimum shipment** buffers a resource until the next delivery brings its stock to the threshold.
- The default supply handler prefers requests below the stock threshold. A producer can use one connected router or transmitter to supply consumers. Surplus goes to a connected core or stays local until another delivery.
- **Split equally** distributes whole units. **Split by resource and port share** uses fractions per resource, such as 0.75 and 0.25. Ports are filled in connection order and unallocated stock stays local.
- Core refills start disabled and require a direct connection. A positive **Request threshold per resource** sets the refill target. Zero permits unlimited incoming production and disables core withdrawals.
- In **Packet handlers**, drag names to change priority or disable a handler to let the next one process the packet. Custom script creators remain available alongside built-ins.

### Route packets across multiple wires

Open **Configure node → Routing** on the sender and turn on **Enable routing**. Leave routing off on intermediate structures. They forward routed packets automatically, skipping their handlers and inventory. Each hop uses a send slot and respects output ports, health and power. The destination receives the original packet through its normal handlers, without starting another automatic route.

- **Resource demand** chooses the nearest structure requesting the resource with enough capacity and stock allowance for the whole shipment. Incoming routed shipments count toward both limits. Check **Routing** on the destination to see them.
- **Storage** chooses the nearest Router built with **Store locally**. **Core** sends resources to the storage core.
- If no destination matches, the sender runs its normal handlers. If a link breaks, the current node tries another path to the same destination. If none exists, it stores the cargo locally under normal inventory limits.

Register a selector in the game console, then choose its name in **Routing**. For example, to supply only CPUs requesting the resource, run this snippet.

```java
game.registerRoutingPredicate("CPU requests", (node, packet) ->
    node.structureType() == com.mixfa.freq_wars.api.enumeration.StructureType.PROCESSOR
        && DefaultImpl.requestedPacket(node, packet));
```

Keep selectors read-only. The router checks reachable candidates in order of hop count and excludes the sender. Registering the same custom name again updates it for all senders. Saves keep the selection and routed resource shipments. If the script is missing, normal handlers run until the name is registered again.

## Player and production

- Press **P** or click **Freeze** to stop simulation while building, wiring, and configuring structures. Construction still costs scrap. **Esc** opens the game menu and preserves the freeze setting when you return.
- Move with **WASD** and press **Space** while moving to dash two tiles. Press **F** to attack. The blue bar shows energy. A dash costs 20 energy and you recover 10 per second. The player starts beside the core on new games and loads.
- Selecting a recipe that requires another module offers **Install module**. This charges the standard installation cost and applies the selected recipe. **Add balancing data** creates the missing configuration for a balancing sender. Set the port shares in the network editor.

## screenshots
![Select resource processor conversion](screenshots/1.png)
![Node configuration](screenshots/2.png)
![game field](screenshots/3.png)
![game field & node editor](screenshots/4.png)
![Enemies attacking](screenshots/6.png)
![2 Jammers focuing one enemy, receiving enemy position from radar](screenshots/7.png)
## Extending the simulation

The desktop game and headless tests both use `internal.logic.core.Simulation`. To run one second without a window, create a session on the simulation thread and advance it once per tick.

```java
try (var simulation = new Simulation(new Engine(), (_, _, _, _) -> {}, null)) {
    simulation.reset(42);
    var built = simulation.events.subscribe(GameEvent.StructureBuilt.class, System.out::println);
    for (int i = 0; i < GameConstants.TICKS_PER_SECOND; i++) simulation.tick();
    built.close();
}
```

- **Structures** — Add built-in definitions to `StructureDefinition`. It indexes the public structure types and behavior choices. Append any new public enum values to preserve existing save ordinals. Reuse the existing price and technology tables. Use the assembler for stateful components and `attachCapabilities` for values derived on load.
- **Power** — Compose a generator, a consumer or both. Grid balancing reads their capabilities. Battery charge is saved separately.
- **Events** — Subscribe to a concrete `GameEvent` record. Handlers run synchronously on the simulation thread. Close subscriptions when their owners detach. A world reset keeps session subscriptions and clears metric history.
- **Metrics** — Accumulate values with `RollingMetric.add`, then call `commit` once per interval, including idle intervals. History is oldest first and uses zero padding on the left.
- **Objectives** — Declare ordered steps in `Objectives`. The last step defines completion. Earlier steps can use `suggestWhen` to skip hints when players have already supplied resources. The guide resolves destinations into UI actions.
