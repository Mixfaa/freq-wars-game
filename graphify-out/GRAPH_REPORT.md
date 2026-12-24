# Graph Report - freq-wars-game  (2026-12-24)

## Corpus Check
- 301 files · ~86,941 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 54 file(s) not represented in the graph (top: (none) 15, .ttf 15, .jar 5)

## Summary
- 2864 nodes · 8843 edges · 157 communities (83 shown, 74 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 930 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `5bc69771`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- DefaultImplTest
- AtlasManagerSystem
- UIRenderingSystem
- StructureControl
- RoutingSettings.java
- EntryPoint
- ResourceConversion
- com.badlogic.ashley.core.Component
- AscensionSystem
- com.badlogic.ashley.core.Entity
- StartupHelper.java
- .entity
- NetworkEditMenu.java
- .render
- RoutingData.java
- ControlUnit
- com.esotericsoftware.kryo.Kryo
- ResourceToken
- com.mixfa.freq_wars.api.network.StructureControl
- StructurePrice
- StructureDefinition
- PositionType
- lombok.experimental.Accessors
- .release
- com.badlogic.ashley.core.Engine
- ResourceType
- NetworkEditManipulationMenu
- UIRenderingSystem.java
- ResourceProcessingSystem
- .deploy
- BalancingMiner
- lombok.RequiredArgsConstructor
- NavigationGrid
- ResourceProcessingUnitImpl
- CodeExecutionSystem.java
- StructureType
- GameImpl
- .obstacle
- Ports
- PortObjectMapImpl
- GameLoopTest
- .extractId
- NetworkStructData
- FastNoiseLite
- com.badlogic.gdx.graphics.Color
- Game
- com.mixfa.freq_wars.api.enumeration.ResourceType
- HotSwapExecutionControl.java
- Timer
- MovingSystemTest
- StructureControlImpl
- RecoverableAction
- com.mixfa.freq_wars.api.enumeration.StructurePrice
- extension.ts
- NetworkNodeGraphTest
- .entity
- StructureImplOptions
- com.mixfa.freq_wars.api.model.NetworkPacket
- .onPacketReceived
- .render
- StructureInfo
- NetworkNodeGraph
- Node
- RollingMetric
- Vector3
- NoiseType
- JShellNameClassResolver.java
- CodeLoadingSystem
- tiles.py
- WebSocketLoggerImpl
- NameComponent
- later/NetworkRouterImpl.java
- StructureComponent
- WorldMapTile
- SessionTest
- Timer
- EnemyType
- Processor
- RecoveryTest.java
- ProductionStats
- NetworkLinkTest
- Vector2
- NoiseType
- devDependencies
- ResourceTokenImpl
- MapSystem
- RoutingTargetSelector
- SystemsContainer
- freq-wars-console/package.json
- scripts
- NetworkRouterImpl
- DataType
- CellularReturnType
- Technology
- MovementKeys
- compilerOptions
- .control
- EntityFactory
- .doMultiple
- .place
- ProcessingModule
- Flags
- FractalType
- District
- NetworkModel
- Service
- CellularDistanceFunction
- .write
- State
- TransformType3D
- PortsImpl
- EnemySystem.java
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
- MovableComponent
- .mapPackets
- LogicIteratingSystem.java
- Utils
- org.junit.jupiter.api.Test
- .runCode
- Jammer
- Vector2i
- TransferRequest
- WebSocketLoggerImpl
- MinerComponent.java
- InitializableSystem.java
- com.badlogic.gdx.graphics.OrthographicCamera
- CloudStorageSystem

## God Nodes (most connected - your core abstractions)
1. `StructureControlImpl` - 95 edges
2. `FastNoiseLite` - 84 edges
3. `StructureControl` - 75 edges
4. `MapSystem` - 69 edges
5. `StructureComponent` - 62 edges
6. `UIRenderingSystem` - 61 edges
7. `Utils` - 58 edges
8. `StructureSystem` - 57 edges
9. `PositionComponent` - 55 edges
10. `CloudStorageSystem` - 53 edges

## Surprising Connections (you probably didn't know these)
- `NetworkDataEditMenuRenderer` --references--> `DataType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/ui/NetworkDataEditMenuRenderer.java → api/src/main/java/com/mixfa/freq_wars/api/nsdata/NetworkStructData.java
- `ControlUnitComponent` --references--> `BooleanData`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/controlunit/ControlUnitComponent.java → api/src/main/java/com/mixfa/freq_wars/api/nsdata/NetworkStructData.java
- `NetworkRouterImpl` --implements--> `NetworkRouter`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/wire/NetworkRouterImpl.java → api/src/main/java/com/mixfa/freq_wars/api/network/NetworkRouter.java
- `PlayerComponent` --references--> `ResourceType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/player/component/PlayerComponent.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ResourceType.java
- `NetworkEditManipulationMenu` --references--> `ProcessingModule`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/ui/NetworkEditManipulationMenu.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ProcessingModule.java

## Import Cycles
- None detected.

## Communities (157 total, 74 thin omitted)

### Community 0 - "DefaultImplTest"
Cohesion: 0.07
Nodes (19): PowerSystem, Grid, ResearchSystem, State, Objective, Build, Deposit, Destination (+11 more)

### Community 1 - "AtlasManagerSystem"
Cohesion: 0.15
Nodes (10): AtlasManagerSystem, Texture, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, PLAYER, ROBOT (+2 more)

### Community 2 - "UIRenderingSystem"
Cohesion: 0.12
Nodes (4): OpeningGuide, TacticalMap, UIRenderingSystem, ContextMenuTest

### Community 4 - "StructureControl"
Cohesion: 0.07
Nodes (9): ContextImpl, NetworkPacket, PacketHandler, PacketHandlerWrapper, PacketReceivedResult, PROCESSED, SKIPPED, StructureControl (+1 more)

### Community 5 - "RoutingSettings.java"
Cohesion: 0.19
Nodes (7): PacketRoutingPredicate, RoutingType, DO_NOT_ROUTE, ROUTE_ALL, ROUTE_FIRST, SKIP, RoutingSettings

### Community 7 - "ResourceConversion"
Cohesion: 0.07
Nodes (24): ResourceProcessingUnit, ResourceConversion, ANALYZE_METADATA, ASSEMBLE_BOARDS, BUILD_CAPACITOR, COMPILE_SCRIPT, DECOMPILE_EXECUTABLE, DECRYPT_IDENTITY (+16 more)

### Community 8 - "com.badlogic.ashley.core.Component"
Cohesion: 0.08
Nodes (15): EntityDamagePredicate, JammerDamagePredicate, SimpleRadiusDamagePredicate, DamageComponent, HealingComponent, BatteryComponent, CloudStorageComponent, JammerComponent (+7 more)

### Community 9 - "AscensionSystem"
Cohesion: 0.18
Nodes (10): AscensionSystem, Phase, COMPLETE, DEFENSE, FRAME, MINDS, NETWORK, QUANTUM (+2 more)

### Community 10 - "com.badlogic.ashley.core.Entity"
Cohesion: 0.09
Nodes (7): StructureSystem, MiningSystem, PlayerSystem, ResourceConsumerComponent, StructureUpdaterData, StructureUpdateSystem, InventoryTransferTest

### Community 12 - ".entity"
Cohesion: 0.14
Nodes (3): SpatialIndex, SpatialQuery, SpatialBenchmark

### Community 16 - "RoutingData.java"
Cohesion: 0.16
Nodes (5): Routed, RoutedResourceToken, findNext(), RoutingData(), NetworkGraphTest

### Community 17 - "ControlUnit"
Cohesion: 0.16
Nodes (6): ControlUnit, JammerControlUnit, RadarControlUnit, ControlUnitComponent, ControlUnitImpl, RadarControlUnitImpl

### Community 18 - "com.esotericsoftware.kryo.Kryo"
Cohesion: 0.13
Nodes (9): TextureComponent, EnumSerializer, EnumSerializer, EnumSerializer, EntitySerializer, ResourceConsumerCompSerializer, StructureComponentSerializer, StructureControlSerializer (+1 more)

### Community 19 - "ResourceToken"
Cohesion: 0.11
Nodes (18): BiFunctionToConsumer, Context, Modificators, Bufferer, Conditional, Builder, Logger, TakeAll (+10 more)

### Community 20 - "com.mixfa.freq_wars.api.network.StructureControl"
Cohesion: 0.08
Nodes (14): DefaultImpl, Behavior, CloudStorageRouter, EqualSplitRouter, OnDemandRouter, RadarBroadcaster, ResourceRouter, RoundRobinRouter (+6 more)

### Community 21 - "StructurePrice"
Cohesion: 0.10
Nodes (18): StructurePrice, BATTERY, FUSION_REACTOR, HEALER, INSTALL_MODULE, JAMMER, MINER, MINER_UPGRADE (+10 more)

### Community 22 - "StructureDefinition"
Cohesion: 0.08
Nodes (25): StructureDefinition, Assembler, BATTERY, BIG, Category, BASE, DEFENSE, ENERGY (+17 more)

### Community 23 - "PositionType"
Cohesion: 0.67
Nodes (3): PositionType, DYNAMIC, STATIC

### Community 25 - ".release"
Cohesion: 0.15
Nodes (3): BalancingSender, Consumable, Splitter

### Community 26 - "com.badlogic.ashley.core.Engine"
Cohesion: 0.09
Nodes (4): WorkloadProviderImpl, QolSystem, Simulation, LogicContextSystem

### Community 27 - "ResourceType"
Cohesion: 0.08
Nodes (21): ResourceType, CAPACITOR, CIRCUIT_BOARD, COIL, COMPILED_SCRIPT, CRYPTO_HASH, DECRYPTED_MINDS, EXECUTABLE_CODE (+13 more)

### Community 32 - ".deploy"
Cohesion: 0.16
Nodes (4): SimpleStructure, StructureFactory, ElectricalEquipment, INSTANCE

### Community 33 - "BalancingMiner"
Cohesion: 0.17
Nodes (7): PacketStream, ResourceTokenStreamV3Impl, Step, CastStep, FilterStep, ModifyStep, TerminateStep

### Community 34 - "lombok.RequiredArgsConstructor"
Cohesion: 0.11
Nodes (13): MinerLevel, LEVEL_1, LEVEL_2, LEVEL_3, ProcessorLevel, LEVEL_1, LEVEL_2, LEVEL_3 (+5 more)

### Community 38 - "StructureType"
Cohesion: 0.09
Nodes (16): StructureType, BATTERY, CLOUD_STORAGE, DATABASE, FUSION_REACTOR, HEALER, JAMMER, MINER (+8 more)

### Community 40 - ".obstacle"
Cohesion: 0.21
Nodes (3): NavigationGridTest, Visit, FoundryTest

### Community 42 - "PortObjectMapImpl"
Cohesion: 0.08
Nodes (6): ConnectionsDependent, PortObjectMap, Utils, PortObjectMapImpl, IterableMapper, Itr

### Community 43 - "GameLoopTest"
Cohesion: 0.13
Nodes (5): GameLoop, GameLoopTest, EntitySystem, LogicEntitySystem, EntitySystem

### Community 44 - ".extractId"
Cohesion: 0.15
Nodes (4): SerializationSupport, SerializationSystem, LegacyStock, REMOVED

### Community 45 - "NetworkStructData"
Cohesion: 0.10
Nodes (10): Copyable, NetworkStructData, BalancingData, BooleanData, NetworkStructDataImpl, NumberData, ResourceData, RoutingData (+2 more)

### Community 48 - "com.badlogic.gdx.graphics.Color"
Cohesion: 0.17
Nodes (6): WorldMapTile, EnemySpawner, instance, Obstacle, instance, WorldStatus

### Community 50 - "com.mixfa.freq_wars.api.enumeration.ResourceType"
Cohesion: 0.11
Nodes (4): AvgCounter, record(), ProductionTreeTable, ProductionTreeTableTest

### Community 56 - "RecoverableAction"
Cohesion: 0.21
Nodes (7): NotificationType, BAD, GOOD, INFO, RecoverableAction, RecoverableGameException, NotificationSink

### Community 57 - "com.mixfa.freq_wars.api.enumeration.StructurePrice"
Cohesion: 0.16
Nodes (5): UpdateType, MINER, NULL, PROCESSOR, STRUCTURE

### Community 58 - "extension.ts"
Cohesion: 0.14
Nodes (7): activate(), debugChannel, findFileRecursive(), getCompleteStatement(), getWebviewContent(), extensionConfig, path

### Community 60 - ".entity"
Cohesion: 0.17
Nodes (4): HealthComponent, DamageSystemTest, RadarSystemTest, SpatialIndexTest

### Community 61 - "StructureImplOptions"
Cohesion: 0.14
Nodes (3): StructureImplOptions, Catalog, Deployment

### Community 62 - "com.mixfa.freq_wars.api.model.NetworkPacket"
Cohesion: 0.15
Nodes (7): Structure, LocalStorage, Terminators, Helper, BalancingMiner, BalancingRedirector, ProcessorImpl

### Community 63 - ".onPacketReceived"
Cohesion: 0.12
Nodes (5): RadarEvent, TargetsEvent, RadarEventListener, RadarTarget, NearestTargetJammer

### Community 65 - "StructureInfo"
Cohesion: 0.23
Nodes (6): DefaultEnemyLogic, EnemyLogic, LogicContext, StructureInfo, UpdatableLogicContext, NetworkEmission

### Community 66 - "NetworkNodeGraph"
Cohesion: 0.13
Nodes (3): NetworkGraphTest, NetworkNodeGraph, Node

### Community 70 - "NoiseType"
Cohesion: 0.22
Nodes (7): NoiseType, Cellular, OpenSimplex2, OpenSimplex2S, Perlin, Value, ValueCubic

### Community 73 - "tiles.py"
Cohesion: 0.21
Nodes (6): box(), chassis(), draw_veins(), line(), plate(), start()

### Community 79 - "WorldMapTile"
Cohesion: 0.12
Nodes (4): EmptyTile, EntityContainer, EntityContainerControl, OreDeposit

### Community 81 - "Timer"
Cohesion: 0.11
Nodes (6): ErrorDisplay, NotificationDisplay, Key, Notice, NotificationColors, NotificationDisplay

### Community 82 - "EnemyType"
Cohesion: 0.29
Nodes (6): EnemyType, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, ROBOT

### Community 83 - "Processor"
Cohesion: 0.19
Nodes (3): StructureCreators, Processor, Radar

### Community 85 - "RecoveryTest.java"
Cohesion: 0.09
Nodes (7): LogicEntitySystem, DamageSystem, Separation, RadarSystem, RadarTargetImpl, WorldSpatialIndex, WeaponSystem

### Community 86 - "ProductionStats"
Cohesion: 0.06
Nodes (14): WorkloadProvider, AnimationSystem, SwordSwingComponent, Subscription, ProductionStats, ProductionPanel, Overlay, LINKS (+6 more)

### Community 87 - "NetworkLinkTest"
Cohesion: 0.13
Nodes (4): NetworkLinkTest, CloudStorageSystem, NetworkPacket, SaveFilesTest

### Community 89 - "NoiseType"
Cohesion: 0.18
Nodes (8): DomainWarpType, BasicGrid, OpenSimplex2, OpenSimplex2Reduced, RotationType3D, ImproveXYPlanes, ImproveXZPlanes, None

### Community 90 - "devDependencies"
Cohesion: 0.18
Nodes (11): eslint, ts-loader, @types/node, @types/vscode, webpack-cli, devDependencies, eslint@^10.5.0, ts-loader@^9.6.2 (+3 more)

### Community 92 - "ResourceTokenImpl"
Cohesion: 0.13
Nodes (3): TokenTable, ResourceTokenImpl, TokenSerializer

### Community 93 - "MapSystem"
Cohesion: 0.10
Nodes (6): HealthSystem, MovingSystem, PositionComponent, MapSystem, EnemySystemTest, NavigationBenchmark

### Community 94 - "RoutingTargetSelector"
Cohesion: 0.26
Nodes (3): RoutedNetworkPacket, Impl, RoutingTargetSelector

### Community 95 - "SystemsContainer"
Cohesion: 0.11
Nodes (10): Option, BigMinerDeployMenu, InstallProcessorModule, InventoryMenu, PowerMenu, RenderableMenu, SetProcessorConversionMenu, StructureCreateMenu (+2 more)

### Community 96 - "freq-wars-console/package.json"
Cohesion: 0.20
Nodes (9): activationEvents, categories, description, displayName, engines, vscode, main, name (+1 more)

### Community 97 - "scripts"
Cohesion: 0.20
Nodes (10): scripts, compile, compile-tests, lint, package, pretest, test, vscode:prepublish (+2 more)

### Community 99 - "DataType"
Cohesion: 0.20
Nodes (8): DataType, BALANCING, BOOLEAN, CONNECTIONS, NUMBER, RESOURCE, ROUTING, STRING

### Community 100 - "CellularReturnType"
Cohesion: 0.22
Nodes (8): CellularReturnType, CellValue, Distance, Distance2, Distance2Add, Distance2Div, Distance2Mul, Distance2Sub

### Community 101 - "Technology"
Cohesion: 0.17
Nodes (9): Technology, ASCENSION, AUTOMATION, ELECTRONICS, FUSION, LOGIC, QUANTUM, SOLAR (+1 more)

### Community 102 - "MovementKeys"
Cohesion: 0.11
Nodes (4): MovementKeys, Lwjgl3Launcher, MainProxy, StartupHelper

### Community 103 - "compilerOptions"
Cohesion: 0.22
Nodes (8): compilerOptions, lib, module, rootDir, sourceMap, strict, target, types

### Community 105 - "EntityFactory"
Cohesion: 0.16
Nodes (6): EntityFactory, LogComponentTest, SerializationSystemTest, CloudStorageSystem, CloudStorageSystem, ConfigureButtonTest

### Community 109 - "ProcessingModule"
Cohesion: 0.40
Nodes (4): ProcessingModule, ADVANCED_LOGIC_MODULE, BASIC_SYNTHESIS_MODULE, QUANTUM_DECRYPTOR_MODULE

### Community 111 - "FractalType"
Cohesion: 0.25
Nodes (7): FractalType, DomainWarpIndependent, DomainWarpProgressive, FBm, None, PingPong, Ridged

### Community 112 - "District"
Cohesion: 0.33
Nodes (5): District, ARCHIVE, EXCHANGE, GARRISON, VAULT

### Community 114 - "Service"
Cohesion: 0.67
Nodes (3): Service, AREA_DAMAGE, REPAIR

### Community 115 - "CellularDistanceFunction"
Cohesion: 0.33
Nodes (5): CellularDistanceFunction, Euclidean, EuclideanSq, Hybrid, Manhattan

### Community 117 - "State"
Cohesion: 0.40
Nodes (5): State, APPROACHING, ATTACKING, DEAD, SEARCHING

### Community 118 - "TransformType3D"
Cohesion: 0.40
Nodes (5): TransformType3D, DefaultOpenSimplex2, ImproveXYPlanes, ImproveXZPlanes, None

### Community 122 - "EnemySystem.java"
Cohesion: 0.17
Nodes (5): EnemyComponent, EnemyFactory, EnemySystem, PrototypingEnemyFactory, ComponentPrototypes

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
Cohesion: 0.10
Nodes (6): GameEngineWrapper, SaveRecoverMenu, GameScreen, MainGameScreen, PauseGameScreen, PlayGameScreen

### Community 143 - "MovableComponent"
Cohesion: 0.07
Nodes (17): PowerComponent, Consumer, Generator, Priority, ESSENTIAL, INDUSTRIAL, LAB, MovableComponent (+9 more)

### Community 152 - "org.junit.jupiter.api.Test"
Cohesion: 0.12
Nodes (7): GameEvents, SimulationTest, NetworkPacket, MovementKeysTest, PlayerSystemTest, RecoveryTest, ConstructionTest

### Community 157 - "Vector2i"
Cohesion: 0.18
Nodes (5): WorldMapComponent, WorldGenerator, RectanglePositionsIterable, Iterator<>, Vector2i

### Community 160 - "WebSocketLoggerImpl"
Cohesion: 0.16
Nodes (4): GameCtx, Session, Logger, WebSocketLoggerImpl

### Community 161 - "MinerComponent.java"
Cohesion: 0.23
Nodes (3): MinerComponent, DepositData, OutpostComponent

### Community 165 - "com.badlogic.gdx.graphics.OrthographicCamera"
Cohesion: 0.14
Nodes (4): CameraControl, EntityRenderingSystem, GameRenderer, RadiusRenderer

### Community 168 - "CloudStorageSystem"
Cohesion: 0.15
Nodes (5): GameConstants, GameException, GameEvent, LogComponent, CloudStorageSystem

## Knowledge Gaps
- **214 isolated node(s):** `NUMBER`, `BOOLEAN`, `RESOURCE`, `STRING`, `CONNECTIONS` (+209 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 587 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **74 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `FastNoiseLite` connect `FastNoiseLite` to `.FastFloor`, `.FastFloor`, `Vector3`, `NoiseType`, `Vector2`, `NoiseType`, `CellularReturnType`, `FractalType`, `CellularDistanceFunction`, `TransformType3D`, `Vector2i`, `CloudStorageSystem`?**
  _High betweenness centrality (0.067) - this node is a cross-community bridge._
- **What connects `NUMBER`, `BOOLEAN`, `RESOURCE` to the rest of the system?**
  _214 weakly-connected nodes found - possible missing edges._
- **Should `DefaultImplTest` be split into smaller, more focused modules?**
  _Cohesion score 0.06562150055991041 - nodes in this community are weakly interconnected._
- **Why does `StructureControl` connect `StructureControl` to `ResourceConversion`, `RoutingData.java`, `com.mixfa.freq_wars.api.network.StructureControl`, `UIRenderingSystem.java`, `.deploy`, `lombok.RequiredArgsConstructor`, `ResourceProcessingUnitImpl`, `.obstacle`, `com.mixfa.freq_wars.api.model.NetworkPacket`, `StructureControlImpl`, `StructureImplOptions`, `com.mixfa.freq_wars.api.model.NetworkPacket`, `.onPacketReceived`, `WebSocketLoggerImpl.java`, `Processor`, `RoutingTargetSelector`, `.control`, `recovered-routing/NetworkRouterImpl.java`, `.mapPackets`, `Utils`, `Jammer`, `CloudStorageSystem`?**
  _High betweenness centrality (0.065) - this node is a cross-community bridge._
- **Should `AtlasManagerSystem` be split into smaller, more focused modules?**
  _Cohesion score 0.1471861471861472 - nodes in this community are weakly interconnected._
- **Why does `StructureControlImpl` connect `StructureControlImpl` to `DefaultImplTest`, `DefaultImplTest.java`, `StructureControl`, `com.badlogic.ashley.core.Component`, `com.badlogic.ashley.core.Entity`, `NetworkEditMenu.java`, `.render`, `com.esotericsoftware.kryo.Kryo`, `com.mixfa.freq_wars.api.network.StructureControl`, `lombok.experimental.Accessors`, `com.badlogic.ashley.core.Engine`, `UIRenderingSystem.java`, `.deploy`, `lombok.RequiredArgsConstructor`, `PortObjectMapImpl`, `.extractId`, `NetworkStructData`, `com.mixfa.freq_wars.api.enumeration.ResourceType`, `com.mixfa.freq_wars.api.model.NetworkPacket`, `.onPacketReceived`, `StructureComponent`, `NetworkLinkTest`, `EntityFactory`, `NetworkModel`, `recovered-routing/NetworkRouterImpl.java`, `PortsImpl`, `.mapPackets`, `Utils`, `TransferRequest`?**
  _High betweenness centrality (0.039) - this node is a cross-community bridge._
- **Should `UIRenderingSystem` be split into smaller, more focused modules?**
  _Cohesion score 0.11553030303030302 - nodes in this community are weakly interconnected._