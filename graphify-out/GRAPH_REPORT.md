# Graph Report - freq-wars-game  (2026-12-27)

## Corpus Check
- 322 files · ~97,250 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 54 file(s) not represented in the graph (top: (none) 15, .ttf 15, .jar 5)

## Summary
- 3029 nodes · 10162 edges · 148 communities (87 shown, 61 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 1019 edges (avg confidence: 0.83)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `66a63483`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- Logger
- StructureImplOptions
- imgui
- PortsImpl
- MapSystem
- NetworkNodeGraph
- PlayerSystem.java
- Utils
- NetworkPacket
- StructureComponent
- WorldMapTile
- EntryPoint
- SettingsWindowManager
- NetworkEditMenu.java
- NetworkStructData
- GameImpl
- ResourceType
- NetworkRouterImpl
- com.mixfa.freq_wars.api.network.StructureControl
- PacketReceivedResult
- SpatialQuery
- PacketStream
- StructurePrice
- ResourceToken
- RollingMetric
- Lwjgl3Launcher.java
- StructureDefinition
- DefaultImplTest
- .extractId
- StructureType
- StructureFactory
- ResourceConversion
- RecoverableAction
- StructureControl
- Structure
- .hasFlag
- StructureControlImpl
- ProductionStats
- Technology
- Node
- FastNoiseLite
- UIRenderingSystem
- SystemsContainer
- NavigationGrid
- .FastFloor
- EntryPoint
- StructureInfo
- NetworkEditManipulationMenu
- org.junit.jupiter.api.Test
- ProcessorLevel
- .keywords
- .onPacketReceived
- extension.ts
- PortObjectMapImpl
- ControlUnitImpl
- NetworkModel
- TickTimer
- Processor
- Vector3
- DataType
- NetworkNodeGraph
- .render
- .label
- GameEvents
- SessionTest.java
- StructureFactory
- NoiseType
- StructureUpdateSystem
- ResourceProcessorComponent
- NetworkDataEditMenuRenderer.java
- RoutingTargetSelector
- com.badlogic.gdx.graphics.OrthographicCamera
- Utils
- JShellNameClassResolver
- Timer
- RadarSystem
- WorldMapComponent
- .render
- StructureControlSerializer.java
- .createSystems
- IterableMapper
- com.badlogic.ashley.core.Entity
- StartupHelper.java
- NoiseType
- .connectNodes
- UIRenderingSystem.java
- CodeLoadingSystem
- ScriptLibrary
- .saveGameTo
- SerializationSystem
- GameException
- AtlasManagerSystem
- InventoryMenu
- .recoveryPaysOnceAndRequiresALiveProcessor
- .setup
- compilerOptions
- CameraControl
- UpdateType
- MovementKeys
- NetworkStructureLevel
- StructureSystem
- ContextMenuTest.java
- .updateConnections
- FractalType
- com.badlogic.ashley.core.Engine
- WorldSpatialIndex
- .headlessSessionDeliversCommittedEventsAndEvaluatesLiveObjectives
- PositionComponent
- AnimationSystem
- .globalAndMinerSpecificRegistrationsShareTheFirstNamedChoiceAcrossMinerSizes
- TransformType3D
- resource_icons.py
- State
- .extractId
- StructureComponent
- StructureControlSerializer.java
- Category
- Objectives.java
- Vector2i
- contributes
- JShellObjectStore.java
- .entity
- .balancingNotificationRepairsOnlyOnceAndKeepsToken
- com.esotericsoftware.kryo.Kryo
- nativeimage.gradle
- settings.gradle
- .canLoadCoreStockFromBeforeResourcesWereRetired
- GameEngineWrapper

## God Nodes (most connected - your core abstractions)
1. `ResourceType` - 163 edges
2. `StructureControl` - 150 edges
3. `StructureControlImpl` - 101 edges
4. `ResourceToken` - 97 edges
5. `NetworkPacket` - 88 edges
6. `StructureType` - 85 edges
7. `FastNoiseLite` - 84 edges
8. `MapSystem` - 78 edges
9. `StructureComponent` - 76 edges
10. `PositionComponent` - 72 edges

## Surprising Connections (you probably didn't know these)
- `SettingsWindow.Impl` --references--> `PacketRoutingPredicate`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/ui/NetworkDataEditMenuRenderer.java → api/src/main/java/com/mixfa/freq_wars/api/model/PacketRoutingPredicate.java
- `Phase` --references--> `ResourceType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/project/AscensionSystem.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ResourceType.java
- `NetworkRouterImpl` --implements--> `NetworkRouter`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/wire/NetworkRouterImpl.java → api/src/main/java/com/mixfa/freq_wars/api/network/NetworkRouter.java
- `ResourceConsumerComponent` --references--> `ResourceType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/resouceConsuming/component/ResourceConsumerComponent.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ResourceType.java
- `ResourceConsumerComponent` --references--> `StructureType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/resouceConsuming/component/ResourceConsumerComponent.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/StructureType.java

## Import Cycles
- None detected.

## Communities (148 total, 61 thin omitted)

### Community 0 - "Logger"
Cohesion: 0.24
Nodes (3): Session, Logger, Logger

### Community 2 - "StructureImplOptions"
Cohesion: 0.06
Nodes (14): LocalStorage, PacketRoutingPredicate, AllPackets, NonResourcePackets, RoutingTargetSelector, AnyTarget, ByStructureType, CloudStorage (+6 more)

### Community 3 - "imgui"
Cohesion: 0.07
Nodes (22): BiFunctionToConsumer, Context, Bufferer, Conditional, Builder, TakeAll, Builder, BuilderImpl (+14 more)

### Community 4 - "PortsImpl"
Cohesion: 0.12
Nodes (4): Ports, findNext(), RoutingData(), PortsImpl

### Community 5 - "MapSystem"
Cohesion: 0.07
Nodes (17): LogicEntitySystem, InitializableSystem, EconomyFeature, ResearchSystem, MapSystem, AscensionSystem, Phase, COMPLETE (+9 more)

### Community 7 - "PlayerSystem.java"
Cohesion: 0.18
Nodes (7): VelocityComponent, MovingSystem, PlayerComponent, WeaponComponent, Weapon, SWORD, PlayerSystemTest

### Community 8 - "Utils"
Cohesion: 0.07
Nodes (20): MinerLevel, LEVEL_1, LEVEL_2, LEVEL_3, DamageScaleFunction, LinearDamageScaleFunction, EntityDamagePredicate, JammerDamagePredicate (+12 more)

### Community 9 - "NetworkPacket"
Cohesion: 0.09
Nodes (9): RadarEvent, RoutingType, DO_NOT_ROUTE, ROUTE, SKIP, NetworkPacket, ByType, RoutingSettings (+1 more)

### Community 10 - "StructureComponent"
Cohesion: 0.14
Nodes (4): EscapeKeyInput, StructureIcons, UiUtils, NotificationColors

### Community 11 - "WorldMapTile"
Cohesion: 0.06
Nodes (12): WorldMapTile, EmptyTile, EnemySpawner, instance, EntityContainer, EntityContainerControl, Obstacle, instance (+4 more)

### Community 12 - "EntryPoint"
Cohesion: 0.07
Nodes (9): GameEngineWrapper, SerializationSystem, LegacyStock, REMOVED, SaveRecoverMenu, GameScreen, MainGameScreen, PauseGameScreen (+1 more)

### Community 14 - "NetworkEditMenu.java"
Cohesion: 0.07
Nodes (4): CodeExecutionSystem, Completions, WebSocketLoggerImpl, WsLogConsumer

### Community 15 - "NetworkStructData"
Cohesion: 0.15
Nodes (11): Impl, Copyable, NetworkStructData, BalancingData, BooleanData, NetworkStructDataImpl, NumberData, ResourceData (+3 more)

### Community 16 - "GameImpl"
Cohesion: 0.07
Nodes (8): Game, Object, SimpleStructure, GameImpl, Catalog, Deployment, Option, UpgradeStructureMenu

### Community 17 - "ResourceType"
Cohesion: 0.07
Nodes (24): ResourceType, CAPACITOR, CIRCUIT_BOARD, COIL, COMPILED_SCRIPT, CRYPTO_HASH, DECRYPTED_MINDS, EXECUTABLE_CODE (+16 more)

### Community 20 - "com.mixfa.freq_wars.api.network.StructureControl"
Cohesion: 0.11
Nodes (3): HotSwapExecutionControl, Provider, CodeExecutionSystemTest

### Community 21 - "PacketReceivedResult"
Cohesion: 0.14
Nodes (6): ContextImpl, ResourceTokenStream, ResourceTokenStreamImpl, PacketReceivedResult, PROCESSED, SKIPPED

### Community 22 - "SpatialQuery"
Cohesion: 0.11
Nodes (4): Separation, SpatialIndex, SpatialQuery, SpatialBenchmark

### Community 23 - "PacketStream"
Cohesion: 0.16
Nodes (9): PacketStream, ResourceTokenStreamV3Impl, Step, CastStep, FilterStep, ModifyStep, TerminateStep, BalancingMiner (+1 more)

### Community 24 - "StructurePrice"
Cohesion: 0.09
Nodes (16): StructurePrice, BATTERY, FUSION_REACTOR, HEALER, INSTALL_MODULE, JAMMER, MINER, MINER_UPGRADE (+8 more)

### Community 25 - "ResourceToken"
Cohesion: 0.08
Nodes (30): eslint, ts-loader, @types/mocha, @types/node, @types/vscode, typescript, typescript-eslint, @vscode/test-cli (+22 more)

### Community 28 - "StructureDefinition"
Cohesion: 0.07
Nodes (25): StructureDefinition, Assembler, BATTERY, BIG, Category, BASE, DEFENSE, ENERGY (+17 more)

### Community 31 - "StructureType"
Cohesion: 0.10
Nodes (15): StructureType, BATTERY, CLOUD_STORAGE, DATABASE, FUSION_REACTOR, HEALER, JAMMER, MINER (+7 more)

### Community 32 - "StructureFactory"
Cohesion: 0.22
Nodes (11): Objective, Build, Deposit, Destination, Focus, Progress, Recipes, Status (+3 more)

### Community 33 - "ResourceConversion"
Cohesion: 0.08
Nodes (23): ResourceConversion, ANALYZE_METADATA, ASSEMBLE_BOARDS, BUILD_CAPACITOR, COMPILE_SCRIPT, DECOMPILE_EXECUTABLE, DECRYPT_IDENTITY, DRAW_WIRE (+15 more)

### Community 35 - "RecoverableAction"
Cohesion: 0.12
Nodes (11): NotificationType, BAD, GOOD, INFO, RecoverableAction, NotificationSink, CopypasteBuffer, NotificationDisplay (+3 more)

### Community 36 - "StructureControl"
Cohesion: 0.07
Nodes (13): DefaultImpl, CloudStorageRouter, EqualSplitRouter, OnDemandRouter, RadarBroadcaster, ResourceRouter, RoundRobinRouter, ShareRouter (+5 more)

### Community 37 - "Structure"
Cohesion: 0.09
Nodes (15): Behavior, GameCtx, Structure, Service, AREA_DAMAGE, REPAIR, Modificators, PacketHandler (+7 more)

### Community 39 - "StructureControlImpl"
Cohesion: 0.09
Nodes (4): StructureLinking, StructureControlImpl, TransferRequest, CloudStorageSystem

### Community 41 - "Technology"
Cohesion: 0.13
Nodes (9): Technology, ASCENSION, AUTOMATION, ELECTRONICS, FUSION, LOGIC, QUANTUM, SOLAR (+1 more)

### Community 42 - "Node"
Cohesion: 0.13
Nodes (3): NetworkGraphTest, NetworkNodeGraph, Node

### Community 44 - "UIRenderingSystem"
Cohesion: 0.15
Nodes (3): OpeningGuide, TacticalMap, UIRenderingSystem

### Community 45 - "SystemsContainer"
Cohesion: 0.09
Nodes (14): ProcessingModule, ADVANCED_LOGIC_MODULE, BASIC_SYNTHESIS_MODULE, QUANTUM_DECRYPTOR_MODULE, BigMinerDeployMenu, InstallProcessorModule, InventoryMenu, PowerMenu (+6 more)

### Community 47 - ".FastFloor"
Cohesion: 0.20
Nodes (3): ScriptEditor, CompletionMenu, SuggestionResponse

### Community 49 - "EntryPoint"
Cohesion: 0.09
Nodes (3): EntryPoint, CyberTheme, MainProxy

### Community 51 - "StructureInfo"
Cohesion: 0.25
Nodes (5): DefaultEnemyLogic, EnemyLogic, LogicContext, StructureInfo, NetworkEmission

### Community 52 - "NetworkEditManipulationMenu"
Cohesion: 0.15
Nodes (4): AvgCounter, NetworkEditManipulationMenu, ConfigureButton, ConfigureButtonTest

### Community 54 - "org.junit.jupiter.api.Test"
Cohesion: 0.11
Nodes (7): LogComponentTest, NetworkGraphTest, NetworkNodeGraphTest, MovementKeysTest, FoundryTest, ScriptLibraryTest, TransferPopupTest

### Community 55 - "ProcessorLevel"
Cohesion: 0.20
Nodes (4): ProcessorLevel, LEVEL_1, LEVEL_2, LEVEL_3

### Community 56 - ".keywords"
Cohesion: 0.14
Nodes (7): ElementDocumentation, ScriptHover, CallSite, Result, SignatureResult, Target, ScriptHoverTest

### Community 59 - "PortObjectMapImpl"
Cohesion: 0.18
Nodes (3): ConnectionsDependent, PortObjectMap, PortObjectMapImpl

### Community 60 - "ControlUnitImpl"
Cohesion: 0.22
Nodes (3): ControlUnit, RadarControlUnit, ControlUnitImpl

### Community 61 - "NetworkModel"
Cohesion: 0.18
Nodes (8): DomainWarpType, BasicGrid, OpenSimplex2, OpenSimplex2Reduced, RotationType3D, ImproveXYPlanes, ImproveXZPlanes, None

### Community 65 - "DataType"
Cohesion: 0.15
Nodes (8): DataType, BALANCING, BOOLEAN, CONNECTIONS, NUMBER, RESOURCE, ROUTING, STRING

### Community 66 - "NetworkNodeGraph"
Cohesion: 0.13
Nodes (5): GameLoop, GameLoopTest, EntitySystem, LogicEntitySystem, EntitySystem

### Community 68 - ".label"
Cohesion: 0.18
Nodes (3): ProductionTreeTable, ProductionTreeTableTest, CloudStorageSystem

### Community 69 - "GameEvents"
Cohesion: 0.07
Nodes (7): TokenTable, GameEvents, Subscription, NetworkModel, NetworkFeature, SessionTest, LegacyToken

### Community 70 - "SessionTest.java"
Cohesion: 0.11
Nodes (6): Routed, RoutedNetworkPacket, RoutedResourceToken, WrappedNetworkPacket, NetworkRouter, NetworkRouterImpl

### Community 71 - "StructureFactory"
Cohesion: 0.10
Nodes (7): EntityFactory, StructureFactory, NameComponent, NameGenerator, CloudStorageComponent, EnemySystemTest, NavigationBenchmark

### Community 72 - "NoiseType"
Cohesion: 0.22
Nodes (7): NoiseType, Cellular, OpenSimplex2, OpenSimplex2S, Perlin, Value, ValueCubic

### Community 74 - "ResourceProcessorComponent"
Cohesion: 0.26
Nodes (3): ResourceProcessingUnit, ResourceProcessorComponent, ResourceProcessingUnitImpl

### Community 75 - "NetworkDataEditMenuRenderer.java"
Cohesion: 0.14
Nodes (6): NetworkDataEditMenuRenderer, MenuOption, OptionSubmenu, OptionSubmenusCache, ParsedOptionSubmenus, SettingsWindow.Impl

### Community 76 - "RoutingTargetSelector"
Cohesion: 0.15
Nodes (12): activate(), classNameDefaults, classTemplateLabels, classTemplates, debugChannel, findFileRecursive(), gameApiCompletions, gameApiTypes (+4 more)

### Community 77 - "com.badlogic.gdx.graphics.OrthographicCamera"
Cohesion: 0.12
Nodes (5): EntityRenderingSystem, FloatingCombatText, Popup, GameRenderer, RadiusRenderer

### Community 80 - "Timer"
Cohesion: 0.12
Nodes (4): RecoverableGameException, SimpleDuration, Timer, ErrorDisplay

### Community 81 - "RadarSystem"
Cohesion: 0.18
Nodes (4): TargetsEvent, RadarTarget, RadarSystem, RadarTargetImpl

### Community 82 - "WorldMapComponent"
Cohesion: 0.16
Nodes (3): WorldGenerator, WorldMapComponent, MovingSystemTest

### Community 83 - ".render"
Cohesion: 0.11
Nodes (8): ProductionPanel, Overlay, LINKS, LOGISTICS, OFF, POWER, WORKLOAD, PauseState

### Community 85 - ".createSystems"
Cohesion: 0.18
Nodes (3): UIServicesContainer, LazyImpl, SettingsWindowManager

### Community 87 - "com.badlogic.ashley.core.Entity"
Cohesion: 0.06
Nodes (9): TickClock, Flags, SimpleRadiusDamagePredicate, LogicIteratingSystem, HealthSystem, Grid, WorldStatus, RadarControlUnitImpl (+1 more)

### Community 89 - "NoiseType"
Cohesion: 0.21
Nodes (6): box(), chassis(), draw_veins(), line(), plate(), start()

### Community 91 - "UIRenderingSystem.java"
Cohesion: 0.10
Nodes (9): GameConstants, ControlUnitComponent, PowerSystem, OutpostComponent, District, ARCHIVE, EXCHANGE, GARRISON (+1 more)

### Community 95 - "SerializationSystem"
Cohesion: 0.14
Nodes (3): State, SerializationSupport, ResourceConsumerCompSerializer

### Community 97 - "AtlasManagerSystem"
Cohesion: 0.16
Nodes (10): AtlasManagerSystem, Texture, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, PLAYER, ROBOT (+2 more)

### Community 103 - "compilerOptions"
Cohesion: 0.20
Nodes (10): scripts, compile, compile-tests, lint, package, pretest, test, vscode:prepublish (+2 more)

### Community 105 - "UpdateType"
Cohesion: 0.33
Nodes (5): UpdateType, MINER, NULL, PROCESSOR, STRUCTURE

### Community 107 - "NetworkStructureLevel"
Cohesion: 0.25
Nodes (5): NetworkStructureLevel, LEVEL_1, LEVEL_2, LEVEL_3, LEVEL_4

### Community 108 - "StructureSystem"
Cohesion: 0.22
Nodes (8): CellularReturnType, CellValue, Distance, Distance2, Distance2Add, Distance2Div, Distance2Mul, Distance2Sub

### Community 110 - ".updateConnections"
Cohesion: 0.22
Nodes (6): webpack, webpack@^5.107.2, buildNumber, extensionConfig, path, webpack

### Community 111 - "FractalType"
Cohesion: 0.22
Nodes (8): compilerOptions, lib, module, rootDir, sourceMap, strict, target, types

### Community 112 - "com.badlogic.ashley.core.Engine"
Cohesion: 0.12
Nodes (3): SimulationFeature, ProductionFeature, ResourceProcessingSystem

### Community 113 - "WorldSpatialIndex"
Cohesion: 0.18
Nodes (6): CombatFeature, Simulation, DamageSystem, PlayerSystem, WorldSpatialIndex, WeaponSystem

### Community 114 - ".headlessSessionDeliversCommittedEventsAndEvaluatesLiveObjectives"
Cohesion: 0.25
Nodes (6): Consumer, Priority, ESSENTIAL, INDUSTRIAL, LAB, SimulationTest

### Community 115 - "PositionComponent"
Cohesion: 0.10
Nodes (7): GameEvent, LogComponent, PositionComponent, PositionType, DYNAMIC, STATIC, InventoryTransferTest

### Community 119 - "resource_icons.py"
Cohesion: 0.25
Nodes (7): FractalType, DomainWarpIndependent, DomainWarpProgressive, FBm, None, PingPong, Ridged

### Community 120 - "State"
Cohesion: 0.40
Nodes (5): State, APPROACHING, ATTACKING, DEAD, SEARCHING

### Community 122 - ".extractId"
Cohesion: 0.29
Nodes (7): State, ARRIVED, IDLE, MOVING, STUCK, UNREACHABLE, WAITING_FOR_ROUTE

### Community 123 - "StructureComponent"
Cohesion: 0.07
Nodes (17): EnemyType, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, ROBOT, EnemyComponent, EnemyFactory (+9 more)

### Community 125 - "Category"
Cohesion: 0.33
Nodes (5): CellularDistanceFunction, Euclidean, EuclideanSq, Hybrid, Manhattan

### Community 126 - "Objectives.java"
Cohesion: 0.33
Nodes (3): PROCESSOR, PROCESSOR, SOLAR

### Community 127 - "Vector2i"
Cohesion: 0.27
Nodes (3): RectanglePositionsIterable, Iterator<>, Vector2i

### Community 128 - "contributes"
Cohesion: 0.40
Nodes (5): TransformType3D, DefaultOpenSimplex2, ImproveXYPlanes, ImproveXZPlanes, None

### Community 130 - "JShellObjectStore.java"
Cohesion: 0.40
Nodes (5): contributes, commands, keybindings, menus, webview/title

### Community 135 - ".balancingNotificationRepairsOnlyOnceAndKeepsToken"
Cohesion: 0.67
Nodes (3): generator-code, dependencies, generator-code@^1.12.0

### Community 137 - "com.esotericsoftware.kryo.Kryo"
Cohesion: 0.15
Nodes (8): TextureComponent, EnumSerializer, EnumSerializer, EnumSerializer, EntitySerializer, StructureComponentSerializer, TextureSerializer, TokenSerializer

### Community 139 - "nativeimage.gradle"
Cohesion: 0.67
Nodes (3): overrides, diff, serialize-javascript

### Community 141 - ".canLoadCoreStockFromBeforeResourcesWereRetired"
Cohesion: 0.22
Nodes (4): SerializationSystemTest, CloudStorageSystem, com.esotericsoftware.kryo.serializers.DefaultSerializers.EnumSerializer, CloudStorageSystem

## Knowledge Gaps
- **208 isolated node(s):** `MINER`, `NULL`, `PROCESSOR`, `STRUCTURE`, `DYNAMIC` (+203 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 601 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **61 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ResourceType` connect `ResourceType` to `.putResourcesTo`, `imgui`, `MapSystem`, `PlayerSystem.java`, `Utils`, `NetworkPacket`, `StructureComponent`, `WorldMapTile`, `NetworkStructData`, `StructurePrice`, `DefaultImplTest`, `StructureType`, `StructureFactory`, `ResourceConversion`, `.projectWindow`, `StructureControl`, `Structure`, `StructureControlImpl`, `ProductionStats`, `Technology`, `UIRenderingSystem`, `NetworkEditManipulationMenu`, `extension.ts`, `DataType`, `.render`, `.label`, `SessionTest.java`, `StructureFactory`, `ResourceProcessorComponent`, `NetworkDataEditMenuRenderer.java`, `com.badlogic.ashley.core.Entity`, `.connectNodes`, `UIRenderingSystem.java`, `AtlasManagerSystem`, `NetworkStructureLevel`, `PositionComponent`, `StructureComponent`, `Objectives.java`, `com.esotericsoftware.kryo.Kryo`, `.canLoadCoreStockFromBeforeResourcesWereRetired`?**
  _High betweenness centrality (0.121) - this node is a cross-community bridge._
- **What connects `MINER`, `NULL`, `PROCESSOR` to the rest of the system?**
  _208 weakly-connected nodes found - possible missing edges._
- **Should `StructureImplOptions` be split into smaller, more focused modules?**
  _Cohesion score 0.059322033898305086 - nodes in this community are weakly interconnected._
- **Why does `FastNoiseLite` connect `FastNoiseLite` to `GameEngineWrapper`, `.FastFloor`, `NetworkModel`, `Vector3`, `NoiseType`, `WorldMapComponent`, `UIRenderingSystem.java`, `InventoryMenu`, `StructureSystem`, `resource_icons.py`, `Category`, `contributes`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **Should `imgui` be split into smaller, more focused modules?**
  _Cohesion score 0.06846846846846846 - nodes in this community are weakly interconnected._
- **Why does `StructureDefinition` connect `StructureDefinition` to `MapSystem`, `Utils`, `StructureComponent`, `StructurePrice`, `StructureType`, `StructureFactory`, `Technology`, `UIRenderingSystem`, `StructureFactory`, `ResourceProcessorComponent`, `com.badlogic.ashley.core.Entity`, `UIRenderingSystem.java`, `.headlessSessionDeliversCommittedEventsAndEvaluatesLiveObjectives`, `PositionComponent`, `StructureComponent`, `Objectives.java`?**
  _High betweenness centrality (0.049) - this node is a cross-community bridge._
- **Should `PortsImpl` be split into smaller, more focused modules?**
  _Cohesion score 0.11688311688311688 - nodes in this community are weakly interconnected._