# World of Zuul: Uncertain Fate 需求分析文档

## 1. 文档说明

本文档用于软件工程实训任务二“小组协同开发”的需求分析与开发计划说明。项目基于经典 `world-of-zuul` 文本冒险游戏扩展，改造为以前后端分离网页端为主要入口，具备完整交互界面、功能逻辑、美术资源、自动化测试和 Maven 项目管理能力的叙事解谜 RPG。

项目小组为 2 人。吴雨诚负责需求分析、任务拆分、开发协调、进度跟踪、集成验收和报告统筹；董修宇负责核心功能开发、测试补充和文档配合。由于任务书建议 3-4 人组队，本项目通过更清晰的 issue 分工、分支记录、提交记录和 PR 审查记录体现两名成员的实际工作量。

## 2. 项目目标

项目名称：World of Zuul: Uncertain Fate

项目定位：基于 Java 后端和 React/Vite 前端的浏览器网页端叙事解谜 RPG。原 Java 命令行游戏入口保留为开发调试和回归测试手段，最终交付、演示和答辩以浏览器网页端为主。

总体目标：

1. 在原始 Zuul 游戏的房间移动和命令解析基础上，扩展完整的游戏剧情和地图探索流程。
2. 增加物品、背包、合成、谜题、小游戏、战斗、最终选择和多结局机制。
3. 提供自定义章节能力，使玩家在通关后能够加载 JSON 配置章节。
4. 将玩家主要交互从命令行改造为浏览器网页端，提供主菜单、探索场景、背包、地图、谜题、小游戏、战斗、结局和 Creator Mode 可视化界面。
5. 通过现有美术资源和补充资源形成统一的暗色奇幻网页游戏视觉风格。
6. 使用 GitHub issue、分支、PR、Actions、前端构建和 Maven 打包形成规范协同开发流程。

## 3. 用户与使用场景

目标用户：

1. 玩家：通过浏览器网页端体验叙事解谜 RPG。
2. 开发小组成员：在 GitHub 上协同开发、测试、集成和发布。
3. 教师/助教：根据仓库提交、issue、测试、报告和演示视频检查实训完成情况。

典型场景：

1. 玩家进入浏览器主菜单，选择新游戏、继续游戏或查看已解锁内容。
2. 玩家在探索界面查看场景图、剧情文本、方向按钮、背包、地图和线索。
3. 玩家通过网页按钮或输入框完成移动、调查、解谜、使用道具和合成。
4. 玩家在关键节点进入可视化小游戏或 Boss 战，并根据结果获得道具或世界状态。
5. 玩家击败 Boss 后进入 Fate Core 最终选择界面，根据反循环关键物品解锁不同结局。
6. 玩家达成真结局后解锁 Creator Mode，在网页端加载并游玩自定义章节。
7. 小组成员基于 issue 开发功能分支，提交 PR，经测试和吴雨诚验收后合并。

## 4. 功能需求

| 编号 | 需求名称 | 预期功能 | 功能实现 | 验收标准 |
| --- | --- | --- | --- | --- |
| FR-01 | 基础命令解析 | 支持玩家输入游戏命令并执行对应动作 | `zuul.core.CommandParser` 解析输入，`zuul.core.Game` 根据命令分发逻辑 | 输入合法命令可得到正确反馈；非法命令有提示 |
| FR-02 | 地图与房间探索 | 玩家可以在多个房间间移动，查看房间描述和出口 | `zuul.world.WorldMap`、`Room`、`Direction`、`RoomFactory` 管理地图结构 | 房间连接正确，移动方向和 README 地图一致 |
| FR-03 | 剧情与线索系统 | 玩家在探索时获得剧情文本、线索和世界状态变化 | `zuul.story`、`zuul.event`、`zuul.state` 负责剧情片段、事件和 flag | 关键剧情节点可重复验证，状态变化可查询 |
| FR-04 | 背包与物品系统 | 玩家可获得、查看、使用物品 | `zuul.player.Inventory`、`zuul.item.ItemRegistry` 管理物品 | `inventory`/`bag` 能展示物品，关键物品影响流程 |
| FR-05 | 合成系统 | 玩家可将材料合成为关键道具 | `zuul.item.CraftingSystem` 和 `CraftingRecipe` 管理配方 | 材料充足时可合成 `soul_bell`，材料不足时提示原因 |
| FR-06 | 谜题系统 | 地图关键节点可通过密码、逻辑、方向序列、物品组合等谜题解锁 | `zuul.puzzle.PuzzleEngine` 和内置谜题类处理解谜逻辑 | 正确答案推进剧情，错误答案不破坏游戏状态 |
| FR-07 | 小游戏系统 | 在关键剧情中触发骰子、点数、连线等小游戏 | `zuul.minigame` API、Session、Registry 和 Bridge 统一小游戏接口 | 小游戏可开始、输入、结束，并返回标准结果 |
| FR-08 | 事件系统 | 小游戏和谜题结果能转换为奖励、世界状态、剧情文本或 Boss 弱化效果 | `zuul.event.EventEngine`、`RewardEvent`、`WorldFlagEvent`、`MiniGameEvent` 等实现事件执行 | 事件执行结果可预测并被单元测试覆盖 |
| FR-09 | Boss 战斗系统 | 玩家在最终区域与 Zuul Overlord 战斗 | `zuul.battle.BattleSystem`、`Boss`、`BossFactory`、`DamageCalculator` 计算战斗过程 | Boss 属性、弱点和战斗结果符合设计 |
| FR-10 | 最终选择与多结局 | 击败 Boss 后根据关键物品数量解锁不同结局选项 | `zuul.ending.FinalChoiceProvider` 和 `FinalChoiceResolver` 生成并解析选择 | 收集不同数量关键物品时，最终选项数量不同 |
| FR-11 | 存档系统 | 玩家可以保存、加载、查看存档 | `zuul.save.SaveService`、`GameSaveData`、`ProfileState` 保存游戏状态 | `save`、`load`、`saves` 命令可正确工作 |
| FR-12 | 自定义章节 | 通关后可加载 JSON 自定义章节 | `zuul.custom` 负责配置加载、验证、世界构建和事件执行 | `custom validate` 可检查章节；Creator Mode 解锁后可游玩 |
| FR-13 | 前后端分离 Web 架构 | 浏览器端负责 UI，Java 后端负责游戏规则 | `zuul.web.WebApi` 暴露 JSON API，`web/src/api.ts` 调用接口 | 前端不复制后端规则，状态来自 `GameSnapshot` |
| FR-14 | 浏览器主菜单 | 玩家可在网页端开始、继续、查看锁定内容和切换语言 | React `MainMenu` 使用封面主视觉和菜单状态 | 新游戏、继续游戏、Creator Mode 锁定态可展示 |
| FR-15 | 网页探索界面 | 场景图、剧情文本、方向移动、事件日志和常用动作可视化 | React `GameScreen`、HUD、叙事面板、方向盘 | 玩家可不输入原始命令完成主要探索 |
| FR-16 | 网页背包/地图/状态 Overlay | 玩家可在网页端查看道具、地图、线索、状态和存档 | Overlay 面板读取 `GameSnapshot` | 道具图标、地图节点、存档操作正常 |
| FR-17 | 网页谜题/小游戏/战斗界面 | 谜题、骰子、点数、连线、Boss 战均有可视化界面 | React 组件读取 puzzle、miniGame、battle 快照 | 关键交互有选中、成功、失败和 loading/error 反馈 |
| FR-18 | 网页最终选择与结局 | Fate Core 选择和结局图在浏览器中展示 | Choice/Ending 组件读取 choices、ending 快照 | 真结局可解锁 Creator Mode |
| FR-19 | 美术资源系统 | 场景、道具、Boss、地图、小游戏、结局资源统一管理 | `web/public/assets` 和 `asset-manifest.json` | 所有 `assetKey` 可解析，缺失时有 fallback |
| FR-20 | Maven 项目管理 | 项目可通过 Maven 编译、测试、打包 | `pom.xml` 配置 Java 21、JUnit、Javalin、JaCoCo、shade plugin，并纳入 `web/dist` | `mvn test package` 通过并生成可执行 Jar |
| FR-21 | 自动化 CI | 代码推送或 PR 时自动运行测试和打包 | `.github/workflows/maven.yml` 触发 Maven CI，前端任务可扩展加入 CI | GitHub Actions 成功完成测试和打包 |

## 5. 非功能需求

1. 可维护性：模块职责清晰，核心游戏流程、事件、谜题、小游戏、战斗、结局、存档和 Web 接口分包管理。
2. 可测试性：核心逻辑需有 JUnit 测试，Web 前端需保留必要的组件和 API 测试。
3. 可扩展性：新增房间、谜题、小游戏、道具和自定义章节时，应尽量复用已有注册表、事件引擎和配置加载机制。
4. 可视化体验：浏览器页面必须使用真实美术资源展示场景、道具、地图、小游戏、战斗和结局，不以纯文本替代主要体验。
5. 可靠性：非法输入、错误配置、API 失败和失败战斗应有明确提示，避免程序崩溃或页面空白。
6. 可交付性：项目必须保留 README、报告、演示视频、CI 记录、前端构建产物和可执行 Jar 作为交付证据。
7. 协同规范：每个开发任务必须对应 issue，代码变更必须走分支、提交、PR、测试、合并流程。

## 6. 模块划分

| 模块 | 包或目录 | 职责 | 负责人建议 |
| --- | --- | --- | --- |
| 核心流程模块 | `src/main/java/zuul/core` | 游戏主循环、命令分发、上下文管理、菜单控制 | 吴雨诚 |
| 世界地图模块 | `src/main/java/zuul/world` | 房间、方向、地图构建和移动关系 | 董修宇 |
| 玩家与物品模块 | `src/main/java/zuul/player`、`zuul/item` | 背包、物品注册、合成配方 | 董修宇 |
| 谜题模块 | `src/main/java/zuul/puzzle` | 谜题接口、谜题引擎、内置谜题 | 董修宇 |
| 事件模块 | `src/main/java/zuul/event` | 游戏事件注册、执行、奖励和状态转换 | 吴雨诚 |
| 小游戏模块 | `src/main/java/zuul/minigame` | 小游戏统一接口、路由、内置小游戏 | 董修宇 |
| 战斗模块 | `src/main/java/zuul/battle` | Boss 模型、战斗结算、伤害计算 | 董修宇 |
| 结局模块 | `src/main/java/zuul/ending` | 最终选择生成、结局解析、真结局解锁 | 吴雨诚 |
| 自定义章节模块 | `src/main/java/zuul/custom` | JSON 配置加载、校验、事件执行和章节世界构建 | 吴雨诚 |
| 存档模块 | `src/main/java/zuul/save` | 保存、加载、存档列表和玩家档案状态 | 吴雨诚 |
| Web 后端模块 | `src/main/java/zuul/web` | Javalin API、Web action、GameSnapshot、存档 API、静态资源服务 | 吴雨诚 |
| Web 前端模块 | `web/src` | React/Vite 页面、组件、交互状态、本地化、前端测试 | 董修宇 |
| 美术资源模块 | `resources/images`、`resources/art-reference`、`web/public/assets` | 场景、道具、Boss、地图、小游戏、结局、UI 面板和 manifest 管理 | 两人协作，董修宇整理，吴雨诚验收 |
| 测试与 CI | `src/test`、`web/src/*.test.*`、`.github/workflows` | 单元测试、前端测试、Maven CI、打包验证 | 两人协作，吴雨诚验收 |

## 7. 开发工期与里程碑

建议开发周期：14 天。若课程安排不同，可将日期整体顺延，保持阶段和验收物不变。

| 阶段 | 时间 | 主要任务 | 输出物 |
| --- | --- | --- | --- |
| M1 需求分析与计划 | 2026-06-05 至 2026-06-06 | 阅读任务书，确定项目主题、功能扩充点、模块划分、分工和 issue | 需求文档、issue 清单、里程碑 |
| M2 核心功能开发 | 2026-06-07 至 2026-06-10 | 完成地图、物品、谜题、事件、小游戏、战斗、结局等核心功能 | 功能分支、单元测试、PR |
| M3 网页端改造与资源接入 | 2026-06-11 至 2026-06-13 | 完成前后端 API、浏览器主界面、Overlay、小游戏/战斗/结局 UI 和 P0 美术资源接入 | Web 页面、asset manifest、前后端测试 |
| M4 集成测试与浏览器验收 | 2026-06-14 至 2026-06-15 | 运行网页端完整流程测试，修复缺陷，补充 README | 浏览器验收记录、测试报告、修复记录、README |
| M5 打包与交付 | 2026-06-16 至 2026-06-18 | Maven 打包、撰写报告、录制 5-10 分钟视频、准备答辩 | 可执行 Jar、REPORT、bilibili 视频、答辩材料 |

## 8. 角色分工

| 角色 | 成员 | 主要职责 | 工作量证据 |
| --- | --- | --- | --- |
| 组长 | 吴雨诚 | 需求分析、任务拆分、issue 管理、进度协调、核心流程和结局/自定义章节集成、PR 审核、报告统筹 | 需求文档、issue 分配、PR Review、合并记录、报告章节 |
| 组员 | 董修宇 | 地图、谜题、物品、小游戏、战斗、Web 前端页面、美术资源整理、测试补充、演示配合 | 功能分支、代码提交、前端页面、资源 manifest、测试用例、PR、视频演示片段 |

更细的函数级分工、文件边界和冲突规避规则见 [细化 Issue 与模块级开发计划](detailed-issue-development-plan.md)。实际开发时优先按该文档中的 `DEV-01` 至 `DEV-27` 创建 GitHub issue。

网页端专项改造、前后端 API、美术资源规范和 `WEB-01` 至 `WEB-12` 任务见 [浏览器网页端游戏改造方案](web-game-transformation-plan.md)。

## 9. 验收标准

课程任务验收：

1. 仓库中存在完整代码、README、需求/流程文档和报告文件。
2. GitHub issue 能体现任务拆分、负责人、状态和验收标准。
3. 每位成员有独立分支和提交记录。
4. Pull Request 有测试结果和审查记录。
5. GitHub Actions 能自动执行 Maven 测试和打包。
6. 项目可生成可执行 Jar。
7. 报告中说明项目设计、实现、测试、协作流程和 AI 辅助使用情况。
8. 视频标题使用【武理26软工实践】前缀并展示核心玩法、代码结构和协作过程。

项目功能验收：

1. 玩家可从起点完成至少一条完整通关路径。
2. 地图探索、谜题、小游戏、战斗、最终选择均可正常运行。
3. 真结局能够解锁 Creator Mode。
4. 自定义章节能被校验和加载。
5. 关键模块测试通过，Maven 打包成功。

## 10. 风险与应对

| 风险 | 影响 | 应对措施 |
| --- | --- | --- |
| 两人小组人手少 | 开发、测试和文档压力集中 | issue 细化到可验收任务，优先保证核心闭环 |
| 功能过多导致集成复杂 | 容易出现流程断点 | 每个模块提供测试，吴雨诚负责阶段性集成 |
| Web 前端与 Java 后端接口不一致 | 演示时交互失败 | API 变更必须同步更新前端测试和文档 |
| 自定义章节配置错误 | 玩家无法进入扩展内容 | 保留 validator，并为样例章节编写测试 |
| GitHub Actions 失败 | 影响交付证明 | 合并前先本地运行 `mvn test package` |
