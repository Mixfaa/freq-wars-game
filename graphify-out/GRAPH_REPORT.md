# Graph Report - freq-wars-game  (2026-12-26)

## Corpus Check
- 309 files · ~95,292 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 54 file(s) not represented in the graph (top: (none) 15, .ttf 15, .jar 5)

## Summary
- 2942 nodes · 9830 edges · 143 communities (94 shown, 49 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 978 edges (avg confidence: 0.83)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `27f79d41`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- DefaultImplTest
- NetworkStructData.java
- UIRenderingSystem
- TickClock
- ProductionPanel
- UiUtils.java
- DataType
- ResourceConversion
- com.badlogic.ashley.core.Component
- Vector2i
- SimpleStructure
- ScriptHover
- DefaultImplTest.java
- StructureControl
- NetworkEditMenu.java
- NetworkModel
- .open
- StructureComponent
- com.esotericsoftware.kryo.Kryo
- PortsImpl
- StructureControl
- StructurePrice
- StructureDefinition
- .label
- lombok.Getter
- ResourceToken
- PortObjectMap
- ResourceType
- lombok.RequiredArgsConstructor
- StructureImplOptions.java
- DefaultImpl.java
- StructureFactory
- SpatialQuery
- SystemsContainer
- WorldSpatialIndex
- ScriptEditor
- CodeExecutionSystem.java
- Game
- Structure
- Context
- ScriptEditor.java
- ControlUnitImpl
- GameLoopTest
- BiFunctionToConsumer
- NetworkStructData
- FastNoiseLite
- GameEngineWrapper
- NavigationGrid
- webpack.config.js
- PacketStream
- HotSwapExecutionControl.java
- NetworkDataEditMenuRenderer.java
- WorkloadProviderImpl
- StructureControlImpl
- org.junit.jupiter.api.Test
- Timer
- extension.ts
- GameException
- NetworkRouterImpl
- NetworkRouterImpl
- Lwjgl3Launcher.java
- com.badlogic.gdx.graphics.OrthographicCamera
- ObjectiveWorld
- NetworkPacket
- NetworkNodeGraph
- Node
- .ratesUseOnlyCompleteSimulationSecondsAndExpireAfterAMinute
- ScriptLibrary.java
- RollingMetric
- .setup
- CodeLoadingSystem
- tiles.py
- SessionTest.java
- StructureInfo
- RoutingTargetSelector
- WorldMapTile
- NetworkStructureLevel
- RecoverableAction
- com.badlogic.ashley.core.Engine
- Processor
- PacketRoutingPredicate
- Vector3
- NetworkNodeGraphTest
- NoiseType
- Vector2
- NoiseType
- freq-wars-console/package.json
- MapSystem
- WeaponStat
- WorldMapComponent
- .obstacle
- scripts
- ScriptLibraryTest.java
- CellularReturnType
- ProcessingModule
- StartupHelper.java
- compilerOptions
- WebSocketLoggerImpl
- .headlessSessionDeliversCommittedEventsAndEvaluatesLiveObjectives
- Texture
- State
- StructureSystem.java
- District
- FractalType
- StructureControlSerializer.java
- EntityFactory
- CellularDistanceFunction
- getMethodParameters
- State
- TransformType3D
- JShellNameClassResolver
- .energySearchFindsIndividualEquipmentAndCorrectResearch
- SerializationSupport
- generator-code
- Category
- .recoveryPaysOnceAndRequiresALiveProcessor
- TextureComponent
- contributes
- overrides
- JShellObjectStore.java
- FoundryTest.java
- Service
- GameEngineWrapper
- StructureType
- com.badlogic.ashley.core.Entity

## God Nodes (most connected - your core abstractions)
1. `ResourceType` - 153 edges
2. `StructureControl` - 109 edges
3. `StructureControlImpl` - 97 edges
4. `ResourceToken` - 85 edges
5. `FastNoiseLite` - 84 edges
6. `StructureType` - 78 edges
7. `MapSystem` - 73 edges
8. `PositionComponent` - 71 edges
9. `StructureComponent` - 71 edges
10. `NetworkPacket` - 68 edges

## Surprising Connections (you probably didn't know these)
- `MyRoutingPredicate` --implements--> `PacketRoutingPredicate`  [EXTRACTED]
  Code/src/main/java/MyRoutingPredicate.java → api/src/main/java/com/mixfa/freq_wars/api/model/PacketRoutingPredicate.java
- `StructureImplOptions` --references--> `PacketRoutingPredicate`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/core/StructureImplOptions.java → api/src/main/java/com/mixfa/freq_wars/api/model/PacketRoutingPredicate.java
- `Phase` --references--> `ResourceType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/project/AscensionSystem.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ResourceType.java
- `NetworkRouterImpl` --implements--> `NetworkRouter`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/wire/NetworkRouterImpl.java → api/src/main/java/com/mixfa/freq_wars/api/network/NetworkRouter.java
- `ResourceConsumerComponent` --references--> `ResourceType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/resouceConsuming/component/ResourceConsumerComponent.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ResourceType.java

## Import Cycles
- None detected.

## Communities (143 total, 49 thin omitted)

### Community 0 - "DefaultImplTest"
Cohesion: 0.05
Nodes (23): Technology, ASCENSION, AUTOMATION, ELECTRONICS, FUSION, LOGIC, QUANTUM, SOLAR (+15 more)

### Community 1 - "NetworkStructData.java"
Cohesion: 0.38
Nodes (3): GameCtx, Modificators, Helper

### Community 2 - "UIRenderingSystem"
Cohesion: 0.07
Nodes (6): CameraControl, OpeningGuide, ProductionPanel, TacticalMap, UIRenderingSystem, PauseState

### Community 3 - "TickClock"
Cohesion: 0.16
Nodes (5): TickClock, MinerComponent, RadarSystem, RadarTargetImpl, ResourceConsumerComponent

### Community 4 - "ProductionPanel"
Cohesion: 0.25
Nodes (6): Overlay, LINKS, LOGISTICS, OFF, POWER, WORKLOAD

### Community 5 - "UiUtils.java"
Cohesion: 0.11
Nodes (4): ResourceIcons, StructureIcons, UiUtils, NotificationColors

### Community 6 - "DataType"
Cohesion: 0.13
Nodes (9): DataType, BALANCING, BOOLEAN, CONNECTIONS, NUMBER, RESOURCE, ROUTING, STRING (+1 more)

### Community 7 - "ResourceConversion"
Cohesion: 0.08
Nodes (23): ResourceConversion, ANALYZE_METADATA, ASSEMBLE_BOARDS, BUILD_CAPACITOR, COMPILE_SCRIPT, DECOMPILE_EXECUTABLE, DECRYPT_IDENTITY, DRAW_WIRE (+15 more)

### Community 8 - "com.badlogic.ashley.core.Component"
Cohesion: 0.06
Nodes (25): EnemyType, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, ROBOT, DamageScaleFunction, LinearDamageScaleFunction (+17 more)

### Community 9 - "Vector2i"
Cohesion: 0.13
Nodes (5): IterableMapper, Itr, RectanglePositionsIterable, Iterator<>, Vector2i

### Community 10 - "SimpleStructure"
Cohesion: 0.13
Nodes (6): SimpleStructure, GameImpl, StructureImplOptions, Catalog, Deployment, Option

### Community 11 - "ScriptHover"
Cohesion: 0.25
Nodes (6): ElementDocumentation, ScriptHover, CallSite, Result, SignatureResult, Target

### Community 12 - "DefaultImplTest.java"
Cohesion: 0.10
Nodes (5): HealthComponent, JammerComponent, PositionComponent, OutpostComponent, Utils

### Community 13 - "StructureControl"
Cohesion: 0.10
Nodes (6): ContextImpl, PacketReceivedResult, PROCESSED, SKIPPED, StructureControl, AllEnabled

### Community 16 - ".open"
Cohesion: 0.20
Nodes (3): ContextMenu, Option, FontTest

### Community 17 - "StructureComponent"
Cohesion: 0.11
Nodes (6): GameConstants, Flags, PositionType, DYNAMIC, STATIC, StructureComponent

### Community 18 - "com.esotericsoftware.kryo.Kryo"
Cohesion: 0.18
Nodes (6): EnumSerializer, EnumSerializer, EnumSerializer, StructureComponentSerializer, TokenSerializer, com.esotericsoftware.kryo.serializers.DefaultSerializers.EnumSerializer

### Community 19 - "PortsImpl"
Cohesion: 0.13
Nodes (4): Ports, findNext(), RoutingData(), PortsImpl

### Community 20 - "StructureControl"
Cohesion: 0.12
Nodes (11): DefaultImpl, CloudStorageRouter, EqualSplitRouter, OnDemandRouter, RadarBroadcaster, ResourceRouter, RoundRobinRouter, ShareRouter (+3 more)

### Community 21 - "StructurePrice"
Cohesion: 0.08
Nodes (21): StructurePrice, BATTERY, FUSION_REACTOR, HEALER, INSTALL_MODULE, JAMMER, MINER, MINER_UPGRADE (+13 more)

### Community 22 - "StructureDefinition"
Cohesion: 0.07
Nodes (20): PROCESSOR, PROCESSOR, StructureDefinition, Assembler, BATTERY, BIG, CORE, CPU (+12 more)

### Community 23 - ".label"
Cohesion: 0.25
Nodes (3): ProductionTreeTable, ProductionTreeTableTest, CloudStorageSystem

### Community 25 - "ResourceToken"
Cohesion: 0.12
Nodes (5): Bufferer, TakeAll, Consumable, ResourceToken, Combiner

### Community 26 - "PortObjectMap"
Cohesion: 0.13
Nodes (3): ConnectionsDependent, PortObjectMap, PortObjectMapImpl

### Community 27 - "ResourceType"
Cohesion: 0.07
Nodes (23): ResourceType, CAPACITOR, CIRCUIT_BOARD, COIL, COMPILED_SCRIPT, CRYPTO_HASH, DECRYPTED_MINDS, EXECUTABLE_CODE (+15 more)

### Community 29 - "lombok.RequiredArgsConstructor"
Cohesion: 0.12
Nodes (9): MinerLevel, LEVEL_1, LEVEL_2, LEVEL_3, ProcessorLevel, LEVEL_1, LEVEL_2, LEVEL_3 (+1 more)

### Community 30 - "StructureImplOptions.java"
Cohesion: 0.20
Nodes (3): StructureCreators, Jammer, Radar

### Community 31 - "DefaultImpl.java"
Cohesion: 0.09
Nodes (6): RadarEvent, TargetsEvent, RadarEventListener, RadarTarget, NearestTargetJammer, ByStructureType

### Community 32 - "StructureFactory"
Cohesion: 0.14
Nodes (3): StructureFactory, NameComponent, NameGenerator

### Community 33 - "SpatialQuery"
Cohesion: 0.12
Nodes (4): SpatialIndex, SpatialQuery, SpatialBenchmark, SpatialIndexTest

### Community 34 - "SystemsContainer"
Cohesion: 0.13
Nodes (10): BigMinerDeployMenu, InstallProcessorModule, InventoryMenu, PowerMenu, RenderableMenu, SetProcessorConversionMenu, StructureCreateMenu, TechnologyMenu (+2 more)

### Community 35 - "WorldSpatialIndex"
Cohesion: 0.12
Nodes (5): LogicIteratingSystem, DamageSystem, MovingSystem, Separation, WorldSpatialIndex

### Community 36 - "ScriptEditor"
Cohesion: 0.18
Nodes (3): ScriptEditor, CompletionMenu, SuggestionResponse

### Community 38 - "Game"
Cohesion: 0.13
Nodes (4): Game, Object, NetworkRouter, UpgradeStructureMenu

### Community 39 - "Structure"
Cohesion: 0.15
Nodes (10): Behavior, Structure, LocalStorage, PacketHandler, BalancingMiner, BalancingRedirector, ProcessorImpl, ElectricalEquipment (+2 more)

### Community 40 - "Context"
Cohesion: 0.19
Nodes (9): Context, ResourceTokenStream, Builder, BuilderImpl, ResourceTokenStreamImpl, Step, FilterStep, ModifyStep (+1 more)

### Community 41 - "ScriptEditor.java"
Cohesion: 0.11
Nodes (4): AvgCounter, NetworkEditManipulationMenu, ConfigureButton, ConfigureButtonTest

### Community 42 - "ControlUnitImpl"
Cohesion: 0.12
Nodes (6): ControlUnit, JammerControlUnit, ResourceProcessingUnit, RadarControlUnit, ResourceProcessorComponent, ResourceProcessingUnitImpl

### Community 43 - "GameLoopTest"
Cohesion: 0.16
Nodes (5): GameLoop, GameLoopTest, EntitySystem, LogicEntitySystem, EntitySystem

### Community 44 - "BiFunctionToConsumer"
Cohesion: 0.15
Nodes (9): BiFunctionToConsumer, Conditional, Builder, Terminators, BalancingSender, CircleSender, FirstPortSender, PutToStorage (+1 more)

### Community 45 - "NetworkStructData"
Cohesion: 0.09
Nodes (9): Copyable, NetworkStructData, BalancingData, BooleanData, NetworkStructDataImpl, NumberData, RoutingData, StringData (+1 more)

### Community 48 - "GameEngineWrapper"
Cohesion: 0.10
Nodes (4): GameEngineWrapper, MainGameScreen, PauseGameScreen, PlayGameScreen

### Community 50 - "webpack.config.js"
Cohesion: 0.22
Nodes (6): webpack, webpack@^5.107.2, buildNumber, extensionConfig, path, webpack

### Community 51 - "PacketStream"
Cohesion: 0.17
Nodes (7): PacketStream, ResourceTokenStreamV3Impl, Step, CastStep, FilterStep, ModifyStep, TerminateStep

### Community 52 - "HotSwapExecutionControl.java"
Cohesion: 0.08
Nodes (4): HotSwapExecutionControl, Provider, SaveFiles, CodeExecutionSystemTest

### Community 53 - "NetworkDataEditMenuRenderer.java"
Cohesion: 0.16
Nodes (6): SerializationSystem, LegacyStock, REMOVED, SaveRecoverMenu, CopypasteBuffer, NetworkDataEditMenuRenderer

### Community 54 - "WorkloadProviderImpl"
Cohesion: 0.13
Nodes (3): WorkloadProvider, WorkloadProviderImpl, NetworkEmission

### Community 55 - "StructureControlImpl"
Cohesion: 0.10
Nodes (3): PacketHandlerWrapper, StructureControlImpl, PacketDispatcher

### Community 56 - "org.junit.jupiter.api.Test"
Cohesion: 0.16
Nodes (5): NetworkGraphTest, MovementKeysTest, SaveFilesTest, ScriptHoverTest, TransferPopupTest

### Community 58 - "extension.ts"
Cohesion: 0.15
Nodes (12): activate(), classNameDefaults, classTemplateLabels, classTemplates, debugChannel, findFileRecursive(), gameApiCompletions, gameApiTypes (+4 more)

### Community 59 - "GameException"
Cohesion: 0.12
Nodes (5): GameException, TokenTable, ResourceTokenImpl, SessionTest, LegacyToken

### Community 62 - "Lwjgl3Launcher.java"
Cohesion: 0.16
Nodes (3): Lwjgl3Launcher, MainProxy, StartupHelper

### Community 63 - "com.badlogic.gdx.graphics.OrthographicCamera"
Cohesion: 0.12
Nodes (5): AtlasManagerSystem, EntityRenderingSystem, GameRenderer, MapRenderer, RadiusRenderer

### Community 64 - "ObjectiveWorld"
Cohesion: 0.22
Nodes (11): Objective, Build, Deposit, Destination, Focus, Progress, Recipes, Status (+3 more)

### Community 65 - "NetworkPacket"
Cohesion: 0.11
Nodes (8): RoutingType, DO_NOT_ROUTE, ROUTE, SKIP, NetworkPacket, RoutingSettings, MyRoutingPredicate, TransferRequest

### Community 66 - "NetworkNodeGraph"
Cohesion: 0.13
Nodes (3): NetworkGraphTest, NetworkNodeGraph, Node

### Community 71 - ".setup"
Cohesion: 0.14
Nodes (3): NetworkLinkTest, CloudStorageSystem, NetworkPacket

### Community 73 - "tiles.py"
Cohesion: 0.21
Nodes (6): box(), chassis(), draw_veins(), line(), plate(), start()

### Community 74 - "SessionTest.java"
Cohesion: 0.20
Nodes (3): Routed, RoutedResourceToken, Splitter

### Community 75 - "StructureInfo"
Cohesion: 0.33
Nodes (5): DefaultEnemyLogic, EnemyLogic, LogicContext, StructureInfo, UpdatableLogicContext

### Community 76 - "RoutingTargetSelector"
Cohesion: 0.11
Nodes (8): RoutedNetworkPacket, Impl, RoutingTargetSelector, AnyTarget, CloudStorage, Enabled, FromList, Healthy

### Community 79 - "WorldMapTile"
Cohesion: 0.08
Nodes (11): DepositData, WorldMapTile, EmptyTile, EnemySpawner, instance, EntityContainer, EntityContainerControl, Obstacle (+3 more)

### Community 80 - "NetworkStructureLevel"
Cohesion: 0.29
Nodes (5): NetworkStructureLevel, LEVEL_1, LEVEL_2, LEVEL_3, LEVEL_4

### Community 81 - "RecoverableAction"
Cohesion: 0.11
Nodes (12): NotificationType, BAD, GOOD, INFO, RecoverableAction, RecoverableGameException, NotificationSink, ErrorDisplay (+4 more)

### Community 82 - "com.badlogic.ashley.core.Engine"
Cohesion: 0.10
Nodes (4): AnimationSystem, SwordSwingComponent, QolSystem, LogicContextSystem

### Community 84 - "PacketRoutingPredicate"
Cohesion: 0.26
Nodes (4): PacketRoutingPredicate, AllPackets, ByType, NonResourcePackets

### Community 87 - "NoiseType"
Cohesion: 0.22
Nodes (7): NoiseType, Cellular, OpenSimplex2, OpenSimplex2S, Perlin, Value, ValueCubic

### Community 89 - "NoiseType"
Cohesion: 0.18
Nodes (8): DomainWarpType, BasicGrid, OpenSimplex2, OpenSimplex2Reduced, RotationType3D, ImproveXYPlanes, ImproveXZPlanes, None

### Community 90 - "freq-wars-console/package.json"
Cohesion: 0.08
Nodes (30): eslint, ts-loader, @types/mocha, @types/node, @types/vscode, typescript, typescript-eslint, @vscode/test-cli (+22 more)

### Community 92 - "MapSystem"
Cohesion: 0.09
Nodes (17): LogicEntitySystem, InitializableSystem, Simulation, GameEvents, Subscription, PowerSystem, ProductionStats, ResearchSystem (+9 more)

### Community 94 - "WorldMapComponent"
Cohesion: 0.19
Nodes (3): WorldMapComponent, WorldGenerator, MovingSystemTest

### Community 97 - "scripts"
Cohesion: 0.20
Nodes (10): scripts, compile, compile-tests, lint, package, pretest, test, vscode:prepublish (+2 more)

### Community 100 - "CellularReturnType"
Cohesion: 0.22
Nodes (8): CellularReturnType, CellValue, Distance, Distance2, Distance2Add, Distance2Div, Distance2Mul, Distance2Sub

### Community 101 - "ProcessingModule"
Cohesion: 0.19
Nodes (4): ProcessingModule, ADVANCED_LOGIC_MODULE, BASIC_SYNTHESIS_MODULE, QUANTUM_DECRYPTOR_MODULE

### Community 103 - "compilerOptions"
Cohesion: 0.22
Nodes (8): compilerOptions, lib, module, rootDir, sourceMap, strict, target, types

### Community 104 - "WebSocketLoggerImpl"
Cohesion: 0.08
Nodes (5): Session, Logger, Logger, WebSocketLoggerImpl, WsLogConsumer

### Community 105 - ".headlessSessionDeliversCommittedEventsAndEvaluatesLiveObjectives"
Cohesion: 0.25
Nodes (6): Consumer, Priority, ESSENTIAL, INDUSTRIAL, LAB, SimulationTest

### Community 106 - "Texture"
Cohesion: 0.25
Nodes (8): Texture, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, PLAYER, ROBOT, SWORD

### Community 107 - "State"
Cohesion: 0.29
Nodes (7): State, ARRIVED, IDLE, MOVING, STUCK, UNREACHABLE, WAITING_FOR_ROUTE

### Community 110 - "District"
Cohesion: 0.25
Nodes (5): District, ARCHIVE, EXCHANGE, GARRISON, VAULT

### Community 111 - "FractalType"
Cohesion: 0.25
Nodes (7): FractalType, DomainWarpIndependent, DomainWarpProgressive, FBm, None, PingPong, Ridged

### Community 112 - "StructureControlSerializer.java"
Cohesion: 0.26
Nodes (3): EntitySerializer, ResourceConsumerCompSerializer, StructureControlSerializer

### Community 113 - "EntityFactory"
Cohesion: 0.07
Nodes (11): EntityFactory, CloudStorageComponent, LogComponentTest, DamageSystemTest, EnemySystemTest, NavigationBenchmark, InventoryTransferTest, PlayerSystemTest (+3 more)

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

### Community 125 - "Category"
Cohesion: 0.33
Nodes (6): Category, BASE, DEFENSE, ENERGY, NETWORK, PRODUCTION

### Community 128 - "contributes"
Cohesion: 0.40
Nodes (5): contributes, commands, keybindings, menus, webview/title

### Community 129 - "overrides"
Cohesion: 0.67
Nodes (3): overrides, diff, serialize-javascript

### Community 133 - "Service"
Cohesion: 0.67
Nodes (3): Service, AREA_DAMAGE, REPAIR

### Community 142 - "GameEngineWrapper"
Cohesion: 0.07
Nodes (4): EntryPoint, MovementKeys, CyberTheme, GameScreen

### Community 143 - "StructureType"
Cohesion: 0.10
Nodes (14): StructureType, BATTERY, CLOUD_STORAGE, DATABASE, FUSION_REACTOR, HEALER, JAMMER, MINER (+6 more)

### Community 151 - "com.badlogic.ashley.core.Entity"
Cohesion: 0.06
Nodes (9): ControlUnitComponent, ControlUnitImpl, JammerDamagePredicate, JammerControlUnitImpl, HealthSystem, BatteryComponent, Grid, RadarComponent (+1 more)

## Knowledge Gaps
- **208 isolated node(s):** `ROUTE`, `DO_NOT_ROUTE`, `SKIP`, `REPAIR`, `AREA_DAMAGE` (+203 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 584 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **49 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ResourceType` connect `ResourceType` to `DefaultImplTest`, `NetworkStructData.java`, `UIRenderingSystem`, `TickClock`, `UiUtils.java`, `DataType`, `ResourceConversion`, `com.badlogic.ashley.core.Component`, `DefaultImplTest.java`, `.open`, `StructureComponent`, `com.esotericsoftware.kryo.Kryo`, `StructureControl`, `StructurePrice`, `StructureDefinition`, `.label`, `ResourceToken`, `ControlUnitImpl`, `NetworkStructData`, `NetworkDataEditMenuRenderer.java`, `StructureControlImpl`, `GameException`, `com.badlogic.gdx.graphics.OrthographicCamera`, `ObjectiveWorld`, `.ratesUseOnlyCompleteSimulationSecondsAndExpireAfterAMinute`, `.setup`, `SessionTest.java`, `WorldMapTile`, `NetworkStructureLevel`, `MapSystem`, `.setNextWindowPosCenter`, `.putResourcesTo`, `StructureSystem.java`, `recovered-routing/NetworkRouterImpl.java`, `District`, `StructureControlSerializer.java`, `com.badlogic.ashley.core.Entity`?**
  _High betweenness centrality (0.091) - this node is a cross-community bridge._
- **What connects `ROUTE`, `DO_NOT_ROUTE`, `SKIP` to the rest of the system?**
  _208 weakly-connected nodes found - possible missing edges._
- **Should `DefaultImplTest` be split into smaller, more focused modules?**
  _Cohesion score 0.05494949494949495 - nodes in this community are weakly interconnected._
- **Why does `FastNoiseLite` connect `FastNoiseLite` to `StructureComponent`, `.FastFloor`, `.FastFloor`, `Vector3`, `NoiseType`, `Vector2`, `NoiseType`, `WorldMapComponent`, `CellularReturnType`, `FractalType`, `CellularDistanceFunction`, `TransformType3D`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **Should `UIRenderingSystem` be split into smaller, more focused modules?**
  _Cohesion score 0.07272727272727272 - nodes in this community are weakly interconnected._
- **Why does `StructureControl` connect `StructureControl` to `NetworkStructData.java`, `SimpleStructure`, `DefaultImplTest.java`, `StructureComponent`, `PortsImpl`, `StructureControl`, `ResourceToken`, `StructureImplOptions.java`, `DefaultImpl.java`, `StructureFactory`, `Game`, `Structure`, `ControlUnitImpl`, `BiFunctionToConsumer`, `StructureControlImpl`, `NetworkPacket`, `SessionTest.java`, `RoutingTargetSelector`, `NetworkStructureLevel`, `Processor`, `PacketRoutingPredicate`, `com.mixfa.freq_wars.api.model.NetworkPacket`, `StructureSystem.java`, `recovered-routing/NetworkRouterImpl.java`, `StructureType`?**
  _High betweenness centrality (0.052) - this node is a cross-community bridge._
- **Should `UiUtils.java` be split into smaller, more focused modules?**
  _Cohesion score 0.11139455782312925 - nodes in this community are weakly interconnected._