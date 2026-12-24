# Graph Report - freq-wars-game  (2026-12-25)

## Corpus Check
- 307 files · ~90,177 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 54 file(s) not represented in the graph (top: (none) 15, .ttf 15, .jar 5)

## Summary
- 2870 nodes · 9594 edges · 159 communities (86 shown, 73 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 953 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `d9857393`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- DefaultImplTest
- com.badlogic.gdx.graphics.OrthographicCamera
- UIRenderingSystem
- ResourceProcessorComponent
- StructureDefinition.java
- NetworkStructData.java
- EntryPoint
- ResourceConversion
- DefaultImplTest.java
- org.jetbrains.annotations.NotNull
- Context
- ScriptHover
- WorldSpatialIndex
- UiUtils.java
- .render
- Utils
- .projectWindow
- ControlUnit
- StructureControlImpl
- MapSystem
- com.mixfa.freq_wars.api.network.StructureControl
- StructurePrice
- StructureDefinition
- .label
- ResourceToken
- WorkloadProviderImpl
- ResourceType
- ScriptEditor.java
- .open
- ObjectiveWorld
- GameEngineWrapper.java
- StructureImplOptions
- Builder
- StructureInfo
- NavigationGrid
- ScriptEditor
- CodeExecutionSystem.java
- StructureType
- .obstacle
- MovingSystemTest
- RoutingData.java
- PortObjectMapImpl
- GameLoopTest
- SerializationSystem
- NetworkStructData
- FastNoiseLite
- PositionComponent
- Game
- SystemsContainer
- PacketStream
- HotSwapExecutionControl.java
- org.junit.jupiter.api.Test
- NetworkModel
- PortsImpl
- MovementKeys
- extension.ts
- NetworkNodeGraphTest
- GameEvents
- .registerCreator
- Vector3
- CameraControl
- DataType
- NetworkNodeGraph
- Node
- RollingMetric
- NoiseType
- ResourceTokenImpl
- PlayerSystem
- CodeLoadingSystem
- tiles.py
- WebSocketLoggerImpl
- Phase
- StructureFactory
- TacticalMap
- Simulation.java
- WorldMapTile
- WorldMapComponent
- NotificationDisplay
- EnemyType
- Processor
- Texture
- com.badlogic.ashley.core.Entity
- ProductionStats
- JammerControlUnitImpl
- Vector2
- NoiseType
- devDependencies
- SessionTest.java
- AnimationSystem
- GameException
- NetworkPacket
- Timer
- freq-wars-console/package.json
- scripts
- ProcessorLevel
- WeaponStat
- CellularReturnType
- Technology
- Lwjgl3Launcher.java
- compilerOptions
- .render
- OpeningGuide
- StartupHelper.java
- State
- StructureComponent
- RoutedNetworkPacket
- .measure
- FractalType
- UpdateType
- NetworkLinkTest
- Consumer
- CellularDistanceFunction
- NetworkRouterImpl
- State
- TransformType3D
- JShellNameClassResolver
- .balancingNotificationRepairsOnlyOnceAndKeepsToken
- com.badlogic.gdx.graphics.Color
- generator-code
- PlayGameScreen
- typescript-eslint
- @vscode/test-cli
- contributes
- overrides
- JShellObjectStore.java
- @types/mocha
- typescript
- @vscode/test-electron
- webpack
- .create
- GameEngineWrapper
- .canLoadCoreStockFromBeforeResourcesWereRetired
- MinerLevel
- PacketHandlerWrapper
- TickTimer
- Category
- LinearDamageScaleFunction
- ScriptLibrary
- LogicIteratingSystem
- PauseState
- MainGameScreen
- Grid
- Jammer

## God Nodes (most connected - your core abstractions)
1. `ResourceType` - 150 edges
2. `StructureControlImpl` - 103 edges
3. `StructureControl` - 96 edges
4. `ResourceToken` - 85 edges
5. `FastNoiseLite` - 84 edges
6. `StructureType` - 77 edges
7. `MapSystem` - 73 edges
8. `PositionComponent` - 70 edges
9. `StructureComponent` - 70 edges
10. `NetworkModel` - 65 edges

## Surprising Connections (you probably didn't know these)
- `Phase` --references--> `ResourceType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/project/AscensionSystem.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ResourceType.java
- `NetworkRouterImpl` --implements--> `NetworkRouter`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/wire/NetworkRouterImpl.java → api/src/main/java/com/mixfa/freq_wars/api/network/NetworkRouter.java
- `ResourceConsumerComponent` --references--> `ResourceType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/resouceConsuming/component/ResourceConsumerComponent.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ResourceType.java
- `ResourceConsumerComponent` --references--> `StructureType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/resouceConsuming/component/ResourceConsumerComponent.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/StructureType.java
- `ResourceConsumerComponent` --references--> `TickClock`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/resouceConsuming/component/ResourceConsumerComponent.java → api/src/main/java/com/mixfa/freq_wars/api/time/TickClock.java

## Import Cycles
- None detected.

## Communities (159 total, 73 thin omitted)

### Community 0 - "DefaultImplTest"
Cohesion: 0.23
Nodes (3): MiningSystem, DefaultImplTest, Structure

### Community 1 - "com.badlogic.gdx.graphics.OrthographicCamera"
Cohesion: 0.11
Nodes (5): AtlasManagerSystem, EntityRenderingSystem, GameRenderer, MapRenderer, RadiusRenderer

### Community 3 - "ResourceProcessorComponent"
Cohesion: 0.23
Nodes (3): ResourceProcessingUnit, ResourceProcessorComponent, ResourceProcessingUnitImpl

### Community 4 - "StructureDefinition.java"
Cohesion: 0.13
Nodes (8): DamageScaleFunction, EntityDamagePredicate, JammerDamagePredicate, SimpleRadiusDamagePredicate, DamageComponent, HealingComponent, JammerComponent, TransmitterComponent

### Community 5 - "NetworkStructData.java"
Cohesion: 0.21
Nodes (6): GameCtx, Modificators, Terminators, PacketHandler, Helper, ProcessorImpl

### Community 7 - "ResourceConversion"
Cohesion: 0.08
Nodes (23): ResourceConversion, ANALYZE_METADATA, ASSEMBLE_BOARDS, BUILD_CAPACITOR, COMPILE_SCRIPT, DECOMPILE_EXECUTABLE, DECRYPT_IDENTITY, DRAW_WIRE (+15 more)

### Community 8 - "DefaultImplTest.java"
Cohesion: 0.07
Nodes (6): ControlUnitComponent, RadarComponent, ResourceConsumerComponent, PacketDispatcher, Utils, RadarSystemTest

### Community 10 - "Context"
Cohesion: 0.13
Nodes (9): BiFunctionToConsumer, Context, Conditional, Builder, Logger, CircleSender, FirstPortSender, PutToStorage (+1 more)

### Community 11 - "ScriptHover"
Cohesion: 0.14
Nodes (5): ElementDocumentation, ScriptHover, Result, Target, ScriptHoverTest

### Community 12 - "WorldSpatialIndex"
Cohesion: 0.05
Nodes (11): TickClock, Separation, RadarSystem, RadarTargetImpl, SpatialIndex, SpatialQuery, WorldSpatialIndex, DamageSystemTest (+3 more)

### Community 13 - "UiUtils.java"
Cohesion: 0.17
Nodes (3): ResourceIcons, StructureIcons, UiUtils

### Community 16 - ".projectWindow"
Cohesion: 0.18
Nodes (6): OutpostComponent, District, ARCHIVE, EXCHANGE, GARRISON, VAULT

### Community 17 - "ControlUnit"
Cohesion: 0.18
Nodes (4): ControlUnit, RadarControlUnit, ControlUnitImpl, RadarControlUnitImpl

### Community 18 - "StructureControlImpl"
Cohesion: 0.08
Nodes (16): NetworkStructureLevel, LEVEL_1, LEVEL_2, LEVEL_3, LEVEL_4, StructureControlImpl, TextureComponent, SerializationSupport (+8 more)

### Community 19 - "MapSystem"
Cohesion: 0.13
Nodes (6): Simulation, EnemySystem, HealthSystem, LogicContextSystem, MovingSystem, MapSystem

### Community 20 - "com.mixfa.freq_wars.api.network.StructureControl"
Cohesion: 0.05
Nodes (21): RadarEvent, TargetsEvent, RadarEventListener, RadarTarget, DefaultImpl, Behavior, CloudStorageRouter, EqualSplitRouter (+13 more)

### Community 21 - "StructurePrice"
Cohesion: 0.09
Nodes (16): StructurePrice, BATTERY, FUSION_REACTOR, HEALER, INSTALL_MODULE, JAMMER, MINER, MINER_UPGRADE (+8 more)

### Community 22 - "StructureDefinition"
Cohesion: 0.13
Nodes (14): StructureDefinition, BATTERY, BIG, CORE, CPU, DRILL, FUSION, JAMMER (+6 more)

### Community 23 - ".label"
Cohesion: 0.20
Nodes (3): ProductionTreeTable, ProductionTreeTableTest, CloudStorageSystem

### Community 25 - "ResourceToken"
Cohesion: 0.11
Nodes (7): Bufferer, TakeAll, BalancingSender, Consumable, ResourceToken, Combiner, Splitter

### Community 27 - "ResourceType"
Cohesion: 0.07
Nodes (22): ResourceType, CAPACITOR, CIRCUIT_BOARD, COIL, COMPILED_SCRIPT, CRYPTO_HASH, DECRYPTED_MINDS, EXECUTABLE_CODE (+14 more)

### Community 29 - ".open"
Cohesion: 0.13
Nodes (5): Construction, ContextMenu, Option, ConstructionTest, ContextMenuTest

### Community 30 - "ObjectiveWorld"
Cohesion: 0.11
Nodes (14): PROCESSOR, PROCESSOR, SOLAR, Objective, Build, Deposit, Destination, Focus (+6 more)

### Community 31 - "GameEngineWrapper.java"
Cohesion: 0.23
Nodes (3): ResourceProcessingSystem, StructureUpdaterData, StructureUpdateSystem

### Community 32 - "StructureImplOptions"
Cohesion: 0.15
Nodes (5): SimpleStructure, GameImpl, StructureImplOptions, Catalog, Deployment

### Community 33 - "Builder"
Cohesion: 0.19
Nodes (8): ResourceTokenStream, Builder, BuilderImpl, ResourceTokenStreamImpl, Step, FilterStep, ModifyStep, TerminalStep

### Community 34 - "StructureInfo"
Cohesion: 0.21
Nodes (5): DefaultEnemyLogic, EnemyLogic, LogicContext, StructureInfo, UpdatableLogicContext

### Community 36 - "ScriptEditor"
Cohesion: 0.23
Nodes (3): ScriptEditor, CompletionMenu, SuggestionResponse

### Community 37 - "CodeExecutionSystem.java"
Cohesion: 0.09
Nodes (3): CodeExecutionSystem, Completions, CodeExecutionSystemTest

### Community 38 - "StructureType"
Cohesion: 0.09
Nodes (14): StructureType, BATTERY, CLOUD_STORAGE, DATABASE, FUSION_REACTOR, HEALER, JAMMER, MINER (+6 more)

### Community 42 - "PortObjectMapImpl"
Cohesion: 0.17
Nodes (3): ConnectionsDependent, PortObjectMap, PortObjectMapImpl

### Community 43 - "GameLoopTest"
Cohesion: 0.16
Nodes (5): GameLoop, GameLoopTest, EntitySystem, LogicEntitySystem, EntitySystem

### Community 44 - "SerializationSystem"
Cohesion: 0.13
Nodes (4): SerializationSystem, LegacyStock, REMOVED, SaveRecoverMenu

### Community 45 - "NetworkStructData"
Cohesion: 0.11
Nodes (10): Copyable, NetworkStructData, BalancingData, BooleanData, NetworkStructDataImpl, NumberData, ResourceData, RoutingData (+2 more)

### Community 48 - "PositionComponent"
Cohesion: 0.10
Nodes (14): GameConstants, EnemyComponent, ComponentPrototypes, HealthComponent, MinerComponent, DepositData, MovableComponent, VelocityComponent (+6 more)

### Community 49 - "Game"
Cohesion: 0.13
Nodes (5): Game, NetworkRouter, CoordsFunctions, Option, UpgradeStructureMenu

### Community 50 - "SystemsContainer"
Cohesion: 0.08
Nodes (12): AvgCounter, BigMinerDeployMenu, InstallProcessorModule, PowerMenu, RenderableMenu, SetProcessorConversionMenu, StructureCreateMenu, TechnologyMenu (+4 more)

### Community 51 - "PacketStream"
Cohesion: 0.17
Nodes (9): PacketStream, ResourceTokenStreamV3Impl, Step, CastStep, FilterStep, ModifyStep, TerminateStep, BalancingMiner (+1 more)

### Community 53 - "org.junit.jupiter.api.Test"
Cohesion: 0.11
Nodes (7): SimulationTest, NetworkPacket, NetworkGraphTest, MovementKeysTest, FoundryTest, ScriptLibraryTest, TransferPopupTest

### Community 58 - "extension.ts"
Cohesion: 0.14
Nodes (7): activate(), debugChannel, findFileRecursive(), getCompleteStatement(), getWebviewContent(), extensionConfig, path

### Community 60 - "GameEvents"
Cohesion: 0.11
Nodes (7): EntityFactory, GameEvent, GameEvents, LogComponent, WeaponSystem, LogComponentTest, EnemySystemTest

### Community 65 - "DataType"
Cohesion: 0.15
Nodes (8): DataType, BALANCING, BOOLEAN, CONNECTIONS, NUMBER, RESOURCE, ROUTING, STRING

### Community 66 - "NetworkNodeGraph"
Cohesion: 0.13
Nodes (3): NetworkGraphTest, NetworkNodeGraph, Node

### Community 69 - "NoiseType"
Cohesion: 0.22
Nodes (7): NoiseType, Cellular, OpenSimplex2, OpenSimplex2S, Perlin, Value, ValueCubic

### Community 71 - "PlayerSystem"
Cohesion: 0.16
Nodes (3): PlayerSystem, InventoryMenu, TransferPopup

### Community 73 - "tiles.py"
Cohesion: 0.21
Nodes (6): box(), chassis(), draw_veins(), line(), plate(), start()

### Community 75 - "Phase"
Cohesion: 0.19
Nodes (10): AscensionSystem, Phase, COMPLETE, DEFENSE, FRAME, MINDS, NETWORK, QUANTUM (+2 more)

### Community 76 - "StructureFactory"
Cohesion: 0.14
Nodes (5): StructureFactory, ElectricalEquipment, INSTANCE, NameComponent, NameGenerator

### Community 78 - "Simulation.java"
Cohesion: 0.17
Nodes (7): LogicEntitySystem, InitializableSystem, DamageSystem, PowerSystem, ResearchSystem, State, CloudStorageSystem

### Community 79 - "WorldMapTile"
Cohesion: 0.11
Nodes (6): WorldMapTile, EmptyTile, EntityContainer, EntityContainerControl, OreDeposit, WorldStatus

### Community 80 - "WorldMapComponent"
Cohesion: 0.18
Nodes (5): WorldMapComponent, WorldGenerator, RectanglePositionsIterable, Iterator<>, Vector2i

### Community 81 - "NotificationDisplay"
Cohesion: 0.08
Nodes (14): NotificationType, BAD, GOOD, INFO, RecoverableAction, RecoverableGameException, NotificationSink, CopypasteBuffer (+6 more)

### Community 82 - "EnemyType"
Cohesion: 0.17
Nodes (8): EnemyType, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, ROBOT, EnemyFactory, PrototypingEnemyFactory

### Community 84 - "Texture"
Cohesion: 0.25
Nodes (8): Texture, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, PLAYER, ROBOT, SWORD

### Community 85 - "com.badlogic.ashley.core.Entity"
Cohesion: 0.08
Nodes (3): QolSystem, BatteryComponent, StructureSystem

### Community 86 - "ProductionStats"
Cohesion: 0.17
Nodes (3): ProductionStats, ProductionPanelTest, CloudStorageSystem

### Community 89 - "NoiseType"
Cohesion: 0.18
Nodes (8): DomainWarpType, BasicGrid, OpenSimplex2, OpenSimplex2Reduced, RotationType3D, ImproveXYPlanes, ImproveXZPlanes, None

### Community 90 - "devDependencies"
Cohesion: 0.18
Nodes (11): eslint, ts-loader, @types/node, @types/vscode, webpack-cli, devDependencies, eslint@^10.5.0, ts-loader@^9.6.2 (+3 more)

### Community 91 - "SessionTest.java"
Cohesion: 0.21
Nodes (4): TokenTable, TokenSerializer, SessionTest, LegacyToken

### Community 92 - "AnimationSystem"
Cohesion: 0.15
Nodes (3): AnimationSystem, SwordSwingComponent, Subscription

### Community 94 - "NetworkPacket"
Cohesion: 0.08
Nodes (14): RoutingType, DO_NOT_ROUTE, ROUTE_ALL, ROUTE_FIRST, SKIP, ContextImpl, NetworkPacket, PacketRoutingPredicate (+6 more)

### Community 95 - "Timer"
Cohesion: 0.19
Nodes (3): SimpleDuration, Timer, ErrorDisplay

### Community 96 - "freq-wars-console/package.json"
Cohesion: 0.20
Nodes (9): activationEvents, categories, description, displayName, engines, vscode, main, name (+1 more)

### Community 97 - "scripts"
Cohesion: 0.20
Nodes (10): scripts, compile, compile-tests, lint, package, pretest, test, vscode:prepublish (+2 more)

### Community 98 - "ProcessorLevel"
Cohesion: 0.33
Nodes (4): ProcessorLevel, LEVEL_1, LEVEL_2, LEVEL_3

### Community 100 - "CellularReturnType"
Cohesion: 0.22
Nodes (8): CellularReturnType, CellValue, Distance, Distance2, Distance2Add, Distance2Div, Distance2Mul, Distance2Sub

### Community 101 - "Technology"
Cohesion: 0.11
Nodes (13): ProcessingModule, ADVANCED_LOGIC_MODULE, BASIC_SYNTHESIS_MODULE, QUANTUM_DECRYPTOR_MODULE, Technology, ASCENSION, AUTOMATION, ELECTRONICS (+5 more)

### Community 103 - "compilerOptions"
Cohesion: 0.22
Nodes (8): compilerOptions, lib, module, rootDir, sourceMap, strict, target, types

### Community 104 - ".render"
Cohesion: 0.09
Nodes (9): WorkloadProvider, ProductionPanel, Overlay, LINKS, LOGISTICS, OFF, POWER, WORKLOAD (+1 more)

### Community 107 - "State"
Cohesion: 0.29
Nodes (7): State, ARRIVED, IDLE, MOVING, STUCK, UNREACHABLE, WAITING_FOR_ROUTE

### Community 108 - "StructureComponent"
Cohesion: 0.10
Nodes (8): Structure, Flags, PositionType, DYNAMIC, STATIC, StructureComponent, InventoryTransferTest, SaveFilesTest

### Community 109 - "RoutedNetworkPacket"
Cohesion: 0.09
Nodes (6): Routed, RoutedNetworkPacket, Impl, RoutedResourceToken, RoutingTargetSelector, TransferRequest

### Community 111 - "FractalType"
Cohesion: 0.25
Nodes (7): FractalType, DomainWarpIndependent, DomainWarpProgressive, FBm, None, PingPong, Ridged

### Community 112 - "UpdateType"
Cohesion: 0.33
Nodes (5): UpdateType, MINER, NULL, PROCESSOR, STRUCTURE

### Community 113 - "NetworkLinkTest"
Cohesion: 0.24
Nodes (3): NetworkLinkTest, CloudStorageSystem, NetworkPacket

### Community 114 - "Consumer"
Cohesion: 0.25
Nodes (7): PowerComponent, Consumer, Generator, Priority, ESSENTIAL, INDUSTRIAL, LAB

### Community 115 - "CellularDistanceFunction"
Cohesion: 0.33
Nodes (5): CellularDistanceFunction, Euclidean, EuclideanSq, Hybrid, Manhattan

### Community 117 - "State"
Cohesion: 0.40
Nodes (5): State, APPROACHING, ATTACKING, DEAD, SEARCHING

### Community 118 - "TransformType3D"
Cohesion: 0.40
Nodes (5): TransformType3D, DefaultOpenSimplex2, ImproveXYPlanes, ImproveXZPlanes, None

### Community 122 - "com.badlogic.gdx.graphics.Color"
Cohesion: 0.21
Nodes (4): EnemySpawner, instance, Obstacle, instance

### Community 124 - "generator-code"
Cohesion: 0.67
Nodes (3): generator-code, dependencies, generator-code@^1.12.0

### Community 128 - "contributes"
Cohesion: 0.67
Nodes (3): contributes, commands, keybindings

### Community 129 - "overrides"
Cohesion: 0.67
Nodes (3): overrides, diff, serialize-javascript

### Community 143 - ".canLoadCoreStockFromBeforeResourcesWereRetired"
Cohesion: 0.22
Nodes (4): SerializationSystemTest, CloudStorageSystem, com.esotericsoftware.kryo.serializers.DefaultSerializers.EnumSerializer, CloudStorageSystem

### Community 144 - "MinerLevel"
Cohesion: 0.22
Nodes (4): MinerLevel, LEVEL_1, LEVEL_2, LEVEL_3

### Community 147 - "Category"
Cohesion: 0.25
Nodes (7): Assembler, Category, BASE, DEFENSE, ENERGY, NETWORK, PRODUCTION

## Knowledge Gaps
- **209 isolated node(s):** `CellValue`, `Distance`, `Distance2`, `Distance2Add`, `Distance2Div` (+204 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 570 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **73 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ResourceType` connect `ResourceType` to `DefaultImplTest`, `com.badlogic.gdx.graphics.OrthographicCamera`, `ResourceProcessorComponent`, `ResourceConversion`, `DefaultImplTest.java`, `UiUtils.java`, `.render`, `.projectWindow`, `StructureControlImpl`, `com.mixfa.freq_wars.api.network.StructureControl`, `StructurePrice`, `.label`, `ResourceToken`, `ObjectiveWorld`, `StructureType`, `NetworkStructData`, `PositionComponent`, `SystemsContainer`, `.unlocked`, `GameEvents`, `DataType`, `ResourceTokenImpl`, `PlayerSystem`, `Phase`, `Simulation.java`, `WorldMapTile`, `com.badlogic.ashley.core.Entity`, `ProductionStats`, `SessionTest.java`, `GameException`, `NetworkPacket`, `Technology`, `OpeningGuide`, `StructureComponent`, `NetworkLinkTest`, `.canLoadCoreStockFromBeforeResourcesWereRetired`?**
  _High betweenness centrality (0.075) - this node is a cross-community bridge._
- **What connects `CellValue`, `Distance`, `Distance2` to the rest of the system?**
  _209 weakly-connected nodes found - possible missing edges._
- **Should `com.badlogic.gdx.graphics.OrthographicCamera` be split into smaller, more focused modules?**
  _Cohesion score 0.10897435897435898 - nodes in this community are weakly interconnected._
- **Why does `FastNoiseLite` connect `FastNoiseLite` to `.FastFloor`, `PositionComponent`, `.FastFloor`, `Vector3`, `NoiseType`, `WorldMapComponent`, `Vector2`, `NoiseType`, `CellularReturnType`, `FractalType`, `CellularDistanceFunction`, `TransformType3D`?**
  _High betweenness centrality (0.066) - this node is a cross-community bridge._
- **Should `StructureDefinition.java` be split into smaller, more focused modules?**
  _Cohesion score 0.1330049261083744 - nodes in this community are weakly interconnected._
- **Why does `StructureControlImpl` connect `StructureControlImpl` to `DefaultImplTest`, `StructureDefinition.java`, `DefaultImplTest.java`, `org.jetbrains.annotations.NotNull`, `UiUtils.java`, `.render`, `com.mixfa.freq_wars.api.network.StructureControl`, `.label`, `lombok.Getter`, `ResourceToken`, `WorkloadProviderImpl`, `ResourceType`, `StructureType`, `NetworkStructData`, `NetworkModel`, `PortsImpl`, `GameEvents`, `PlayerSystem`, `StructureFactory`, `NotificationDisplay`, `com.badlogic.ashley.core.Entity`, `GameException`, `NetworkPacket`, `StructureComponent`, `RoutedNetworkPacket`, `NetworkLinkTest`, `.balancingNotificationRepairsOnlyOnceAndKeepsToken`, `PacketHandlerWrapper`?**
  _High betweenness centrality (0.041) - this node is a cross-community bridge._
- **Should `EntryPoint` be split into smaller, more focused modules?**
  _Cohesion score 0.10256410256410256 - nodes in this community are weakly interconnected._