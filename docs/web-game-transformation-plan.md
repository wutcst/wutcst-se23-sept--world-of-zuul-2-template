# 浏览器网页端游戏改造方案

## 1. 改造目标

项目交付目标从“Java 命令行文本冒险游戏”调整为“前后端分离的浏览器网页端叙事解谜 RPG”。

命令行入口保留为开发调试和回归测试入口，但最终展示、答辩和用户体验以浏览器网页端为主。玩家不再需要记忆大量命令，而是在浏览器中通过主菜单、场景画面、方向按钮、背包、地图、谜题面板、小游戏界面、战斗面板、最终选择界面完成完整游戏流程。

## 2. 总体架构

```text
浏览器 React/Vite 前端
  - 页面渲染
  - 玩家操作
  - 美术资源展示
  - 本地化文本
  - 游戏状态快照呈现
        |
        | HTTP JSON API
        v
Java Javalin 后端
  - 游戏规则
  - 命令调度
  - 地图/谜题/事件/小游戏/战斗/结局
  - 存档
  - 自定义章节
        |
        v
Maven 构建与打包
  - 后端测试
  - 前端构建产物纳入 Jar
  - GitHub Actions 自动验证
```

开发期：

1. 前端使用 `web` 目录下的 React + Vite 独立开发。
2. 后端使用 `src/main/java/zuul/web` 暴露 JSON API。
3. 前后端通过 `GameSnapshot` / `web/src/types.ts` 对齐数据结构。

交付期：

1. `npm run build` 生成 `web/dist`。
2. Maven 将 `web/dist` 作为静态资源打入 Jar。
3. `java -jar target/world-of-zuul-uncertain-fate-1.0.0.jar` 启动后，浏览器访问本地 Web 页面完成游戏。

## 3. 前端页面目标

浏览器端需要形成完整可玩的游戏体验，而不是命令行的简单包装。

| 页面/状态 | 目标 | 主要组件 | 资源需求 |
| --- | --- | --- | --- |
| 主菜单 | 展示标题、开始、继续、章节、档案、设置 | `MainMenu`、菜单按钮、本地化切换 | 封面主视觉、标题图、菜单背景 |
| 探索界面 | 展示当前场景、方向移动、剧情文本、常用动作 | `GameScreen`、场景背景、底部叙事面板、方向盘、事件日志 | 房间场景图、UI 面板底纹 |
| 背包界面 | 展示道具格子、道具图标、详情和使用按钮 | overlay inventory、item card、item detail | 道具图标、背包面板 |
| 地图界面 | 展示已探索房间和当前位置 | overlay map、节点地图 | 世界地图、区域地图、锁定/解锁状态图 |
| 谜题界面 | 展示谜题描述、选项或输入动作 | puzzle modal、option grid | 谜题房间背景、符文/镜像/书页元素 |
| 小游戏界面 | 骰子、点数、连线小游戏可视化 | mini-game panel、dice stage、point board、link grid | 小游戏背景、骰子结果图、连线 tile |
| 战斗界面 | 展示 Boss、血量、行动按钮、战斗反馈 | battle panel、boss art、HP bar、action effects | Boss 立绘、战斗背景、技能特效 |
| 最终选择 | 展示 Fate Core 和解锁选项 | choice panel、choice list | 最终选择面板、命运核心背景 |
| 结局界面 | 展示结局图、标题、文本、返回/继续 | ending panel | 结局插图、Creator Mode 解锁图 |
| 自定义章节 | 展示章节列表、校验结果、进入按钮 | creator menu、chapter list | 空白章节空间、Creator UI 面板 |
| 存档界面 | 展示保存、读取、删除存档 | save overlay、save list | 存档面板、档案图标 |

## 4. 后端 API 目标

后端只负责游戏规则和状态，不负责浏览器 UI 细节。

| API | 方法 | 输入 | 输出 | 说明 |
| --- | --- | --- | --- | --- |
| `/api/game/state` | GET | `locale` | `GameSnapshot` | 获取当前游戏快照 |
| `/api/game/new` | POST | `locale` | `GameSnapshot` | 开始新游戏 |
| `/api/game/continue` | POST | `locale` | `GameSnapshot` | 继续最近存档 |
| `/api/game/actions` | POST | `GameActionRequest` | `GameSnapshot` | 执行移动、查看、使用、谜题、战斗、小游戏等动作 |
| `/api/game/saves` | GET | 无 | `List<String>` | 获取存档列表 |
| `/api/game/saves` | POST | `SaveRequest` | `GameSnapshot` | 保存游戏 |
| `/api/game/saves/{id}/load` | POST | save id | `GameSnapshot` | 读取存档 |
| `/api/game/saves/{id}` | DELETE | save id | `GameSnapshot` | 删除存档 |

数据契约：

1. Java 后端以 `GameSnapshot` 作为前端唯一状态来源。
2. TypeScript 的 `web/src/types.ts` 必须与 Java `GameSnapshot` 同步。
3. 前端不重新实现游戏规则，只根据 `availableActions` 和各状态字段展示可用操作。
4. 新增 UI 状态时，先修改 Java snapshot，再同步 TS 类型、API 测试和组件测试。

## 5. 美术风格规范

现有资源风格为暗色奇幻叙事 RPG：低饱和深蓝灰、暗紫、黑金、青白灵魂光；像素风与手绘插画结合；界面采用半透明深色面板、黑金边框、细符文装饰和电影式 16:9 场景构图。

统一风格要求：

1. 场景图：16:9，优先 `1280x720` 或 `1920x1080`，暗色奇幻、电影式构图、中心留出 UI 可读区域。
2. 道具图标：`512x512`，透明背景，单个物品居中，边缘微光，低饱和，清晰可读。
3. Boss/角色立绘：`1024x1024`，透明背景或可抠图暗色背景，能自然叠加在战斗面板。
4. UI 面板：半透明深蓝灰底，黑金细边框，少量符文装饰，不在图片中写死 UI 文本。
5. 地图：节点式区域地图，羊皮纸或暗色魔法地图质感，节点与路径清晰。
6. 小游戏资源：背景与 tile 独立，HUD、分数、倒计时、按钮文字必须由代码渲染。
7. 结局图：强叙事画面，保留右侧或下方文字面板空间。

禁止事项：

1. 不使用纯 CSS 渐变或抽象背景替代主场景图。
2. 不把整张 UI 截图当作前端界面，按钮、文本、状态必须代码原生可交互。
3. 不在不同场景混用明显不同画风的素材。
4. 不生成带不可控文字的背景图，除非该文字属于标题图或 Logo。
5. 不让图片遮挡按钮、剧情文本、血条和操作区域。

## 6. 资源补充计划

当前已有资源包括：

1. 封面、标题、世界地图。
2. Fate Hall、Memory Library、Mirror Corridor、Order Altar、Soul Garden、Alchemy Workshop、Triple Seal Gate、Zuul Throne 等场景。
3. Zuul Overlord 立绘。
4. 关键道具、材料、结局图。
5. 骰子、点数、连线小游戏背景和 tile。
6. `resources/art-reference/concepts` 中的主菜单、探索、战斗、最终选择、背包地图概念图。

优先补充资源：

| 优先级 | 资源 | 目标路径 | 用途 |
| --- | --- | --- | --- |
| P0 | `cover_title_logo.png` | `web/public/assets/cover/` | 主菜单标题 |
| P0 | `scene_broken_bookshelf.png` | `web/public/assets/scenes/` | 破损书架独立场景 |
| P0 | `scene_mirror_corridor_locked.png` / `solved.png` | `web/public/assets/scenes/` | 镜像谜题状态切换 |
| P0 | `scene_order_altar_purified.png` | `web/public/assets/scenes/` | 净化后状态 |
| P0 | `scene_soul_garden_pure.png` | `web/public/assets/scenes/` | 花园恢复状态 |
| P0 | `scene_throne_room_collapsed.png` | `web/public/assets/scenes/` | Boss 战后进入最终选择 |
| P0 | `scene_uncertain_self_space.png` | `web/public/assets/scenes/` | 隐藏 Boss 或真结局空间 |
| P0 | `ui_dialog_box.png`、`ui_battle_panel.png`、`ui_inventory_panel.png` | `web/public/assets/ui/` | 统一网页端 UI 底板 |
| P1 | `boss_zuul_overlord_phase2.png`、`boss_zuul_overlord_defeated.png` | `web/public/assets/characters/` | 战斗阶段和战后反馈 |
| P1 | `character_player_portrait.png` | `web/public/assets/characters/` | 状态栏或剧情头像 |
| P1 | `map_world_locked.png`、`map_world_unlocked.png` | `web/public/assets/maps/` | 地图探索进度 |
| P1 | `cover_creator_mode.png`、`scene_blank_chapter_space.png` | `web/public/assets/cover/` / `scenes/` | Creator Mode 解锁与入口 |
| P2 | 小怪、装备、饰品、更多区域地图 | 对应 assets 子目录 | 后续扩展 |

资源接入要求：

1. 新资源加入 `web/public/assets` 后，必须同步 `asset-manifest.json`。
2. 后端 `GameSnapshot` 中的 `assetKey` 必须能在 manifest 中找到。
3. 缺失资源统一回退到 `fallback`，不能导致页面空白。
4. 资源文件名采用小写短横线或下划线，不使用空格和中文文件名。

## 7. 前端模块拆分建议

现有 `App.tsx` 已包含较多页面逻辑。后续改造应逐步拆分，降低冲突。

建议目录：

```text
web/src
├── api.ts
├── types.ts
├── App.tsx
├── components
│   ├── MainMenu.tsx
│   ├── GameShell.tsx
│   ├── TopHud.tsx
│   ├── NarrativePanel.tsx
│   ├── DirectionPad.tsx
│   ├── OverlayPanel.tsx
│   ├── InventoryPanel.tsx
│   ├── MapPanel.tsx
│   ├── SavePanel.tsx
│   ├── PuzzleModal.tsx
│   ├── MiniGamePanel.tsx
│   ├── BattlePanel.tsx
│   ├── ChoicePanel.tsx
│   └── EndingPanel.tsx
├── assets
│   └── assetKeys.ts
├── i18n.ts
└── styles
    ├── tokens.css
    ├── layout.css
    ├── panels.css
    ├── minigame.css
    └── battle.css
```

拆分原则：

1. `App.tsx` 只负责状态获取、全局 loading/error、页面组合。
2. 每个组件只接收 `GameSnapshot` 的必要字段。
3. `api.ts` 只封装 HTTP，不处理游戏规则。
4. `types.ts` 只放类型，不放渲染逻辑。
5. CSS 按布局、面板、小游戏、战斗等主题拆分，避免多人同时改一个大文件。

## 8. 细化 Issue

### WEB-01 网页端目标重定义与文档更新

负责人：吴雨诚

主要文件：`docs/*`

验收：

1. 需求文档明确浏览器网页端为最终交付目标。
2. 命令行入口定位为调试入口。
3. 文档包含前后端分离、API、页面、美术资源和验收标准。

### WEB-02 前后端数据契约梳理

负责人：吴雨诚

主要文件：`src/main/java/zuul/web/GameSnapshot.java`、`web/src/types.ts`、相关测试

验收：

1. `GameSnapshot` 字段覆盖主菜单、探索、背包、地图、谜题、小游戏、战斗、结局、存档。
2. `types.ts` 与 Java 字段保持一致。
3. 后端和前端测试均覆盖关键字段。

### WEB-03 API 动作模型完善

负责人：吴雨诚

主要文件：`GameAction.java`、`GameActionRequest.java`、`GameSessionService.java`、`web/src/api.ts`

验收：

1. 移动、查看、回答谜题、使用物品、小游戏操作、战斗操作、最终选择、存档动作均有明确 action。
2. 非法 action 有统一错误响应。
3. 前端不拼接复杂命令规则。

### WEB-04 主菜单与启动流程

负责人：董修宇

主要文件：`web/src/components/MainMenu.tsx`、`web/src/App.tsx`、`web/src/styles/*`

验收：

1. 使用封面主视觉和标题图。
2. 新游戏、继续游戏、Creator Mode 锁定态可展示。
3. 中英文切换可用。

### WEB-05 探索主界面

负责人：董修宇

主要文件：`GameShell`、`TopHud`、`NarrativePanel`、`DirectionPad`

验收：

1. 当前房间背景图随 `assetKey` 切换。
2. 方向按钮只展示可用出口。
3. 剧情文本、事件日志和玩家状态可读。

### WEB-06 背包、地图、线索、状态、存档 Overlay

负责人：董修宇

主要文件：`OverlayPanel`、`InventoryPanel`、`MapPanel`、`SavePanel`

验收：

1. 道具图标正常加载，缺失时有 fallback。
2. 地图能显示当前位置和已探索区域。
3. 存档保存、读取、删除可操作。

### WEB-07 谜题与最终选择 UI

负责人：董修宇

主要文件：`PuzzleModal`、`ChoicePanel`

验收：

1. 谜题提示、选项和答案输入可操作。
2. 最终选择按解锁状态展示。
3. 选择后能进入对应结局。

### WEB-08 小游戏可视化 UI

负责人：董修宇

主要文件：`MiniGamePanel`、小游戏相关 CSS、资源 manifest

验收：

1. 骰子小游戏有掷骰动画或结果反馈。
2. 点数小游戏显示卡牌、分数和锁定状态。
3. 连线小游戏显示 tile、选中态和消除反馈。

### WEB-09 战斗 UI 与反馈动效

负责人：董修宇

主要文件：`BattlePanel`、战斗 CSS、Boss 资源

验收：

1. Boss 立绘、血条、回合、特性、玩家行动正常展示。
2. 攻击、防御、使用道具有视觉反馈。
3. 胜利后进入最终选择流程。

### WEB-10 结局与 Creator Mode 页面

负责人：吴雨诚

主要文件：`EndingPanel`、Creator Mode UI、custom chapter 相关前端

验收：

1. 不同结局显示对应结局图。
2. 真结局显示 Creator Mode 解锁状态。
3. 可进入自定义章节列表和章节游玩流程。

### WEB-11 美术资源补充与 manifest 接入

负责人：两人协作，董修宇主负责资源整理，吴雨诚验收

主要文件：`resources/images/manifest_full.csv`、`web/public/assets/**`、`asset-manifest.json`

验收：

1. P0 资源全部存在并被 manifest 引用。
2. 文件名、尺寸、风格符合规范。
3. 页面没有缺图、拉伸、遮挡文字的问题。

### WEB-12 网页端测试与浏览器验收

负责人：吴雨诚统筹，两人协作

主要文件：`web/src/*.test.*`、后端 web 测试、README

验收：

1. `cd web && npm test && npm run build` 通过。
2. `mvn -B test package` 通过。
3. 浏览器可完成“开始游戏 -> 探索 -> 谜题/小游戏 -> 战斗 -> 最终选择 -> 结局”的主流程。
4. 桌面和移动宽度下无文字溢出、按钮重叠、关键内容遮挡。

## 9. 验收标准

网页端改造完成时必须满足：

1. 浏览器页面是最终主要入口，命令行只作为调试入口。
2. 玩家可以不输入原始命令，仅通过网页按钮和输入框完成主要流程。
3. 前端和后端通过 JSON API 通信，前端不复制后端游戏规则。
4. 美术资源风格统一，场景、道具、Boss、小游戏、结局均有可见图像资源。
5. 关键交互有可见状态反馈，包括 loading、error、selected、disabled、success/failure。
6. 页面适配至少 `1280x720` 演示分辨率，并尽量支持常见笔记本和移动预览。
7. 自动化测试和打包通过。
8. README、报告和视频均以浏览器网页端作为展示重点。
