# Graph Report - freq-wars-game  (2026-12-28)

## Corpus Check
- 326 files · ~103,191 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 54 file(s) not represented in the graph (top: (none) 15, .ttf 15, .jar 5)

## Summary
- 3230 nodes · 10118 edges · 161 communities (94 shown, 67 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 1106 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `a37a0ca1`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- CommandPaletteMenu
- com.badlogic.ashley.core.Engine
- com.mixfa.freq_wars.api.network.StructureControl
- PositionComponent
- ResourceConversion
- EnemyType
- Context
- BuildBar.java
- StructureUpdateSystem
- StructureSystem
- NetworkEditManipulationMenu.java
- SystemsContainer
- Game
- WorldSpatialIndex
- DefaultImpl
- NetworkDataEditMenuRenderer.java
- Game
- org.junit.jupiter.api.Test
- .onPacketReceived
- com.mixfa.freq_wars.api.network.StructureControl
- StructureDefinition
- EntryPoint
- ResourceToken
- GameImpl
- .tile
- com.badlogic.ashley.core.Engine
- .open
- com.badlogic.ashley.core.Entity
- DefaultImplTest
- com.badlogic.ashley.core.Component
- MinerLevel
- org.junit.jupiter.api.Test
- NetworkModel
- MapSystem
- CyberTheme.java
- NetworkStructData
- StartupHelper.java
- .consumePress
- .render
- ResourceProcessorComponent
- FastNoiseLite
- GameCtx.java
- lombok.Getter
- StructureDefinition
- RoutingTargetSelector
- GameEngineWrapper
- com.mixfa.freq_wars.api.enumeration.ResourceType
- StructureControlImpl
- UIRenderingSystem
- com.esotericsoftware.kryo.Kryo
- WebSocketLoggerImpl
- NetworkRouterImpl
- .extractId
- MainGameScreen
- .createSystems
- EntryPoint
- RollingMetric
- EntityRenderingSystem
- com.badlogic.ashley.core.Engine
- StructureSettings
- com.mixfa.freq_wars.api.enumeration.StructureType
- Jammer
- TokenTable
- .generateWorld
- EntityFactory
- Ports
- .enemy
- EntityRenderingSystem
- Node
- Vector3
- DefaultImplTest.java
- .open
- NoiseType
- lombok.RequiredArgsConstructor
- Processor
- GameEngineWrapper
- EnemySystem.java
- .generateWorld
- NetworkDataEditMenuRenderer.java
- GameCtx.java
- .coreLinksSurviveRecovery
- PacketRoutingPredicate
- Builder
- StructureComponent.java
- EnemySystem
- WorkloadProviderImpl
- NameComponent
- com.badlogic.gdx.graphics.OrthographicCamera
- com.badlogic.gdx.graphics.Color
- ResourceProcessingSystem
- .balancingNotificationRepairsOnlyOnceAndKeepsToken
- TacticalMap
- StructureImplOptions
- NetworkEditManipulationMenu.java
- Technology
- Lwjgl3Launcher.java
- RoutingTargetSelector
- compilerOptions
- InventoryMenu
- NetworkNodeGraphTest
- AtlasManagerSystem
- PacketHandlerWrapper
- ErrorDisplay.java
- com.mixfa.freq_wars.api.model.NetworkPacket
- AscensionSystem
- RoutingTargetSelector
- RoutingSettings
- StartupHelper
- ResourceProcessorComponent
- .shouldDamage
- LazyImpl
- Game
- TickTimer
- resource_icons.py
- District
- .extractId
- com.badlogic.ashley.core.EntitySystem
- Radar
- Category
- NetworkNodeGraphTest
- getMethodParameters
- .requiredStock
- SerializationSupport
- WorkloadProvider
- build.gradle
- Lwjgl3Launcher.java
- StartupHelper
- ConnectionsDependent
- GameImpl
- .balancingNotificationRepairsOnlyOnceAndKeepsToken
- NetworkStructureLevel
- ProductionPanelTest
- Utils
- Category
- Utils
- ResourceProcessorComponent
- District
- PowerComponent
- CyberTheme.java
- com.mixfa.freq_wars.api.network.PacketHandler
- .setId
- .installFeatures

## God Nodes (most connected - your core abstractions)
1. `StructureControlImpl` - 124 edges
2. `StructureControl` - 85 edges
3. `FastNoiseLite` - 84 edges
4. `NetworkModel` - 72 edges
5. `MapSystem` - 67 edges
6. `ResourceType` - 62 edges
7. `StructureSystem` - 59 edges
8. `StructureDefinition` - 57 edges
9. `PositionComponent` - 56 edges
10. `GameImpl` - 56 edges

## Surprising Connections (you probably didn't know these)
- `PlayerComponent` --references--> `ResourceType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/player/component/PlayerComponent.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ResourceType.java
- `ControlUnitComponent` --references--> `BooleanData`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/controlunit/ControlUnitComponent.java → api/src/main/java/com/mixfa/freq_wars/api/nsdata/NetworkStructData.java
- `EnemySystem` --references--> `TickClock`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/enemy/EnemySystem.java → api/src/main/java/com/mixfa/freq_wars/api/time/TickClock.java
- `NetworkEditManipulationMenu` --references--> `ProcessingModule`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/ui/NetworkEditManipulationMenu.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ProcessingModule.java
- `NetworkEditManipulationMenu` --references--> `ResourceConversion`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/ui/NetworkEditManipulationMenu.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ResourceConversion.java

## Import Cycles
- None detected.

## Communities (161 total, 67 thin omitted)

### Community 0 - "CommandPaletteMenu"
Cohesion: 0.07
Nodes (13): RoutingType, ROUTE, SKIP, ContextImpl, NetworkPacket, AllPackets, ByType, NonResourcePackets (+5 more)

### Community 1 - "com.badlogic.ashley.core.Engine"
Cohesion: 0.10
Nodes (6): ResearchSystem, State, TechnologyMenu, DefaultImplTest, Structure, CloudStorageSystem

### Community 2 - "com.mixfa.freq_wars.api.network.StructureControl"
Cohesion: 0.13
Nodes (3): ConnectionSelectData, AllEnabled, CloudStorageStructureImpl

### Community 4 - "PositionComponent"
Cohesion: 0.07
Nodes (5): PositionComponent, PositionType, DYNAMIC, STATIC, Utils

### Community 5 - "ResourceConversion"
Cohesion: 0.06
Nodes (30): ControlUnit, JammerControlUnit, ResourceProcessingUnit, RadarControlUnit, ResourceConversion, ANALYZE_METADATA, ASSEMBLE_BOARDS, BUILD_CAPACITOR (+22 more)

### Community 6 - "EnemyType"
Cohesion: 0.09
Nodes (12): NotificationType, BAD, GOOD, INFO, RecoverableAction, RecoverableGameException, NotificationSink, CopypasteBuffer (+4 more)

### Community 7 - "Context"
Cohesion: 0.13
Nodes (15): Context, ResourceTokenStream, Builder, BuilderImpl, ResourceTokenStreamImpl, Step, FilterStep, ModifyStep (+7 more)

### Community 8 - "BuildBar.java"
Cohesion: 0.12
Nodes (4): BuildBar, ResourceIcons, StructureIcons, FontTest

### Community 9 - "StructureUpdateSystem"
Cohesion: 0.27
Nodes (3): MiningSystem, StructureUpdaterData, StructureUpdateSystem

### Community 10 - "StructureSystem"
Cohesion: 0.18
Nodes (6): Simulation, EconomyFeature, ProductionFeature, CloudStorageSystem, StructureSystem, NetworkFeature

### Community 11 - "NetworkEditManipulationMenu.java"
Cohesion: 0.10
Nodes (7): AvgCounter, ResourceProcessingUnitImpl, NetworkEditManipulationMenu, OptionSubmenus, MenuOption, OptionSubmenu, Parsed

### Community 12 - "SystemsContainer"
Cohesion: 0.11
Nodes (10): AscensionWindow, CommandPaletteMenu, InstallProcessorModule, PowerMenu, RenderableMenu, SetProcessorConversionMenu, StructureCreateMenu, ConfigureButton (+2 more)

### Community 13 - "Game"
Cohesion: 0.08
Nodes (18): Copyable, NetworkStructData, BalancingData, BooleanData, DataType, BALANCING, BOOLEAN, CONNECTIONS (+10 more)

### Community 14 - "WorldSpatialIndex"
Cohesion: 0.21
Nodes (7): CombatFeature, DamageSystem, Separation, PlayerSystem, WorldSpatialIndex, WeaponSystem, InventoryTransferTest

### Community 15 - "DefaultImpl"
Cohesion: 0.08
Nodes (19): Behavior, Structure, DefaultImpl, CloudStorageRouter, EqualSplitRouter, LocalStorage, NearestTargetJammer, OnDemandRouter (+11 more)

### Community 16 - "NetworkDataEditMenuRenderer.java"
Cohesion: 0.08
Nodes (5): PowerSystem, SerializationSystem, LegacyStock, REMOVED, BigMinerDeployMenu

### Community 17 - "Game"
Cohesion: 0.15
Nodes (6): Game, SimpleStructure, StructureImplOptions, Catalog, Deployment, Option

### Community 18 - "org.junit.jupiter.api.Test"
Cohesion: 0.10
Nodes (6): NetworkGraphTest, ProductionTreeTableTest, ContextMenuTest, ImprovementsTest, ScriptHoverTest, TransferPopupTest

### Community 20 - "com.mixfa.freq_wars.api.network.StructureControl"
Cohesion: 0.08
Nodes (30): eslint, ts-loader, @types/mocha, @types/node, @types/vscode, typescript, typescript-eslint, @vscode/test-cli (+22 more)

### Community 21 - "StructureDefinition"
Cohesion: 0.19
Nodes (11): Objective, Build, Deposit, Destination, Focus, Progress, Recipes, Status (+3 more)

### Community 23 - "ResourceToken"
Cohesion: 0.07
Nodes (11): GameException, BiFunctionToConsumer, Bufferer, Conditional, Builder, TakeAll, Consumable, ResourceToken (+3 more)

### Community 24 - "GameImpl"
Cohesion: 0.08
Nodes (4): GameImpl, StructureFactory, ElectricalEquipment, INSTANCE

### Community 25 - ".tile"
Cohesion: 0.13
Nodes (3): SpatialIndex, SpatialQuery, SpatialBenchmark

### Community 28 - "com.badlogic.ashley.core.Entity"
Cohesion: 0.08
Nodes (10): PortDirection, BOTH, IN, OUT, PortsImpl, EntityPortView, JammerControlUnitImpl, BatteryComponent (+2 more)

### Community 29 - "DefaultImplTest"
Cohesion: 0.10
Nodes (3): HotSwapExecutionControl, Provider, CodeExecutionSystemTest

### Community 30 - "com.badlogic.ashley.core.Component"
Cohesion: 0.12
Nodes (15): EntityDamagePredicate, DamageComponent, NameComponent, HealingComponent, PowerComponent, JammerComponent, VelocityComponent, PlayerComponent (+7 more)

### Community 31 - "MinerLevel"
Cohesion: 0.17
Nodes (8): MinerLevel, LEVEL_1, LEVEL_2, LEVEL_3, ProcessorLevel, LEVEL_1, LEVEL_2, LEVEL_3

### Community 32 - "org.junit.jupiter.api.Test"
Cohesion: 0.17
Nodes (3): ScriptEditor, CompletionMenu, SuggestionResponse

### Community 34 - "MapSystem"
Cohesion: 0.11
Nodes (5): HealthSystem, LogicContextSystem, MapSystem, MovingSystem, NavigationBenchmark

### Community 36 - "NetworkStructData"
Cohesion: 0.16
Nodes (9): PacketStream, ResourceTokenStreamV3Impl, Step, CastStep, FilterStep, ModifyStep, TerminateStep, BalancingMiner (+1 more)

### Community 37 - "StartupHelper.java"
Cohesion: 0.09
Nodes (22): ResourceType, CAPACITOR, CIRCUIT_BOARD, COIL, COMPILED_SCRIPT, CRYPTO_HASH, DECRYPTED_MINDS, EXECUTABLE_CODE (+14 more)

### Community 39 - ".consumePress"
Cohesion: 0.15
Nodes (3): SaveRecoverMenu, EscapeKeyInput, PauseGameScreen

### Community 41 - "ResourceProcessorComponent"
Cohesion: 0.14
Nodes (3): NetworkDataEditMenuRenderer, DataRenderer, SettingsWindow.Impl

### Community 43 - "GameCtx.java"
Cohesion: 0.23
Nodes (4): GameCtx, Modificators, PacketHandler, Helper

### Community 45 - "StructureDefinition"
Cohesion: 0.09
Nodes (19): StructureDefinition, Assembler, BATTERY, BIG, ControlHook, CORE, CPU, DRILL (+11 more)

### Community 47 - "RoutingTargetSelector"
Cohesion: 0.13
Nodes (6): RoutingTargetSelector, AnyTarget, CloudStorage, Enabled, FromList, Healthy

### Community 48 - "GameEngineWrapper"
Cohesion: 0.10
Nodes (5): WorldMapTile, EmptyTile, EntityContainer, EntityContainerControl, OreDeposit

### Community 49 - "com.mixfa.freq_wars.api.enumeration.ResourceType"
Cohesion: 0.15
Nodes (3): record(), ProductionTreeTable, UiUtils

### Community 50 - "StructureControlImpl"
Cohesion: 0.08
Nodes (4): StructureLinking, StructureControlImpl, TransferRequest, PacketDispatcher

### Community 51 - "UIRenderingSystem"
Cohesion: 0.06
Nodes (7): CameraControl, DepositData, OpeningGuide, ProductionPanel, TacticalMap, UIRenderingSystem, PauseState

### Community 52 - "com.esotericsoftware.kryo.Kryo"
Cohesion: 0.12
Nodes (9): TextureComponent, ResourceConsumerComponent, EnumSerializer, EnumSerializer, EnumSerializer, EntitySerializer, ResourceConsumerCompSerializer, TextureSerializer (+1 more)

### Community 53 - "WebSocketLoggerImpl"
Cohesion: 0.23
Nodes (6): ElementDocumentation, ScriptHover, CallSite, Result, SignatureResult, Target

### Community 54 - "NetworkRouterImpl"
Cohesion: 0.11
Nodes (7): Routed, RoutedNetworkPacket, Impl, RoutedResourceToken, WrappedNetworkPacket, NetworkRouter, NetworkRouterImpl

### Community 55 - ".extractId"
Cohesion: 0.10
Nodes (18): StructurePrice, BATTERY, FUSION_REACTOR, HEALER, INSTALL_MODULE, JAMMER, MINER, MINER_UPGRADE (+10 more)

### Community 56 - "MainGameScreen"
Cohesion: 0.14
Nodes (3): GameScreen, MainGameScreen, PlayGameScreen

### Community 57 - ".createSystems"
Cohesion: 0.08
Nodes (3): CodeLoadingSystem, SimpleFileVisitor<>, CodeLoadingSystemTest

### Community 59 - "RollingMetric"
Cohesion: 0.11
Nodes (4): InitializableSystem, ProductionStats, RollingMetric, RollingMetricTest

### Community 60 - "EntityRenderingSystem"
Cohesion: 0.18
Nodes (8): DomainWarpType, BasicGrid, OpenSimplex2, OpenSimplex2Reduced, RotationType3D, ImproveXYPlanes, ImproveXZPlanes, None

### Community 61 - "com.badlogic.ashley.core.Engine"
Cohesion: 0.11
Nodes (3): AnimationSystem, SwordSwingComponent, SimulationFeature

### Community 62 - "StructureSettings"
Cohesion: 0.11
Nodes (15): StructureType, BATTERY, CLOUD_STORAGE, DATABASE, FUSION_REACTOR, HEALER, JAMMER, MINER (+7 more)

### Community 65 - "com.mixfa.freq_wars.api.enumeration.StructureType"
Cohesion: 0.17
Nodes (4): GameEvent, LogComponent, StructureComponentSerializer, StructureComponent

### Community 67 - "TokenTable"
Cohesion: 0.14
Nodes (7): TokenTable, SessionTest, LegacyToken, SerializationSystemTest, CloudStorageSystem, com.esotericsoftware.kryo.serializers.DefaultSerializers.EnumSerializer, CloudStorageSystem

### Community 68 - ".generateWorld"
Cohesion: 0.16
Nodes (5): GameLoop, GameLoopTest, EntitySystem, LogicEntitySystem, EntitySystem

### Community 69 - "EntityFactory"
Cohesion: 0.15
Nodes (5): EntityFactory, GameEvents, LogComponentTest, MovementKeysTest, ConfigureButtonTest

### Community 70 - "Ports"
Cohesion: 0.09
Nodes (3): Ports, PortView, findNext()

### Community 72 - "EntityRenderingSystem"
Cohesion: 0.06
Nodes (16): Subscription, AtlasManagerSystem, Texture, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, PLAYER (+8 more)

### Community 75 - "DefaultImplTest.java"
Cohesion: 0.12
Nodes (3): RadarEvent, TargetsEvent, GameConstants

### Community 76 - ".open"
Cohesion: 0.12
Nodes (7): Option, Overlay, LINKS, LOGISTICS, OFF, POWER, WORKLOAD

### Community 77 - "NoiseType"
Cohesion: 0.22
Nodes (7): NoiseType, Cellular, OpenSimplex2, OpenSimplex2S, Perlin, Value, ValueCubic

### Community 78 - "lombok.RequiredArgsConstructor"
Cohesion: 0.17
Nodes (3): SettingsWindow, Impl, SettingsWindowManager

### Community 79 - "Processor"
Cohesion: 0.15
Nodes (4): StructureCreators, Processor, CoordsFunctions, CoordsFunction

### Community 81 - "EnemySystem.java"
Cohesion: 0.25
Nodes (3): EnemyComponent, PrototypingEnemyFactory, ComponentPrototypes

### Community 82 - ".generateWorld"
Cohesion: 0.18
Nodes (5): WorldGenerator, WorldMapComponent, RectanglePositionsIterable, Iterator<>, Vector2i

### Community 83 - "NetworkDataEditMenuRenderer.java"
Cohesion: 0.15
Nodes (12): activate(), classNameDefaults, classTemplateLabels, classTemplates, debugChannel, findFileRecursive(), gameApiCompletions, gameApiTypes (+4 more)

### Community 85 - ".coreLinksSurviveRecovery"
Cohesion: 0.17
Nodes (6): NetworkLinkTest, CloudStorageSystem, NetworkPacket, NetworkPacket, NetworkPacket, NetworkPacket

### Community 86 - "PacketRoutingPredicate"
Cohesion: 0.12
Nodes (6): Object, ProcessingModule, ADVANCED_LOGIC_MODULE, BASIC_SYNTHESIS_MODULE, QUANTUM_DECRYPTOR_MODULE, PacketRoutingPredicate

### Community 87 - "Builder"
Cohesion: 0.23
Nodes (6): DefaultEnemyLogic, EnemyLogic, LogicContext, StructureInfo, UpdatableLogicContext, NetworkEmission

### Community 89 - "EnemySystem"
Cohesion: 0.15
Nodes (3): EnemySystem, RadarSystem, RadarTargetImpl

### Community 93 - "com.badlogic.gdx.graphics.Color"
Cohesion: 0.19
Nodes (4): EnemySpawner, instance, Obstacle, instance

### Community 96 - ".balancingNotificationRepairsOnlyOnceAndKeepsToken"
Cohesion: 0.08
Nodes (6): Session, Logger, Logger, WebSocketLoggerImpl, WsLogConsumer, LogicIteratingSystem

### Community 98 - "StructureImplOptions"
Cohesion: 0.21
Nodes (6): box(), chassis(), draw_veins(), line(), plate(), start()

### Community 99 - "NetworkEditManipulationMenu.java"
Cohesion: 0.22
Nodes (7): EnemyType, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, ROBOT, EnemyFactory

### Community 103 - "compilerOptions"
Cohesion: 0.18
Nodes (4): HealthComponent, DamageSystemTest, RadarSystemTest, SpatialIndexTest

### Community 104 - "InventoryMenu"
Cohesion: 0.14
Nodes (4): InventoryMenu, UpgradeStructureMenu, UpgradeOption, TransferPopup

### Community 106 - "AtlasManagerSystem"
Cohesion: 0.17
Nodes (9): Technology, ASCENSION, AUTOMATION, ELECTRONICS, FUSION, LOGIC, QUANTUM, SOLAR (+1 more)

### Community 109 - "com.mixfa.freq_wars.api.model.NetworkPacket"
Cohesion: 0.20
Nodes (8): MovableComponent, State, ARRIVED, IDLE, MOVING, STUCK, UNREACHABLE, WAITING_FOR_ROUTE

### Community 110 - "AscensionSystem"
Cohesion: 0.19
Nodes (10): AscensionSystem, Phase, COMPLETE, DEFENSE, FRAME, MINDS, NETWORK, QUANTUM (+2 more)

### Community 116 - "LazyImpl"
Cohesion: 0.29
Nodes (3): NavigationGridTest, Visit, FoundryTest

### Community 119 - "resource_icons.py"
Cohesion: 0.20
Nodes (10): scripts, compile, compile-tests, lint, package, pretest, test, vscode:prepublish (+2 more)

### Community 121 - "District"
Cohesion: 0.33
Nodes (5): District, ARCHIVE, EXCHANGE, GARRISON, VAULT

### Community 124 - "Radar"
Cohesion: 0.25
Nodes (6): Consumer, Priority, ESSENTIAL, INDUSTRIAL, LAB, SimulationTest

### Community 125 - "Category"
Cohesion: 0.22
Nodes (8): CellularReturnType, CellValue, Distance, Distance2, Distance2Add, Distance2Div, Distance2Mul, Distance2Sub

### Community 126 - "NetworkNodeGraphTest"
Cohesion: 0.22
Nodes (6): webpack, webpack@^5.107.2, buildNumber, extensionConfig, path, webpack

### Community 127 - "getMethodParameters"
Cohesion: 0.22
Nodes (8): compilerOptions, lib, module, rootDir, sourceMap, strict, target, types

### Community 129 - "SerializationSupport"
Cohesion: 0.16
Nodes (4): SaveFiles, SerializationSupport, StructureControlSerializer, SaveFilesTest

### Community 136 - "GameImpl"
Cohesion: 0.25
Nodes (7): FractalType, DomainWarpIndependent, DomainWarpProgressive, FBm, None, PingPong, Ridged

### Community 138 - "NetworkStructureLevel"
Cohesion: 0.33
Nodes (5): NetworkStructureLevel, LEVEL_1, LEVEL_2, LEVEL_3, LEVEL_4

### Community 141 - "Category"
Cohesion: 0.33
Nodes (6): Category, BASE, DEFENSE, ENERGY, NETWORK, PRODUCTION

### Community 145 - "Utils"
Cohesion: 0.33
Nodes (5): CellularDistanceFunction, Euclidean, EuclideanSq, Hybrid, Manhattan

### Community 148 - "ResourceProcessorComponent"
Cohesion: 0.40
Nodes (5): State, APPROACHING, ATTACKING, DEAD, SEARCHING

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

## Knowledge Gaps
- **211 isolated node(s):** `ROUTE`, `SKIP`, `PROCESSED`, `SKIPPED`, `ASCENSION` (+206 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 621 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **67 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `StructureControlImpl` connect `StructureControlImpl` to `CommandPaletteMenu`, `com.badlogic.ashley.core.Engine`, `list`, `PositionComponent`, `BuildBar.java`, `StructureSystem`, `org.junit.jupiter.api.Test`, `GameImpl`, `com.badlogic.ashley.core.Entity`, `com.badlogic.ashley.core.Component`, `NetworkModel`, `ResourceProcessorComponent`, `lombok.Getter`, `StructureDefinition`, `com.mixfa.freq_wars.api.enumeration.ResourceType`, `com.esotericsoftware.kryo.Kryo`, `EntryPoint`, `com.mixfa.freq_wars.api.enumeration.StructureType`, `EntityFactory`, `Ports`, `DefaultImplTest.java`, `.coreLinksSurviveRecovery`, `StructureComponent.java`, `TacticalMap`, `RoutingTargetSelector`, `compilerOptions`, `PacketHandlerWrapper`, `SerializationSupport`, `StructureControlImpl.java`, `.balancingNotificationRepairsOnlyOnceAndKeepsToken`, `NetworkStructureLevel`?**
  _High betweenness centrality (0.071) - this node is a cross-community bridge._
- **What connects `ROUTE`, `SKIP`, `PROCESSED` to the rest of the system?**
  _211 weakly-connected nodes found - possible missing edges._
- **Should `CommandPaletteMenu` be split into smaller, more focused modules?**
  _Cohesion score 0.0689484126984127 - nodes in this community are weakly interconnected._
- **Why does `FastNoiseLite` connect `FastNoiseLite` to `StructureSystem`, `EntityRenderingSystem`, `.FastFloor`, `Vector3`, `DefaultImplTest.java`, `NoiseType`, `.generateWorld`, `RoutingTargetSelector`, `Category`, `GameImpl`, `Utils`, `District`?**
  _High betweenness centrality (0.053) - this node is a cross-community bridge._
- **Should `com.badlogic.ashley.core.Engine` be split into smaller, more focused modules?**
  _Cohesion score 0.09813664596273292 - nodes in this community are weakly interconnected._
- **Why does `ResourceType` connect `StartupHelper.java` to `CommandPaletteMenu`, `com.badlogic.ashley.core.Engine`, `list`, `ResourceConversion`, `BuildBar.java`, `ResourceToken`, `com.badlogic.ashley.core.Component`, `GameEngineWrapper`, `com.mixfa.freq_wars.api.enumeration.ResourceType`, `.extractId`, `com.mixfa.freq_wars.api.enumeration.StructureType`, `TokenTable`, `DefaultImplTest.java`, `AtlasManagerSystem`, `District`, `StructureControlImpl.java`, `ProductionPanelTest`?**
  _High betweenness centrality (0.044) - this node is a cross-community bridge._
- **Should `com.mixfa.freq_wars.api.network.StructureControl` be split into smaller, more focused modules?**
  _Cohesion score 0.12682926829268293 - nodes in this community are weakly interconnected._