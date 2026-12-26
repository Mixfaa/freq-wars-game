# Graph Report - freq-wars-game  (2026-12-26)

## Corpus Check
- 313 files · ~96,334 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 54 file(s) not represented in the graph (top: (none) 15, .ttf 15, .jar 5)

## Summary
- 3050 nodes · 9856 edges · 145 communities (89 shown, 56 thin omitted)
- Extraction: 90% EXTRACTED · 10% INFERRED · 0% AMBIGUOUS · INFERRED: 992 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `c961dcfe`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- StructureControl
- com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl
- com.badlogic.ashley.core.Entity
- imgui
- RoutingTargetSelector
- SerializationSystem.java
- NetworkNodeGraph
- PacketRoutingPredicate
- PlayerSystem
- SerializationSystem.java
- StructureComponent
- WorldMapTile
- MovementKeys
- StructureType
- NetworkEditMenu.java
- NetworkStructData
- Game
- DefaultImplTest.java
- Technology
- HealthComponent
- com.mixfa.freq_wars.api.network.StructureControl
- com.badlogic.gdx.graphics.OrthographicCamera
- StructureDefinition
- Step
- lombok.Getter
- ResourceToken
- RollingMetric
- PacketDispatcher.java
- StructureDefinition
- Technology
- RecoveryTest.java
- GameEngineWrapper
- StructureFactory
- SpatialQuery
- NameGenerator
- .onPacketReceived
- RoutedNetworkPacket
- NetworkStructData.java
- PortsImpl.java
- NetworkDataEditMenuRenderer.java
- SwordSwingComponent
- Node
- FastNoiseLite
- NotificationType
- GameImpl
- NavigationGrid
- .FastFloor
- GameEvents
- AscensionSystem
- SessionTest.java
- DataType
- .render
- org.junit.jupiter.api.Test
- PortObjectMapImpl
- .keywords
- Timer
- extension.ts
- NetworkModel
- .spreadAtTarget
- NetworkModel
- StructureImplOptions
- ControlUnit
- .setup
- .rejectsDuplicateAndMissingReferencesAndAllowsRetry
- NetworkNodeGraph
- NetworkEditManipulationMenu
- com.mixfa.freq_wars.api.enumeration.ResourceType
- UIRenderingSystem
- ResourceProcessorComponent
- StructureImplOptions
- CodeLoadingSystem
- .balancingNotificationRepairsOnlyOnceAndKeepsToken
- AtlasManagerSystem
- .render
- RoutingTargetSelector
- TokenTable
- District
- WorldMapTile
- .obstacle
- EntityFactory
- Game.java
- NetworkDataEditMenuRenderer
- StructureControlImpl
- StructureInfo
- org.junit.jupiter.api.Test
- .getWorldMapComponent
- CodeLoadingSystem
- NoiseType
- ErrorDisplay.java
- WorldMapTile
- .headlessSessionDeliversCommittedEventsAndEvaluatesLiveObjectives
- WorkloadProvider
- StructureControlSerializer.java
- com.mixfa.freq_wars.internal.logic.ui.SystemsContainer
- Utils
- .scansInFamilyOrderAndRefreshesPositionsOnNextScan
- InventoryMenu
- Jammer
- ScriptEditor.java
- MapSystem
- EntityRenderingSystem
- compilerOptions
- NetworkPacket
- lombok.Getter
- .extractId
- StructureSystem
- Texture
- .updateConnections
- FractalType
- TransferRequest
- ResourceProcessorComponent
- ProcessorLevel
- .onWsConnected
- Category
- TransformType3D
- resource_icons.py
- State
- UpdateType
- .extractId
- MinerLevel
- Category
- Construction
- contributes
- JShellObjectStore.java
- com.badlogic.ashley.core.Component
- .balancingNotificationRepairsOnlyOnceAndKeepsToken
- lombok.RequiredArgsConstructor
- nativeimage.gradle
- settings.gradle
- GameEngineWrapper

## God Nodes (most connected - your core abstractions)
1. `StructureControl` - 129 edges
2. `ResourceType` - 126 edges
3. `ResourceToken` - 85 edges
4. `FastNoiseLite` - 84 edges
5. `NetworkPacket` - 72 edges
6. `StructureType` - 71 edges
7. `StructureControlImpl` - 70 edges
8. `NetworkModel` - 68 edges
9. `MapSystem` - 68 edges
10. `PositionComponent` - 63 edges

## Surprising Connections (you probably didn't know these)
- `NetworkRouterImpl` --references--> `NetworkModel`  [EXTRACTED]
  recovered-routing/later/NetworkRouterImpl.java → core/src/main/java/com/mixfa/freq_wars/internal/logic/wire/model/NetworkModel.java
- `NotificationDisplay` --references--> `RecoverableAction`  [EXTRACTED]
  core/src/test/java/com/mixfa/freq_wars/internal/logic/resource/RecoveryTest.java → api/src/main/java/com/mixfa/freq_wars/api/RecoverableAction.java
- `Phase` --references--> `ResourceType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/project/AscensionSystem.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ResourceType.java
- `ResourceConsumerComponent` --references--> `ResourceType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/resouceConsuming/component/ResourceConsumerComponent.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ResourceType.java
- `ResourceConsumerComponent` --references--> `StructureType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/resouceConsuming/component/ResourceConsumerComponent.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/StructureType.java

## Import Cycles
- None detected.

## Communities (145 total, 56 thin omitted)

### Community 0 - "StructureControl"
Cohesion: 0.07
Nodes (14): DefaultImpl, CloudStorageRouter, EqualSplitRouter, LocalStorage, OnDemandRouter, RadarBroadcaster, ResourceRouter, RoundRobinRouter (+6 more)

### Community 2 - "com.badlogic.ashley.core.Entity"
Cohesion: 0.04
Nodes (16): TickClock, JammerDamagePredicate, SimpleRadiusDamagePredicate, WorkloadProviderImpl, LogicIteratingSystem, QolSystem, JammerControlUnitImpl, Grid (+8 more)

### Community 3 - "imgui"
Cohesion: 0.07
Nodes (21): BiFunctionToConsumer, Context, Bufferer, Conditional, Builder, TakeAll, Builder, BuilderImpl (+13 more)

### Community 4 - "RoutingTargetSelector"
Cohesion: 0.17
Nodes (6): RoutingTargetSelector, AnyTarget, CloudStorage, Enabled, FromList, Healthy

### Community 5 - "SerializationSystem.java"
Cohesion: 0.08
Nodes (10): LogicEntitySystem, InitializableSystem, DamageSystem, PowerSystem, ResearchSystem, CloudStorageSystem, CloudStorageComponent, AscensionSystem (+2 more)

### Community 7 - "PacketRoutingPredicate"
Cohesion: 0.15
Nodes (3): PacketRoutingPredicate, AllPackets, NonResourcePackets

### Community 8 - "PlayerSystem"
Cohesion: 0.23
Nodes (3): PlayerSystem, WeaponSystem, InventoryTransferTest

### Community 9 - "SerializationSystem.java"
Cohesion: 0.09
Nodes (17): GameConstants, DamageScaleFunction, EntityDamagePredicate, DamageComponent, EnemyComponent, ComponentPrototypes, JammerComponent, MovableComponent (+9 more)

### Community 10 - "StructureComponent"
Cohesion: 0.12
Nodes (4): TechnologyMenu, EscapeKeyInput, UiUtils, NotificationColors

### Community 11 - "WorldMapTile"
Cohesion: 0.08
Nodes (11): DepositData, WorldMapTile, EmptyTile, EnemySpawner, instance, EntityContainer, EntityContainerControl, Obstacle (+3 more)

### Community 13 - "StructureType"
Cohesion: 0.12
Nodes (14): StructureType, BATTERY, CLOUD_STORAGE, DATABASE, FUSION_REACTOR, HEALER, JAMMER, MINER (+6 more)

### Community 15 - "NetworkStructData"
Cohesion: 0.08
Nodes (9): Impl, BalancingData, BooleanData, NetworkStructDataImpl, NumberData, ResourceData, RoutingData, StringData (+1 more)

### Community 17 - "DefaultImplTest.java"
Cohesion: 0.06
Nodes (22): ResourceType, CAPACITOR, CIRCUIT_BOARD, COIL, COMPILED_SCRIPT, CRYPTO_HASH, DECRYPTED_MINDS, EXECUTABLE_CODE (+14 more)

### Community 18 - "Technology"
Cohesion: 0.10
Nodes (12): PROCESSOR, PROCESSOR, Technology, ASCENSION, AUTOMATION, ELECTRONICS, FUSION, LOGIC (+4 more)

### Community 19 - "HealthComponent"
Cohesion: 0.08
Nodes (11): EnemyType, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, ROBOT, LinearDamageScaleFunction, EnemyFactory (+3 more)

### Community 20 - "com.mixfa.freq_wars.api.network.StructureControl"
Cohesion: 0.09
Nodes (3): HotSwapExecutionControl, Provider, CodeExecutionSystemTest

### Community 22 - "StructureDefinition"
Cohesion: 0.07
Nodes (6): Flags, SpatialIndex, SpatialQuery, DamageSystemTest, SpatialBenchmark, SpatialIndexTest

### Community 23 - "Step"
Cohesion: 0.17
Nodes (9): PacketStream, ResourceTokenStreamV3Impl, Step, CastStep, FilterStep, ModifyStep, TerminateStep, BalancingMiner (+1 more)

### Community 24 - "lombok.Getter"
Cohesion: 0.10
Nodes (17): StructurePrice, BATTERY, FUSION_REACTOR, HEALER, INSTALL_MODULE, JAMMER, MINER, MINER_UPGRADE (+9 more)

### Community 25 - "ResourceToken"
Cohesion: 0.08
Nodes (30): eslint, ts-loader, @types/mocha, @types/node, @types/vscode, typescript, typescript-eslint, @vscode/test-cli (+22 more)

### Community 28 - "StructureDefinition"
Cohesion: 0.12
Nodes (15): StructureDefinition, Assembler, BATTERY, BIG, CORE, CPU, DRILL, FUSION (+7 more)

### Community 29 - "Technology"
Cohesion: 0.26
Nodes (3): MiningSystem, DefaultImplTest, Structure

### Community 30 - "RecoveryTest.java"
Cohesion: 0.09
Nodes (5): GameException, RecoverableAction, RecoverableGameException, GameEvent, LogComponent

### Community 31 - "GameEngineWrapper"
Cohesion: 0.05
Nodes (7): EntryPoint, GameEngineWrapper, GameScreen, MainGameScreen, PauseGameScreen, PlayGameScreen, MainProxy

### Community 32 - "StructureFactory"
Cohesion: 0.18
Nodes (11): Objective, Build, Deposit, Destination, Focus, Progress, Recipes, Status (+3 more)

### Community 33 - "SpatialQuery"
Cohesion: 0.08
Nodes (23): ResourceConversion, ANALYZE_METADATA, ASSEMBLE_BOARDS, BUILD_CAPACITOR, COMPILE_SCRIPT, DECOMPILE_EXECUTABLE, DECRYPT_IDENTITY, DRAW_WIRE (+15 more)

### Community 35 - ".onPacketReceived"
Cohesion: 0.19
Nodes (3): JammerControlUnit, RadarTarget, NearestTargetJammer

### Community 36 - "RoutedNetworkPacket"
Cohesion: 0.09
Nodes (6): Routed, RoutedNetworkPacket, RoutedResourceToken, NetworkRouter, NetworkRouterImpl, NetworkRouterImpl

### Community 37 - "NetworkStructData.java"
Cohesion: 0.17
Nodes (13): Behavior, GameCtx, Structure, Service, AREA_DAMAGE, REPAIR, Modificators, ResourceTokenStream (+5 more)

### Community 40 - "NetworkDataEditMenuRenderer.java"
Cohesion: 0.10
Nodes (9): NetworkDataEditMenuRenderer, MenuOption, OptionSubmenu, OptionSubmenusCache, ParsedOptionSubmenus, SettingsWindow.Impl, ResourceIcons, StructureIcons (+1 more)

### Community 42 - "Node"
Cohesion: 0.13
Nodes (3): NetworkGraphTest, NetworkNodeGraph, Node

### Community 44 - "NotificationType"
Cohesion: 0.15
Nodes (10): NotificationType, BAD, GOOD, INFO, Copyable, NotificationSink, CopypasteBuffer, NotificationDisplay (+2 more)

### Community 47 - ".FastFloor"
Cohesion: 0.18
Nodes (3): ScriptEditor, CompletionMenu, SuggestionResponse

### Community 49 - "GameEvents"
Cohesion: 0.08
Nodes (6): AnimationSystem, GameEvents, Subscription, ProductionStats, ProductionPanelTest, CloudStorageSystem

### Community 50 - "AscensionSystem"
Cohesion: 0.25
Nodes (8): Phase, COMPLETE, DEFENSE, FRAME, MINDS, NETWORK, QUANTUM, READY

### Community 51 - "SessionTest.java"
Cohesion: 0.08
Nodes (5): Session, Logger, Logger, Splitter, WebSocketLoggerImpl

### Community 52 - "DataType"
Cohesion: 0.18
Nodes (8): DataType, BALANCING, BOOLEAN, CONNECTIONS, NUMBER, RESOURCE, ROUTING, STRING

### Community 53 - ".render"
Cohesion: 0.07
Nodes (9): CameraControl, ProductionPanel, Overlay, LINKS, LOGISTICS, OFF, POWER, WORKLOAD (+1 more)

### Community 54 - "org.junit.jupiter.api.Test"
Cohesion: 0.12
Nodes (7): SimulationTest, NetworkPacket, NetworkGraphTest, NetworkNodeGraphTest, ConstructionTest, ContextMenuTest, TransferPopupTest

### Community 55 - "PortObjectMapImpl"
Cohesion: 0.21
Nodes (3): ConnectionsDependent, PortObjectMap, PortObjectMapImpl

### Community 56 - ".keywords"
Cohesion: 0.19
Nodes (7): ElementDocumentation, ScriptHover, CallSite, Result, SignatureResult, Target, ScriptHoverTest

### Community 57 - "Timer"
Cohesion: 0.11
Nodes (3): Ports, findNext(), RoutingData()

### Community 59 - "NetworkModel"
Cohesion: 0.12
Nodes (3): ElectricalEquipment, INSTANCE, NetworkModel

### Community 60 - ".spreadAtTarget"
Cohesion: 0.24
Nodes (3): RectanglePositionsIterable, Iterator<>, Vector2i

### Community 61 - "NetworkModel"
Cohesion: 0.10
Nodes (15): DomainWarpType, BasicGrid, OpenSimplex2, OpenSimplex2Reduced, NoiseType, Cellular, OpenSimplex2, OpenSimplex2S (+7 more)

### Community 62 - "StructureImplOptions"
Cohesion: 0.18
Nodes (5): Radar, StructureImplOptions, Catalog, Deployment, Option

### Community 63 - "ControlUnit"
Cohesion: 0.17
Nodes (3): ControlUnit, ResourceProcessingUnit, RadarControlUnit

### Community 64 - ".setup"
Cohesion: 0.19
Nodes (3): NetworkLinkTest, CloudStorageSystem, NetworkPacket

### Community 66 - "NetworkNodeGraph"
Cohesion: 0.16
Nodes (5): GameLoop, GameLoopTest, EntitySystem, LogicEntitySystem, EntitySystem

### Community 67 - "NetworkEditManipulationMenu"
Cohesion: 0.08
Nodes (8): ProcessingModule, ADVANCED_LOGIC_MODULE, BASIC_SYNTHESIS_MODULE, QUANTUM_DECRYPTOR_MODULE, AvgCounter, SaveRecoverMenu, NetworkEditManipulationMenu, ConfigureButton

### Community 68 - "com.mixfa.freq_wars.api.enumeration.ResourceType"
Cohesion: 0.15
Nodes (4): ByResource, record(), ProductionTreeTable, ProductionTreeTableTest

### Community 69 - "UIRenderingSystem"
Cohesion: 0.10
Nodes (7): BigMinerDeployMenu, InstallProcessorModule, RenderableMenu, OpeningGuide, SystemsContainer, TacticalMap, UIRenderingSystem

### Community 76 - "RoutingTargetSelector"
Cohesion: 0.15
Nodes (12): activate(), classNameDefaults, classTemplateLabels, classTemplates, debugChannel, findFileRecursive(), gameApiCompletions, gameApiTypes (+4 more)

### Community 77 - "TokenTable"
Cohesion: 0.14
Nodes (7): TokenTable, SessionTest, LegacyToken, SerializationSystemTest, CloudStorageSystem, com.esotericsoftware.kryo.serializers.DefaultSerializers.EnumSerializer, CloudStorageSystem

### Community 78 - "District"
Cohesion: 0.13
Nodes (7): District, ARCHIVE, EXCHANGE, GARRISON, VAULT, ContextMenu, Option

### Community 80 - ".obstacle"
Cohesion: 0.15
Nodes (3): NavigationGridTest, Visit, FoundryTest

### Community 81 - "EntityFactory"
Cohesion: 0.11
Nodes (6): EntityFactory, Simulation, LogComponentTest, EnemySystemTest, MovementKeysTest, ConfigureButtonTest

### Community 83 - "NetworkDataEditMenuRenderer"
Cohesion: 0.12
Nodes (5): UIServicesContainer, LazyImpl, SettingsWindow, Impl, SettingsWindowManager

### Community 84 - "StructureControlImpl"
Cohesion: 0.09
Nodes (3): PacketHandlerWrapper, NetworkStructData, StructureControlImpl

### Community 85 - "StructureInfo"
Cohesion: 0.30
Nodes (5): DefaultEnemyLogic, EnemyLogic, LogicContext, StructureInfo, UpdatableLogicContext

### Community 86 - "org.junit.jupiter.api.Test"
Cohesion: 0.16
Nodes (4): StructureCreators, Processor, CoordsFunctions, CoordsFunction

### Community 88 - "CodeLoadingSystem"
Cohesion: 0.06
Nodes (5): CodeLoadingSystem, SimpleFileVisitor<>, CodeLoadingSystemTest, Lwjgl3Launcher, StartupHelper

### Community 89 - "NoiseType"
Cohesion: 0.21
Nodes (6): box(), chassis(), draw_veins(), line(), plate(), start()

### Community 92 - ".headlessSessionDeliversCommittedEventsAndEvaluatesLiveObjectives"
Cohesion: 0.25
Nodes (7): PowerComponent, Consumer, Generator, Priority, ESSENTIAL, INDUSTRIAL, LAB

### Community 94 - "StructureControlSerializer.java"
Cohesion: 0.32
Nodes (3): SerializationSupport, ResourceConsumerCompSerializer, StructureControlSerializer

### Community 95 - "com.mixfa.freq_wars.internal.logic.ui.SystemsContainer"
Cohesion: 0.15
Nodes (5): InventoryMenu, PowerMenu, SetProcessorConversionMenu, StructureCreateMenu, TransferPopup

### Community 96 - "Utils"
Cohesion: 0.09
Nodes (6): NetworkStructureLevel, LEVEL_1, LEVEL_2, LEVEL_3, LEVEL_4, Utils

### Community 97 - ".scansInFamilyOrderAndRefreshesPositionsOnNextScan"
Cohesion: 0.27
Nodes (5): ControlUnitComponent, ControlUnitImpl, RadarComponent, RadarControlUnitImpl, RadarSystemTest

### Community 103 - "compilerOptions"
Cohesion: 0.20
Nodes (10): scripts, compile, compile-tests, lint, package, pretest, test, vscode:prepublish (+2 more)

### Community 104 - "NetworkPacket"
Cohesion: 0.07
Nodes (14): RadarEvent, TargetsEvent, RoutingType, DO_NOT_ROUTE, ROUTE, SKIP, ContextImpl, NetworkPacket (+6 more)

### Community 107 - ".extractId"
Cohesion: 0.10
Nodes (4): State, SerializationSystem, LegacyStock, REMOVED

### Community 108 - "StructureSystem"
Cohesion: 0.22
Nodes (8): CellularReturnType, CellValue, Distance, Distance2, Distance2Add, Distance2Div, Distance2Mul, Distance2Sub

### Community 109 - "Texture"
Cohesion: 0.25
Nodes (8): Texture, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, PLAYER, ROBOT, SWORD

### Community 110 - ".updateConnections"
Cohesion: 0.22
Nodes (6): webpack, webpack@^5.107.2, buildNumber, extensionConfig, path, webpack

### Community 111 - "FractalType"
Cohesion: 0.22
Nodes (8): compilerOptions, lib, module, rootDir, sourceMap, strict, target, types

### Community 115 - "ProcessorLevel"
Cohesion: 0.33
Nodes (4): ProcessorLevel, LEVEL_1, LEVEL_2, LEVEL_3

### Community 117 - "Category"
Cohesion: 0.33
Nodes (6): Category, BASE, DEFENSE, ENERGY, NETWORK, PRODUCTION

### Community 119 - "resource_icons.py"
Cohesion: 0.25
Nodes (7): FractalType, DomainWarpIndependent, DomainWarpProgressive, FBm, None, PingPong, Ridged

### Community 120 - "State"
Cohesion: 0.40
Nodes (5): State, APPROACHING, ATTACKING, DEAD, SEARCHING

### Community 121 - "UpdateType"
Cohesion: 0.33
Nodes (5): UpdateType, MINER, NULL, PROCESSOR, STRUCTURE

### Community 122 - ".extractId"
Cohesion: 0.29
Nodes (7): State, ARRIVED, IDLE, MOVING, STUCK, UNREACHABLE, WAITING_FOR_ROUTE

### Community 124 - "MinerLevel"
Cohesion: 0.40
Nodes (4): MinerLevel, LEVEL_1, LEVEL_2, LEVEL_3

### Community 125 - "Category"
Cohesion: 0.33
Nodes (5): CellularDistanceFunction, Euclidean, EuclideanSq, Hybrid, Manhattan

### Community 128 - "contributes"
Cohesion: 0.40
Nodes (5): TransformType3D, DefaultOpenSimplex2, ImproveXYPlanes, ImproveXZPlanes, None

### Community 130 - "JShellObjectStore.java"
Cohesion: 0.40
Nodes (5): contributes, commands, keybindings, menus, webview/title

### Community 132 - "com.badlogic.ashley.core.Component"
Cohesion: 0.10
Nodes (11): HealingComponent, HealthComponent, BatteryComponent, VelocityComponent, PlayerComponent, OutpostComponent, WeaponComponent, Weapon (+3 more)

### Community 135 - ".balancingNotificationRepairsOnlyOnceAndKeepsToken"
Cohesion: 0.67
Nodes (3): generator-code, dependencies, generator-code@^1.12.0

### Community 137 - "lombok.RequiredArgsConstructor"
Cohesion: 0.15
Nodes (8): TextureComponent, EnumSerializer, EnumSerializer, EnumSerializer, EntitySerializer, StructureComponentSerializer, TextureSerializer, TokenSerializer

### Community 139 - "nativeimage.gradle"
Cohesion: 0.67
Nodes (3): overrides, diff, serialize-javascript

## Knowledge Gaps
- **208 isolated node(s):** `INSTANCE`, `SWORD`, `DO_NOT_ROUTE`, `ROUTE`, `SKIP` (+203 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 605 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **56 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `ResourceType` connect `DefaultImplTest.java` to `StructureControl`, `com.badlogic.ashley.core.Entity`, `imgui`, `SerializationSystem.java`, `PlayerSystem`, `SerializationSystem.java`, `StructureComponent`, `WorldMapTile`, `NetworkStructData`, `Technology`, `lombok.Getter`, `Technology`, `RecoveryTest.java`, `StructureFactory`, `SpatialQuery`, `NetworkStructData.java`, `.resourcesUnsafe`, `NetworkDataEditMenuRenderer.java`, `GameEvents`, `AscensionSystem`, `SessionTest.java`, `Timer`, `NetworkModel`, `.setup`, `com.mixfa.freq_wars.api.enumeration.ResourceType`, `UIRenderingSystem`, `AtlasManagerSystem`, `TokenTable`, `District`, `StructureControlImpl`, `WorldMapTile`, `Utils`, `NetworkPacket`, `ResourceProcessorComponent`, `com.badlogic.ashley.core.Component`, `lombok.RequiredArgsConstructor`?**
  _High betweenness centrality (0.087) - this node is a cross-community bridge._
- **What connects `INSTANCE`, `SWORD`, `DO_NOT_ROUTE` to the rest of the system?**
  _208 weakly-connected nodes found - possible missing edges._
- **Should `StructureControl` be split into smaller, more focused modules?**
  _Cohesion score 0.06645569620253164 - nodes in this community are weakly interconnected._
- **Why does `FastNoiseLite` connect `FastNoiseLite` to `GameEngineWrapper`, `NetworkModel`, `WorldMapTile`, `InventoryMenu`, `.SingleCellular`, `StructureSystem`, `resource_icons.py`, `Category`, `contributes`?**
  _High betweenness centrality (0.073) - this node is a cross-community bridge._
- **Should `com.badlogic.ashley.core.Entity` be split into smaller, more focused modules?**
  _Cohesion score 0.04102233676975945 - nodes in this community are weakly interconnected._
- **Why does `StructureControl` connect `StructureControl` to `com.mixfa.freq_wars.internal.logic.inventory.StructureControlImpl`, `imgui`, `RoutingTargetSelector`, `SerializationSystem.java`, `PacketRoutingPredicate`, `Game`, `.onPacketReceived`, `RoutedNetworkPacket`, `NetworkStructData.java`, `Timer`, `StructureImplOptions`, `ControlUnit`, `StructureImplOptions`, `StructureControlImpl`, `org.junit.jupiter.api.Test`, `Utils`, `Jammer`, `NetworkPacket`, `ResourceProcessorComponent`, `com.badlogic.ashley.core.Component`?**
  _High betweenness centrality (0.041) - this node is a cross-community bridge._
- **Should `imgui` be split into smaller, more focused modules?**
  _Cohesion score 0.06660006660006661 - nodes in this community are weakly interconnected._