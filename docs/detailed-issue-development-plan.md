# 细化 Issue 与模块级开发计划

本文档在 `requirements-analysis.md` 和 `issues-and-development-workflow.md` 基础上继续细化，用于两人小组协同开发时控制模块边界，减少代码冲突和重复开发。项目当前最终目标已经调整为浏览器网页端游戏；网页端专项任务、API 和美术资源规范见 [浏览器网页端游戏改造方案](web-game-transformation-plan.md)。

核心原则：

1. 高内聚：每个 issue 尽量只围绕一个包、一个模块或一类函数职责展开。
2. 低耦合：模块之间通过现有接口、注册表、事件结果、上下文对象交互，不互相直接改内部实现。
3. 少改共享文件：`Game.java`、`GameFactory.java`、`GameContext.java`、`WebApi.java` 属于高冲突文件，只有集成 issue 允许集中修改。
4. 先接口后实现：涉及跨模块功能时，先确认输入、输出、状态字段和测试，再并行开发。
5. 每个 issue 都必须有验收测试或明确的手动验收步骤。

## 1. 代码边界与冲突等级

| 冲突等级 | 文件或目录 | 说明 | 处理规则 |
| --- | --- | --- | --- |
| 高 | `src/main/java/zuul/core/Game.java` | 游戏命令、流程编排、多个模块都依赖 | 仅组长或集成 issue 修改，其他 issue 只提需求 |
| 高 | `src/main/java/zuul/core/GameContext.java` | 共享运行状态 | 新增状态字段前必须先在 issue 中说明原因 |
| 高 | `src/main/java/zuul/core/GameFactory.java` | 模块注册、依赖装配 | 由组长在集成阶段统一注册新模块 |
| 高 | `src/main/java/zuul/web/GameSessionService.java` | Web 快照、动作转换、前后端连接 | Web issue 修改，后端 issue 不直接改 |
| 中 | `src/main/java/zuul/world/RoomFactory.java` | 主地图和事件/谜题绑定 | 地图 issue 修改，其他 issue 不直接改房间连接 |
| 中 | `src/main/java/zuul/state/FlagRegistry.java` | flag 常量和命名约定 | 新增 flag 先在 issue 中登记命名 |
| 低 | `zuul.battle`、`zuul.puzzle`、`zuul.minigame`、`zuul.item`、`zuul.ending` | 内聚模块目录 | 对应模块负责人可独立开发 |
| 低 | `src/test/java/zuul/<module>` | 模块测试 | 对应模块 issue 自行补充 |
| 低 | `docs`、`.github` | 文档和流程 | 吴雨诚负责，成员可补充个人工作说明 |

## 2. 模块接口契约

跨模块调用尽量遵守以下契约，避免重复实现。

| 模块 | 对外入口 | 输入 | 输出 | 不应承担的职责 |
| --- | --- | --- | --- | --- |
| 命令解析 | `CommandParser.parse(String)` | 原始输入字符串 | `Command` | 不判断游戏规则 |
| 游戏编排 | `Game.handleCommand(Command)` | 标准命令对象 | 输出文本、状态变化 | 不实现具体谜题、小游戏算法 |
| 地图 | `WorldMap.getRoom(String)`、`Room.getExit(Direction)` | 房间 ID、方向 | 房间对象或空 | 不处理背包、战斗、结局 |
| 谜题 | `PuzzleEngine.attemptCurrentPuzzle(String, GameContext)` | 玩家答案、上下文 | `PuzzleResult` | 不直接控制主循环和 Web |
| 事件 | `EventEngine.trigger(String, GameContext)` | 事件 ID、上下文 | `EventResult` | 不解析玩家命令 |
| 小游戏 | `MiniGameBridge.startMiniGame(...)`、`dispatch(...)` | 小游戏请求和消息 | `MiniGameResponse` | 不发放奖励，奖励交给事件解析 |
| 物品 | `Inventory`、`ItemRegistry`、`CraftingSystem` | 物品 ID、背包 | 物品描述、合成结果 | 不控制地图跳转 |
| 战斗 | `BattleSystem.fight(...)` 或现有战斗入口 | 玩家/Boss/状态 | `CombatResult` | 不决定最终结局 |
| 结局 | `FinalChoiceProvider`、`FinalChoiceResolver` | 关键物品和选择 | `FinalChoiceResult` | 不实现战斗计算 |
| 自定义章节 | `CustomChapterService` | JSON 章节 ID/配置 | 章节信息、事件、世界地图 | 不修改主线地图 |
| 存档 | `SaveService.save/load/list...` | 存档 ID、上下文 | 文本结果、状态恢复 | 不执行业务命令 |
| Web 后端 | `GameSessionService.perform(...)` | Web action request | `GameSnapshot` | 不重新实现游戏规则，不渲染 UI |
| Web 前端 | `api.ts`、React components | `GameSnapshot`、assets manifest | 浏览器游戏界面 | 不复制后端规则 |

## 3. 函数级职责要求

### 3.1 `zuul.core`

| 函数或类 | 当前职责 | 开发要求 | 测试要求 |
| --- | --- | --- | --- |
| `CommandParser.parse(String)` | 解析命令词和参数 | 保持纯解析，不访问 `GameContext` | 覆盖空输入、单词命令、多词参数 |
| `Game.handleInput(String)` | 入口输入处理 | 只做菜单/命令分发，不新增具体业务算法 | 通过 Web 或 core 测试覆盖 |
| `Game.handleCommand(Command)` | 命令到模块的调度 | 新命令只在集成 issue 中接入 | 用端到端命令测试覆盖 |
| `Game.move(String)` | 移动流程编排 | 不在此写地图结构，只调用 `Room`/`WorldMap` | 通过地图路线测试覆盖 |
| `Game.craft(String)` | 合成命令入口 | 只调用 `CraftingSystem`，不写配方细节 | 覆盖成功/失败 |
| `Game.answer(String)` | 谜题答案入口 | 只调用 `PuzzleEngine` 或自定义谜题状态 | 覆盖有谜题/无谜题 |
| `Game.choose(String)` | 最终选择入口 | 只调用 `FinalChoiceResolver` | 覆盖编号和 ID 两种选择 |
| `Game.custom(String)` | 自定义章节命令入口 | 只调用 `CustomChapterService` | 覆盖未解锁/已解锁 |
| `GameContext` | 保存运行态 | 只放跨模块必要状态，避免临时变量长期化 | 新状态必须有存档或恢复测试 |
| `GameFactory` | 装配依赖和注册模块 | 统一注册事件、谜题、小游戏 | 集成测试确认注册生效 |

### 3.2 `zuul.world`

| 函数或类 | 当前职责 | 开发要求 | 测试要求 |
| --- | --- | --- | --- |
| `Room.setExit(Direction, Room)` | 建立房间连接 | 只处理连接，不触发事件 | 测试双向/单向连接是否符合设计 |
| `Room.describe(boolean)` | 房间描述 | 根据谜题完成状态选择描述 | 测试 solved/unsolved 描述 |
| `Room.setEventId(String)` | 绑定房间事件 | 只存事件 ID，不注册事件对象 | 测试房间事件 ID 正确 |
| `Room.setPuzzleId(String)` | 绑定谜题 | 只存谜题 ID，不执行谜题 | 测试房间谜题 ID 正确 |
| `WorldMap.addRoom(Room)` | 添加房间 | 保持 ID 唯一，必要时补充重复 ID 防护 | 测试房间可查询 |
| `RoomFactory.createWorld()` | 创建主线地图 | 只修改地图拓扑和绑定 ID，不改事件实现 | 完整地图快照测试 |

### 3.3 `zuul.item` 与 `zuul.player`

| 函数或类 | 当前职责 | 开发要求 | 测试要求 |
| --- | --- | --- | --- |
| `Inventory.addItem(String)` | 添加物品 | 是否允许重复要有明确测试 | 覆盖重复/新增物品 |
| `Inventory.contains(String)` | 查询物品 | 只判断 ID，不查注册表 | 覆盖存在/不存在 |
| `Inventory.describe()` | 背包展示 | 不硬编码复杂剧情，只展示物品 ID 或名称 | 覆盖空背包/非空背包 |
| `ItemRegistry.defaults()` | 默认物品注册 | 只负责物品定义，不发放物品 | 覆盖关键物品均存在 |
| `CraftingRecipe.canCraft(Inventory)` | 判断材料 | 不修改背包 | 覆盖材料齐全/缺失 |
| `CraftingSystem.craft(String, Inventory)` | 合成执行 | 配方集中维护，返回 boolean 或后续扩展结果对象 | 覆盖 `soul_bell` 成功/失败 |
| `Player.damage/heal` | 生命值变化 | 保证边界值，避免负数或超限设计不清 | 覆盖死亡和恢复 |

### 3.4 `zuul.puzzle`

| 函数或类 | 当前职责 | 开发要求 | 测试要求 |
| --- | --- | --- | --- |
| `Puzzle.getPuzzleId()` | 谜题唯一 ID | ID 命名与房间绑定一致 | 注册表测试 |
| `Puzzle.getDescription()` | 谜题说明 | 不改变状态 | 单独断言说明不为空 |
| `Puzzle.attempt(String, PuzzleContext)` | 解谜尝试 | 只处理本谜题规则和必要 flag/奖励 | 成功、失败、重复尝试 |
| `Puzzle.isSolved(PuzzleContext)` | 解谜状态 | 只读取状态，不写状态 | solved flag 测试 |
| `PuzzleEngine.inspectCurrentPuzzle(...)` | 查看当前谜题 | 不知道具体谜题类型 | 无谜题/有谜题测试 |
| `PuzzleEngine.attemptCurrentPuzzle(...)` | 当前谜题执行 | 不写具体谜题答案 | 转发和空谜题测试 |
| `PuzzleRegistry.register/get` | 谜题注册 | 避免重复 ID 覆盖，必要时加防护 | 注册和查询测试 |

### 3.5 `zuul.event`

| 函数或类 | 当前职责 | 开发要求 | 测试要求 |
| --- | --- | --- | --- |
| `GameEvent.trigger(GameContext)` | 单个事件执行 | 事件只负责自己的状态变化 | 每个新事件一个单元测试 |
| `EventEngine.register(GameEvent)` | 事件注册 | ID 唯一，注册在 `GameFactory` 统一完成 | 注册和触发测试 |
| `EventEngine.triggerRoomEvent(...)` | 触发当前房间事件 | 只按房间 `eventId` 转发 | 重复触发不重复奖励 |
| `EventEngine.trigger(...)` | 事件总入口 | 延迟任务不立即完成事件 | 覆盖小游戏/自定义战斗延迟 |
| `EventEngine.applyMiniGameResult(...)` | 小游戏结果转事件结果 | 只调用 resolver，不直接写具体奖励表 | 覆盖不同结果类型 |
| `DefaultMiniGameResultResolver.resolve(...)` | 小游戏结果解释 | 统一处理奖励、flag、文本 | 每个事件 ID 分支测试 |
| `RewardEvent`、`WorldFlagEvent`、`StoryEvent` | 原子事件 | 只做单一动作 | 单一职责测试 |

### 3.6 `zuul.minigame`

| 函数或类 | 当前职责 | 开发要求 | 测试要求 |
| --- | --- | --- | --- |
| `MiniGameModule.getDescriptor()` | 小游戏元信息 | 不创建 session | 描述字段完整 |
| `MiniGameModule.createSession(...)` | 创建 session | 不处理奖励 | session 初始化测试 |
| `MiniGameSession.start()` | 开始小游戏 | 返回初始视图和提示 | start 响应测试 |
| `MiniGameSession.handleMessage(...)` | 处理玩家输入 | 只处理本小游戏规则 | 合法/非法输入测试 |
| `MiniGameSession.refresh()` | 刷新状态 | 处理倒计时等无输入变化 | 过期和未过期测试 |
| `MiniGameSession.viewState()` | 输出前端视图数据 | 不修改状态 | 快照结构测试 |
| `MiniGameBridge.dispatch(...)` | 消息路由 | 不知道具体游戏算法 | session 不存在/存在测试 |
| `MiniGameRegistry.defaults()` | 默认小游戏注册 | 新小游戏只在此或 `GameFactory` 注册 | 注册表包含所有内置小游戏 |

### 3.7 `zuul.battle`

| 函数或类 | 当前职责 | 开发要求 | 测试要求 |
| --- | --- | --- | --- |
| `BossFactory.create...` | 创建 Boss 配置 | 不依赖玩家输入 | 默认 Boss 属性测试 |
| `DamageCalculator` | 伤害公式 | 保持纯计算函数，不读写 `GameContext` | 边界伤害测试 |
| `BattleSystem` | 战斗结算 | 只返回战斗结果，不决定结局文本 | 胜利/失败/弱点影响测试 |
| `BossTrait` | Boss 特性 | 特性只影响战斗数据 | 特性组合测试 |
| `CombatResult` | 战斗结果 | 数据对象不包含流程逻辑 | 字段断言测试 |

### 3.8 `zuul.ending`

| 函数或类 | 当前职责 | 开发要求 | 测试要求 |
| --- | --- | --- | --- |
| `FinalChoiceProvider.availableChoices(...)` | 根据关键物品生成选项 | 只读背包和 flag，不改状态 | 0-5 个关键物品测试 |
| `FinalChoiceResolver.resolve(...)` | 执行最终选择 | 只处理结局 flag、profile、文本 | 每个选择结果测试 |
| `EndingResolver` | 普通结局解析 | 不处理 Boss 伤害 | 结局映射测试 |
| `FinalChoiceType` | 结局枚举 | 新增结局需同步 provider/resolver/test | 枚举覆盖测试 |

### 3.9 `zuul.custom`

| 函数或类 | 当前职责 | 开发要求 | 测试要求 |
| --- | --- | --- | --- |
| `CustomChapterLoader.load(...)` | 读取 JSON | 不校验业务完整性太多，交给 validator | 文件存在/不存在/格式错误 |
| `CustomChapterValidator.validate(...)` | 校验配置 | 返回清晰错误，不构建世界 | 缺字段、非法引用测试 |
| `CustomWorldBuilder.build(...)` | 构建自定义地图 | 不注册主线事件 | 房间、出口、事件绑定测试 |
| `CustomChapterService` | 自定义章节门面 | 对外提供 list/info/validate/play | 服务级流程测试 |
| `CustomEventExecutor.execute(...)` | 执行自定义事件动作 | 动作类型单一、可扩展 | 每种动作单独测试 |
| `CustomBattleEvent`、`CustomPuzzleEvent` | 自定义事件 | 只启动对应状态，不写主流程 | 触发状态测试 |
| `LegacyBossArchive` | Boss 档案读写 | 文件路径和 ID 清洗独立处理 | 存、查、删测试 |

### 3.10 `zuul.save`

| 函数或类 | 当前职责 | 开发要求 | 测试要求 |
| --- | --- | --- | --- |
| `SaveService.save(String, GameContext)` | 保存当前状态 | 只调用 snapshot，不执行命令 | 成功保存和非法 ID 测试 |
| `SaveService.load(String, GameContext)` | 恢复状态 | 恢复后上下文一致 | 位置、背包、flag、phase 测试 |
| `SaveService.listSaves()` | 列出存档 | 不读取完整存档内容 | 空列表/多存档测试 |
| `SaveService.deleteSave(...)` | 删除存档 | 不影响 profile | 删除存在/不存在测试 |
| `SaveService.loadProfile/saveProfile` | 持久化玩家档案 | 与普通存档分离 | Creator Mode 持久化测试 |
| `GameSaveData`、`ProfileState` | 数据对象 | 不加业务方法 | JSON 序列化测试 |

### 3.11 `zuul.web` 与 `web/src`

| 函数或类 | 当前职责 | 开发要求 | 测试要求 |
| --- | --- | --- | --- |
| `WebApi.createApp()` | HTTP 路由 | 只绑定 API，不写游戏规则 | API smoke test |
| `GameSessionService.perform(...)` | Web 动作入口 | 只转换 action 到 Game 命令或小游戏消息 | 每种 action 测试 |
| `GameSessionService.snapshot(...)` | 游戏状态快照 | 只读 context，不修改状态 | 快照字段测试 |
| `GameSnapshot` | 前端数据结构 | 字段变更必须同步 TS 类型 | Java 和前端测试 |
| `web/src/api.ts` | 前端 API | 只处理请求响应，不写 UI 状态 | API mock 测试 |
| `web/src/App.tsx` | 前端界面 | 只调用 API 和渲染状态 | 组件交互测试 |
| `web/src/types.ts` | TS 类型 | 与 `GameSnapshot` 同步 | 类型检查和测试 |

## 4. 细化 Issue 清单

以下 issue 粒度比原始 13 个更小，更适合两人并行开发。编号可作为 GitHub issue 标题前缀。

### DEV-01 需求、架构边界与 issue 建设

负责人：吴雨诚

主要文件：`docs/*`、`.github/*`

禁止修改：业务代码

函数要求：无

验收：

1. 需求文档包含模块划分、函数职责和开发计划。
2. issue/PR 模板可直接使用。
3. GitHub milestone、label 和 issue 按文档创建。

### DEV-02 命令解析与命令契约测试

负责人：吴雨诚

主要文件：`src/main/java/zuul/core/Command.java`、`CommandParser.java`、`src/test/java/zuul/core/CommandParserTest.java`

禁止修改：`Game.java` 业务分支逻辑

函数要求：

1. `CommandParser.parse` 保持无副作用。
2. 支持命令词大小写/空格容错。
3. 参数原样保留，供业务模块处理。

验收：

1. 空输入返回 unknown 或等价非法命令。
2. `go north` 解析为 command=`go`，argument=`north`。
3. `choose write_own_chapter` 保留完整参数。

### DEV-03 主地图拓扑与房间绑定

负责人：董修宇

主要文件：`src/main/java/zuul/world/*`、`src/test/java/zuul/world/WorldMapTest.java`

慎改文件：`RoomFactory.java` 可改，但不要同时修改事件实现。

函数要求：

1. `RoomFactory.createWorld` 只负责创建房间、出口、`eventId`、`puzzleId`。
2. `Room.describe(boolean)` 根据谜题状态选择普通/已解决描述。
3. `WorldMap.getRooms` 返回不可变视图，避免外部误改。

验收：

1. README 中主地图每条边都有测试或人工验证。
2. 所有房间 ID 唯一。
3. 所有绑定的 `eventId`、`puzzleId` 有后续 issue 负责注册。

### DEV-04 房间描述与剧情文本解耦

负责人：吴雨诚

主要文件：`src/main/java/zuul/story/*`、`src/main/java/zuul/world/RoomFactory.java`、相关测试

禁止修改：谜题、战斗算法

函数要求：

1. `StoryTextProvider` 只负责文本选择，不改变游戏状态。
2. 房间 fallback 文本和本地化文本保持一致语义。
3. 剧情文本中的关键道具名与 `ItemRegistry` ID 对齐。

验收：

1. 起点、记忆图书馆、炼金工坊、王座等关键房间文本可读取。
2. 缺少本地化文本时 fallback 不为空。

### DEV-05 物品注册与背包语义

负责人：董修宇

主要文件：`src/main/java/zuul/item/Item.java`、`ItemRegistry.java`、`src/main/java/zuul/player/Inventory.java`、测试

禁止修改：事件奖励发放逻辑

函数要求：

1. `ItemRegistry.defaults` 注册所有主线关键物品和材料。
2. `Inventory.addItem` 的重复策略必须固定并测试。
3. `Inventory.describe` 不依赖 Web 或剧情模块。

验收：

1. README 中列出的反循环关键物品均能查到。
2. 材料物品、合成结果物品均能查到。
3. 空背包和非空背包输出稳定。

### DEV-06 合成系统与配方测试

负责人：董修宇

主要文件：`src/main/java/zuul/item/CraftingSystem.java`、`CraftingRecipe.java`、`src/test/java/zuul/item/CraftingSystemTest.java`

禁止修改：`Game.craft`，除非集成 issue 统一处理提示文本。

函数要求：

1. `CraftingRecipe.canCraft` 只判断材料，不改背包。
2. `CraftingSystem.craft` 负责扣除/保留材料策略并发放结果。
3. `craftSoulBell` 只作为 `craft("soul_bell", inventory)` 的便捷入口。

验收：

1. 缺少任一材料不能合成。
2. 材料齐全可以合成 `soul_bell`。
3. 重复合成策略明确，不产生异常。

### DEV-07 谜题注册表与引擎

负责人：董修宇

主要文件：`src/main/java/zuul/puzzle/Puzzle*.java`、`src/test/java/zuul/puzzle/PuzzleRegistryTest.java`

禁止修改：具体内置谜题规则

函数要求：

1. `PuzzleRegistry.register` 注册 ID 到实例。
2. `PuzzleEngine.inspectCurrentPuzzle` 只负责当前房间谜题查询。
3. `PuzzleEngine.attemptCurrentPuzzle` 将输入转交具体谜题。

验收：

1. 无谜题房间返回明确提示。
2. 有谜题房间能返回描述。
3. 未注册谜题 ID 有明确失败表现，不崩溃。

### DEV-08 内置谜题规则完善

负责人：董修宇

主要文件：`src/main/java/zuul/puzzle/builtin/*`、对应测试

禁止修改：`PuzzleEngine`、`Game.java`

函数要求：

1. 每个谜题类只实现自己的 `attempt` 和 `isSolved`。
2. 谜题成功时设置对应 solved flag 或发放对应线索。
3. 谜题失败不破坏玩家背包、地图和事件状态。

验收：

1. `PasswordPuzzle` 覆盖正确、错误、重复输入。
2. `DirectionSequencePuzzle` 覆盖正确序列和错误序列。
3. `LogicChoicePuzzle` 覆盖碎片数量不足和满足。
4. `ItemCombinationPuzzle` 覆盖材料缺失和满足。

### DEV-09 事件引擎基础能力

负责人：吴雨诚

主要文件：`src/main/java/zuul/event/EventEngine.java`、`GameEvent.java`、`EventResult.java`、测试

禁止修改：小游戏具体实现、谜题具体实现

函数要求：

1. `triggerRoomEvent` 只从当前房间读取事件 ID。
2. `trigger` 对未注册事件不崩溃。
3. 延迟任务存在时不提前标记事件完成。
4. `completeEvent` 只负责事件完成 flag 和 room event 清理。

验收：

1. 普通事件触发后设置 `event_completed.<id>`。
2. 小游戏启动事件不会立即完成。
3. 自定义战斗/自定义谜题启动事件不会立即完成。

### DEV-10 原子事件与奖励/flag

负责人：吴雨诚

主要文件：`RewardEvent.java`、`WorldFlagEvent.java`、`StoryEvent.java`、`BossDoorEvent.java`、测试

禁止修改：`EventEngine` 路由

函数要求：

1. `RewardEvent.trigger` 只发放一个奖励并返回文本。
2. `WorldFlagEvent.trigger` 只设置一个或一组 flag。
3. `StoryEvent.trigger` 只输出文本。
4. `BossDoorEvent.trigger` 只判断进入 Boss 的条件。

验收：

1. 重复触发不会重复发放关键奖励，或重复策略明确。
2. flag 名称符合 `FlagRegistry` 或文档命名。
3. Boss 门条件覆盖有/无 `soul_bell`。

### DEV-11 小游戏 API 与桥接层

负责人：董修宇

主要文件：`src/main/java/zuul/minigame/api/*`、`bridge/*`、`MiniGameBridgeTest.java`

禁止修改：内置小游戏规则

函数要求：

1. `MiniGameBridge.startMiniGame` 创建 session 并返回 start response。
2. `MiniGameBridge.dispatch` 只按 sessionId 路由。
3. `MiniGameBridge.refresh` 不创建新 session。
4. `MiniGameSessionManager` 管理 session 生命周期。

验收：

1. 不存在的 session 返回可理解错误。
2. 已结束 session 不能继续改变结果。
3. viewState 可被 Web 层读取。

### DEV-12 骰子小游戏

负责人：董修宇

主要文件：`src/main/java/zuul/minigame/builtin/dice/*`、测试

禁止修改：事件奖励解析

函数要求：

1. `DiceMiniGame.createSession` 只创建骰子 session。
2. `DiceMiniGameSession.handleMessage` 支持 roll 或等价动作。
3. 结果类型映射到 `MiniGameResultType`。

验收：

1. 掷骰后 session 结束。
2. 结果包含 score 和必要 data。
3. 非法输入有提示。

### DEV-13 点数小游戏

负责人：董修宇

主要文件：`src/main/java/zuul/minigame/builtin/point/*`、测试

禁止修改：Web UI

函数要求：

1. session 内部维护题目和当前分数。
2. `handleMessage` 校验输入并更新进度。
3. `viewState` 暴露前端需要的数据，不暴露内部随机实现。

验收：

1. 正确输入增加分数。
2. 错误输入进入失败或部分成功。
3. 刷新状态不改变分数。

### DEV-14 连线小游戏

负责人：董修宇

主要文件：`src/main/java/zuul/minigame/builtin/linkmatch/*`、测试

禁止修改：`MiniGameBridge`

函数要求：

1. `createBoard` 只生成棋盘。
2. `canMatch` 和 `hasPath` 只判断路径。
3. `handleMessage` 解析坐标并调用匹配判断。
4. `viewState` 输出棋盘、倒计时、阶段。

验收：

1. 可匹配路径能消除。
2. 不可匹配路径不能消除。
3. 时间到后返回失败或超时结果。

### DEV-15 小游戏结果到主线事件映射

负责人：吴雨诚

主要文件：`DefaultMiniGameResultResolver.java`、`MiniGameResultResolver.java`、测试

禁止修改：小游戏算法

函数要求：

1. `resolve(eventId, result, context)` 按事件 ID 和结果类型解释奖励。
2. result 为 null 或 cancelled 时返回稳定文本。
3. 奖励和 flag 写入只发生在 resolver 或事件层。

验收：

1. 骰子大成功能获得对应关键物品或状态。
2. 失败结果不误发奖励。
3. 未知 eventId 有明确默认处理。

### DEV-16 Boss 配置与伤害公式

负责人：董修宇

主要文件：`src/main/java/zuul/battle/*`、`src/test/java/zuul/battle/*`

禁止修改：结局系统

函数要求：

1. `BossFactory` 只负责创建 Boss。
2. `DamageCalculator` 保持纯函数或近似纯函数。
3. `BattleSystem` 输入战斗对象，输出 `CombatResult`。

验收：

1. 默认 Boss 属性符合设计。
2. 玩家拥有弱化条件时伤害或难度变化可验证。
3. 胜利、失败都能返回稳定结果。

### DEV-17 最终选择生成

负责人：吴雨诚

主要文件：`FinalChoiceProvider.java`、`FinalChoice.java`、`FinalChoiceType.java`、测试

禁止修改：Boss 战斗

函数要求：

1. 只根据关键物品数量和 ID 生成选项。
2. 生成顺序稳定，方便 Web 和命令行展示。
3. 每个 `FinalChoice` 包含 ID、标题、描述或等价字段。

验收：

1. 0 个关键物品只解锁基础选项。
2. 5 个关键物品解锁 `write_own_chapter`。
3. 输入编号和 ID 都能找到对应选择。

### DEV-18 最终选择解析与 Creator Mode

负责人：吴雨诚

主要文件：`FinalChoiceResolver.java`、`EndingResolver.java`、`SaveService` profile 相关测试

禁止修改：选择生成规则

函数要求：

1. `resolve` 根据选择设置结局 flag。
2. 真结局设置 `cycle_broken` 和 `creator_mode_unlocked`。
3. profile 持久化由 `SaveService` 处理。

验收：

1. 普通结局不会误解锁 Creator Mode。
2. 真结局解锁后重启/继续仍保留。
3. 已完成结局记录可查询。

### DEV-19 存档快照与恢复

负责人：吴雨诚

主要文件：`src/main/java/zuul/save/*`、`src/test/java/zuul/save/SaveServiceTest.java`

禁止修改：游戏命令业务逻辑

函数要求：

1. `snapshot(GameContext)` 捕获位置、生命、背包、状态、flag、counter、phase。
2. `load` 恢复上下文，不新建不必要的全局依赖。
3. profile 与普通 save 分离。

验收：

1. 保存后文件存在。
2. 加载后当前位置、背包和 flag 一致。
3. 自定义战斗状态保存/恢复符合设计。

### DEV-20 自定义章节加载与校验

负责人：吴雨诚

主要文件：`CustomChapterLoader.java`、`CustomChapterValidator.java`、配置类、测试

禁止修改：主线地图和主线事件

函数要求：

1. loader 负责 JSON 到 config。
2. validator 检查 chapterId、startRoom、room 引用、event 引用、enemy 配置。
3. 错误信息面向用户可读。

验收：

1. 合法章节通过。
2. 缺少起点、非法出口、非法事件均失败。
3. 错误信息包含具体字段或 ID。

### DEV-21 自定义世界构建与事件执行

负责人：吴雨诚

主要文件：`CustomWorldBuilder.java`、`CustomChapterService.java`、`CustomEventExecutor.java`、测试

禁止修改：内置 `RoomFactory`

函数要求：

1. `CustomWorldBuilder.build` 只构建自定义 `WorldMap`。
2. `CustomChapterService.play` 负责从主线切换到自定义章节。
3. `CustomEventExecutor.execute` 按动作类型执行，如 setFlag、giveItem、text。

验收：

1. `custom list/info/validate/play` 行为稳定。
2. 未解锁 Creator Mode 时拒绝 play。
3. 自定义事件能设置 flag 或发放物品。

### DEV-22 Web 后端快照与动作转换

负责人：吴雨诚

主要文件：`src/main/java/zuul/web/GameSessionService.java`、`GameSnapshot.java`、`GameAction*.java`、测试

禁止修改：前端 UI 和游戏规则模块

函数要求：

1. `perform` 校验 action 后调用 Game。
2. `toCommand` 只做 action 到命令字符串转换。
3. `snapshot` 只读 context 生成 `GameSnapshot`。
4. `availableActions` 根据 phase 和当前状态生成动作列表。

验收：

1. NEW_GAME、COMMAND、SAVE、LOAD、MINI_GAME 等动作可用。
2. 快照包含房间、背包、地图、谜题、小游戏、战斗、结局信息。
3. 非法 action 返回明确异常或错误。

### DEV-23 Web 前端页面与类型同步

负责人：董修宇

主要文件：`web/src/App.tsx`、`api.ts`、`types.ts`、`locales/*`、前端测试

禁止修改：Java 后端

函数要求：

1. `api.ts` 只封装 HTTP 请求。
2. `types.ts` 与 `GameSnapshot` 字段同步。
3. `App.tsx` 只渲染状态和触发 action，不写游戏规则。
4. 本地化文本不混入业务判断。

验收：

1. 页面可开始、继续、输入命令。
2. 小游戏和最终选择有可操作 UI。
3. `npm test` 和 `npm run build` 通过。
4. 浏览器网页端是主要游玩入口，命令行仅作为调试入口。

### DEV-24 Maven CI 与自动打包

负责人：吴雨诚

主要文件：`pom.xml`、`.github/workflows/maven.yml`、README 运行说明

禁止修改：业务模块

函数要求：无

验收：

1. `mvn -B test package` 通过。
2. shade jar 可执行并启动 Web 服务或主入口。
3. GitHub Actions 在 push/PR 时通过。

### DEV-25 主流程集成与回归测试

负责人：两人协作，吴雨诚合并

主要文件：`src/test/java/zuul/core/*`、`README.md`、必要时少量修改 `Game.java`、`GameFactory.java`

允许修改高冲突文件：是，仅此 issue

函数要求：

1. `GameFactory` 统一注册事件、谜题、小游戏和服务。
2. `Game` 只补齐模块调用，不把模块内部算法写进来。
3. 新增命令必须通过 `CommandParser` 和 `handleCommand` 接入。

验收：

1. README walkthrough 至少一条路线可走通。
2. 真结局可解锁 Creator Mode。
3. 自定义章节可进入。
4. `mvn -B test package` 通过。

### DEV-26 文档、报告与演示视频

负责人：吴雨诚主写，董修宇补充个人工作

主要文件：`README.md`、`REPORT.docx` 或 `REPORT.pdf`、`docs/*`

禁止修改：业务代码

函数要求：无

验收：

1. README 说明运行、玩法、架构、测试和打包方式。
2. 报告说明需求、设计、实现、测试、协作、AI 使用情况。
3. 视频标题以【武理26软工实践】开头。
4. 报告中列出每位成员对应 issue、分支和提交。

### DEV-27 浏览器网页端专项改造

负责人：两人协作，吴雨诚负责后端 API 和验收，董修宇负责前端页面和资源接入

主要文件：`src/main/java/zuul/web/*`、`web/src/*`、`web/public/assets/**`、`resources/images/manifest_full.csv`

允许修改高冲突文件：`GameSessionService.java` 可由吴雨诚统一修改，前端成员不直接修改后端高冲突文件。

函数要求：

1. `WebApi.createApp` 保持 API 路由和静态资源服务职责。
2. `GameSessionService.perform` 只把 Web action 转换为游戏操作，不写前端展示逻辑。
3. `GameSnapshot` 覆盖主菜单、探索、背包、地图、谜题、小游戏、战斗、结局、存档和资源 key。
4. `web/src/api.ts` 只封装请求，不实现规则。
5. React 组件只负责展示和交互，不复制 Java 规则。
6. `asset-manifest.json` 管理所有图片资源 key，缺图必须 fallback。

验收：

1. 浏览器可完成主流程，不依赖命令行。
2. 场景、道具、地图、小游戏、Boss、结局均有图像资源展示。
3. P0 美术资源完成接入。
4. `cd web && npm test && npm run build` 通过。
5. `mvn -B test package` 通过。
6. README 和报告以网页端作为主要演示方式。

## 5. 两人并行开发安排

建议按以下顺序推进，尽量避免同时修改同一文件。

| 时间 | 吴雨诚任务 | 董修宇任务 | 集成点 |
| --- | --- | --- | --- |
| Day 1 | DEV-01、DEV-02 | DEV-03 | 确认命令和地图 ID |
| Day 2 | DEV-04、DEV-09 | DEV-05、DEV-06 | 确认 itemId、flag 命名 |
| Day 3 | DEV-10、DEV-15 | DEV-07、DEV-08 | 确认 puzzleId 和 eventId |
| Day 4 | DEV-17、DEV-18 | DEV-11、DEV-12 | 确认小游戏结果类型 |
| Day 5 | DEV-19 | DEV-13、DEV-14 | 确认存档是否保存小游戏状态 |
| Day 6 | DEV-20、DEV-21 | DEV-16 | 确认 Boss 和自定义敌人字段 |
| Day 7 | DEV-22 | DEV-23 | 对齐 `GameSnapshot` 和 `types.ts` |
| Day 8 | DEV-27 后端 API、资源验收 | DEV-27 前端页面、资源接入 | 浏览器网页端主流程 |
| Day 9 | DEV-24、DEV-25 | DEV-25 回归协助 | 合并高冲突文件 |
| Day 10 | DEV-26、答辩材料 | README 补充、视频演示 | 最终交付 |

## 6. ID 与命名约定

统一命名能减少重复开发。

| 类型 | 命名格式 | 示例 |
| --- | --- | --- |
| 房间 ID | 小写蛇形 | `memory_library`、`zuul_throne` |
| 谜题 ID | `<room>_<purpose>` | `rune_floor_sequence` |
| 事件 ID | `<room>_<action>` | `broken_shelf_truth` |
| 物品 ID | 小写蛇形 | `blank_dice`、`soul_bell` |
| flag | `<domain>.<name>` 或 `<prefix>.<id>` | `event_completed.broken_shelf_truth` |
| 存档 ID | 字母、数字、下划线、短横线 | `slot_1` |
| 分支名 | `<type>/<issue>-<name>` | `feature/dev-08-puzzles` |

## 7. PR 合并顺序

推荐合并顺序：

1. 文档和模板：DEV-01。
2. 低冲突基础模块：DEV-02、DEV-03、DEV-05、DEV-07、DEV-11、DEV-16、DEV-17。
3. 业务规则模块：DEV-06、DEV-08、DEV-10、DEV-12、DEV-13、DEV-14、DEV-15、DEV-18、DEV-19。
4. 自定义和 Web 基础：DEV-20、DEV-21、DEV-22、DEV-23。
5. 浏览器网页端专项：DEV-27。
6. 工程和集成：DEV-24、DEV-25。
7. 交付材料：DEV-26。

如果两个 PR 同时修改高冲突文件，必须先合并一个，另一个 rebase 或重新同步后再验收。

## 8. 每个 Issue 的最小交付物

每个 issue 至少交付：

1. 代码或文档变更。
2. 对应测试，或明确的手动验收步骤。
3. PR 描述中的“修改文件范围”。
4. PR 描述中的“未修改共享文件”说明。
5. 若新增 ID，需要在 PR 中列出新增的 roomId、eventId、puzzleId、itemId、flag。
