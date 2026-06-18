# kai-fa-galgamer

基于 `World of Zuul` 拓展的网页端叙事解谜 RPG。项目以 WHUT 软件工程实践课程为背景，将传统 Java 文本冒险改造为 Spring Boot 后端驱动、React + Vite 前端呈现的前后端分离游戏。

![游戏封面](assets/game-demo-cover.png)

## 一、项目简介

《World of Zuul: Uncertain Fate》讲述了挑战者闯入 Zuul 世界、对抗命运核心循环的故事。玩家需要在命运大厅、记忆图书馆、镜像回廊、符文地板、灵魂花园、炼金工坊、三重封印门与祖尔王座等区域探索，通过解谜、收集关键道具、完成小游戏、合成灵魂之铃并挑战最终 Boss，最终根据反循环关键道具数量解锁不同结局。

项目核心目标不是简单复刻命令行版 Zuul，而是完成一次完整的现代化改造：

- 使用浏览器图形界面替代命令行输入。
- 使用 RESTful API 与统一 `GameSnapshot` 数据契约驱动前后端交互。
- 后端集中维护游戏规则、地图状态、背包、谜题、小游戏、战斗、结局与存档。
- 前端根据后端下发的动作列表动态渲染按钮、弹窗、地图、战斗面板和结局界面。
- 通过 GitHub Issues、功能分支、Pull Request 与 GitHub Actions 支撑协同开发流程。

## 二、功能亮点

| 模块 | 说明 |
| --- | --- |
| 地图探索 | 内置 13 个房间，支持方向移动、查看、调查、已探索地图展示与封印门阻挡逻辑。 |
| 剧情对话 | 支持 ADV 式分支对话、条件判断与效果执行，可根据世界状态切换叙事。 |
| 谜题系统 | 包含密码、方向序列、物品合成、三重封印门等谜题类型。 |
| 背包与合成 | 支持关键道具收集、材料消耗、灵魂之铃合成与 Boss 战道具影响。 |
| 小游戏 | 内置掷骰、二十一点、连连看三类小游戏，并根据成功等级发放奖励。 |
| Boss 战 | Zuul Overlord 具备阶段变化、攻击/防御/掷骰/灵魂之铃等战斗动作。 |
| 多结局 | 击败 Boss 后根据 5 件反循环关键道具解锁 6 个阶梯式结局选项。 |
| Creator Mode | 达成真结局后解锁创作者模式，可校验、保存、读取和试玩自定义章节 JSON。 |
| 存档系统 | 支持存档、读档、存档列表、删除存档，并保存房间、背包、Flag、Boss 状态等数据。 |
| 自动化质量保障 | 后端 JUnit 测试与前端生产构建均接入 GitHub Actions。 |

## 三、技术栈

| 层次 | 技术 |
| --- | --- |
| 后端语言 | Java 21 |
| 后端框架 | Spring Boot 3.5.3 |
| API 文档 | springdoc-openapi / Swagger UI |
| 构建工具 | Maven |
| 前端框架 | React 19 |
| 前端构建 | Vite 8 |
| HTTP 客户端 | Axios |
| 样式 | CSS Tokens + 模块化 CSS |
| 测试 | JUnit 5 / Spring Boot Test |
| CI | GitHub Actions |

## 四、项目架构

```text
浏览器 React 前端
    |
    | HTTP JSON API
    v
Spring Boot Controller
    |
    v
Service 层：房间 / 玩家 / 物品 / 谜题 / 事件 / 小游戏 / Boss / 结局 / 存档
    |
    v
Model + State：GameSnapshot / Room / GamePhase / WorldState / SaveData
```

后端是游戏规则的唯一权威来源。前端不直接计算游戏状态，而是根据后端返回的 `GameSnapshot` 渲染当前房间、玩家属性、可执行动作、对话、谜题、小游戏、战斗、结局和 Creator Mode 面板。

![系统架构](assets/architecture.png)

## 五、启动方式

### 1. 环境要求

- JDK 21
- Maven 3.8+
- Node.js 22+
- npm

### 2. 启动后端

在项目根目录执行：

```bash
mvn spring-boot:run
```

后端默认运行在：

```text
http://localhost:8080
```

常用接口：

```text
GET    /api/game/menu
GET    /api/game/init
GET    /api/game/state
POST   /api/game/action
POST   /api/game/save
POST   /api/game/load
GET    /api/game/saves
DELETE /api/game/saves/{saveId}
```

Swagger UI：

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI JSON：

```text
http://localhost:8080/v3/api-docs
```

### 3. 启动前端

新开一个终端，进入 `frontend` 目录：

```bash
cd frontend
npm install
npm run dev
```

前端默认运行在：

```text
http://localhost:5173
```

Vite 已配置代理：

```js
server: {
  proxy: {
    '/api': 'http://localhost:8080',
  },
}
```

因此前端页面中的 `/api/**` 请求会转发到本地 Spring Boot 后端。

### 4. 构建与测试

后端测试：

```bash
mvn test
```

后端打包：

```bash
mvn clean package
java -jar target/zuul-galgamer-1.1-SNAPSHOT.jar
```

前端检查与构建：

```bash
cd frontend
npm run lint
npm run build
```

## 六、游戏流程概览

1. 从主菜单开始新游戏，进入命运大厅。
2. 探索记忆、镜像、秩序、灵魂、炼金等区域。
3. 通过调查、解谜和小游戏获得反循环关键道具。
4. 收集材料并在炼金工坊合成 `soul_bell`。
5. 打开三重封印门，进入 `zuul_throne`。
6. 挑战并击败最终 Boss `Zuul Overlord`。
7. 根据持有的 5 件反循环关键道具数量选择结局。
8. 达成真结局 `write_own_chapter` 后解锁 Creator Mode。

5 件反循环关键道具如下：

| 道具 ID | 中文名 | 来源 |
| --- | --- | --- |
| `blank_dice` | 空白骰子 | 破损书架真相线索 |
| `savebreaker_key` | 碎档钥匙 | 镜像大成功或碎镜室 |
| `nameless_badge` | 无名徽章 | 三重封印门 |
| `pure_seed` | 纯净种子 | 灵魂花园大成功 |
| `throne_fragment` | 王座碎片 | 击败最终 Boss |

## 七、API 数据契约

核心游戏接口统一返回 `GameSnapshot`。前端只依赖该快照渲染 UI。

```json
{
  "currentRoomId": "fate_hall",
  "roomTitle": "命运大厅",
  "roomDescription": "破碎石阶延伸向四条岔路，地面的六面骰纹路像仍在缓慢转动。",
  "playerHp": 100,
  "inventoryItems": [],
  "gamePhase": "EXPLORING",
  "roomAssetKey": "scene.fate_hall",
  "availableActions": [
    {
      "actionType": "MOVE",
      "label": "前往北",
      "target": "north",
      "requiresInput": false
    }
  ],
  "logs": [
    "新游戏已初始化。你在命运大厅醒来。"
  ],
  "systemMessage": "新游戏已初始化。",
  "errorMessage": null
}
```

主要阶段由 `GamePhase` 枚举表示：

```text
MAIN_MENU / EXPLORING / PUZZLE / MINIGAME / CRAFTING / BATTLE / GAME_OVER / ENDING / CREATOR
```

## 八、项目结构

```text
kai-fa-galgamer/
├── pom.xml                         # Maven 与 Spring Boot 后端配置
├── README.md                       # 项目说明文档
├── docs/                           # 需求、接口与阶段文档
├── assets/                         # README 截图、架构图、CI 截图等展示资源
├── custom-chapters/                # Creator Mode 自定义章节 JSON 示例
├── data/                           # 本地存档与运行数据目录
├── src/
│   ├── main/java/cn/edu/whut/sept/zuul/
│   │   ├── Application.java        # Spring Boot 启动类
│   │   ├── controller/             # 游戏接口与 Creator Mode 接口
│   │   ├── service/                # 房间、玩家、物品、战斗、结局等业务服务
│   │   ├── dialogue/               # ADV 对话引擎
│   │   ├── event/                  # 事件系统
│   │   ├── item/                   # 物品与合成结果
│   │   ├── minigame/               # 小游戏服务与奖励解析
│   │   ├── model/                  # GameSnapshot、Room、GamePhase 等模型
│   │   ├── puzzle/                 # 谜题引擎与内置谜题
│   │   ├── save/                   # 存档服务与存档数据结构
│   │   └── state/                  # 世界状态 Flag 与计数器
│   └── test/java/                  # 后端单元测试与集成测试
└── frontend/
    ├── package.json                # React/Vite 前端依赖与脚本
    ├── vite.config.js              # Vite 配置与 API 代理
    ├── public/assets/              # 游戏场景、角色、道具、UI 图片资源
    └── src/
        ├── api/                    # Axios API 封装
        ├── components/             # 游戏主界面、背包、谜题、战斗、结局等组件
        └── styles/                 # 前端样式文件
```

## 九、分支描述

项目采用 `master + feature/issue-*` 的分支模型。`master` 用于保存稳定集成版本，具体功能在 issue 分支上开发，经测试后合并。

| 分支 | 主要内容 |
| --- | --- |
| `master` | 稳定主分支，保存已集成的课程交付版本。 |
| `feature/issue-2-backend` | 后端 Spring Boot 初始化、基础包结构与 Maven 配置。 |
| `feature/issue-3-frontendInit` | React + Vite 前端初始化、基础页面结构与依赖配置。 |
| `feature/issue-4-api-contract-swagger` | `GameSnapshot` API 契约、Swagger/OpenAPI 文档与接口骨架。 |
| `feature/issue-5-map-exploration-system` | 地图、房间、方向移动、查看、调查与探索日志。 |
| `feature/issue-6-inventory-items` | 背包、物品、材料收集、灵魂之铃合成与前端结构优化。 |
| `feature/issue-7-minigame-rewards` | 掷骰、二十一点、连连看小游戏及奖励结算机制。 |
| `feature/issue-8-boss-room` | Zuul Overlord Boss 战、结局选择与战斗界面资源。 |
| `feature/issue-9-integration` | 前后端完整游戏流程集成、存档安全、Creator Mode v1 与贴图修复。 |
| `feature/issue-10-improvement` | 自定义章节配置、NPC 对话分支、Boss 可视化、数值与 UI 体验优化。 |

![分支流程](assets/branch-flow.png)

## 十、测试与 CI

当前项目包含 16 个后端测试类、47 个测试用例，覆盖游戏控制器、房间对话联动、谜题事件、背包道具、Boss 失败流程、战斗服务、存档安全、小游戏、连连看路径、对话引擎、Creator Mode 等模块。

本地执行：

```bash
mvn test
```

GitHub Actions 工作流 `.github/workflows/code-check.yml` 包含两个任务：

| Job | 环境 | 动作 |
| --- | --- | --- |
| Backend Maven Test | Ubuntu + Temurin JDK 21 | 执行 `mvn test` |
| Frontend Build | Ubuntu + Node.js 22 | 执行 `npm install` 与 `npm run build` |

![CI 结果](assets/ci-result.png)

## 十一、参考文档

- `docs/需求文档.md`：项目需求、游戏设定与开发阶段说明。
- `docs/api-contract-issue-3.md`：核心 API 数据契约。
- `docs/issue-4-map-exploration.md`：地图、房间与探索动作系统说明。

## 十二、开源协议

本项目采用 **MIT License** 开源协议。

允许任何人自由使用、复制、修改、合并、发布、分发、再授权和销售本项目代码，但需保留原始版权声明与许可声明。软件按“现状”提供，作者不对使用本项目产生的任何问题承担担保责任。
