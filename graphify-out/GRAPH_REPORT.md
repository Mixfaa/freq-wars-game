# Graph Report - freq-wars-game  (2027-01-01)

## Corpus Check
- 362 files · ~132,352 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 43 file(s) not represented in the graph (top: .ttf 15, (none) 5, .jar 5)

## Summary
- 3850 nodes · 12715 edges · 175 communities (108 shown, 67 thin omitted)
- Extraction: 87% EXTRACTED · 13% INFERRED · 0% AMBIGUOUS · INFERRED: 1596 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `f6ae6ee3`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- GameSettings.java
- DefaultImplTest
- com.mixfa.freq_wars.api.model.ResourceToken
- GameConstants.java
- GameEngineWrapper
- DefaultImpl.java
- NetworkEditMenu.java
- StructureImplOptions
- ChannelData
- PubSubRoutingTest
- GameLoopTest
- ProductionStats
- com.mixfa.freq_wars.api.model.NetworkPacket
- StructureDefinition
- UIRenderingSystem
- com.badlogic.ashley.core.Engine
- .label
- .onPacketReceived
- com.mixfa.freq_wars.api.network.StructureControl
- Utils
- ConnectionSelectData
- .entity
- SimpleStructure
- SpatialQuery
- com.esotericsoftware.kryo.Kryo
- .extractId
- PortsImpl
- DefaultImplTest
- ResourceConversion
- PortView
- org.junit.jupiter.api.Test
- org.junit.jupiter.api.Test
- Context
- StructureControl
- SettingsWindow
- ResourceType
- BigMinerDeployMenu.java
- WorkloadProviderImpl
- list
- LinkPath
- FastNoiseLite
- EnemySystem
- lombok.Getter
- Lwjgl3Launcher.java
- AscensionSystem
- WorldMapTile
- PubSubRoutingTest.java
- ResourceProcessorComponent
- NameComponent
- ScriptLibrary
- WebSocketLoggerImpl
- ResourceTokenImpl
- .extractId
- com.mixfa.freq_wars.api.enumeration.ResourceType
- Jammer
- Processor
- .initialize
- EntityRenderingSystem
- .placementAndCreatorRegistrationAreScopedToOneEngine
- ResourceToken
- NetworkStructData
- StartupHelper.java
- ObjectiveWorld
- .instance
- Game
- SaveRecoverMenu
- NetworkRouterImpl
- LinkRouteEditor
- .generateWorld
- Vector3
- SerializationSystem
- StructureType
- NoiseType
- GameCtx.java
- StructureInfo
- EntryPoint
- PacketReceivedResult
- com.badlogic.ashley.core.Entity
- NetworkDataEditMenuRenderer.java
- RollingMetric
- .apply
- Technology
- ResourceData
- PacketRoutingPredicate
- NavigationGrid
- StructureSystem
- UiUtils
- .publish
- UiTheme
- Weapon
- PauseGameScreen
- NetworkModel
- com.mixfa.freq_wars.api.enumeration.StructureType
- StructureImplOptions
- ControlUnit
- .load
- .render
- function
- Step
- JShellNameClassResolver.java
- NetworkStructureLevel
- CameraControl
- TokenTable
- RoutingObserver
- com.mixfa.freq_wars.api.model.NetworkPacket
- WireEditController
- RoutingTargetSelector
- PortObjectMapImpl
- SelectionInspector
- DamageSystemTest.java
- NetworkPacket
- District
- .createSystems
- ControlUnitComponent
- resource_icons.py
- NetworkEditManipulationMenu
- InventoryMenu
- LinkRoutes
- .getEngine
- com.badlogic.gdx.graphics.OrthographicCamera
- Category
- NetworkNodeGraphTest
- getMethodParameters
- RoutingSettingsEditor
- .tile
- ResourceProcessingUnitImpl
- build.gradle
- NotificationDisplay
- StructureControlImpl
- MovingSystemTest
- LazyImpl
- GameImpl
- ProductionPanel
- PowerSystem
- ModuleFilter
- QolSystem
- EnemyType
- .onPacketReceived
- NetworkEditManipulationMenuTest.java
- Utils
- GameEvents
- ProcessingModule
- District
- PowerComponent
- WebSocketLoggerImpl
- CyberTheme.java
- AllEnabled
- com.mixfa.freq_wars.api.network.PacketHandler
- .setId
- .installFeatures
- State
- MovementKeys
- PacketHandler
- MapSystem
- .read

## God Nodes (most connected - your core abstractions)
1. `StructureControl` - 212 edges
2. `StructureControlImpl` - 127 edges
3. `FastNoiseLite` - 84 edges
4. `NetworkModel` - 79 edges
5. `MapSystem` - 66 edges
6. `Game` - 63 edges
7. `RoutingTargetSelector` - 62 edges
8. `GameImpl` - 61 edges
9. `StructureDefinition` - 61 edges
10. `StructureSystem` - 61 edges

## Surprising Connections (you probably didn't know these)
- `NetworkEditManipulationMenu` --references--> `ProcessingModule`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/ui/NetworkEditManipulationMenu.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ProcessingModule.java
- `NetworkRouterImpl` --references--> `DispatchHistory`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/wire/NetworkRouterImpl.java → api/src/main/java/com/mixfa/freq_wars/api/network/DispatchHistory.java
- `ScoredRoute` --references--> `StructureControl`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/wire/NetworkRouterImpl.java → api/src/main/java/com/mixfa/freq_wars/api/network/StructureControl.java
- `PlayerComponent` --references--> `ResourceType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/player/component/PlayerComponent.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ResourceType.java
- `ControlUnitComponent` --references--> `BooleanData`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/controlunit/ControlUnitComponent.java → api/src/main/java/com/mixfa/freq_wars/api/nsdata/NetworkStructData.java

## Import Cycles
- None detected.

## Communities (175 total, 67 thin omitted)

### Community 2 - "com.mixfa.freq_wars.api.model.ResourceToken"
Cohesion: 0.08
Nodes (8): Terminators, BalancingSender, CircleSender, FirstPortSender, PutToStorage, RoutedPacketSender, Consumable, Requesting

### Community 3 - "GameConstants.java"
Cohesion: 0.09
Nodes (15): EntityDamagePredicate, DamageComponent, HealingComponent, BatteryComponent, PowerComponent, JammerComponent, MinerComponent, VelocityComponent (+7 more)

### Community 5 - "DefaultImpl.java"
Cohesion: 0.07
Nodes (11): MINER, PROCESSOR, DefaultImpl, CombatBehaviors, LocalStorage, NearestTargetJammer, RadarBroadcaster, Service (+3 more)

### Community 8 - "StructureImplOptions"
Cohesion: 0.21
Nodes (3): StructureImplOptions, Catalog, Deployment

### Community 9 - "ChannelData"
Cohesion: 0.07
Nodes (16): Copyable, BooleanData, ChannelData, DataType, BALANCING, BOOLEAN, CHANNEL, CONNECTIONS (+8 more)

### Community 11 - "GameLoopTest"
Cohesion: 0.16
Nodes (5): GameLoop, GameLoopTest, EntitySystem, LogicEntitySystem, EntitySystem

### Community 12 - "ProductionStats"
Cohesion: 0.14
Nodes (4): InitializableSystem, ProductionStats, ProductionPanelTest, CloudStorageSystem

### Community 14 - "com.mixfa.freq_wars.api.model.NetworkPacket"
Cohesion: 0.05
Nodes (19): Routed, RoutedNetworkPacket, Impl, RoutedResourceToken, WrappedNetworkPacket, NetworkRouter, RoutingTargetScorer, FromList (+11 more)

### Community 15 - "StructureDefinition"
Cohesion: 0.06
Nodes (30): StructureDefinition, Assembler, BATTERY, BIG, Category, BASE, DEFENSE, ENERGY (+22 more)

### Community 16 - "UIRenderingSystem"
Cohesion: 0.07
Nodes (9): BuildBar, CommandPaletteMenu, Option, Construction, OpeningGuide, ResourceIcons, SystemsContainer, TacticalMap (+1 more)

### Community 17 - "com.badlogic.ashley.core.Engine"
Cohesion: 0.06
Nodes (13): AnimationSystem, SwordSwingComponent, CombatFeature, Simulation, SimulationFeature, Subscription, ProductionFeature, Separation (+5 more)

### Community 18 - ".label"
Cohesion: 0.14
Nodes (3): ProductionTreeTable, ProductionTreeTableTest, CloudStorageSystem

### Community 20 - "com.mixfa.freq_wars.api.network.StructureControl"
Cohesion: 0.08
Nodes (30): eslint, ts-loader, @types/mocha, @types/node, @types/vscode, typescript, typescript-eslint, @vscode/test-cli (+22 more)

### Community 22 - "ConnectionSelectData"
Cohesion: 0.09
Nodes (12): DemandRouters, MultiHopDemandRouter, OnDemandRouter, SupplyRouter, ResourceRouter, SimpleRouters, CloudStorageRouter, EqualSplitRouter (+4 more)

### Community 23 - ".entity"
Cohesion: 0.12
Nodes (5): HealthComponent, DamageSystemTest, RadarSystemTest, RecoveryTest, SpatialIndexTest

### Community 24 - "SimpleStructure"
Cohesion: 0.12
Nodes (4): SimpleStructure, StructureFactory, ElectricalEquipment, INSTANCE

### Community 25 - "SpatialQuery"
Cohesion: 0.09
Nodes (3): SpatialIndex, SpatialQuery, SpatialBenchmark

### Community 26 - "com.esotericsoftware.kryo.Kryo"
Cohesion: 0.15
Nodes (9): TextureComponent, EnumSerializer, EnumSerializer, EnumSerializer, ResourceConsumerCompSerializer, StructureComponentSerializer, TextureSerializer, TokenSerializer (+1 more)

### Community 28 - "PortsImpl"
Cohesion: 0.15
Nodes (5): PortDirection, BOTH, IN, OUT, PortsImpl

### Community 29 - "DefaultImplTest"
Cohesion: 0.10
Nodes (3): HotSwapExecutionControl, Provider, CodeExecutionSystemTest

### Community 30 - "ResourceConversion"
Cohesion: 0.09
Nodes (23): ResourceConversion, ANALYZE_METADATA, ASSEMBLE_BOARDS, BUILD_CAPACITOR, COMPILE_SCRIPT, DECOMPILE_EXECUTABLE, DECRYPT_IDENTITY, DRAW_WIRE (+15 more)

### Community 31 - "PortView"
Cohesion: 0.10
Nodes (5): Ports, PortView, findNext(), RoutingData(), EntityPortView

### Community 32 - "org.junit.jupiter.api.Test"
Cohesion: 0.16
Nodes (4): Completions, ScriptEditor, CompletionMenu, SuggestionResponse

### Community 33 - "org.junit.jupiter.api.Test"
Cohesion: 0.07
Nodes (11): CameraControlTest, BigMinerBalanceTest, NetworkGraphTest, LinkPathTest, NotificationDisplay, Structure, SaveFilesTest, ContextMenuTest (+3 more)

### Community 34 - "Context"
Cohesion: 0.19
Nodes (9): Context, ResourceTokenStream, Builder, BuilderImpl, ResourceTokenStreamImpl, Step, FilterStep, ModifyStep (+1 more)

### Community 35 - "StructureControl"
Cohesion: 0.08
Nodes (4): UseRouter, ChannelRouting, StructureControl, SelfReferencingHandler

### Community 36 - "SettingsWindow"
Cohesion: 0.16
Nodes (3): SettingsWindow, Impl, SettingsWindowManager

### Community 37 - "ResourceType"
Cohesion: 0.08
Nodes (21): ResourceType, CAPACITOR, CIRCUIT_BOARD, COIL, COMPILED_SCRIPT, CRYPTO_HASH, DECRYPTED_MINDS, EXECUTABLE_CODE (+13 more)

### Community 38 - "BigMinerDeployMenu.java"
Cohesion: 0.19
Nodes (8): Option, BigMinerDeployMenu, InstallProcessorModule, PowerMenu, RenderableMenu, StructureCreateMenu, UpgradeStructureMenu, UpgradeOption

### Community 40 - "list"
Cohesion: 0.07
Nodes (3): AscensionWindow, TechnologyMenu, StructureIcons

### Community 41 - "LinkPath"
Cohesion: 0.08
Nodes (3): EntityRenderingSystem, LinkPath, Sample

### Community 43 - "EnemySystem"
Cohesion: 0.12
Nodes (6): EnemyComponent, EnemyFactory, EnemySystem, WaveProfile, PrototypingEnemyFactory, ComponentPrototypes

### Community 44 - "lombok.Getter"
Cohesion: 0.09
Nodes (4): SimpleDuration, TickTimer, Timer, StructureSettings

### Community 45 - "Lwjgl3Launcher.java"
Cohesion: 0.16
Nodes (3): Lwjgl3Launcher, MainProxy, StartupHelper

### Community 47 - "AscensionSystem"
Cohesion: 0.15
Nodes (10): AscensionSystem, Phase, COMPLETE, DEFENSE, FRAME, MINDS, NETWORK, QUANTUM (+2 more)

### Community 48 - "WorldMapTile"
Cohesion: 0.08
Nodes (10): WorldMapTile, EmptyTile, EnemySpawner, instance, EntityContainer, EntityContainerControl, Obstacle, instance (+2 more)

### Community 49 - "PubSubRoutingTest.java"
Cohesion: 0.07
Nodes (4): GameEvent, LogComponent, StructureComponent, InventoryTransferTest

### Community 50 - "ResourceProcessorComponent"
Cohesion: 0.10
Nodes (6): ResourceProcessorComponent, ConversionPicker, Action, SetProcessorConversionMenu, SetProcessorConversionMenuTest, CloudStorageSystem

### Community 53 - "WebSocketLoggerImpl"
Cohesion: 0.21
Nodes (6): ElementDocumentation, ScriptHover, CallSite, Result, SignatureResult, Target

### Community 55 - ".extractId"
Cohesion: 0.09
Nodes (18): StructurePrice, BATTERY, BIG_MINER_2X2, BIG_MINER_3X3, FUSION_REACTOR, HEALER, INSTALL_MODULE, JAMMER (+10 more)

### Community 56 - "com.mixfa.freq_wars.api.enumeration.ResourceType"
Cohesion: 0.12
Nodes (3): DispatchHistory, FairDemandScorer, record()

### Community 57 - "Jammer"
Cohesion: 0.21
Nodes (3): StructureCreators, Jammer, Radar

### Community 58 - "Processor"
Cohesion: 0.20
Nodes (3): Processor, CoordsFunctions, CoordsFunction

### Community 59 - ".initialize"
Cohesion: 0.12
Nodes (4): Session, Logger, Logger, LogicIteratingSystem

### Community 60 - "EntityRenderingSystem"
Cohesion: 0.18
Nodes (8): DomainWarpType, BasicGrid, OpenSimplex2, OpenSimplex2Reduced, RotationType3D, ImproveXYPlanes, ImproveXZPlanes, None

### Community 61 - ".placementAndCreatorRegistrationAreScopedToOneEngine"
Cohesion: 0.16
Nodes (3): NavigationGridTest, Visit, FoundryTest

### Community 62 - "ResourceToken"
Cohesion: 0.19
Nodes (7): BiFunctionToConsumer, Bufferer, Conditional, Builder, TakeAll, ResourceToken, Combiner

### Community 65 - "NetworkStructData"
Cohesion: 0.12
Nodes (4): NetworkStructData, CopypasteBuffer, NetworkDataEditMenuRenderer, DataRenderer

### Community 67 - "ObjectiveWorld"
Cohesion: 0.15
Nodes (12): Objective, Build, Deposit, Destination, Focus, Progress, Recipes, Status (+4 more)

### Community 68 - ".instance"
Cohesion: 0.33
Nodes (4): PacketStream, ResourceTokenStreamV3Impl, BalancingMiner, BalancingRedirector

### Community 69 - "Game"
Cohesion: 0.11
Nodes (3): Game, Object, GameImpl

### Community 71 - "NetworkRouterImpl"
Cohesion: 0.12
Nodes (3): NetworkNodeGraph, Node, NetworkNodeGraphTest

### Community 72 - "LinkRouteEditor"
Cohesion: 0.19
Nodes (3): LinkRouteEditor, IntBuffer, LinkRouteEditorTest

### Community 73 - ".generateWorld"
Cohesion: 0.18
Nodes (5): WorldGenerator, WorldMapComponent, RectanglePositionsIterable, Iterator<>, Vector2i

### Community 75 - "SerializationSystem"
Cohesion: 0.13
Nodes (6): State, SerializationSystem, LegacyStock, REMOVED, StructureControlSerializer, SaveRecoverMenu

### Community 76 - "StructureType"
Cohesion: 0.12
Nodes (14): StructureType, BATTERY, CLOUD_STORAGE, DATABASE, FUSION_REACTOR, HEALER, JAMMER, MINER (+6 more)

### Community 77 - "NoiseType"
Cohesion: 0.22
Nodes (7): NoiseType, Cellular, OpenSimplex2, OpenSimplex2S, Perlin, Value, ValueCubic

### Community 78 - "GameCtx.java"
Cohesion: 0.32
Nodes (4): GameCtx, Structure, Modificators, Helper

### Community 79 - "StructureInfo"
Cohesion: 0.22
Nodes (6): DefaultEnemyLogic, EnemyLogic, LogicContext, StructureInfo, UpdatableLogicContext, NetworkEmission

### Community 80 - "EntryPoint"
Cohesion: 0.08
Nodes (3): EntryPoint, EscapeKeyInput, FontTest

### Community 81 - "PacketReceivedResult"
Cohesion: 0.21
Nodes (3): PacketReceivedResult, PROCESSED, SKIPPED

### Community 82 - "com.badlogic.ashley.core.Entity"
Cohesion: 0.08
Nodes (3): JammerDamagePredicate, SimpleRadiusDamagePredicate, WorldStatus

### Community 83 - "NetworkDataEditMenuRenderer.java"
Cohesion: 0.15
Nodes (12): activate(), classNameDefaults, classTemplateLabels, classTemplates, debugChannel, findFileRecursive(), gameApiCompletions, gameApiTypes (+4 more)

### Community 86 - "Technology"
Cohesion: 0.17
Nodes (9): Technology, ASCENSION, AUTOMATION, ELECTRONICS, FUSION, LOGIC, QUANTUM, SOLAR (+1 more)

### Community 88 - "PacketRoutingPredicate"
Cohesion: 0.11
Nodes (5): PacketRoutingPredicate, AllPackets, ByResource, NonResourcePackets, NotLocallyRequested

### Community 90 - "StructureSystem"
Cohesion: 0.11
Nodes (12): MinerLevel, LEVEL_1, LEVEL_2, LEVEL_3, EconomyFeature, ResearchSystem, MiningSystem, ResourceProcessingSystem (+4 more)

### Community 92 - ".publish"
Cohesion: 0.09
Nodes (3): InFlightTracker, TransferRequest, PacketDispatcher

### Community 93 - "UiTheme"
Cohesion: 0.13
Nodes (11): UiTheme, AMBER_TERMINAL, CRIMSON_OPS, CYBER, MIDNIGHT_VIOLET, NORDIC_SLATE, PAPER_LIGHT, PHOSPHOR_GREEN (+3 more)

### Community 95 - "PauseGameScreen"
Cohesion: 0.17
Nodes (3): GameScreen, PauseGameScreen, PlayGameScreen

### Community 96 - "NetworkModel"
Cohesion: 0.12
Nodes (8): SimulationTest, NetworkPacket, NetworkLinkTest, CloudStorageSystem, NetworkPacket, NetworkPacket, NetworkPacket, NetworkPacket

### Community 98 - "StructureImplOptions"
Cohesion: 0.21
Nodes (6): box(), chassis(), draw_veins(), line(), plate(), start()

### Community 99 - "ControlUnit"
Cohesion: 0.20
Nodes (4): ControlUnit, JammerControlUnit, ResourceProcessingUnit, RadarControlUnit

### Community 100 - ".load"
Cohesion: 0.20
Nodes (3): UiThemeTest, GameSettingsTest, GameSettingsMenuTest

### Community 103 - "Step"
Cohesion: 0.27
Nodes (5): Step, CastStep, FilterStep, ModifyStep, TerminateStep

### Community 105 - "NetworkStructureLevel"
Cohesion: 0.14
Nodes (9): ProcessorLevel, LEVEL_1, LEVEL_2, LEVEL_3, NetworkStructureLevel, LEVEL_1, LEVEL_2, LEVEL_3 (+1 more)

### Community 107 - "TokenTable"
Cohesion: 0.08
Nodes (14): ContextImpl, EntityFactory, TokenTable, WaveState, LogComponentTest, SessionTest, LegacyToken, SerializationSystemTest (+6 more)

### Community 109 - "com.mixfa.freq_wars.api.model.NetworkPacket"
Cohesion: 0.20
Nodes (8): MovableComponent, State, ARRIVED, IDLE, MOVING, STUCK, UNREACHABLE, WAITING_FOR_ROUTE

### Community 110 - "WireEditController"
Cohesion: 0.21
Nodes (5): WireEditController, HandleKind, CORNER, SEGMENT, TileSelector

### Community 112 - "PortObjectMapImpl"
Cohesion: 0.10
Nodes (5): ConnectionsDependent, BalancingData, PortObjectMap, PortObjectMapImpl, Utils

### Community 114 - "DamageSystemTest.java"
Cohesion: 0.09
Nodes (9): RadarEvent, TargetsEvent, TickClock, DamageSystem, HealthSystem, RadarSystem, RadarTargetImpl, ResourceConsumerComponent (+1 more)

### Community 115 - "NetworkPacket"
Cohesion: 0.17
Nodes (6): RoutingType, ROUTE, SKIP, NetworkPacket, ByType, MyRoutingPredicate

### Community 116 - "District"
Cohesion: 0.33
Nodes (5): District, ARCHIVE, EXCHANGE, GARRISON, VAULT

### Community 118 - "ControlUnitComponent"
Cohesion: 0.29
Nodes (3): ControlUnitComponent, ControlUnitImpl, RadarControlUnitImpl

### Community 119 - "resource_icons.py"
Cohesion: 0.20
Nodes (10): scripts, compile, compile-tests, lint, package, pretest, test, vscode:prepublish (+2 more)

### Community 120 - "NetworkEditManipulationMenu"
Cohesion: 0.12
Nodes (5): AvgCounter, CloudStorageStructureImpl, NetworkEditManipulationMenu, ConfigureButton, SettingsCandidate

### Community 121 - "InventoryMenu"
Cohesion: 0.16
Nodes (3): InventoryMenu, TransferPopup, TransferPopupTest

### Community 124 - "com.badlogic.gdx.graphics.OrthographicCamera"
Cohesion: 0.09
Nodes (14): AtlasManagerSystem, Texture, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, PLAYER, ROBOT (+6 more)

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
Cohesion: 0.09
Nodes (9): RoutingSettings, ChannelDataEditor, ChannelStats, OptionSubmenus, MenuOption, OptionSubmenu, Parsed, RoutingSettingsEditor (+1 more)

### Community 129 - ".tile"
Cohesion: 0.15
Nodes (6): LogicContextSystem, EnemySystemTest, WorkloadProvider, WorkloadProvider, WorkloadProvider, NavigationBenchmark

### Community 132 - "NotificationDisplay"
Cohesion: 0.07
Nodes (13): NotificationType, BAD, GOOD, INFO, RecoverableAction, RecoverableGameException, NotificationSink, ErrorDisplay (+5 more)

### Community 133 - "StructureControlImpl"
Cohesion: 0.10
Nodes (3): StructureLinking, StructureControlImpl, NetworkTopology

### Community 136 - "GameImpl"
Cohesion: 0.25
Nodes (7): FractalType, DomainWarpIndependent, DomainWarpProgressive, FBm, None, PingPong, Ridged

### Community 137 - "ProductionPanel"
Cohesion: 0.10
Nodes (9): WorkloadProvider, ProductionPanel, Overlay, EMISSION, LINKS, LOGISTICS, OFF, POWER (+1 more)

### Community 139 - "ModuleFilter"
Cohesion: 0.25
Nodes (6): ModuleFilter, ADVANCED, ALL, BASIC, CURRENT, QUANTUM

### Community 141 - "EnemyType"
Cohesion: 0.29
Nodes (6): EnemyType, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, ROBOT

### Community 145 - "Utils"
Cohesion: 0.33
Nodes (5): CellularDistanceFunction, Euclidean, EuclideanSq, Hybrid, Manhattan

### Community 146 - "GameEvents"
Cohesion: 0.33
Nodes (3): GameEvents, MovementKeysTest, PlayerSystemTest

### Community 148 - "ProcessingModule"
Cohesion: 0.50
Nodes (4): ProcessingModule, ADVANCED_LOGIC_MODULE, BASIC_SYNTHESIS_MODULE, QUANTUM_DECRYPTOR_MODULE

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

### Community 170 - "PacketHandler"
Cohesion: 0.15
Nodes (4): Behavior, PacketHandler, PacketHandlerWrapper, ProcessorImpl

### Community 171 - "MapSystem"
Cohesion: 0.11
Nodes (6): GameConstants, MapSystem, MovingSystem, PositionType, DYNAMIC, STATIC

## Knowledge Gaps
- **226 isolated node(s):** `LEVEL_1`, `LEVEL_2`, `LEVEL_3`, `LEVEL_1`, `LEVEL_2` (+221 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 667 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **67 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `StructureControl` connect `StructureControl` to `DefaultImplTest`, `com.mixfa.freq_wars.api.model.ResourceToken`, `DefaultImpl.java`, `NetworkEditMenu.java`, `StructureImplOptions`, `com.mixfa.freq_wars.api.model.NetworkPacket`, `ConnectionSelectData`, `SimpleStructure`, `list`, `lombok.Getter`, `PubSubRoutingTest.java`, `ResourceProcessorComponent`, `com.mixfa.freq_wars.api.enumeration.ResourceType`, `Jammer`, `Processor`, `.placementAndCreatorRegistrationAreScopedToOneEngine`, `Game`, `GameCtx.java`, `PacketReceivedResult`, `ResourceData`, `PacketRoutingPredicate`, `.publish`, `ControlUnit`, `NetworkStructureLevel`, `TokenTable`, `RoutingObserver`, `NetworkPacket`, `RoutingSettingsEditor`, `NotificationDisplay`, `StructureControlImpl`, `.onPacketReceived`, `AllEnabled`, `PacketHandler`?**
  _High betweenness centrality (0.103) - this node is a cross-community bridge._
- **What connects `LEVEL_1`, `LEVEL_2`, `LEVEL_3` to the rest of the system?**
  _226 weakly-connected nodes found - possible missing edges._
- **Should `DefaultImplTest` be split into smaller, more focused modules?**
  _Cohesion score 0.1493212669683258 - nodes in this community are weakly interconnected._
- **Why does `StructureControlImpl` connect `StructureControlImpl` to `DefaultImplTest`, `com.mixfa.freq_wars.api.model.ResourceToken`, `GameConstants.java`, `NetworkEditMenu.java`, `ChannelData`, `PubSubRoutingTest`, `com.badlogic.ashley.core.Engine`, `Utils`, `.entity`, `SimpleStructure`, `com.esotericsoftware.kryo.Kryo`, `.extractId`, `PortsImpl`, `PortView`, `org.junit.jupiter.api.Test`, `StructureControl`, `list`, `lombok.Getter`, `PubSubRoutingTest.java`, `com.mixfa.freq_wars.api.enumeration.ResourceType`, `NetworkStructData`, `SerializationSystem`, `com.badlogic.ashley.core.Entity`, `StructureSystem`, `.publish`, `com.mixfa.freq_wars.api.enumeration.StructureType`, `.render`, `function`, `NetworkStructureLevel`, `TokenTable`, `PortObjectMapImpl`, `RoutingSettingsEditor`, `.onPacketReceived`, `PacketHandler`?**
  _High betweenness centrality (0.056) - this node is a cross-community bridge._
- **Should `com.mixfa.freq_wars.api.model.ResourceToken` be split into smaller, more focused modules?**
  _Cohesion score 0.08108108108108109 - nodes in this community are weakly interconnected._
- **Why does `FastNoiseLite` connect `FastNoiseLite` to `StructureSystem`, `EntityRenderingSystem`, `.FastFloor`, `.generateWorld`, `Vector3`, `NoiseType`, `RoutingTargetSelector`, `Category`, `GameImpl`, `Utils`, `District`, `MapSystem`?**
  _High betweenness centrality (0.048) - this node is a cross-community bridge._
- **Should `GameConstants.java` be split into smaller, more focused modules?**
  _Cohesion score 0.08514013749338974 - nodes in this community are weakly interconnected._