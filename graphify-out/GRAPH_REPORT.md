# Graph Report - freq-wars-game  (2026-12-26)

## Corpus Check
- 312 files · ~95,775 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 54 file(s) not represented in the graph (top: (none) 15, .ttf 15, .jar 5)

## Summary
- 3019 nodes · 9867 edges · 145 communities (83 shown, 62 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 987 edges (avg confidence: 0.83)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `e1b79df6`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- DefaultImplTest
- Structure
- .render
- imgui
- AscensionSystem
- StructureType
- Processor
- ResourceConversion
- EnemyType
- org.jetbrains.annotations.NotNull
- StructureImplOptions
- ScriptHover
- PositionComponent
- NetworkPacket
- NetworkEditMenu.java
- GameException
- .open
- DefaultImplTest.java
- com.esotericsoftware.kryo.Kryo
- PortsImpl
- com.mixfa.freq_wars.api.network.StructureControl
- StructurePrice
- StructureDefinition
- .label
- lombok.Getter
- ResourceToken
- PortObjectMap
- ResourceType
- ScriptEditor.java
- lombok.RequiredArgsConstructor
- Game
- RadarEventListener
- StructureFactory
- SpatialQuery
- GameImpl
- com.badlogic.ashley.core.Engine
- ScriptEditor
- CodeExecutionSystem.java
- com.badlogic.gdx.math.Vector3
- Context
- ScriptEditor.java
- ControlUnit
- GameLoopTest
- UIRenderingSystem
- NetworkStructData
- FastNoiseLite
- GameEngineWrapper
- NavigationGrid
- webpack.config.js
- PacketStream
- HotSwapExecutionControl.java
- SaveRecoverMenu
- ProductionStats
- StructureControlImpl
- .keywords
- Timer
- extension.ts
- SessionTest.java
- RoutedNetworkPacket
- NetworkModel
- Lwjgl3Launcher.java
- com.badlogic.gdx.graphics.OrthographicCamera
- ObjectiveWorld
- DefaultImpl.java
- NetworkNodeGraph
- Node
- PowerSystem
- ResourceProcessorComponent
- .setup
- CodeLoadingSystem
- tiles.py
- .release
- RoutingTargetSelector
- .createSystems
- WorldMapTile
- StructureUpdateSystem
- RecoverableAction
- RenderableMenu
- Technology
- Vector3
- org.junit.jupiter.api.Test
- NoiseType
- Vector2
- NoiseType
- freq-wars-console/package.json
- Logger
- District
- WeaponStat
- MovingSystemTest
- .setNextWindowPosCenter
- scripts
- InventoryMenu
- Utils
- CellularReturnType
- ScriptLibrary
- StartupHelper.java
- compilerOptions
- WebSocketLoggerImpl
- .headlessSessionDeliversCommittedEventsAndEvaluatesLiveObjectives
- AtlasManagerSystem
- State
- StructureSystem
- .initializeCore
- FractalType
- TransferRequest
- HealthComponent
- CellularDistanceFunction
- getMethodParameters
- State
- TransformType3D
- JShellNameClassResolver
- .canLoadCoreStockFromBeforeResourcesWereRetired
- .extractId
- generator-code
- Category
- UpdateType
- TacticalMap
- contributes
- overrides
- JShellObjectStore.java
- MovementKeys
- ContextMenuTest.java
- StartupHelper
- .balancingNotificationRepairsOnlyOnceAndKeepsToken
- .setId
- GameEngineWrapper
- com.badlogic.ashley.core.Entity

## God Nodes (most connected - your core abstractions)
1. `ResourceType` - 146 edges
2. `StructureControlImpl` - 94 edges
3. `StructureControl` - 90 edges
4. `FastNoiseLite` - 84 edges
5. `ResourceToken` - 81 edges
6. `NetworkPacket` - 71 edges
7. `PositionComponent` - 70 edges
8. `MapSystem` - 68 edges
9. `StructureComponent` - 66 edges
10. `StructureType` - 64 edges

## Surprising Connections (you probably didn't know these)
- `StructureImplOptions` --references--> `PacketRoutingPredicate`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/core/StructureImplOptions.java → api/src/main/java/com/mixfa/freq_wars/api/model/PacketRoutingPredicate.java
- `NetworkDataEditMenuRenderer` --references--> `DataType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/ui/NetworkDataEditMenuRenderer.java → api/src/main/java/com/mixfa/freq_wars/api/nsdata/NetworkStructData.java
- `NetworkEditManipulationMenu` --references--> `ProcessingModule`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/ui/NetworkEditManipulationMenu.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ProcessingModule.java
- `NetworkEditManipulationMenu` --references--> `ResourceConversion`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/ui/NetworkEditManipulationMenu.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ResourceConversion.java
- `Phase` --references--> `ResourceType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/project/AscensionSystem.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ResourceType.java

## Import Cycles
- None detected.

## Communities (145 total, 62 thin omitted)

### Community 0 - "DefaultImplTest"
Cohesion: 0.22
Nodes (3): MiningSystem, DefaultImplTest, Structure

### Community 1 - "Structure"
Cohesion: 0.18
Nodes (11): GameCtx, Structure, Service, AREA_DAMAGE, REPAIR, Modificators, Terminators, PacketHandler (+3 more)

### Community 2 - ".render"
Cohesion: 0.12
Nodes (8): ProductionPanel, Overlay, LINKS, LOGISTICS, OFF, POWER, WORKLOAD, PauseState

### Community 3 - "imgui"
Cohesion: 0.22
Nodes (3): BigMinerDeployMenu, UiUtils, NotificationColors

### Community 4 - "AscensionSystem"
Cohesion: 0.17
Nodes (10): AscensionSystem, Phase, COMPLETE, DEFENSE, FRAME, MINDS, NETWORK, QUANTUM (+2 more)

### Community 5 - "StructureType"
Cohesion: 0.10
Nodes (16): StructureType, BATTERY, CLOUD_STORAGE, DATABASE, FUSION_REACTOR, HEALER, JAMMER, MINER (+8 more)

### Community 6 - "Processor"
Cohesion: 0.20
Nodes (3): Processor, CoordsFunctions, CoordsFunction

### Community 7 - "ResourceConversion"
Cohesion: 0.08
Nodes (23): ResourceConversion, ANALYZE_METADATA, ASSEMBLE_BOARDS, BUILD_CAPACITOR, COMPILE_SCRIPT, DECOMPILE_EXECUTABLE, DECRYPT_IDENTITY, DRAW_WIRE (+15 more)

### Community 8 - "EnemyType"
Cohesion: 0.08
Nodes (13): EnemyType, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, ROBOT, LinearDamageScaleFunction, DefaultEnemyLogic (+5 more)

### Community 10 - "StructureImplOptions"
Cohesion: 0.12
Nodes (6): ByStructureType, StructureImplOptions, Catalog, Deployment, Option, StructureCreateMenu

### Community 11 - "ScriptHover"
Cohesion: 0.14
Nodes (7): ElementDocumentation, ScriptHover, CallSite, Result, SignatureResult, Target, ScriptHoverTest

### Community 12 - "PositionComponent"
Cohesion: 0.10
Nodes (17): GameConstants, DamageScaleFunction, EntityDamagePredicate, DamageComponent, EnemyComponent, ComponentPrototypes, HealingComponent, BatteryComponent (+9 more)

### Community 13 - "NetworkPacket"
Cohesion: 0.09
Nodes (8): ContextImpl, NetworkPacket, PacketReceivedResult, PROCESSED, SKIPPED, StructureControl, AllEnabled, RoutingSettings

### Community 17 - "DefaultImplTest.java"
Cohesion: 0.07
Nodes (5): RadarEvent, TargetsEvent, ResourceConsumerComponent, StructureComponent, PacketDispatcher

### Community 18 - "com.esotericsoftware.kryo.Kryo"
Cohesion: 0.16
Nodes (9): TextureComponent, EnumSerializer, EnumSerializer, EnumSerializer, EntitySerializer, ResourceConsumerCompSerializer, StructureComponentSerializer, StructureControlSerializer (+1 more)

### Community 19 - "PortsImpl"
Cohesion: 0.12
Nodes (3): Ports, findNext(), RoutingData()

### Community 20 - "com.mixfa.freq_wars.api.network.StructureControl"
Cohesion: 0.09
Nodes (11): DefaultImpl, CloudStorageRouter, EqualSplitRouter, OnDemandRouter, RadarBroadcaster, ResourceRouter, RoundRobinRouter, ShareRouter (+3 more)

### Community 21 - "StructurePrice"
Cohesion: 0.10
Nodes (16): StructurePrice, BATTERY, FUSION_REACTOR, HEALER, INSTALL_MODULE, JAMMER, MINER, MINER_UPGRADE (+8 more)

### Community 22 - "StructureDefinition"
Cohesion: 0.09
Nodes (18): PROCESSOR, PROCESSOR, StructureDefinition, Assembler, BATTERY, BIG, CORE, CPU (+10 more)

### Community 25 - "ResourceToken"
Cohesion: 0.10
Nodes (14): BiFunctionToConsumer, Context, Bufferer, Conditional, Builder, TakeAll, FilterStep, BalancingSender (+6 more)

### Community 26 - "PortObjectMap"
Cohesion: 0.19
Nodes (3): ConnectionsDependent, PortObjectMap, PortObjectMapImpl

### Community 27 - "ResourceType"
Cohesion: 0.07
Nodes (23): ResourceType, CAPACITOR, CIRCUIT_BOARD, COIL, COMPILED_SCRIPT, CRYPTO_HASH, DECRYPTED_MINDS, EXECUTABLE_CODE (+15 more)

### Community 29 - "lombok.RequiredArgsConstructor"
Cohesion: 0.09
Nodes (14): MinerLevel, LEVEL_1, LEVEL_2, LEVEL_3, ProcessorLevel, LEVEL_1, LEVEL_2, LEVEL_3 (+6 more)

### Community 30 - "Game"
Cohesion: 0.13
Nodes (6): Game, Object, StructureCreators, Jammer, Radar, UpgradeStructureMenu

### Community 32 - "StructureFactory"
Cohesion: 0.10
Nodes (6): SimpleStructure, StructureFactory, ElectricalEquipment, INSTANCE, NameComponent, NameGenerator

### Community 33 - "SpatialQuery"
Cohesion: 0.11
Nodes (5): Separation, SpatialIndex, SpatialQuery, SpatialBenchmark, SpatialIndexTest

### Community 34 - "GameImpl"
Cohesion: 0.09
Nodes (4): GameImpl, InstallProcessorModule, PowerMenu, SystemsContainer

### Community 35 - "com.badlogic.ashley.core.Engine"
Cohesion: 0.08
Nodes (8): WorkloadProviderImpl, LogicIteratingSystem, DamageSystem, MovingSystem, RadarSystem, RadarTargetImpl, ResourceProcessingSystem, WorldSpatialIndex

### Community 36 - "ScriptEditor"
Cohesion: 0.19
Nodes (3): ScriptEditor, CompletionMenu, SuggestionResponse

### Community 40 - "Context"
Cohesion: 0.24
Nodes (8): ResourceTokenStream, Builder, BuilderImpl, ResourceTokenStreamImpl, Step, FilterStep, ModifyStep, TerminalStep

### Community 41 - "ScriptEditor.java"
Cohesion: 0.13
Nodes (4): AvgCounter, NetworkEditManipulationMenu, ConfigureButton, ConfigureButtonTest

### Community 42 - "ControlUnit"
Cohesion: 0.11
Nodes (5): ControlUnit, JammerControlUnit, ResourceProcessingUnit, RadarControlUnit, RadarTarget

### Community 43 - "GameLoopTest"
Cohesion: 0.16
Nodes (5): GameLoop, GameLoopTest, EntitySystem, LogicEntitySystem, EntitySystem

### Community 45 - "NetworkStructData"
Cohesion: 0.08
Nodes (17): NetworkStructData, BalancingData, BooleanData, DataType, BALANCING, BOOLEAN, CONNECTIONS, NUMBER (+9 more)

### Community 48 - "GameEngineWrapper"
Cohesion: 0.09
Nodes (4): GameEngineWrapper, GameScreen, PauseGameScreen, PlayGameScreen

### Community 49 - "NavigationGrid"
Cohesion: 0.07
Nodes (9): LogicContext, StructureInfo, UpdatableLogicContext, NavigationGrid, Field, WorldMapComponent, WorldGenerator, Iterator<> (+1 more)

### Community 50 - "webpack.config.js"
Cohesion: 0.22
Nodes (6): webpack, webpack@^5.107.2, buildNumber, extensionConfig, path, webpack

### Community 51 - "PacketStream"
Cohesion: 0.19
Nodes (8): PacketStream, ResourceTokenStreamV3Impl, Step, CastStep, ModifyStep, TerminateStep, BalancingMiner, BalancingRedirector

### Community 54 - "ProductionStats"
Cohesion: 0.05
Nodes (9): WorkloadProvider, AnimationSystem, SwordSwingComponent, Subscription, ProductionStats, RollingMetric, RollingMetricTest, ProductionPanelTest (+1 more)

### Community 57 - "Timer"
Cohesion: 0.13
Nodes (4): RecoverableGameException, SimpleDuration, Timer, ErrorDisplay

### Community 58 - "extension.ts"
Cohesion: 0.15
Nodes (12): activate(), classNameDefaults, classTemplateLabels, classTemplates, debugChannel, findFileRecursive(), gameApiCompletions, gameApiTypes (+4 more)

### Community 59 - "SessionTest.java"
Cohesion: 0.08
Nodes (7): Routed, RoutedResourceToken, TokenTable, ResourceTokenImpl, TokenSerializer, SessionTest, LegacyToken

### Community 60 - "RoutedNetworkPacket"
Cohesion: 0.11
Nodes (4): RoutedNetworkPacket, Impl, NetworkRouter, NetworkRouterImpl

### Community 63 - "com.badlogic.gdx.graphics.OrthographicCamera"
Cohesion: 0.14
Nodes (3): EntityRenderingSystem, GameRenderer, RadiusRenderer

### Community 64 - "ObjectiveWorld"
Cohesion: 0.19
Nodes (11): Objective, Build, Deposit, Destination, Focus, Progress, Recipes, Status (+3 more)

### Community 65 - "DefaultImpl.java"
Cohesion: 0.06
Nodes (13): RoutingType, DO_NOT_ROUTE, ROUTE, SKIP, LocalStorage, PacketRoutingPredicate, AllPackets, ByResource (+5 more)

### Community 66 - "NetworkNodeGraph"
Cohesion: 0.13
Nodes (3): NetworkGraphTest, NetworkNodeGraph, Node

### Community 70 - "ResourceProcessorComponent"
Cohesion: 0.24
Nodes (6): ProcessingModule, ADVANCED_LOGIC_MODULE, BASIC_SYNTHESIS_MODULE, QUANTUM_DECRYPTOR_MODULE, ResourceProcessorComponent, ResourceProcessingUnitImpl

### Community 71 - ".setup"
Cohesion: 0.19
Nodes (3): NetworkLinkTest, CloudStorageSystem, NetworkPacket

### Community 73 - "tiles.py"
Cohesion: 0.21
Nodes (6): box(), chassis(), draw_veins(), line(), plate(), start()

### Community 76 - "RoutingTargetSelector"
Cohesion: 0.10
Nodes (6): RoutingTargetSelector, AnyTarget, CloudStorage, Enabled, FromList, Healthy

### Community 77 - ".createSystems"
Cohesion: 0.10
Nodes (5): UIServicesContainer, LazyImpl, SettingsWindow, Impl, SettingsWindowManager

### Community 79 - "WorldMapTile"
Cohesion: 0.08
Nodes (8): EmptyTile, EnemySpawner, instance, EntityContainer, EntityContainerControl, Obstacle, instance, OreDeposit

### Community 81 - "RecoverableAction"
Cohesion: 0.11
Nodes (12): NotificationType, BAD, GOOD, INFO, Copyable, RecoverableAction, NotificationSink, CopypasteBuffer (+4 more)

### Community 83 - "Technology"
Cohesion: 0.13
Nodes (12): Technology, ASCENSION, AUTOMATION, ELECTRONICS, FUSION, LOGIC, QUANTUM, SOLAR (+4 more)

### Community 86 - "org.junit.jupiter.api.Test"
Cohesion: 0.15
Nodes (5): CodeExecutionSystemTest, NetworkGraphTest, NetworkNodeGraphTest, MovementKeysTest, ScriptLibraryTest

### Community 87 - "NoiseType"
Cohesion: 0.22
Nodes (7): NoiseType, Cellular, OpenSimplex2, OpenSimplex2S, Perlin, Value, ValueCubic

### Community 89 - "NoiseType"
Cohesion: 0.18
Nodes (8): DomainWarpType, BasicGrid, OpenSimplex2, OpenSimplex2Reduced, RotationType3D, ImproveXYPlanes, ImproveXZPlanes, None

### Community 90 - "freq-wars-console/package.json"
Cohesion: 0.08
Nodes (30): eslint, ts-loader, @types/mocha, @types/node, @types/vscode, typescript, typescript-eslint, @vscode/test-cli (+22 more)

### Community 91 - "Logger"
Cohesion: 0.27
Nodes (3): Session, Logger, Logger

### Community 92 - "District"
Cohesion: 0.25
Nodes (5): District, ARCHIVE, EXCHANGE, GARRISON, VAULT

### Community 94 - "MovingSystemTest"
Cohesion: 0.16
Nodes (4): MovingSystemTest, NavigationGridTest, Visit, FoundryTest

### Community 97 - "scripts"
Cohesion: 0.20
Nodes (10): scripts, compile, compile-tests, lint, package, pretest, test, vscode:prepublish (+2 more)

### Community 98 - "InventoryMenu"
Cohesion: 0.20
Nodes (3): InventoryMenu, TransferPopup, TransferPopupTest

### Community 100 - "CellularReturnType"
Cohesion: 0.22
Nodes (8): CellularReturnType, CellValue, Distance, Distance2, Distance2Add, Distance2Div, Distance2Mul, Distance2Sub

### Community 103 - "compilerOptions"
Cohesion: 0.22
Nodes (8): compilerOptions, lib, module, rootDir, sourceMap, strict, target, types

### Community 105 - ".headlessSessionDeliversCommittedEventsAndEvaluatesLiveObjectives"
Cohesion: 0.20
Nodes (7): Consumer, Priority, ESSENTIAL, INDUSTRIAL, LAB, SimulationTest, NetworkPacket

### Community 106 - "AtlasManagerSystem"
Cohesion: 0.16
Nodes (10): AtlasManagerSystem, Texture, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, PLAYER, ROBOT (+2 more)

### Community 107 - "State"
Cohesion: 0.29
Nodes (7): State, ARRIVED, IDLE, MOVING, STUCK, UNREACHABLE, WAITING_FOR_ROUTE

### Community 108 - "StructureSystem"
Cohesion: 0.08
Nodes (18): EntityFactory, LogicEntitySystem, InitializableSystem, Simulation, GameEvent, GameEvents, LogComponent, CloudStorageSystem (+10 more)

### Community 111 - "FractalType"
Cohesion: 0.25
Nodes (7): FractalType, DomainWarpIndependent, DomainWarpProgressive, FBm, None, PingPong, Ridged

### Community 113 - "HealthComponent"
Cohesion: 0.09
Nodes (8): HealthComponent, PositionType, DYNAMIC, STATIC, DamageSystemTest, EnemySystemTest, NavigationBenchmark, RadarSystemTest

### Community 115 - "CellularDistanceFunction"
Cohesion: 0.33
Nodes (5): CellularDistanceFunction, Euclidean, EuclideanSq, Hybrid, Manhattan

### Community 117 - "State"
Cohesion: 0.40
Nodes (5): State, APPROACHING, ATTACKING, DEAD, SEARCHING

### Community 118 - "TransformType3D"
Cohesion: 0.40
Nodes (5): TransformType3D, DefaultOpenSimplex2, ImproveXYPlanes, ImproveXZPlanes, None

### Community 121 - ".canLoadCoreStockFromBeforeResourcesWereRetired"
Cohesion: 0.22
Nodes (4): SerializationSystemTest, CloudStorageSystem, com.esotericsoftware.kryo.serializers.DefaultSerializers.EnumSerializer, CloudStorageSystem

### Community 122 - ".extractId"
Cohesion: 0.12
Nodes (4): SerializationSupport, SerializationSystem, LegacyStock, REMOVED

### Community 124 - "generator-code"
Cohesion: 0.67
Nodes (3): generator-code, dependencies, generator-code@^1.12.0

### Community 125 - "Category"
Cohesion: 0.33
Nodes (6): Category, BASE, DEFENSE, ENERGY, NETWORK, PRODUCTION

### Community 126 - "UpdateType"
Cohesion: 0.33
Nodes (5): UpdateType, MINER, NULL, PROCESSOR, STRUCTURE

### Community 128 - "contributes"
Cohesion: 0.40
Nodes (5): contributes, commands, keybindings, menus, webview/title

### Community 129 - "overrides"
Cohesion: 0.67
Nodes (3): overrides, diff, serialize-javascript

### Community 151 - "com.badlogic.ashley.core.Entity"
Cohesion: 0.05
Nodes (17): ControlUnitComponent, ControlUnitImpl, Flags, JammerDamagePredicate, SimpleRadiusDamagePredicate, QolSystem, JammerControlUnitImpl, HealthSystem (+9 more)

## Knowledge Gaps
- **208 isolated node(s):** `REPAIR`, `AREA_DAMAGE`, `INSTANCE`, `CellValue`, `Distance` (+203 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 592 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **62 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ResourceType` connect `ResourceType` to `DefaultImplTest`, `imgui`, `AscensionSystem`, `StructureType`, `ResourceConversion`, `PositionComponent`, `DefaultImplTest.java`, `com.esotericsoftware.kryo.Kryo`, `PortsImpl`, `com.mixfa.freq_wars.api.network.StructureControl`, `StructurePrice`, `StructureDefinition`, `.label`, `ResourceToken`, `lombok.RequiredArgsConstructor`, `GameImpl`, `NetworkStructData`, `ProductionStats`, `StructureControlImpl`, `SessionTest.java`, `ObjectiveWorld`, `DefaultImpl.java`, `ResourceProcessorComponent`, `.setup`, `WorldMapTile`, `RenderableMenu`, `Technology`, `.putResourcesTo`, `District`, `.setNextWindowPosCenter`, `AtlasManagerSystem`, `StructureSystem`, `.canLoadCoreStockFromBeforeResourcesWereRetired`, `com.badlogic.ashley.core.Entity`?**
  _High betweenness centrality (0.076) - this node is a cross-community bridge._
- **What connects `REPAIR`, `AREA_DAMAGE`, `INSTANCE` to the rest of the system?**
  _208 weakly-connected nodes found - possible missing edges._
- **Should `.render` be split into smaller, more focused modules?**
  _Cohesion score 0.12121212121212122 - nodes in this community are weakly interconnected._
- **Why does `FastNoiseLite` connect `FastNoiseLite` to `DefaultImplTest.java`, `.FastFloor`, `NavigationGrid`, `.FastFloor`, `Vector3`, `NoiseType`, `Vector2`, `NoiseType`, `CellularReturnType`, `FractalType`, `CellularDistanceFunction`, `TransformType3D`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Should `StructureType` be split into smaller, more focused modules?**
  _Cohesion score 0.1 - nodes in this community are weakly interconnected._
- **Why does `WorldMapTile` connect `com.badlogic.ashley.core.Entity` to `DefaultImplTest`, `PositionComponent`, `DefaultImplTest.java`, `NavigationGrid`, `SessionTest.java`, `WorldMapTile`, `MovingSystemTest`, `Utils`, `AtlasManagerSystem`, `StructureSystem`?**
  _High betweenness centrality (0.037) - this node is a cross-community bridge._
- **Should `ResourceConversion` be split into smaller, more focused modules?**
  _Cohesion score 0.07671957671957672 - nodes in this community are weakly interconnected._