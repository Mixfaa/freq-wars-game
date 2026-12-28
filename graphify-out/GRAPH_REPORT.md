# Graph Report - freq-wars-game  (2026-12-28)

## Corpus Check
- 322 files · ~98,222 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 54 file(s) not represented in the graph (top: (none) 15, .ttf 15, .jar 5)

## Summary
- 3134 nodes · 9851 edges · 154 communities (86 shown, 68 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 1045 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `0b17dd5c`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- EntryPoint
- GameEvents
- StructureType
- ResourceToken
- DefaultImpl
- com.badlogic.gdx.graphics.OrthographicCamera
- EnemyType
- PortsImpl
- Utils
- NetworkPacket
- StructureComponent
- WorldMapTile
- GameEngineWrapper
- SettingsWindowManager
- NetworkEditMenu.java
- Copyable
- ResourceType
- ControlUnit
- Timer
- com.mixfa.freq_wars.api.network.StructureControl
- .place
- .extractId
- PacketStream
- StructurePrice
- ResourceToken
- com.badlogic.ashley.core.Engine
- .open
- StructureDefinition
- DefaultImplTest
- StructureImplOptions
- StructureInfo
- StructureFactory
- ResourceConversion
- ScriptLibrary.java
- .setup
- DefaultImpl
- StartupHelper.java
- .extractId
- StructureControlImpl
- NetworkRouterImpl
- ResourceProcessorComponent
- Node
- FastNoiseLite
- UIRenderingSystem
- SystemsContainer
- NavigationGrid
- .FastFloor
- MovementKeys
- EntityFactory
- SerializationSystem
- NotificationDisplay
- org.junit.jupiter.api.Test
- .extractId
- .keywords
- Utils
- ResourceTokenImpl
- PortObjectMapImpl
- EntityRenderingSystem
- NetworkModel
- StructureSettings
- Processor
- Vector3
- .write
- .render
- .label
- NetworkModel
- later/NetworkRouterImpl.java
- com.badlogic.ashley.core.Entity
- NoiseType
- .getWorldMapComponent
- WorkloadProvider
- NetworkDataEditMenuRenderer.java
- RoutingTargetSelector
- AtlasManagerSystem
- lombok.RequiredArgsConstructor
- JShellNameClassResolver
- ProductionPanel
- .entity
- WorldMapComponent
- NetworkDataEditMenuRenderer.java
- GameCtx.java
- .placementAndCreatorRegistrationAreScopedToOneEngine
- CodeLoadingSystem
- ResourceProcessorComponent
- .enemy
- NoiseType
- MovingSystem
- .required
- com.mixfa.freq_wars.api.model.NetworkPacket
- WebSocketLoggerImpl
- OpeningGuide
- TacticalMap
- InventoryMenu
- DefaultImplTest.java
- Technology
- NetworkLinkTest
- RoutingTargetSelector
- compilerOptions
- .onPacketReceived
- .render
- Texture
- StructureSystem
- .setId
- .updateConnections
- FractalType
- .shouldDamage
- ContextMenuTest.java
- .headlessSessionDeliversCommittedEventsAndEvaluatesLiveObjectives
- SimpleStructure
- LazyImpl
- Game
- WeaponStat
- resource_icons.py
- GameLoopTest
- .extractId
- PacketDispatcher.java
- SwordSwingComponent
- Category
- NetworkNodeGraphTest
- contributes
- JShellObjectStore.java
- StructureUpdateSystem
- Lwjgl3Launcher.java
- .balancingNotificationRepairsOnlyOnceAndKeepsToken
- GameImpl
- com.esotericsoftware.kryo.Kryo
- nativeimage.gradle
- settings.gradle
- GameEngineWrapper
- State
- RollingMetric
- NetworkEditManipulationMenu.java
- Phase
- .render
- NameComponent
- MapSystem

## God Nodes (most connected - your core abstractions)
1. `StructureControl` - 123 edges
2. `StructureControlImpl` - 99 edges
3. `FastNoiseLite` - 82 edges
4. `ResourceToken` - 80 edges
5. `ResourceType` - 73 edges
6. `NetworkModel` - 70 edges
7. `MapSystem` - 70 edges
8. `StructureSystem` - 67 edges
9. `StructureComponent` - 64 edges
10. `GameImpl` - 61 edges

## Surprising Connections (you probably didn't know these)
- `NetworkRouterImpl` --implements--> `NetworkRouter`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/wire/NetworkRouterImpl.java → api/src/main/java/com/mixfa/freq_wars/api/network/NetworkRouter.java
- `EnemyComponent` --references--> `EnemyType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/enemy/component/EnemyComponent.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/EnemyType.java
- `PlayerComponent` --references--> `ResourceType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/player/component/PlayerComponent.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ResourceType.java
- `ControlUnitComponent` --references--> `BooleanData`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/controlunit/ControlUnitComponent.java → api/src/main/java/com/mixfa/freq_wars/api/nsdata/NetworkStructData.java
- `NetworkRouterImpl` --references--> `NetworkModel`  [EXTRACTED]
  recovered-routing/later/NetworkRouterImpl.java → core/src/main/java/com/mixfa/freq_wars/internal/logic/wire/model/NetworkModel.java

## Import Cycles
- None detected.

## Communities (154 total, 68 thin omitted)

### Community 1 - "GameEvents"
Cohesion: 0.14
Nodes (6): AnimationSystem, GameEvents, Subscription, ProductionStats, FloatingCombatText, Popup

### Community 2 - "StructureType"
Cohesion: 0.14
Nodes (13): StructureType, BATTERY, CLOUD_STORAGE, DATABASE, FUSION_REACTOR, HEALER, JAMMER, MINER (+5 more)

### Community 3 - "ResourceToken"
Cohesion: 0.07
Nodes (24): BiFunctionToConsumer, Context, Bufferer, Conditional, Builder, TakeAll, ResourceTokenStream, Builder (+16 more)

### Community 4 - "DefaultImpl"
Cohesion: 0.09
Nodes (13): DefaultImpl, CloudStorageRouter, EqualSplitRouter, LocalStorage, OnDemandRouter, ResourceRouter, RoundRobinRouter, Service (+5 more)

### Community 6 - "EnemyType"
Cohesion: 0.11
Nodes (9): EnemyType, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, ROBOT, LinearDamageScaleFunction, EnemyFactory (+1 more)

### Community 8 - "Utils"
Cohesion: 0.08
Nodes (17): GameConstants, DamageScaleFunction, EntityDamagePredicate, DamageComponent, EnemyComponent, ComponentPrototypes, HealingComponent, HealthComponent (+9 more)

### Community 9 - "NetworkPacket"
Cohesion: 0.09
Nodes (10): RoutingType, DO_NOT_ROUTE, ROUTE, SKIP, PacketRoutingPredicate, AllPackets, ByType, NonResourcePackets (+2 more)

### Community 10 - "StructureComponent"
Cohesion: 0.19
Nodes (3): EscapeKeyInput, UiUtils, NotificationColors

### Community 11 - "WorldMapTile"
Cohesion: 0.08
Nodes (8): EmptyTile, EnemySpawner, instance, EntityContainer, EntityContainerControl, Obstacle, instance, OreDeposit

### Community 12 - "GameEngineWrapper"
Cohesion: 0.09
Nodes (5): GameEngineWrapper, GameScreen, MainGameScreen, PauseGameScreen, PlayGameScreen

### Community 13 - "SettingsWindowManager"
Cohesion: 0.17
Nodes (3): SettingsWindow, Impl, SettingsWindowManager

### Community 14 - "NetworkEditMenu.java"
Cohesion: 0.10
Nodes (3): CodeExecutionSystem, Completions, CodeExecutionSystemTest

### Community 15 - "Copyable"
Cohesion: 0.07
Nodes (18): Copyable, NetworkStructData, BalancingData, BooleanData, DataType, BALANCING, BOOLEAN, CONNECTIONS (+10 more)

### Community 17 - "ResourceType"
Cohesion: 0.08
Nodes (22): ResourceType, CAPACITOR, CIRCUIT_BOARD, COIL, COMPILED_SCRIPT, CRYPTO_HASH, DECRYPTED_MINDS, EXECUTABLE_CODE (+14 more)

### Community 18 - "ControlUnit"
Cohesion: 0.18
Nodes (5): ControlUnit, RadarControlUnit, ControlUnitComponent, ControlUnitImpl, RadarControlUnitImpl

### Community 19 - "Timer"
Cohesion: 0.18
Nodes (3): SimpleDuration, Timer, ErrorDisplay

### Community 22 - ".extractId"
Cohesion: 0.05
Nodes (10): TickClock, Flags, DamageSystem, Separation, RadarSystem, RadarTargetImpl, SpatialIndex, SpatialQuery (+2 more)

### Community 23 - "PacketStream"
Cohesion: 0.17
Nodes (9): PacketStream, ResourceTokenStreamV3Impl, Step, CastStep, FilterStep, ModifyStep, TerminateStep, BalancingMiner (+1 more)

### Community 24 - "StructurePrice"
Cohesion: 0.08
Nodes (22): StructurePrice, BATTERY, FUSION_REACTOR, HEALER, INSTALL_MODULE, JAMMER, MINER, MINER_UPGRADE (+14 more)

### Community 25 - "ResourceToken"
Cohesion: 0.08
Nodes (30): eslint, ts-loader, @types/mocha, @types/node, @types/vscode, typescript, typescript-eslint, @vscode/test-cli (+22 more)

### Community 26 - "com.badlogic.ashley.core.Engine"
Cohesion: 0.11
Nodes (9): CombatFeature, WorkloadProviderImpl, Simulation, SimulationFeature, EconomyFeature, ProductionFeature, PlayerSystem, WeaponSystem (+1 more)

### Community 27 - ".open"
Cohesion: 0.30
Nodes (3): ContextMenu, Option, FontTest

### Community 28 - "StructureDefinition"
Cohesion: 0.07
Nodes (23): StructureDefinition, Assembler, BATTERY, BIG, Category, BASE, DEFENSE, ENERGY (+15 more)

### Community 29 - "DefaultImplTest"
Cohesion: 0.10
Nodes (5): InitializableSystem, PowerSystem, Grid, DefaultImplTest, Structure

### Community 30 - "StructureImplOptions"
Cohesion: 0.16
Nodes (6): Jammer, Radar, StructureImplOptions, Catalog, Deployment, Option

### Community 31 - "StructureInfo"
Cohesion: 0.20
Nodes (6): DefaultEnemyLogic, EnemyLogic, LogicContext, StructureInfo, LogicContextSystem, UpdatableLogicContext

### Community 32 - "StructureFactory"
Cohesion: 0.20
Nodes (11): Objective, Build, Deposit, Destination, Focus, Progress, Recipes, Status (+3 more)

### Community 33 - "ResourceConversion"
Cohesion: 0.07
Nodes (24): ResourceProcessingUnit, ResourceConversion, ANALYZE_METADATA, ASSEMBLE_BOARDS, BUILD_CAPACITOR, COMPILE_SCRIPT, DECOMPILE_EXECUTABLE, DECRYPT_IDENTITY (+16 more)

### Community 36 - "DefaultImpl"
Cohesion: 0.09
Nodes (8): RadarBroadcaster, UseRouter, ContextImpl, NetworkPacket, PacketReceivedResult, PROCESSED, SKIPPED, StructureControl

### Community 42 - "Node"
Cohesion: 0.07
Nodes (5): NetworkNodeGraph, Node, NetworkGraphTest, NetworkNodeGraph, Node

### Community 45 - "SystemsContainer"
Cohesion: 0.13
Nodes (9): BigMinerDeployMenu, InstallProcessorModule, InventoryMenu, PowerMenu, RenderableMenu, SetProcessorConversionMenu, StructureCreateMenu, SystemsContainer (+1 more)

### Community 47 - ".FastFloor"
Cohesion: 0.19
Nodes (3): ScriptEditor, CompletionMenu, SuggestionResponse

### Community 51 - "EntityFactory"
Cohesion: 0.16
Nodes (6): EntityFactory, LogComponentTest, SerializationSystemTest, CloudStorageSystem, CloudStorageSystem, ConfigureButtonTest

### Community 52 - "SerializationSystem"
Cohesion: 0.19
Nodes (4): SerializationSystem, LegacyStock, REMOVED, SaveRecoverMenu

### Community 53 - "NotificationDisplay"
Cohesion: 0.11
Nodes (11): NotificationType, BAD, GOOD, INFO, RecoverableAction, RecoverableGameException, NotificationSink, NotificationDisplay (+3 more)

### Community 54 - "org.junit.jupiter.api.Test"
Cohesion: 0.13
Nodes (6): SimulationTest, NetworkPacket, MovingSystemTest, NetworkGraphTest, MovementKeysTest, ScriptHoverTest

### Community 56 - ".keywords"
Cohesion: 0.25
Nodes (6): ElementDocumentation, ScriptHover, CallSite, Result, SignatureResult, Target

### Community 57 - "Utils"
Cohesion: 0.05
Nodes (8): LogicEntitySystem, QolSystem, JammerControlUnitImpl, EnemySystem, ResourceConsumerComponent, CloudStorageComponent, Utils, RadarSystemTest

### Community 58 - "ResourceTokenImpl"
Cohesion: 0.12
Nodes (5): GameException, TokenTable, ResourceTokenImpl, SessionTest, LegacyToken

### Community 59 - "PortObjectMapImpl"
Cohesion: 0.06
Nodes (9): ConnectionsDependent, PortObjectMap, PortObjectMapImpl, Utils, IterableMapper, Itr, RectanglePositionsIterable, Iterator<> (+1 more)

### Community 61 - "NetworkModel"
Cohesion: 0.18
Nodes (8): DomainWarpType, BasicGrid, OpenSimplex2, OpenSimplex2Reduced, RotationType3D, ImproveXYPlanes, ImproveXZPlanes, None

### Community 63 - "Processor"
Cohesion: 0.19
Nodes (3): Processor, CoordsFunctions, CoordsFunction

### Community 68 - ".label"
Cohesion: 0.20
Nodes (3): ProductionTreeTable, ProductionTreeTableTest, CloudStorageSystem

### Community 71 - "com.badlogic.ashley.core.Entity"
Cohesion: 0.06
Nodes (12): record(), OutpostComponent, District, ARCHIVE, EXCHANGE, GARRISON, VAULT, MinerComponent (+4 more)

### Community 72 - "NoiseType"
Cohesion: 0.22
Nodes (7): NoiseType, Cellular, OpenSimplex2, OpenSimplex2S, Perlin, Value, ValueCubic

### Community 73 - ".getWorldMapComponent"
Cohesion: 0.27
Nodes (3): PositionType, DYNAMIC, STATIC

### Community 75 - "NetworkDataEditMenuRenderer.java"
Cohesion: 0.10
Nodes (8): CopypasteBuffer, NetworkDataEditMenuRenderer, MenuOption, OptionSubmenu, OptionSubmenusCache, ParsedOptionSubmenus, SettingsWindow.Impl, StructureIcons

### Community 76 - "RoutingTargetSelector"
Cohesion: 0.15
Nodes (12): activate(), classNameDefaults, classTemplateLabels, classTemplates, debugChannel, findFileRecursive(), gameApiCompletions, gameApiTypes (+4 more)

### Community 78 - "lombok.RequiredArgsConstructor"
Cohesion: 0.12
Nodes (10): MinerLevel, LEVEL_1, LEVEL_2, LEVEL_3, NetworkStructureLevel, LEVEL_1, LEVEL_2, LEVEL_3 (+2 more)

### Community 80 - "ProductionPanel"
Cohesion: 0.18
Nodes (7): ProductionPanel, Overlay, LINKS, LOGISTICS, OFF, POWER, WORKLOAD

### Community 81 - ".entity"
Cohesion: 0.12
Nodes (4): DamageSystemTest, PlayerSystemTest, RecoveryTest, SpatialIndexTest

### Community 83 - "NetworkDataEditMenuRenderer.java"
Cohesion: 0.07
Nodes (3): Ports, findNext(), RoutingData()

### Community 84 - "GameCtx.java"
Cohesion: 0.14
Nodes (9): Behavior, GameCtx, Structure, Modificators, Logger, PacketHandler, PacketHandlerWrapper, Helper (+1 more)

### Community 85 - ".placementAndCreatorRegistrationAreScopedToOneEngine"
Cohesion: 0.16
Nodes (3): NavigationGridTest, Visit, FoundryTest

### Community 87 - "ResourceProcessorComponent"
Cohesion: 0.16
Nodes (6): ProcessorLevel, LEVEL_1, LEVEL_2, LEVEL_3, ResourceProcessorComponent, ResourceProcessingUnitImpl

### Community 89 - "NoiseType"
Cohesion: 0.21
Nodes (6): box(), chassis(), draw_veins(), line(), plate(), start()

### Community 92 - ".required"
Cohesion: 0.25
Nodes (4): ProcessingModule, ADVANCED_LOGIC_MODULE, BASIC_SYNTHESIS_MODULE, QUANTUM_DECRYPTOR_MODULE

### Community 94 - "WebSocketLoggerImpl"
Cohesion: 0.12
Nodes (3): WebSocketLoggerImpl, WsLogConsumer, LogicIteratingSystem

### Community 99 - "DefaultImplTest.java"
Cohesion: 0.05
Nodes (10): GameEvent, LogComponent, ResearchSystem, WorldGenerator, WorldMapTile, AscensionSystem, CloudStorageSystem, StructureSystem (+2 more)

### Community 100 - "Technology"
Cohesion: 0.12
Nodes (12): PROCESSOR, PROCESSOR, Technology, ASCENSION, AUTOMATION, ELECTRONICS, FUSION, LOGIC (+4 more)

### Community 101 - "NetworkLinkTest"
Cohesion: 0.23
Nodes (3): NetworkLinkTest, CloudStorageSystem, NetworkPacket

### Community 102 - "RoutingTargetSelector"
Cohesion: 0.07
Nodes (13): Routed, RoutedNetworkPacket, Impl, RoutedResourceToken, WrappedNetworkPacket, NetworkRouter, RoutingTargetSelector, AnyTarget (+5 more)

### Community 103 - "compilerOptions"
Cohesion: 0.20
Nodes (10): scripts, compile, compile-tests, lint, package, pretest, test, vscode:prepublish (+2 more)

### Community 105 - ".onPacketReceived"
Cohesion: 0.15
Nodes (6): JammerControlUnit, RadarEvent, TargetsEvent, RadarTarget, NearestTargetJammer, StructureCreators

### Community 107 - "Texture"
Cohesion: 0.25
Nodes (8): Texture, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, PLAYER, ROBOT, SWORD

### Community 108 - "StructureSystem"
Cohesion: 0.22
Nodes (8): CellularReturnType, CellValue, Distance, Distance2, Distance2Add, Distance2Div, Distance2Mul, Distance2Sub

### Community 110 - ".updateConnections"
Cohesion: 0.22
Nodes (6): webpack, webpack@^5.107.2, buildNumber, extensionConfig, path, webpack

### Community 111 - "FractalType"
Cohesion: 0.22
Nodes (8): compilerOptions, lib, module, rootDir, sourceMap, strict, target, types

### Community 114 - ".headlessSessionDeliversCommittedEventsAndEvaluatesLiveObjectives"
Cohesion: 0.29
Nodes (7): PowerComponent, Consumer, Generator, Priority, ESSENTIAL, INDUSTRIAL, LAB

### Community 115 - "SimpleStructure"
Cohesion: 0.12
Nodes (4): SimpleStructure, StructureFactory, ElectricalEquipment, INSTANCE

### Community 117 - "Game"
Cohesion: 0.12
Nodes (5): Game, Object, AllEnabled, CloudStorageStructureImpl, UpgradeStructureMenu

### Community 118 - "WeaponStat"
Cohesion: 0.24
Nodes (4): Weapon, SWORD, WeaponStat, WeaponStatImpl

### Community 119 - "resource_icons.py"
Cohesion: 0.25
Nodes (7): FractalType, DomainWarpIndependent, DomainWarpProgressive, FBm, None, PingPong, Ridged

### Community 120 - "GameLoopTest"
Cohesion: 0.13
Nodes (5): GameLoop, GameLoopTest, EntitySystem, LogicEntitySystem, EntitySystem

### Community 122 - ".extractId"
Cohesion: 0.29
Nodes (7): State, ARRIVED, IDLE, MOVING, STUCK, UNREACHABLE, WAITING_FOR_ROUTE

### Community 125 - "Category"
Cohesion: 0.33
Nodes (5): CellularDistanceFunction, Euclidean, EuclideanSq, Hybrid, Manhattan

### Community 128 - "contributes"
Cohesion: 0.40
Nodes (5): TransformType3D, DefaultOpenSimplex2, ImproveXYPlanes, ImproveXZPlanes, None

### Community 130 - "JShellObjectStore.java"
Cohesion: 0.40
Nodes (5): contributes, commands, keybindings, menus, webview/title

### Community 133 - "Lwjgl3Launcher.java"
Cohesion: 0.16
Nodes (3): Lwjgl3Launcher, MainProxy, StartupHelper

### Community 135 - ".balancingNotificationRepairsOnlyOnceAndKeepsToken"
Cohesion: 0.67
Nodes (3): generator-code, dependencies, generator-code@^1.12.0

### Community 137 - "com.esotericsoftware.kryo.Kryo"
Cohesion: 0.17
Nodes (8): TextureComponent, EnumSerializer, EnumSerializer, EnumSerializer, EntitySerializer, StructureComponentSerializer, TextureSerializer, TokenSerializer

### Community 139 - "nativeimage.gradle"
Cohesion: 0.67
Nodes (3): overrides, diff, serialize-javascript

### Community 150 - "State"
Cohesion: 0.40
Nodes (5): State, APPROACHING, ATTACKING, DEAD, SEARCHING

### Community 152 - "NetworkEditManipulationMenu.java"
Cohesion: 0.12
Nodes (3): AvgCounter, NetworkEditManipulationMenu, ConfigureButton

### Community 153 - "Phase"
Cohesion: 0.20
Nodes (9): Phase, COMPLETE, DEFENSE, FRAME, MINDS, NETWORK, QUANTUM, READY (+1 more)

### Community 167 - "MapSystem"
Cohesion: 0.16
Nodes (3): HealthSystem, MapSystem, WorldStatus

## Knowledge Gaps
- **209 isolated node(s):** `ASCENSION`, `AUTOMATION`, `ELECTRONICS`, `FUSION`, `LOGIC` (+204 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 625 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **68 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `StructureControlImpl` connect `StructureControlImpl` to `PortsImpl`, `Utils`, `Copyable`, `DefaultImplTest`, `DefaultImpl`, `.extractId`, `ResourceProcessorComponent`, `EntityFactory`, `.extractId`, `Utils`, `PortObjectMapImpl`, `StructureSettings`, `.render`, `com.badlogic.ashley.core.Entity`, `NetworkDataEditMenuRenderer.java`, `lombok.RequiredArgsConstructor`, `.entity`, `NetworkDataEditMenuRenderer.java`, `GameCtx.java`, `com.mixfa.freq_wars.api.model.NetworkPacket`, `DefaultImplTest.java`, `NetworkLinkTest`, `com.mixfa.freq_wars.api.model.ResourceToken`, `SimpleStructure`, `PacketDispatcher.java`, `GameImpl`, `com.esotericsoftware.kryo.Kryo`?**
  _High betweenness centrality (0.069) - this node is a cross-community bridge._
- **What connects `ASCENSION`, `AUTOMATION`, `ELECTRONICS` to the rest of the system?**
  _209 weakly-connected nodes found - possible missing edges._
- **Should `EntryPoint` be split into smaller, more focused modules?**
  _Cohesion score 0.08669354838709678 - nodes in this community are weakly interconnected._
- **Why does `StructureControl` connect `DefaultImpl` to `ResourceToken`, `DefaultImpl`, `PortsImpl`, `NetworkPacket`, `PacketStream`, `StructureImplOptions`, `ResourceConversion`, `StructureControlImpl`, `lombok.RequiredArgsConstructor`, `NetworkDataEditMenuRenderer.java`, `GameCtx.java`, `ResourceProcessorComponent`, `DefaultImplTest.java`, `RoutingTargetSelector`, `.onPacketReceived`, `SimpleStructure`?**
  _High betweenness centrality (0.053) - this node is a cross-community bridge._
- **Should `GameEvents` be split into smaller, more focused modules?**
  _Cohesion score 0.1383399209486166 - nodes in this community are weakly interconnected._
- **Why does `SystemsContainer` connect `SystemsContainer` to `EntryPoint`, `com.badlogic.gdx.graphics.OrthographicCamera`, `StructureComponent`, `GameEngineWrapper`, `Timer`, `UIRenderingSystem`, `.FastFloor`, `SerializationSystem`, `NotificationDisplay`, `.render`, `NetworkModel`, `com.badlogic.ashley.core.Entity`, `NetworkDataEditMenuRenderer.java`, `ProductionPanel`, `OpeningGuide`, `TacticalMap`, `DefaultImplTest.java`, `LazyImpl`, `Game`, `StructureUpdateSystem`, `GameImpl`, `NetworkEditManipulationMenu.java`, `MapSystem`?**
  _High betweenness centrality (0.050) - this node is a cross-community bridge._
- **Should `StructureType` be split into smaller, more focused modules?**
  _Cohesion score 0.14285714285714285 - nodes in this community are weakly interconnected._