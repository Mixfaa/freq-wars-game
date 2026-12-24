# Graph Report - freq-wars-game  (2026-12-24)

## Corpus Check
- 302 files · ~86,948 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 54 file(s) not represented in the graph (top: (none) 15, .ttf 15, .jar 5)

## Summary
- 2861 nodes · 8893 edges · 153 communities (76 shown, 77 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 961 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `27aafd46`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- DefaultImplTest
- PowerSystem
- UIRenderingSystem
- StructureComponent
- StructureControl
- RoutingSettings.java
- EntryPoint
- ResourceConversion
- MapSystem
- org.jetbrains.annotations.NotNull
- com.badlogic.ashley.core.Entity
- StartupHelper.java
- .entity
- NetworkEditMenu.java
- .render
- com.mixfa.freq_wars.api.enumeration.StructureType
- StructureControl.java
- ControlUnit
- com.esotericsoftware.kryo.Kryo
- ResourceToken
- com.mixfa.freq_wars.api.network.StructureControl
- StructurePrice
- StructureDefinition
- PositionType
- lombok.experimental.Accessors
- com.mixfa.freq_wars.api.model.ResourceToken
- WorkloadProviderImpl
- ResourceType
- NetworkEditManipulationMenu
- UiUtils
- NetworkDataEditMenuRenderer
- WorldGenerator.java
- .deploy
- BalancingMiner
- lombok.RequiredArgsConstructor
- NavigationGrid
- ResourceProcessorComponent
- CodeExecutionSystem.java
- StructureType
- Simulation.java
- WorldMapComponent
- Ports
- PortObjectMapImpl
- GameLoopTest
- SerializationSystem
- NetworkStructData
- FastNoiseLite
- ControlUnitComponent
- GameImpl
- com.mixfa.freq_wars.api.enumeration.ResourceType
- com.mixfa.freq_wars.api.model.NetworkPacket
- HotSwapExecutionControl.java
- Timer
- MovingSystemTest
- StructureControlImpl
- MovementKeys
- com.mixfa.freq_wars.api.enumeration.StructurePrice
- extension.ts
- NetworkNodeGraphTest
- .entity
- StructureImplOptions
- .registerCreator
- .onPacketReceived
- CameraControl
- SerializationSupport
- NetworkNodeGraph
- Node
- RollingMetric
- StartupHelper
- CyberTheme.java
- JShellNameClassResolver.java
- CodeLoadingSystem
- tiles.py
- WebSocketLoggerImpl.java
- SaveFiles.java
- NameComponent
- later/NetworkRouterImpl.java
- StructureSystem
- WorldMapTile
- TokenTable
- Timer
- EnemyType
- Processor
- .entity
- QolSystem
- ProductionStats
- NetworkLinkTest
- Vector2
- NoiseType
- devDependencies
- HealthSystem
- ResourceTokenImpl
- .enemy
- RoutingTargetSelector
- SystemsContainer
- freq-wars-console/package.json
- scripts
- NetworkRouterImpl
- CellularReturnType
- Technology
- Lwjgl3Launcher.java
- compilerOptions
- .getWorkloadProvider
- com.mixfa.freq_wars.api.enumeration.ResourceType
- PacketHandlerWrapper
- ResourceProcessingUnit
- .place
- ProcessingModule
- Flags
- FractalType
- District
- NetworkModel
- CellularDistanceFunction
- .write
- State
- TransformType3D
- .icon
- generator-code
- typescript-eslint
- @vscode/test-cli
- contributes
- overrides
- JShellObjectStore.java
- @types/mocha
- typescript
- @vscode/test-electron
- webpack
- LinearDamageScaleFunction
- GameEngineWrapper.java
- PowerComponent
- LogicIteratingSystem.java
- Utils
- org.junit.jupiter.api.Test
- CodeExecutionSystemTest.java
- Jammer
- Vector2i
- WebSocketLoggerImpl
- com.badlogic.ashley.core.Engine
- InitializableSystem.java
- CloudStorageSystem

## God Nodes (most connected - your core abstractions)
1. `StructureControlImpl` - 95 edges
2. `FastNoiseLite` - 84 edges
3. `StructureControl` - 75 edges
4. `MapSystem` - 73 edges
5. `StructureComponent` - 62 edges
6. `UIRenderingSystem` - 61 edges
7. `GameImpl` - 60 edges
8. `Utils` - 58 edges
9. `StructureSystem` - 57 edges
10. `PositionComponent` - 55 edges

## Surprising Connections (you probably didn't know these)
- `SystemsContainer` --references--> `Game`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/ui/SystemsContainer.java → api/src/main/java/com/mixfa/freq_wars/api/core/Game.java
- `GameImpl` --references--> `NetworkRouter`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/core/impl/GameImpl.java → api/src/main/java/com/mixfa/freq_wars/api/network/NetworkRouter.java
- `NetworkRouterImpl` --implements--> `NetworkRouter`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/wire/NetworkRouterImpl.java → api/src/main/java/com/mixfa/freq_wars/api/network/NetworkRouter.java
- `NetworkDataEditMenuRenderer` --references--> `DataType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/ui/NetworkDataEditMenuRenderer.java → api/src/main/java/com/mixfa/freq_wars/api/nsdata/NetworkStructData.java
- `ControlUnitComponent` --references--> `BooleanData`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/controlunit/ControlUnitComponent.java → api/src/main/java/com/mixfa/freq_wars/api/nsdata/NetworkStructData.java

## Import Cycles
- None detected.

## Communities (153 total, 77 thin omitted)

### Community 0 - "DefaultImplTest"
Cohesion: 0.07
Nodes (16): ResearchSystem, State, AscensionSystem, Phase, COMPLETE, DEFENSE, FRAME, MINDS (+8 more)

### Community 1 - "PowerSystem"
Cohesion: 0.06
Nodes (17): AnimationSystem, SwordSwingComponent, Subscription, PowerSystem, AtlasManagerSystem, Texture, DRONE_1, DRONE_2 (+9 more)

### Community 2 - "UIRenderingSystem"
Cohesion: 0.10
Nodes (4): RenderableMenu, OpeningGuide, TacticalMap, UIRenderingSystem

### Community 4 - "StructureControl"
Cohesion: 0.07
Nodes (8): ContextImpl, NetworkPacket, PacketHandler, PacketReceivedResult, PROCESSED, SKIPPED, StructureControl, CloudStorageStructureImpl

### Community 5 - "RoutingSettings.java"
Cohesion: 0.17
Nodes (7): RoutingType, DO_NOT_ROUTE, ROUTE_ALL, ROUTE_FIRST, SKIP, PacketRoutingPredicate, RoutingSettings

### Community 7 - "ResourceConversion"
Cohesion: 0.09
Nodes (23): ResourceConversion, ANALYZE_METADATA, ASSEMBLE_BOARDS, BUILD_CAPACITOR, COMPILE_SCRIPT, DECOMPILE_EXECUTABLE, DECRYPT_IDENTITY, DRAW_WIRE (+15 more)

### Community 8 - "MapSystem"
Cohesion: 0.06
Nodes (19): EntityDamagePredicate, DamageComponent, DamageSystem, EnemyComponent, EnemySystem, PrototypingEnemyFactory, ComponentPrototypes, CloudStorageComponent (+11 more)

### Community 10 - "com.badlogic.ashley.core.Entity"
Cohesion: 0.10
Nodes (3): JammerDamagePredicate, SimpleRadiusDamagePredicate, Grid

### Community 12 - ".entity"
Cohesion: 0.15
Nodes (3): SpatialIndex, SpatialQuery, SpatialBenchmark

### Community 17 - "ControlUnit"
Cohesion: 0.24
Nodes (3): ControlUnit, JammerControlUnit, RadarControlUnit

### Community 18 - "com.esotericsoftware.kryo.Kryo"
Cohesion: 0.14
Nodes (8): TextureComponent, EnumSerializer, EnumSerializer, EnumSerializer, EntitySerializer, StructureComponentSerializer, TextureSerializer, TokenSerializer

### Community 19 - "ResourceToken"
Cohesion: 0.10
Nodes (18): BiFunctionToConsumer, Context, Modificators, Bufferer, Conditional, Builder, Logger, TakeAll (+10 more)

### Community 20 - "com.mixfa.freq_wars.api.network.StructureControl"
Cohesion: 0.09
Nodes (17): DefaultImpl, Behavior, CloudStorageRouter, EqualSplitRouter, LocalStorage, OnDemandRouter, RadarBroadcaster, ResourceRouter (+9 more)

### Community 21 - "StructurePrice"
Cohesion: 0.11
Nodes (17): StructurePrice, BATTERY, FUSION_REACTOR, HEALER, INSTALL_MODULE, JAMMER, MINER, MINER_UPGRADE (+9 more)

### Community 22 - "StructureDefinition"
Cohesion: 0.06
Nodes (27): StructureDefinition, Assembler, BATTERY, BIG, Category, BASE, DEFENSE, ENERGY (+19 more)

### Community 23 - "PositionType"
Cohesion: 0.67
Nodes (3): PositionType, DYNAMIC, STATIC

### Community 25 - "com.mixfa.freq_wars.api.model.ResourceToken"
Cohesion: 0.10
Nodes (8): Terminators, BalancingSender, CircleSender, FirstPortSender, PutToStorage, RoutedPacketSender, Consumable, Splitter

### Community 27 - "ResourceType"
Cohesion: 0.09
Nodes (21): ResourceType, CAPACITOR, CIRCUIT_BOARD, COIL, COMPILED_SCRIPT, CRYPTO_HASH, DECRYPTED_MINDS, EXECUTABLE_CODE (+13 more)

### Community 28 - "NetworkEditManipulationMenu"
Cohesion: 0.13
Nodes (4): AvgCounter, NetworkEditManipulationMenu, ConfigureButton, ConfigureButtonTest

### Community 32 - ".deploy"
Cohesion: 0.16
Nodes (4): SimpleStructure, StructureFactory, ElectricalEquipment, INSTANCE

### Community 33 - "BalancingMiner"
Cohesion: 0.10
Nodes (12): Structure, PacketStream, ResourceTokenStreamV3Impl, Step, CastStep, FilterStep, ModifyStep, TerminateStep (+4 more)

### Community 34 - "lombok.RequiredArgsConstructor"
Cohesion: 0.07
Nodes (19): MinerLevel, LEVEL_1, LEVEL_2, LEVEL_3, ProcessorLevel, LEVEL_1, LEVEL_2, LEVEL_3 (+11 more)

### Community 35 - "NavigationGrid"
Cohesion: 0.06
Nodes (16): DefaultEnemyLogic, EnemyLogic, LogicContext, StructureInfo, UpdatableLogicContext, MovableComponent, State, ARRIVED (+8 more)

### Community 36 - "ResourceProcessorComponent"
Cohesion: 0.09
Nodes (5): ResourceProcessorComponent, ResourceProcessingSystem, ResourceProcessingUnitImpl, StructureUpdaterData, StructureUpdateSystem

### Community 38 - "StructureType"
Cohesion: 0.13
Nodes (14): StructureType, BATTERY, CLOUD_STORAGE, DATABASE, FUSION_REACTOR, HEALER, JAMMER, MINER (+6 more)

### Community 39 - "Simulation.java"
Cohesion: 0.12
Nodes (6): Simulation, RadarSystem, RadarTargetImpl, NotificationDisplay, SerializationSystemTest, CloudStorageSystem

### Community 40 - "WorldMapComponent"
Cohesion: 0.14
Nodes (5): WorldMapComponent, WorldGenerator, NavigationGridTest, Visit, FoundryTest

### Community 42 - "PortObjectMapImpl"
Cohesion: 0.14
Nodes (3): ConnectionsDependent, PortObjectMap, PortObjectMapImpl

### Community 43 - "GameLoopTest"
Cohesion: 0.13
Nodes (5): GameLoop, GameLoopTest, EntitySystem, LogicEntitySystem, EntitySystem

### Community 44 - "SerializationSystem"
Cohesion: 0.18
Nodes (5): SerializationSystem, LegacyStock, REMOVED, SaveRecoverMenu, MainGameScreen

### Community 45 - "NetworkStructData"
Cohesion: 0.07
Nodes (18): Copyable, NetworkStructData, BalancingData, BooleanData, DataType, BALANCING, BOOLEAN, CONNECTIONS (+10 more)

### Community 48 - "ControlUnitComponent"
Cohesion: 0.29
Nodes (3): ControlUnitComponent, ControlUnitImpl, RadarControlUnitImpl

### Community 49 - "GameImpl"
Cohesion: 0.09
Nodes (4): Game, GameImpl, Option, UpgradeStructureMenu

### Community 50 - "com.mixfa.freq_wars.api.enumeration.ResourceType"
Cohesion: 0.14
Nodes (3): ProductionTreeTable, SetProcessorConversionMenu, ProductionTreeTableTest

### Community 57 - "com.mixfa.freq_wars.api.enumeration.StructurePrice"
Cohesion: 0.16
Nodes (5): UpdateType, MINER, NULL, PROCESSOR, STRUCTURE

### Community 58 - "extension.ts"
Cohesion: 0.14
Nodes (7): activate(), debugChannel, findFileRecursive(), getCompleteStatement(), getWebviewContent(), extensionConfig, path

### Community 60 - ".entity"
Cohesion: 0.15
Nodes (3): HealthComponent, RadarSystemTest, CloudStorageSystem

### Community 61 - "StructureImplOptions"
Cohesion: 0.24
Nodes (3): StructureImplOptions, Catalog, Deployment

### Community 63 - ".onPacketReceived"
Cohesion: 0.12
Nodes (6): RadarEvent, TargetsEvent, RadarEventListener, RadarTarget, NearestTargetJammer, JammerControlUnitImpl

### Community 65 - "SerializationSupport"
Cohesion: 0.39
Nodes (3): SerializationSupport, ResourceConsumerCompSerializer, StructureControlSerializer

### Community 66 - "NetworkNodeGraph"
Cohesion: 0.09
Nodes (3): NetworkGraphTest, NetworkNodeGraph, Node

### Community 73 - "tiles.py"
Cohesion: 0.21
Nodes (6): box(), chassis(), draw_veins(), line(), plate(), start()

### Community 78 - "StructureSystem"
Cohesion: 0.11
Nodes (6): GameEvent, LogComponent, StructureSystem, PlayerSystem, WeaponSystem, InventoryTransferTest

### Community 79 - "WorldMapTile"
Cohesion: 0.09
Nodes (10): WorldMapTile, EmptyTile, EnemySpawner, instance, EntityContainer, EntityContainerControl, Obstacle, instance (+2 more)

### Community 80 - "TokenTable"
Cohesion: 0.27
Nodes (3): TokenTable, SessionTest, LegacyToken

### Community 81 - "Timer"
Cohesion: 0.09
Nodes (11): NotificationType, BAD, GOOD, INFO, RecoverableAction, RecoverableGameException, NotificationSink, ErrorDisplay (+3 more)

### Community 82 - "EnemyType"
Cohesion: 0.22
Nodes (7): EnemyType, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, ROBOT, EnemyFactory

### Community 83 - "Processor"
Cohesion: 0.20
Nodes (3): Processor, CoordsFunctions, CoordsFunction

### Community 86 - "ProductionStats"
Cohesion: 0.08
Nodes (11): ProductionStats, ProductionPanel, Overlay, LINKS, LOGISTICS, OFF, POWER, WORKLOAD (+3 more)

### Community 87 - "NetworkLinkTest"
Cohesion: 0.23
Nodes (3): NetworkLinkTest, CloudStorageSystem, NetworkPacket

### Community 89 - "NoiseType"
Cohesion: 0.10
Nodes (15): DomainWarpType, BasicGrid, OpenSimplex2, OpenSimplex2Reduced, NoiseType, Cellular, OpenSimplex2, OpenSimplex2S (+7 more)

### Community 90 - "devDependencies"
Cohesion: 0.18
Nodes (11): eslint, ts-loader, @types/node, @types/vscode, webpack-cli, devDependencies, eslint@^10.5.0, ts-loader@^9.6.2 (+3 more)

### Community 94 - "RoutingTargetSelector"
Cohesion: 0.15
Nodes (6): Routed, RoutedNetworkPacket, Impl, RoutedResourceToken, RoutingData(), RoutingTargetSelector

### Community 95 - "SystemsContainer"
Cohesion: 0.11
Nodes (7): BigMinerDeployMenu, InstallProcessorModule, InventoryMenu, PowerMenu, StructureCreateMenu, SystemsContainer, TransferPopup

### Community 96 - "freq-wars-console/package.json"
Cohesion: 0.20
Nodes (9): activationEvents, categories, description, displayName, engines, vscode, main, name (+1 more)

### Community 97 - "scripts"
Cohesion: 0.20
Nodes (10): scripts, compile, compile-tests, lint, package, pretest, test, vscode:prepublish (+2 more)

### Community 100 - "CellularReturnType"
Cohesion: 0.22
Nodes (8): CellularReturnType, CellValue, Distance, Distance2, Distance2Add, Distance2Div, Distance2Mul, Distance2Sub

### Community 101 - "Technology"
Cohesion: 0.18
Nodes (9): Technology, ASCENSION, AUTOMATION, ELECTRONICS, FUSION, LOGIC, QUANTUM, SOLAR (+1 more)

### Community 103 - "compilerOptions"
Cohesion: 0.22
Nodes (8): compilerOptions, lib, module, rootDir, sourceMap, strict, target, types

### Community 105 - "com.mixfa.freq_wars.api.enumeration.ResourceType"
Cohesion: 0.13
Nodes (13): record(), Objective, Build, Deposit, Destination, Focus, Progress, Recipes (+5 more)

### Community 109 - "ProcessingModule"
Cohesion: 0.50
Nodes (4): ProcessingModule, ADVANCED_LOGIC_MODULE, BASIC_SYNTHESIS_MODULE, QUANTUM_DECRYPTOR_MODULE

### Community 111 - "FractalType"
Cohesion: 0.25
Nodes (7): FractalType, DomainWarpIndependent, DomainWarpProgressive, FBm, None, PingPong, Ridged

### Community 112 - "District"
Cohesion: 0.33
Nodes (5): District, ARCHIVE, EXCHANGE, GARRISON, VAULT

### Community 115 - "CellularDistanceFunction"
Cohesion: 0.33
Nodes (5): CellularDistanceFunction, Euclidean, EuclideanSq, Hybrid, Manhattan

### Community 117 - "State"
Cohesion: 0.40
Nodes (5): State, APPROACHING, ATTACKING, DEAD, SEARCHING

### Community 118 - "TransformType3D"
Cohesion: 0.40
Nodes (5): TransformType3D, DefaultOpenSimplex2, ImproveXYPlanes, ImproveXZPlanes, None

### Community 124 - "generator-code"
Cohesion: 0.67
Nodes (3): generator-code, dependencies, generator-code@^1.12.0

### Community 128 - "contributes"
Cohesion: 0.67
Nodes (3): contributes, commands, keybindings

### Community 129 - "overrides"
Cohesion: 0.67
Nodes (3): overrides, diff, serialize-javascript

### Community 142 - "GameEngineWrapper.java"
Cohesion: 0.11
Nodes (4): GameEngineWrapper, GameScreen, PauseGameScreen, PlayGameScreen

### Community 143 - "PowerComponent"
Cohesion: 0.29
Nodes (7): PowerComponent, Consumer, Generator, Priority, ESSENTIAL, INDUSTRIAL, LAB

### Community 152 - "org.junit.jupiter.api.Test"
Cohesion: 0.10
Nodes (10): EntityFactory, GameEvents, LogComponentTest, SimulationTest, NetworkPacket, NetworkGraphTest, MovementKeysTest, PlayerSystemTest (+2 more)

### Community 157 - "Vector2i"
Cohesion: 0.27
Nodes (3): RectanglePositionsIterable, Iterator<>, Vector2i

### Community 160 - "WebSocketLoggerImpl"
Cohesion: 0.22
Nodes (3): GameCtx, Session, Logger

### Community 161 - "com.badlogic.ashley.core.Engine"
Cohesion: 0.12
Nodes (6): HealingComponent, MinerComponent, DepositData, MiningSystem, ResourceConsumerComponent, OutpostComponent

### Community 168 - "CloudStorageSystem"
Cohesion: 0.11
Nodes (3): GameConstants, CloudStorageSystem, LogicContextSystem

## Knowledge Gaps
- **214 isolated node(s):** `ROUTE_ALL`, `ROUTE_FIRST`, `DO_NOT_ROUTE`, `SKIP`, `REPAIR` (+209 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 587 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **77 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `StructureControl` connect `StructureControl` to `StructureComponent`, `StructureControl.java`, `com.mixfa.freq_wars.api.network.StructureControl`, `com.mixfa.freq_wars.api.model.ResourceToken`, `.deploy`, `BalancingMiner`, `lombok.RequiredArgsConstructor`, `ResourceProcessorComponent`, `com.mixfa.freq_wars.api.model.NetworkPacket`, `StructureControlImpl`, `StructureImplOptions`, `.registerCreator`, `.onPacketReceived`, `NetworkNodeGraph`, `later/NetworkRouterImpl.java`, `Processor`, `RoutingTargetSelector`, `PacketHandlerWrapper`, `.resources`, `Utils`, `Jammer`, `CloudStorageSystem`?**
  _High betweenness centrality (0.063) - this node is a cross-community bridge._
- **What connects `ROUTE_ALL`, `ROUTE_FIRST`, `DO_NOT_ROUTE` to the rest of the system?**
  _214 weakly-connected nodes found - possible missing edges._
- **Should `DefaultImplTest` be split into smaller, more focused modules?**
  _Cohesion score 0.06615240766713418 - nodes in this community are weakly interconnected._
- **Why does `FastNoiseLite` connect `FastNoiseLite` to `WorldGenerator.java`, `WorldMapComponent`, `.FastFloor`, `Vector2`, `NoiseType`, `.SingleCellular`, `CellularReturnType`, `FractalType`, `CellularDistanceFunction`, `TransformType3D`?**
  _High betweenness centrality (0.059) - this node is a cross-community bridge._
- **Should `PowerSystem` be split into smaller, more focused modules?**
  _Cohesion score 0.05734767025089606 - nodes in this community are weakly interconnected._
- **Why does `StructureControlImpl` connect `StructureControlImpl` to `DefaultImplTest`, `StructureComponent`, `StructureControl`, `org.jetbrains.annotations.NotNull`, `com.badlogic.ashley.core.Entity`, `NetworkEditMenu.java`, `.render`, `com.mixfa.freq_wars.api.enumeration.StructureType`, `com.esotericsoftware.kryo.Kryo`, `lombok.experimental.Accessors`, `com.mixfa.freq_wars.api.model.ResourceToken`, `NetworkDataEditMenuRenderer`, `.deploy`, `lombok.RequiredArgsConstructor`, `NetworkStructData`, `com.mixfa.freq_wars.api.model.NetworkPacket`, `SerializationSupport`, `NetworkNodeGraph`, `StructureSystem`, `NetworkLinkTest`, `com.mixfa.freq_wars.api.enumeration.ResourceType`, `PacketHandlerWrapper`, `NetworkModel`, `.resources`, `Utils`, `org.junit.jupiter.api.Test`, `com.badlogic.ashley.core.Engine`, `CloudStorageSystem`?**
  _High betweenness centrality (0.057) - this node is a cross-community bridge._
- **Should `UIRenderingSystem` be split into smaller, more focused modules?**
  _Cohesion score 0.10241820768136557 - nodes in this community are weakly interconnected._