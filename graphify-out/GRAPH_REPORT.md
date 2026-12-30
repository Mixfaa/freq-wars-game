# Graph Report - freq-wars-game  (2026-12-30)

## Corpus Check
- 355 files · ~122,804 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .ttf 15, (none) 5, .jar 5)

## Summary
- 3717 nodes · 12142 edges · 172 communities (100 shown, 72 thin omitted)
- Extraction: 87% EXTRACTED · 13% INFERRED · 0% AMBIGUOUS · INFERRED: 1526 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `5d02bafc`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- RoutingSettings
- DefaultImplTest
- com.mixfa.freq_wars.api.network.StructureControl
- com.badlogic.ashley.core.Entity
- GameEngineWrapper
- DefaultImpl.java
- DefaultImplTest.java
- StructureImplOptions
- NetworkStructDataImpl
- com.mixfa.freq_wars.api.enumeration.ResourceType
- GameLoopTest
- GameEvents
- lombok.Getter
- .mapPackets
- StructureDefinition
- com.mixfa.freq_wars.api.enumeration.StructureType
- .routeResourceToken
- .onPacketReceived
- com.mixfa.freq_wars.api.network.StructureControl
- .ports
- UiTheme
- GameCtx.java
- SimpleStructure
- .entity
- StructureInfo
- Utils
- PortsImpl
- DefaultImplTest
- ResourceConversion
- NetworkStructureLevel
- org.junit.jupiter.api.Test
- org.junit.jupiter.api.Test
- UiUtils
- .open
- SettingsWindow
- ResourceType
- Game.java
- .consumePress
- .tile
- .instance
- FastNoiseLite
- PacketReceivedResult
- TickTimer
- Lwjgl3Launcher.java
- NetworkRouterImpl
- WorldMapTile
- GameConstants.java
- ConversionPicker
- NetworkModel
- ScriptLibrary
- WebSocketLoggerImpl
- ResourceTokenImpl
- .extractId
- StructureControl
- StructureCreators.java
- GameImpl
- Game
- EntityRenderingSystem
- .generateWorld
- .apply
- ResourceToken
- NetworkStructData
- StartupHelper
- ObjectiveWorld
- GameCtx.java
- RoutingObserver
- TransferRequest
- RoutingData
- NetworkNodeGraph
- .generateWorld
- Vector3
- UIRenderingSystem
- StructureType
- NoiseType
- RollingMetric
- Terminators
- EntryPoint
- com.badlogic.gdx.graphics.OrthographicCamera
- .extractId
- NetworkDataEditMenuRenderer.java
- SerializationSystem
- ResourceProcessorComponent
- EntityFactory
- PubSubRoutingTest
- Technology
- NavigationGrid
- StructureSystem
- EntityRenderingSystem
- PortView
- GameSettings
- PositionComponent.java
- PauseGameScreen
- WebSocketLoggerImpl
- NetworkNodeGraphTest
- StructureImplOptions
- NameComponent
- UIRenderingSystem
- .render
- RoutingTargetSelector
- .requiredStock
- JShellNameClassResolver.java
- MainGameScreen
- com.badlogic.gdx.graphics.OrthographicCamera
- PowerComponent
- Simulation
- com.mixfa.freq_wars.api.model.NetworkPacket
- ChannelData
- RoutingTargetSelector
- EntityFactory
- DataType
- EnemySystem
- QolSystem
- CodeLoadingSystem
- Game
- .drawOverlay
- resource_icons.py
- .label
- InventoryMenu
- MapSystem
- .createPubSub
- FloatingCombatText.java
- Category
- NetworkNodeGraphTest
- getMethodParameters
- RoutingSettingsEditor
- .tile
- PositionType
- build.gradle
- NotificationDisplay
- StructureControlImpl
- .entity
- PacketHandlerWrapper
- GameImpl
- WorkloadProviderImpl.java
- NetworkPacket
- ResourceProcessingUnitImpl
- ModuleFilter
- Texture
- SetProcessorConversionMenuTest
- .onPacketReceived
- EnemyType
- Utils
- com.badlogic.ashley.core.Engine
- NetworkEditManipulationMenu
- com.esotericsoftware.kryo.Kryo
- District
- PowerComponent
- CyberTheme.java
- .renderSharedMenu
- com.mixfa.freq_wars.api.network.PacketHandler
- .setId
- .installFeatures
- State
- EscapeKeyInput
- ResourceIcons.java
- .write

## God Nodes (most connected - your core abstractions)
1. `StructureControl` - 107 edges
2. `StructureControlImpl` - 88 edges
3. `FastNoiseLite` - 84 edges
4. `NetworkModel` - 67 edges
5. `MapSystem` - 65 edges
6. `RoutingTargetSelector` - 61 edges
7. `Game` - 60 edges
8. `StructureSystem` - 60 edges
9. `GameImpl` - 56 edges
10. `StructureDefinition` - 55 edges

## Surprising Connections (you probably didn't know these)
- `GameImpl` --implements--> `Game`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/core/impl/GameImpl.java → api/src/main/java/com/mixfa/freq_wars/api/core/Game.java
- `RoutingSettingsEditor` --references--> `PacketRoutingPredicate`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/ui/RoutingSettingsEditor.java → api/src/main/java/com/mixfa/freq_wars/api/model/PacketRoutingPredicate.java
- `NetworkRouterImpl` --references--> `DispatchHistory`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/wire/NetworkRouterImpl.java → api/src/main/java/com/mixfa/freq_wars/api/network/DispatchHistory.java
- `GameImpl` --references--> `NetworkRouter`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/core/impl/GameImpl.java → api/src/main/java/com/mixfa/freq_wars/api/network/NetworkRouter.java
- `NetworkRouterImpl` --implements--> `NetworkRouter`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/wire/NetworkRouterImpl.java → api/src/main/java/com/mixfa/freq_wars/api/network/NetworkRouter.java

## Import Cycles
- None detected.

## Communities (172 total, 72 thin omitted)

### Community 1 - "DefaultImplTest"
Cohesion: 0.07
Nodes (16): ResearchSystem, State, AscensionSystem, Phase, COMPLETE, DEFENSE, FRAME, MINDS (+8 more)

### Community 2 - "com.mixfa.freq_wars.api.network.StructureControl"
Cohesion: 0.10
Nodes (7): ResourceRouter, SimpleRouters, CloudStorageRouter, EqualSplitRouter, RoundRobinRouter, ConnectionSelectData, AllEnabled

### Community 3 - "com.badlogic.ashley.core.Entity"
Cohesion: 0.04
Nodes (11): JammerDamagePredicate, SimpleRadiusDamagePredicate, JammerControlUnitImpl, BatteryComponent, Grid, MinerComponent, DepositData, RadarSystem (+3 more)

### Community 5 - "DefaultImpl.java"
Cohesion: 0.07
Nodes (11): CombatBehaviors, LocalStorage, NearestTargetJammer, RadarBroadcaster, Service, AREA_DAMAGE, REPAIR, DemandRouters (+3 more)

### Community 6 - "DefaultImplTest.java"
Cohesion: 0.05
Nodes (3): RadarEvent, TargetsEvent, InitializableSystem

### Community 8 - "StructureImplOptions"
Cohesion: 0.17
Nodes (4): StructureImplOptions, Catalog, Deployment, Option

### Community 9 - "NetworkStructDataImpl"
Cohesion: 0.12
Nodes (6): Copyable, BalancingData, BooleanData, NetworkStructDataImpl, StringData, WorkloadData

### Community 10 - "com.mixfa.freq_wars.api.enumeration.ResourceType"
Cohesion: 0.11
Nodes (4): DemandCalculator, DispatchHistory, FairDemandScorer, record()

### Community 11 - "GameLoopTest"
Cohesion: 0.16
Nodes (5): GameLoop, GameLoopTest, EntitySystem, LogicEntitySystem, EntitySystem

### Community 12 - "GameEvents"
Cohesion: 0.12
Nodes (4): GameEvents, ProductionStats, PlayerSystemTest, CloudStorageSystem

### Community 13 - "lombok.Getter"
Cohesion: 0.09
Nodes (4): SimpleDuration, TickClock, Timer, StructureSettings

### Community 14 - ".mapPackets"
Cohesion: 0.06
Nodes (14): MultiHopDemandRouter, NetworkRouter, RoutingTargetScorer, FromList, RoutingTargetSelector, AnyTarget, ByChannel, ByStructureType (+6 more)

### Community 15 - "StructureDefinition"
Cohesion: 0.08
Nodes (24): StructureDefinition, Assembler, BATTERY, BIG, Category, BASE, DEFENSE, ENERGY (+16 more)

### Community 17 - ".routeResourceToken"
Cohesion: 0.11
Nodes (3): BalancingSender, Consumable, Splitter

### Community 20 - "com.mixfa.freq_wars.api.network.StructureControl"
Cohesion: 0.08
Nodes (30): eslint, ts-loader, @types/mocha, @types/node, @types/vscode, typescript, typescript-eslint, @vscode/test-cli (+22 more)

### Community 22 - "UiTheme"
Cohesion: 0.13
Nodes (10): UiTheme, AMBER_TERMINAL, CRIMSON_OPS, CYBER, MIDNIGHT_VIOLET, NORDIC_SLATE, PAPER_LIGHT, PHOSPHOR_GREEN (+2 more)

### Community 23 - "GameCtx.java"
Cohesion: 0.13
Nodes (14): Context, ResourceTokenStream, Builder, BuilderImpl, ResourceTokenStreamImpl, Step, FilterStep, ModifyStep (+6 more)

### Community 24 - "SimpleStructure"
Cohesion: 0.13
Nodes (4): SimpleStructure, StructureFactory, ElectricalEquipment, INSTANCE

### Community 25 - ".entity"
Cohesion: 0.14
Nodes (3): SpatialIndex, SpatialQuery, SpatialBenchmark

### Community 26 - "StructureInfo"
Cohesion: 0.24
Nodes (3): LogicContext, StructureInfo, UpdatableLogicContext

### Community 27 - "Utils"
Cohesion: 0.09
Nodes (4): ConnectionsDependent, PortObjectMap, PortObjectMapImpl, Utils

### Community 28 - "PortsImpl"
Cohesion: 0.15
Nodes (5): PortDirection, BOTH, IN, OUT, PortsImpl

### Community 29 - "DefaultImplTest"
Cohesion: 0.08
Nodes (4): HotSwapExecutionControl, Provider, SaveFiles, CodeExecutionSystemTest

### Community 30 - "ResourceConversion"
Cohesion: 0.05
Nodes (33): ControlUnit, ResourceProcessingUnit, RadarControlUnit, ProcessingModule, ADVANCED_LOGIC_MODULE, BASIC_SYNTHESIS_MODULE, QUANTUM_DECRYPTOR_MODULE, ResourceConversion (+25 more)

### Community 31 - "NetworkStructureLevel"
Cohesion: 0.11
Nodes (13): MinerLevel, LEVEL_1, LEVEL_2, LEVEL_3, ProcessorLevel, LEVEL_1, LEVEL_2, LEVEL_3 (+5 more)

### Community 32 - "org.junit.jupiter.api.Test"
Cohesion: 0.17
Nodes (3): ScriptEditor, CompletionMenu, SuggestionResponse

### Community 33 - "org.junit.jupiter.api.Test"
Cohesion: 0.07
Nodes (10): CameraControlTest, SimulationTest, NetworkPacket, NetworkGraphTest, MovementKeysTest, RecoveryTest, SaveFilesTest, ImprovementsTest (+2 more)

### Community 35 - ".open"
Cohesion: 0.10
Nodes (9): Option, Overlay, EMISSION, LINKS, LOGISTICS, OFF, POWER, WORKLOAD (+1 more)

### Community 36 - "SettingsWindow"
Cohesion: 0.17
Nodes (3): SettingsWindow, Impl, SettingsWindowManager

### Community 37 - "ResourceType"
Cohesion: 0.07
Nodes (26): ResourceType, CAPACITOR, CIRCUIT_BOARD, COIL, COMPILED_SCRIPT, CRYPTO_HASH, DECRYPTED_MINDS, EXECUTABLE_CODE (+18 more)

### Community 41 - ".instance"
Cohesion: 0.33
Nodes (4): PacketStream, ResourceTokenStreamV3Impl, BalancingMiner, BalancingRedirector

### Community 43 - "PacketReceivedResult"
Cohesion: 0.19
Nodes (3): PacketReceivedResult, PROCESSED, SKIPPED

### Community 48 - "WorldMapTile"
Cohesion: 0.08
Nodes (10): WorldMapTile, EmptyTile, EnemySpawner, instance, EntityContainer, EntityContainerControl, Obstacle, instance (+2 more)

### Community 49 - "GameConstants.java"
Cohesion: 0.07
Nodes (4): GameConstants, GameEvent, LogComponent, StructureIcons

### Community 51 - "NetworkModel"
Cohesion: 0.09
Nodes (6): NetworkModel, NetworkLinkTest, NetworkPacket, NetworkPacket, NetworkPacket, NetworkPacket

### Community 53 - "WebSocketLoggerImpl"
Cohesion: 0.24
Nodes (6): ElementDocumentation, ScriptHover, CallSite, Result, SignatureResult, Target

### Community 55 - ".extractId"
Cohesion: 0.09
Nodes (20): StructurePrice, BATTERY, BIG_MINER_2X2, BIG_MINER_3X3, FUSION_REACTOR, HEALER, INSTALL_MODULE, JAMMER (+12 more)

### Community 56 - "StructureControl"
Cohesion: 0.09
Nodes (5): ContextImpl, ChannelRouting, StructureControl, ScoredRoute, SelfReferencingHandler

### Community 57 - "StructureCreators.java"
Cohesion: 0.14
Nodes (4): JammerControlUnit, StructureCreators, Jammer, Radar

### Community 58 - "GameImpl"
Cohesion: 0.14
Nodes (4): Processor, CoordsFunctions, CoordsFunction, GameImpl

### Community 59 - "Game"
Cohesion: 0.15
Nodes (3): Game, DefaultImpl, CloudStorageStructureImpl

### Community 60 - "EntityRenderingSystem"
Cohesion: 0.18
Nodes (8): DomainWarpType, BasicGrid, OpenSimplex2, OpenSimplex2Reduced, RotationType3D, ImproveXYPlanes, ImproveXZPlanes, None

### Community 61 - ".generateWorld"
Cohesion: 0.14
Nodes (4): MovingSystemTest, NavigationGridTest, Visit, FoundryTest

### Community 62 - ".apply"
Cohesion: 0.16
Nodes (3): CyberTheme, Rgba, UiThemeTest

### Community 64 - "ResourceToken"
Cohesion: 0.19
Nodes (9): BiFunctionToConsumer, Modificators, Bufferer, Conditional, Builder, Logger, TakeAll, ResourceToken (+1 more)

### Community 65 - "NetworkStructData"
Cohesion: 0.09
Nodes (7): NetworkStructData, CopypasteBuffer, NetworkDataEditMenuRenderer, DataRenderer, UIServicesContainer, LazyImpl, NetworkDataEditMenuRendererTest

### Community 67 - "ObjectiveWorld"
Cohesion: 0.20
Nodes (11): Objective, Build, Deposit, Destination, Focus, Progress, Recipes, Status (+3 more)

### Community 68 - "GameCtx.java"
Cohesion: 0.24
Nodes (6): Behavior, GameCtx, Structure, PacketHandler, Helper, ProcessorImpl

### Community 71 - "RoutingData"
Cohesion: 0.23
Nodes (5): Routed, RoutedNetworkPacket, Impl, RoutedResourceToken, RoutingData

### Community 73 - ".generateWorld"
Cohesion: 0.18
Nodes (5): WorldGenerator, WorldMapComponent, RectanglePositionsIterable, Iterator<>, Vector2i

### Community 75 - "UIRenderingSystem"
Cohesion: 0.12
Nodes (8): AscensionWindow, BuildBar, CommandPaletteMenu, OpeningGuide, ProductionPanel, SelectionInspector, SystemsContainer, UIRenderingSystem

### Community 76 - "StructureType"
Cohesion: 0.10
Nodes (15): StructureType, BATTERY, CLOUD_STORAGE, DATABASE, FUSION_REACTOR, HEALER, JAMMER, MINER (+7 more)

### Community 77 - "NoiseType"
Cohesion: 0.22
Nodes (7): NoiseType, Cellular, OpenSimplex2, OpenSimplex2S, Perlin, Value, ValueCubic

### Community 79 - "Terminators"
Cohesion: 0.23
Nodes (5): Terminators, CircleSender, FirstPortSender, PutToStorage, RoutedPacketSender

### Community 83 - "NetworkDataEditMenuRenderer.java"
Cohesion: 0.15
Nodes (12): activate(), classNameDefaults, classTemplateLabels, classTemplates, debugChannel, findFileRecursive(), gameApiCompletions, gameApiTypes (+4 more)

### Community 84 - "SerializationSystem"
Cohesion: 0.13
Nodes (6): WaveState, SerializationSupport, SerializationSystem, LegacyStock, REMOVED, StructureControlSerializer

### Community 86 - "EntityFactory"
Cohesion: 0.30
Nodes (3): EntityFactory, LogComponentTest, ConfigureButtonTest

### Community 88 - "Technology"
Cohesion: 0.17
Nodes (9): Technology, ASCENSION, AUTOMATION, ELECTRONICS, FUSION, LOGIC, QUANTUM, SOLAR (+1 more)

### Community 90 - "StructureSystem"
Cohesion: 0.09
Nodes (10): EconomyFeature, PowerSystem, ProductionFeature, MiningSystem, ResourceProcessingSystem, CloudStorageSystem, StructureSystem, StructureUpdaterData (+2 more)

### Community 92 - "PortView"
Cohesion: 0.09
Nodes (5): Ports, PortView, findNext(), RoutingData(), EntityPortView

### Community 93 - "GameSettings"
Cohesion: 0.15
Nodes (4): GameSettings, SettingsFile, GameSettingsTest, GameSettingsMenuTest

### Community 94 - "PositionComponent.java"
Cohesion: 0.10
Nodes (12): EntityDamagePredicate, DamageComponent, HealingComponent, JammerComponent, VelocityComponent, MovingSystem, PlayerComponent, PositionComponent (+4 more)

### Community 95 - "PauseGameScreen"
Cohesion: 0.15
Nodes (3): GameScreen, PauseGameScreen, PlayGameScreen

### Community 96 - "WebSocketLoggerImpl"
Cohesion: 0.10
Nodes (4): Session, Logger, WebSocketLoggerImpl, WsLogConsumer

### Community 98 - "StructureImplOptions"
Cohesion: 0.21
Nodes (6): box(), chassis(), draw_veins(), line(), plate(), start()

### Community 106 - "com.badlogic.gdx.graphics.OrthographicCamera"
Cohesion: 0.09
Nodes (5): CameraControl, ContextMenuOpener, MovementKeys, GameRenderer, RadiusRenderer

### Community 107 - "PowerComponent"
Cohesion: 0.29
Nodes (7): PowerComponent, Consumer, Generator, Priority, ESSENTIAL, INDUSTRIAL, LAB

### Community 109 - "com.mixfa.freq_wars.api.model.NetworkPacket"
Cohesion: 0.20
Nodes (8): MovableComponent, State, ARRIVED, IDLE, MOVING, STUCK, UNREACHABLE, WAITING_FOR_ROUTE

### Community 112 - "EntityFactory"
Cohesion: 0.12
Nodes (9): TokenTable, SessionTest, LegacyToken, SerializationSystemTest, CloudStorageSystem, CloudStorageSystem, CloudStorageSystem, CloudStorageSystem (+1 more)

### Community 113 - "DataType"
Cohesion: 0.18
Nodes (9): DataType, BALANCING, BOOLEAN, CHANNEL, CONNECTIONS, NUMBER, RESOURCE, ROUTING (+1 more)

### Community 114 - "EnemySystem"
Cohesion: 0.11
Nodes (8): EnemyComponent, DefaultEnemyLogic, EnemyFactory, EnemyLogic, EnemySystem, PrototypingEnemyFactory, ComponentPrototypes, NetworkEmission

### Community 116 - "CodeLoadingSystem"
Cohesion: 0.08
Nodes (3): CodeLoadingSystem, SimpleFileVisitor<>, CodeLoadingSystemTest

### Community 117 - "Game"
Cohesion: 0.24
Nodes (4): Weapon, SWORD, WeaponStat, WeaponStatImpl

### Community 119 - "resource_icons.py"
Cohesion: 0.20
Nodes (10): scripts, compile, compile-tests, lint, package, pretest, test, vscode:prepublish (+2 more)

### Community 120 - ".label"
Cohesion: 0.21
Nodes (4): ProductionTreeTable, SettingsWindow.Impl, ProductionTreeTableTest, CloudStorageSystem

### Community 124 - "FloatingCombatText.java"
Cohesion: 0.20
Nodes (3): Subscription, FloatingCombatText, Popup

### Community 125 - "Category"
Cohesion: 0.22
Nodes (8): CellularReturnType, CellValue, Distance, Distance2, Distance2Add, Distance2Div, Distance2Mul, Distance2Sub

### Community 126 - "NetworkNodeGraphTest"
Cohesion: 0.22
Nodes (6): webpack, webpack@^5.107.2, buildNumber, extensionConfig, path, webpack

### Community 127 - "getMethodParameters"
Cohesion: 0.22
Nodes (8): compilerOptions, lib, module, rootDir, sourceMap, strict, target, types

### Community 128 - "RoutingSettingsEditor"
Cohesion: 0.15
Nodes (7): ChannelDataEditor, ChannelStats, OptionSubmenus, MenuOption, OptionSubmenu, Parsed, RoutingSettingsEditor

### Community 129 - ".tile"
Cohesion: 0.17
Nodes (5): LogicContextSystem, EnemySystemTest, WorkloadProvider, WorkloadProvider, NavigationBenchmark

### Community 130 - "PositionType"
Cohesion: 0.67
Nodes (3): PositionType, DYNAMIC, STATIC

### Community 132 - "NotificationDisplay"
Cohesion: 0.07
Nodes (13): NotificationType, BAD, GOOD, INFO, RecoverableAction, RecoverableGameException, NotificationSink, ErrorDisplay (+5 more)

### Community 133 - "StructureControlImpl"
Cohesion: 0.11
Nodes (3): StructureLinking, StructureControlImpl, CloudStorageSystem

### Community 134 - ".entity"
Cohesion: 0.19
Nodes (3): HealthComponent, RadarSystemTest, SpatialIndexTest

### Community 136 - "GameImpl"
Cohesion: 0.25
Nodes (7): FractalType, DomainWarpIndependent, DomainWarpProgressive, FBm, None, PingPong, Ridged

### Community 137 - "WorkloadProviderImpl.java"
Cohesion: 0.12
Nodes (3): WorkloadProviderImpl, LogicIteratingSystem, CloudStorageComponent

### Community 138 - "NetworkPacket"
Cohesion: 0.09
Nodes (12): RoutingType, ROUTE, SKIP, NetworkPacket, PacketRoutingPredicate, AllPackets, ByResource, ByType (+4 more)

### Community 140 - "ModuleFilter"
Cohesion: 0.25
Nodes (6): ModuleFilter, ADVANCED, ALL, BASIC, CURRENT, QUANTUM

### Community 141 - "Texture"
Cohesion: 0.25
Nodes (8): Texture, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, PLAYER, ROBOT, SWORD

### Community 144 - "EnemyType"
Cohesion: 0.29
Nodes (6): EnemyType, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, ROBOT

### Community 145 - "Utils"
Cohesion: 0.33
Nodes (5): CellularDistanceFunction, Euclidean, EuclideanSq, Hybrid, Manhattan

### Community 146 - "com.badlogic.ashley.core.Engine"
Cohesion: 0.10
Nodes (10): AnimationSystem, SwordSwingComponent, CombatFeature, DamageSystem, Separation, PlayerSystem, WorldSpatialIndex, WeaponSystem (+2 more)

### Community 147 - "NetworkEditManipulationMenu"
Cohesion: 0.11
Nodes (11): BigMinerDeployMenu, InstallProcessorModule, NetworkEditMenu, PowerMenu, RenderableMenu, SetProcessorConversionMenu, StructureCreateMenu, UpgradeStructureMenu (+3 more)

### Community 148 - "com.esotericsoftware.kryo.Kryo"
Cohesion: 0.14
Nodes (10): TextureComponent, EnumSerializer, EnumSerializer, EnumSerializer, Serializer<GameEvent.Burned>, EntitySerializer, ResourceConsumerCompSerializer, StructureComponentSerializer (+2 more)

### Community 149 - "District"
Cohesion: 0.40
Nodes (5): TransformType3D, DefaultOpenSimplex2, ImproveXYPlanes, ImproveXZPlanes, None

### Community 151 - "PowerComponent"
Cohesion: 0.40
Nodes (5): contributes, commands, keybindings, menus, webview/title

### Community 154 - "CyberTheme.java"
Cohesion: 0.67
Nodes (3): generator-code, dependencies, generator-code@^1.12.0

### Community 157 - "com.mixfa.freq_wars.api.network.PacketHandler"
Cohesion: 0.67
Nodes (3): overrides, diff, serialize-javascript

### Community 168 - "State"
Cohesion: 0.40
Nodes (5): State, APPROACHING, ATTACKING, DEAD, SEARCHING

## Knowledge Gaps
- **227 isolated node(s):** `REPAIR`, `AREA_DAMAGE`, `NUMBER`, `BOOLEAN`, `RESOURCE` (+222 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 664 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **72 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `FastNoiseLite` connect `FastNoiseLite` to `StructureSystem`, `GameConstants.java`, `EntityRenderingSystem`, `.FastFloor`, `.generateWorld`, `Vector3`, `NoiseType`, `RoutingTargetSelector`, `Category`, `GameImpl`, `Utils`, `District`?**
  _High betweenness centrality (0.049) - this node is a cross-community bridge._
- **What connects `REPAIR`, `AREA_DAMAGE`, `NUMBER` to the rest of the system?**
  _227 weakly-connected nodes found - possible missing edges._
- **Should `DefaultImplTest` be split into smaller, more focused modules?**
  _Cohesion score 0.06666666666666667 - nodes in this community are weakly interconnected._
- **Why does `UiTheme` connect `UiTheme` to `DefaultImplTest.java`, `imgui`, `.apply`, `GameSettings`?**
  _High betweenness centrality (0.033) - this node is a cross-community bridge._
- **Should `com.mixfa.freq_wars.api.network.StructureControl` be split into smaller, more focused modules?**
  _Cohesion score 0.1048951048951049 - nodes in this community are weakly interconnected._
- **Why does `StructureControlImpl` connect `StructureControlImpl` to `DefaultImplTest`, `com.mixfa.freq_wars.api.network.StructureControl`, `com.badlogic.ashley.core.Entity`, `DefaultImplTest.java`, `com.mixfa.freq_wars.api.enumeration.ResourceType`, `lombok.Getter`, `com.mixfa.freq_wars.api.enumeration.StructureType`, `.ports`, `PortsImpl`, `NetworkStructureLevel`, `.tile`, `GameConstants.java`, `NetworkModel`, `StructureControl`, `NetworkStructData`, `TransferRequest`, `.extractId`, `EntityFactory`, `StructureSystem`, `PortView`, `PositionComponent.java`, `RoutingTargetSelector`, `EntityFactory`, `.entity`, `PacketHandlerWrapper`, `com.esotericsoftware.kryo.Kryo`?**
  _High betweenness centrality (0.029) - this node is a cross-community bridge._
- **Should `com.badlogic.ashley.core.Entity` be split into smaller, more focused modules?**
  _Cohesion score 0.042947056645686786 - nodes in this community are weakly interconnected._