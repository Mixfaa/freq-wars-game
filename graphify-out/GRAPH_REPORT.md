# Graph Report - freq-wars-game  (2026-12-24)

## Corpus Check
- 298 files · ~86,666 words
- Verdict: corpus is large enough that graph structure adds value.
- Unclassified: 53 file(s) not represented in the graph (top: (none) 15, .ttf 15, .jar 4)

## Summary
- 2841 nodes · 8862 edges · 156 communities (81 shown, 75 thin omitted)
- Extraction: 89% EXTRACTED · 11% INFERRED · 0% AMBIGUOUS · INFERRED: 970 edges (avg confidence: 0.84)
- Token cost: 0 input · 0 output

## Graph Freshness
- Built from commit: `c0b3b9a6`
- Run `git rev-parse HEAD` and compare to check if the graph is stale.
- Run `graphify update .` after code changes (no API cost).

## Community Hubs (Navigation)
- ResearchSystem
- NetworkPacket
- UIRenderingSystem
- DefaultImplTest.java
- com.mixfa.freq_wars.api.enumeration.ResourceType
- StructureControl
- EntryPoint
- ResourceConversion
- com.badlogic.ashley.core.Engine
- NetworkModel
- .resourceCell
- StartupHelper.java
- SpatialIndex
- StructureDefinition.java
- .render
- DefaultImpl
- NetworkRouterImpl
- .open
- SerializationSupport
- ResourceToken
- .entity
- StructurePrice
- StructureDefinition
- later/NetworkRouterImpl.java
- lombok.experimental.Accessors
- com.esotericsoftware.kryo.Kryo
- WorkloadProviderImpl
- ResourceType
- SystemsContainer
- LogicIteratingSystem.java
- NetworkDataEditMenuRenderer
- wire/NetworkRouterImpl.java
- .deploy
- BalancingMiner
- lombok.RequiredArgsConstructor
- NavigationGrid
- SimpleStructure
- StructureType
- CodeExecutionSystem
- GameImpl
- Ports
- PortObjectMapImpl
- GameLoopTest
- .extractId
- NetworkStructData
- FastNoiseLite
- com.mixfa.freq_wars.api.model.ResourceToken
- Game
- .label
- org.jetbrains.annotations.NotNull
- HotSwapExecutionControl.java
- .obstacle
- StructureControlImpl
- LogicContextSystem
- com.mixfa.freq_wars.api.enumeration.StructurePrice
- extension.ts
- NetworkNodeGraphTest
- org.junit.jupiter.api.Test
- StructureImplOptions
- com.mixfa.freq_wars.api.model.NetworkPacket
- ControlUnit
- .createSystems
- StructureInfo
- NetworkNodeGraph
- Node
- RollingMetric
- PortsImpl
- .control
- JShellNameClassResolver.java
- CodeLoadingSystem
- tiles.py
- .configureWebSocket
- .registerCreator
- NetworkPacket
- SaveRecoverMenu
- .setId
- WorldMapTile
- District
- Timer
- EnemySystem
- Processor
- .render
- PlayerSystem
- com.mixfa.freq_wars.internal.logic.events.GameEvents
- NetworkLinkTest
- Vector2
- NoiseType
- devDependencies
- WeaponStat
- ResourceTokenImpl
- .getWorldMapComponent
- StartupHelper.java
- freq-wars-console/package.json
- scripts
- .updateConnections
- DataType
- CellularReturnType
- Technology
- Lwjgl3Launcher.java
- compilerOptions
- EntityFactory
- InitializableSystem
- CloudStorageSystem
- QolSystem
- CyberTheme.java
- FractalType
- MovableComponent.java
- StructureUpdateSystem
- ResourceProcessingSystem
- CellularDistanceFunction
- MovementKeys
- State
- TransformType3D
- ContextMenuTest.java
- Vector3
- generator-code
- CloudStorageSystem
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
- PlayGameScreen
- NoiseType
- SerializationSystem
- PositionType
- com.badlogic.ashley.core.Entity
- ProcessingModule
- .icon
- Jammer
- Vector2i
- .balancingNotificationRepairsOnlyOnceAndKeepsToken
- Utils
- TacticalMap
- com.badlogic.gdx.graphics.OrthographicCamera
- GameConstants.java

## God Nodes (most connected - your core abstractions)
1. `StructureControl` - 97 edges
2. `StructureControlImpl` - 92 edges
3. `FastNoiseLite` - 84 edges
4. `NetworkModel` - 71 edges
5. `MapSystem` - 69 edges
6. `UIRenderingSystem` - 61 edges
7. `PositionComponent` - 59 edges
8. `StructureComponent` - 58 edges
9. `StructureSystem` - 57 edges
10. `StructureDefinition` - 56 edges

## Surprising Connections (you probably didn't know these)
- `NetworkRouterImpl` --references--> `NetworkModel`  [EXTRACTED]
  recovered-routing/later/NetworkRouterImpl.java → core/src/main/java/com/mixfa/freq_wars/internal/logic/wire/model/NetworkModel.java
- `PlayerComponent` --references--> `ResourceType`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/player/component/PlayerComponent.java → api/src/main/java/com/mixfa/freq_wars/api/enumeration/ResourceType.java
- `ControlUnitComponent` --references--> `BooleanData`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/controlunit/ControlUnitComponent.java → api/src/main/java/com/mixfa/freq_wars/api/nsdata/NetworkStructData.java
- `GameImpl` --implements--> `Game`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/core/impl/GameImpl.java → api/src/main/java/com/mixfa/freq_wars/api/core/Game.java
- `GameImpl` --references--> `NetworkRouter`  [EXTRACTED]
  core/src/main/java/com/mixfa/freq_wars/internal/logic/core/impl/GameImpl.java → api/src/main/java/com/mixfa/freq_wars/api/network/NetworkRouter.java

## Import Cycles
- None detected.

## Communities (156 total, 75 thin omitted)

### Community 0 - "ResearchSystem"
Cohesion: 0.07
Nodes (19): ContextImpl, ResearchSystem, State, AscensionSystem, Phase, COMPLETE, DEFENSE, FRAME (+11 more)

### Community 1 - "NetworkPacket"
Cohesion: 0.13
Nodes (5): PacketHandler, PacketHandlerWrapper, PacketReceivedResult, PROCESSED, SKIPPED

### Community 2 - "UIRenderingSystem"
Cohesion: 0.12
Nodes (3): RenderableMenu, OpeningGuide, UIRenderingSystem

### Community 4 - "com.mixfa.freq_wars.api.enumeration.ResourceType"
Cohesion: 0.16
Nodes (18): Objective, Build, Connect, Deposit, Destination, Focus, Line, Mine (+10 more)

### Community 5 - "StructureControl"
Cohesion: 0.10
Nodes (3): RadarTarget, StructureControl, AllEnabled

### Community 7 - "ResourceConversion"
Cohesion: 0.08
Nodes (24): ResourceProcessingUnit, ResourceConversion, ANALYZE_METADATA, ASSEMBLE_BOARDS, BUILD_CAPACITOR, COMPILE_SCRIPT, DECOMPILE_EXECUTABLE, DECRYPT_IDENTITY (+16 more)

### Community 8 - "com.badlogic.ashley.core.Engine"
Cohesion: 0.10
Nodes (11): EntityDamagePredicate, DamageComponent, EnemyComponent, HealingComponent, JammerComponent, VelocityComponent, PlayerComponent, PositionComponent (+3 more)

### Community 12 - "SpatialIndex"
Cohesion: 0.12
Nodes (3): SpatialIndex, SpatialQuery, SpatialBenchmark

### Community 13 - "StructureDefinition.java"
Cohesion: 0.09
Nodes (3): ResourceProcessorComponent, StructureIcons, UiUtils

### Community 15 - "DefaultImpl"
Cohesion: 0.08
Nodes (16): DefaultImpl, Behavior, CloudStorageRouter, CoreSupplier, EqualSplitRouter, LocalStorage, NearestTargetJammer, OnDemandRouter (+8 more)

### Community 16 - "NetworkRouterImpl"
Cohesion: 0.18
Nodes (5): RoutedNetworkPacket, Impl, NetworkRouter, RoutingPredicate, NetworkRouterImpl

### Community 18 - "SerializationSupport"
Cohesion: 0.21
Nodes (4): SerializationSupport, EntitySerializer, ResourceConsumerCompSerializer, StructureControlSerializer

### Community 19 - "ResourceToken"
Cohesion: 0.10
Nodes (12): BiFunctionToConsumer, Modificators, Bufferer, Conditional, Builder, Logger, TakeAll, BalancingSender (+4 more)

### Community 20 - ".entity"
Cohesion: 0.16
Nodes (4): HealthComponent, DamageSystemTest, RadarSystemTest, SpatialIndexTest

### Community 21 - "StructurePrice"
Cohesion: 0.10
Nodes (18): StructurePrice, BATTERY, FUSION_REACTOR, HEALER, INSTALL_MODULE, JAMMER, MINER, MINER_UPGRADE (+10 more)

### Community 22 - "StructureDefinition"
Cohesion: 0.06
Nodes (30): StructureDefinition, Assembler, BATTERY, BIG, Category, BASE, DEFENSE, ENERGY (+22 more)

### Community 25 - "com.esotericsoftware.kryo.Kryo"
Cohesion: 0.14
Nodes (7): TextureComponent, EnumSerializer, EnumSerializer, EnumSerializer, StructureComponentSerializer, TextureSerializer, com.esotericsoftware.kryo.serializers.DefaultSerializers.EnumSerializer

### Community 27 - "ResourceType"
Cohesion: 0.09
Nodes (21): ResourceType, CAPACITOR, CIRCUIT_BOARD, COIL, COMPILED_SCRIPT, CRYPTO_HASH, DECRYPTED_MINDS, EXECUTABLE_CODE (+13 more)

### Community 28 - "SystemsContainer"
Cohesion: 0.13
Nodes (7): InstallProcessorModule, PowerMenu, SetProcessorConversionMenu, StructureCreateMenu, NetworkEditManipulationMenu, ConfigureButton, SystemsContainer

### Community 31 - "wire/NetworkRouterImpl.java"
Cohesion: 0.11
Nodes (6): Routed, RoutedResourceToken, findNext(), RoutingData(), record(), NetworkGraphTest

### Community 32 - ".deploy"
Cohesion: 0.12
Nodes (5): StructureFactory, ElectricalEquipment, INSTANCE, NameComponent, NameGenerator

### Community 33 - "BalancingMiner"
Cohesion: 0.10
Nodes (16): Context, PacketStream, ResourceTokenStreamV3Impl, ResourceTokenStream, Builder, BuilderImpl, ResourceTokenStreamImpl, Step (+8 more)

### Community 34 - "lombok.RequiredArgsConstructor"
Cohesion: 0.10
Nodes (14): MinerLevel, LEVEL_1, LEVEL_2, LEVEL_3, ProcessorLevel, LEVEL_1, LEVEL_2, LEVEL_3 (+6 more)

### Community 38 - "StructureType"
Cohesion: 0.13
Nodes (14): StructureType, BATTERY, CLOUD_STORAGE, DATABASE, FUSION_REACTOR, HEALER, JAMMER, MINER (+6 more)

### Community 42 - "PortObjectMapImpl"
Cohesion: 0.20
Nodes (3): ConnectionsDependent, PortObjectMap, PortObjectMapImpl

### Community 43 - "GameLoopTest"
Cohesion: 0.13
Nodes (5): GameLoop, GameLoopTest, EntitySystem, LogicEntitySystem, EntitySystem

### Community 45 - "NetworkStructData"
Cohesion: 0.13
Nodes (8): Copyable, NetworkStructData, BooleanData, NetworkStructDataImpl, NumberData, ResourceData, StringData, WorkloadData

### Community 49 - "Game"
Cohesion: 0.17
Nodes (4): Game, Option, BigMinerDeployMenu, UpgradeStructureMenu

### Community 50 - ".label"
Cohesion: 0.16
Nodes (3): ResourceProcessingUnitImpl, ProductionTreeTable, ProductionTreeTableTest

### Community 56 - "LogicContextSystem"
Cohesion: 0.16
Nodes (4): LogicContextSystem, MovingSystem, EnemySystemTest, NavigationBenchmark

### Community 57 - "com.mixfa.freq_wars.api.enumeration.StructurePrice"
Cohesion: 0.15
Nodes (5): UpdateType, MINER, NULL, PROCESSOR, STRUCTURE

### Community 58 - "extension.ts"
Cohesion: 0.14
Nodes (7): activate(), debugChannel, findFileRecursive(), getCompleteStatement(), getWebviewContent(), extensionConfig, path

### Community 60 - "org.junit.jupiter.api.Test"
Cohesion: 0.15
Nodes (5): GameEvents, CodeExecutionSystemTest, MovementKeysTest, RecoveryTest, TransferPopupTest

### Community 61 - "StructureImplOptions"
Cohesion: 0.28
Nodes (3): StructureImplOptions, Catalog, Deployment

### Community 62 - "com.mixfa.freq_wars.api.model.NetworkPacket"
Cohesion: 0.14
Nodes (5): Helper, BalancingMiner, BalancingRedirector, ProcessorImpl, CloudStorageStructureImpl

### Community 63 - "ControlUnit"
Cohesion: 0.14
Nodes (7): ControlUnit, JammerControlUnit, RadarControlUnit, Structure, ControlUnitComponent, ControlUnitImpl, RadarControlUnitImpl

### Community 65 - "StructureInfo"
Cohesion: 0.17
Nodes (7): DefaultEnemyLogic, EnemyLogic, ComponentPrototypes, LogicContext, StructureInfo, UpdatableLogicContext, NetworkEmission

### Community 66 - "NetworkNodeGraph"
Cohesion: 0.14
Nodes (3): NetworkGraphTest, NetworkNodeGraph, Node

### Community 70 - ".control"
Cohesion: 0.33
Nodes (4): Terminators, CircleSender, PutToStorage, RoutedPacketSender

### Community 73 - "tiles.py"
Cohesion: 0.21
Nodes (6): box(), chassis(), draw_veins(), line(), plate(), start()

### Community 76 - "NetworkPacket"
Cohesion: 0.18
Nodes (4): RadarEvent, TargetsEvent, RadarEventListener, NetworkPacket

### Community 79 - "WorldMapTile"
Cohesion: 0.08
Nodes (10): WorldMapTile, EmptyTile, EnemySpawner, instance, EntityContainer, EntityContainerControl, Obstacle, instance (+2 more)

### Community 80 - "District"
Cohesion: 0.33
Nodes (5): District, ARCHIVE, EXCHANGE, GARRISON, VAULT

### Community 81 - "Timer"
Cohesion: 0.07
Nodes (15): NotificationType, BAD, GOOD, INFO, RecoverableAction, RecoverableGameException, SimpleDuration, Timer (+7 more)

### Community 82 - "EnemySystem"
Cohesion: 0.12
Nodes (9): EnemyType, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, ROBOT, EnemyFactory, EnemySystem (+1 more)

### Community 83 - "Processor"
Cohesion: 0.18
Nodes (3): Processor, CoordsFunctions, CoordsFunction

### Community 84 - ".render"
Cohesion: 0.12
Nodes (8): WorkloadProvider, ProductionPanel, Overlay, LINKS, LOGISTICS, OFF, POWER, WORKLOAD

### Community 85 - "PlayerSystem"
Cohesion: 0.13
Nodes (4): PlayerSystem, InventoryMenu, TransferPopup, InventoryTransferTest

### Community 86 - "com.mixfa.freq_wars.internal.logic.events.GameEvents"
Cohesion: 0.09
Nodes (6): AnimationSystem, SwordSwingComponent, Subscription, ProductionStats, ProductionPanelTest, CloudStorageSystem

### Community 89 - "NoiseType"
Cohesion: 0.18
Nodes (8): DomainWarpType, BasicGrid, OpenSimplex2, OpenSimplex2Reduced, RotationType3D, ImproveXYPlanes, ImproveXZPlanes, None

### Community 90 - "devDependencies"
Cohesion: 0.18
Nodes (11): eslint, ts-loader, @types/node, @types/vscode, webpack-cli, devDependencies, eslint@^10.5.0, ts-loader@^9.6.2 (+3 more)

### Community 91 - "WeaponStat"
Cohesion: 0.24
Nodes (4): Weapon, SWORD, WeaponStat, WeaponStatImpl

### Community 92 - "ResourceTokenImpl"
Cohesion: 0.13
Nodes (5): TokenTable, ResourceTokenImpl, TokenSerializer, SessionTest, LegacyToken

### Community 96 - "freq-wars-console/package.json"
Cohesion: 0.20
Nodes (9): activationEvents, categories, description, displayName, engines, vscode, main, name (+1 more)

### Community 97 - "scripts"
Cohesion: 0.20
Nodes (10): scripts, compile, compile-tests, lint, package, pretest, test, vscode:prepublish (+2 more)

### Community 99 - "DataType"
Cohesion: 0.20
Nodes (7): DataType, BALANCING, BOOLEAN, CONNECTIONS, NUMBER, RESOURCE, STRING

### Community 100 - "CellularReturnType"
Cohesion: 0.22
Nodes (8): CellularReturnType, CellValue, Distance, Distance2, Distance2Add, Distance2Div, Distance2Mul, Distance2Sub

### Community 101 - "Technology"
Cohesion: 0.17
Nodes (9): Technology, ASCENSION, AUTOMATION, ELECTRONICS, FUSION, LOGIC, QUANTUM, SOLAR (+1 more)

### Community 103 - "compilerOptions"
Cohesion: 0.22
Nodes (8): compilerOptions, lib, module, rootDir, sourceMap, strict, target, types

### Community 105 - "EntityFactory"
Cohesion: 0.16
Nodes (6): EntityFactory, LogComponentTest, SerializationSystemTest, CloudStorageSystem, CloudStorageSystem, ConfigureButtonTest

### Community 108 - "CloudStorageSystem"
Cohesion: 0.09
Nodes (6): Simulation, GameEvent, LogComponent, PowerSystem, CloudStorageSystem, WeaponSystem

### Community 111 - "FractalType"
Cohesion: 0.25
Nodes (7): FractalType, DomainWarpIndependent, DomainWarpProgressive, FBm, None, PingPong, Ridged

### Community 112 - "MovableComponent.java"
Cohesion: 0.20
Nodes (8): MovableComponent, State, ARRIVED, IDLE, MOVING, STUCK, UNREACHABLE, WAITING_FOR_ROUTE

### Community 113 - "StructureUpdateSystem"
Cohesion: 0.21
Nodes (3): MiningSystem, StructureUpdaterData, StructureUpdateSystem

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

### Community 128 - "contributes"
Cohesion: 0.67
Nodes (3): contributes, commands, keybindings

### Community 129 - "overrides"
Cohesion: 0.67
Nodes (3): overrides, diff, serialize-javascript

### Community 142 - "PlayGameScreen"
Cohesion: 0.10
Nodes (4): GameEngineWrapper, GameScreen, PauseGameScreen, PlayGameScreen

### Community 144 - "NoiseType"
Cohesion: 0.22
Nodes (7): NoiseType, Cellular, OpenSimplex2, OpenSimplex2S, Perlin, Value, ValueCubic

### Community 145 - "SerializationSystem"
Cohesion: 0.14
Nodes (3): SerializationSystem, LegacyStock, REMOVED

### Community 149 - "PositionType"
Cohesion: 0.67
Nodes (3): PositionType, DYNAMIC, STATIC

### Community 150 - "com.badlogic.ashley.core.Entity"
Cohesion: 0.08
Nodes (5): JammerDamagePredicate, SimpleRadiusDamagePredicate, JammerControlUnitImpl, Grid, StructureSystem

### Community 152 - "ProcessingModule"
Cohesion: 0.50
Nodes (4): ProcessingModule, ADVANCED_LOGIC_MODULE, BASIC_SYNTHESIS_MODULE, QUANTUM_DECRYPTOR_MODULE

### Community 157 - "Vector2i"
Cohesion: 0.18
Nodes (5): WorldMapComponent, WorldGenerator, RectanglePositionsIterable, Iterator<>, Vector2i

### Community 160 - ".balancingNotificationRepairsOnlyOnceAndKeepsToken"
Cohesion: 0.21
Nodes (3): GameCtx, Session, Logger

### Community 161 - "Utils"
Cohesion: 0.09
Nodes (12): DamageSystem, CloudStorageComponent, MinerComponent, DepositData, Separation, RadarComponent, RadarSystem, RadarTargetImpl (+4 more)

### Community 165 - "com.badlogic.gdx.graphics.OrthographicCamera"
Cohesion: 0.07
Nodes (15): HealthSystem, AtlasManagerSystem, Texture, DRONE_1, DRONE_2, DRONE_3, FOOD_BOT, PLAYER (+7 more)

### Community 168 - "GameConstants.java"
Cohesion: 0.16
Nodes (3): GameConstants, GameException, BatteryComponent

## Knowledge Gaps
- **208 isolated node(s):** `PROCESSED`, `SKIPPED`, `CellValue`, `Distance`, `Distance2` (+203 more)
  These have ≤1 connection - possible missing edges. (Counts symbols only; 579 node(s) total have ≤1 connection when file, concept and rationale nodes are included.)
- **75 thin communities (<3 nodes) omitted from report** — run `graphify query` to explore isolated nodes.

## Suggested Questions
_Questions this graph is uniquely positioned to answer:_

- **Why does `StructureControlImpl` connect `StructureControlImpl` to `ResearchSystem`, `NetworkPacket`, `DefaultImplTest.java`, `com.mixfa.freq_wars.api.enumeration.ResourceType`, `StructureControl`, `com.badlogic.ashley.core.Engine`, `NetworkModel`, `StructureDefinition.java`, `.render`, `SerializationSupport`, `.entity`, `later/NetworkRouterImpl.java`, `lombok.experimental.Accessors`, `com.esotericsoftware.kryo.Kryo`, `NetworkDataEditMenuRenderer`, `wire/NetworkRouterImpl.java`, `.deploy`, `lombok.RequiredArgsConstructor`, `com.mixfa.freq_wars.api.model.ResourceToken`, `org.jetbrains.annotations.NotNull`, `com.mixfa.freq_wars.api.enumeration.StructureType`, `NetworkNodeGraphTest`, `com.mixfa.freq_wars.api.model.NetworkPacket`, `PortsImpl`, `EntityFactory`, `CloudStorageSystem`, `com.badlogic.ashley.core.Entity`, `Utils`?**
  _High betweenness centrality (0.075) - this node is a cross-community bridge._
- **What connects `PROCESSED`, `SKIPPED`, `CellValue` to the rest of the system?**
  _208 weakly-connected nodes found - possible missing edges._
- **Should `ResearchSystem` be split into smaller, more focused modules?**
  _Cohesion score 0.07140902872777018 - nodes in this community are weakly interconnected._
- **Why does `FastNoiseLite` connect `FastNoiseLite` to `.FastFloor`, `Vector2`, `NoiseType`, `CellularReturnType`, `.FastFloor`, `FractalType`, `CellularDistanceFunction`, `TransformType3D`, `Vector3`, `NoiseType`, `Vector2i`, `GameConstants.java`?**
  _High betweenness centrality (0.068) - this node is a cross-community bridge._
- **Should `NetworkPacket` be split into smaller, more focused modules?**
  _Cohesion score 0.13450292397660818 - nodes in this community are weakly interconnected._
- **Why does `StructureControl` connect `StructureControl` to `ResearchSystem`, `NetworkPacket`, `DefaultImplTest.java`, `NetworkModel`, `StructureDefinition.java`, `DefaultImpl`, `NetworkRouterImpl`, `.deploy`, `BalancingMiner`, `lombok.RequiredArgsConstructor`, `com.mixfa.freq_wars.api.model.ResourceToken`, `StructureControlImpl`, `StructureImplOptions`, `com.mixfa.freq_wars.api.model.NetworkPacket`, `ControlUnit`, `.control`, `.registerCreator`, `NetworkPacket`, `Processor`, `Jammer`?**
  _High betweenness centrality (0.058) - this node is a cross-community bridge._
- **Should `UIRenderingSystem` be split into smaller, more focused modules?**
  _Cohesion score 0.12477718360071301 - nodes in this community are weakly interconnected._