# Issue 与协同开发流程

## 1. GitHub 流程总览

本项目采用“issue 驱动 + 功能分支 + Pull Request + CI 验收”的协同流程。

标准步骤：

1. 吴雨诚根据需求文档创建 milestone 和 issue。
2. 每个 issue 指定负责人、标签、验收标准和预计完成时间。
3. 负责人从 `main` 创建功能分支开发。
4. 开发完成后本地运行测试，并提交符合规范的 commit。
5. 推送个人分支到 GitHub，创建 Pull Request。
6. GitHub Actions 自动运行 Maven 测试和打包。
7. 吴雨诚检查功能、测试和代码说明，通过后合并到 `main`。
8. 合并后更新 issue 状态和项目进度。

## 2. 分支模型

主分支：

| 分支 | 用途 | 规则 |
| --- | --- | --- |
| `main` | 稳定版本和最终交付版本 | 只通过 PR 合并，不直接开发 |
| `feature/<issue-id>-<name>` | 新功能开发 | 每个功能 issue 一个分支 |
| `fix/<issue-id>-<name>` | 缺陷修复 | 每个 bug issue 一个分支 |
| `docs/<issue-id>-<name>` | 文档和报告 | 文档变更使用独立分支 |

示例：

```text
feature/03-puzzle-system
feature/05-final-choice
fix/12-save-load-state
docs/15-report-and-video
```

## 3. Commit 规范

提交信息建议格式：

```text
<type>(<scope>): <summary>
```

常用类型：

| 类型 | 含义 | 示例 |
| --- | --- | --- |
| `feat` | 新功能 | `feat(puzzle): add direction sequence puzzle` |
| `fix` | 修复缺陷 | `fix(save): restore custom chapter state after load` |
| `test` | 测试 | `test(ending): cover creator mode unlock` |
| `docs` | 文档 | `docs(report): add requirement analysis` |
| `refactor` | 重构 | `refactor(core): split command handling helpers` |
| `chore` | 工程配置 | `chore(ci): update maven workflow` |

## 4. PR 验收清单

每个 PR 至少包含：

1. 关联 issue 编号，例如 `Closes #3`。
2. 变更说明，说明新增功能或修复内容。
3. 测试说明，列出已运行的命令。
4. 截图或演示说明，若涉及 Web 界面。
5. 吴雨诚 Review 记录。
6. GitHub Actions 通过记录。

合并条件：

1. 功能满足 issue 验收标准。
2. `mvn test package` 通过。
3. 相关测试已补充或说明不需要补充的原因。
4. README 或需求文档中需要同步的内容已经同步。

## 5. 标签与里程碑

建议标签：

| 标签 | 用途 |
| --- | --- |
| `requirement` | 需求分析和功能定义 |
| `feature` | 新功能 |
| `bug` | 缺陷修复 |
| `test` | 测试任务 |
| `docs` | 文档、报告、视频 |
| `ci` | GitHub Actions、Maven、打包 |
| `frontend` | Web 前端 |
| `backend` | Java 后端 |
| `integration` | 集成与验收 |

建议 milestone：

| Milestone | 时间 | 目标 |
| --- | --- | --- |
| `M1 Requirement & Planning` | 2026-06-05 至 2026-06-06 | 需求、issue、分工、流程确定 |
| `M2 Core Gameplay` | 2026-06-07 至 2026-06-10 | 完成核心玩法闭环 |
| `M3 Web Game Transformation` | 2026-06-11 至 2026-06-13 | 完成浏览器网页端、前后端 API、自定义章节和美术资源接入 |
| `M4 Browser QA & Integration` | 2026-06-14 至 2026-06-15 | 网页端完整流程验收、集成测试和修复 |
| `M5 Delivery` | 2026-06-16 至 2026-06-18 | 打包、报告、视频、答辩 |

## 6. 建议 Issue 清单

以下 issue 可直接在 GitHub 中创建。负责人中的“吴雨诚”为组长，“董修宇”为另一位组员。

如果需要将任务进一步拆到函数职责、文件边界和冲突规避粒度，请优先使用 [细化 Issue 与模块级开发计划](detailed-issue-development-plan.md)。本节保留为课程报告中的一级 issue 和 milestone 说明；实际 GitHub 创建 issue 时，建议采用 `DEV-01` 至 `DEV-27` 的细化任务。

项目最终目标已调整为前后端分离的浏览器网页端游戏。网页端专项任务、页面规划、API 契约、美术资源规范和 `WEB-01` 至 `WEB-12` issue 见 [浏览器网页端游戏改造方案](web-game-transformation-plan.md)。

### Issue 1: 项目需求分析与开发计划

标签：`requirement`、`docs`

负责人：吴雨诚

里程碑：`M1 Requirement & Planning`

任务内容：

1. 阅读任务书并提炼课程要求。
2. 确定项目主题、目标用户、功能范围和验收标准。
3. 输出需求分析文档和开发工期计划。

验收标准：

1. 仓库中存在需求文档。
2. 文档包含预期功能、功能实现、模块划分和开发工期。
3. 小组成员确认分工。

### Issue 2: GitHub 协同流程与模板建设

标签：`docs`、`ci`

负责人：吴雨诚

里程碑：`M1 Requirement & Planning`

任务内容：

1. 建立 issue、PR 和 commit 规范。
2. 创建 GitHub issue/PR 模板。
3. 明确分支模型和合并规则。

验收标准：

1. 仓库中存在协同流程文档。
2. `.github/ISSUE_TEMPLATE` 和 PR 模板可用。
3. 所有后续任务均能按模板创建和追踪。

### Issue 3: 核心命令与地图探索完善

标签：`feature`、`backend`

负责人：董修宇

里程碑：`M2 Core Gameplay`

任务内容：

1. 检查 `go`、`look`、`inspect` 等探索命令。
2. 校验房间连接、出口描述和 README 地图一致性。
3. 补充地图相关测试。

验收标准：

1. 玩家可以完成主地图探索路线。
2. 非法方向或非法对象有明确提示。
3. `WorldMapTest` 等测试通过。

### Issue 4: 物品、背包与合成系统

标签：`feature`、`backend`

负责人：董修宇

里程碑：`M2 Core Gameplay`

任务内容：

1. 完善关键物品、材料物品和物品注册。
2. 验证背包展示和物品获取逻辑。
3. 完成 `soul_bell` 合成流程。

验收标准：

1. 玩家能查看背包并获得关键物品。
2. 材料充足时可以合成 `soul_bell`。
3. `ItemRegistryTest` 和 `CraftingSystemTest` 通过。

### Issue 5: 谜题系统与事件联动

标签：`feature`、`backend`

负责人：董修宇

里程碑：`M2 Core Gameplay`

任务内容：

1. 完善密码、方向序列、逻辑选择和物品组合谜题。
2. 将谜题结果接入事件系统。
3. 补充谜题失败和成功路径测试。

验收标准：

1. 关键剧情谜题均能触发并给出反馈。
2. 成功解谜可推进 flag、奖励或房间解锁。
3. 谜题相关测试通过。

### Issue 6: 小游戏系统完善

标签：`feature`、`backend`

负责人：董修宇

里程碑：`M2 Core Gameplay`

任务内容：

1. 验证骰子、点数、连线小游戏流程。
2. 确保小游戏返回统一结果。
3. 将小游戏结果转换为奖励或剧情状态。

验收标准：

1. 小游戏可以开始、接收输入、结束并返回结果。
2. `MiniGameBridgeTest` 和内置小游戏测试通过。
3. 主流程中小游戏失败不会导致程序异常。

### Issue 7: Boss 战斗与最终选择系统

标签：`feature`、`backend`

负责人：吴雨诚

里程碑：`M2 Core Gameplay`

任务内容：

1. 验证 Boss 属性、弱点和伤害计算。
2. 完善击败 Boss 后进入 Fate Core 选择流程。
3. 根据关键物品数量生成结局选项。

验收标准：

1. 玩家击败 Boss 后能进入最终选择状态。
2. 不同关键物品数量解锁不同选项。
3. 战斗和结局测试通过。

### Issue 8: 存档系统与游戏状态恢复

标签：`feature`、`backend`

负责人：吴雨诚

里程碑：`M3 Web Game Transformation`

任务内容：

1. 验证 `save`、`load`、`saves` 命令。
2. 确保存档包含当前位置、背包、flag、阶段等核心状态。
3. 补充读写失败提示。

验收标准：

1. 玩家可保存并恢复游戏。
2. 恢复后关键剧情状态不丢失。
3. `SaveServiceTest` 通过。

### Issue 9: 自定义章节与 Creator Mode

标签：`feature`、`backend`

负责人：吴雨诚

里程碑：`M3 Web Game Transformation`

任务内容：

1. 验证自定义章节 JSON 加载和校验。
2. 确保真结局后解锁 Creator Mode。
3. 准备至少一个可演示的自定义章节。

验收标准：

1. 未解锁时不能游玩自定义章节。
2. 解锁后可 `custom list`、`custom validate`、`custom play`。
3. 自定义章节相关测试通过。

### Issue 10: 浏览器网页端交互界面

标签：`feature`、`frontend`

负责人：两人协作，董修宇主开发，吴雨诚负责 API 契约和验收

里程碑：`M3 Web Game Transformation`

任务内容：

1. 将浏览器网页端作为主要游戏入口，完善主菜单、探索界面、背包、地图、谜题、小游戏、战斗、最终选择和结局界面。
2. 验证 `GameSnapshot` 与 `web/src/types.ts` 数据结构一致。
3. 接入场景、道具、地图、Boss、小游戏和结局美术资源。
4. 补充前端 API、组件和浏览器主流程测试。

验收标准：

1. 浏览器中可以完成主要游戏流程，不依赖命令行输入。
2. 关键页面均有符合现有资源风格的美术资源。
3. `cd web && npm test && npm run build` 通过。
4. Web 页面可用于视频演示和答辩展示。

### Issue 11: CI、测试覆盖与自动化打包

标签：`ci`、`test`

负责人：吴雨诚

里程碑：`M4 Integration & QA`

任务内容：

1. 确认 GitHub Actions 在 push 和 PR 时执行。
2. 本地和远程运行 `mvn test package`。
3. 检查可执行 Jar 的生成和运行方式。

验收标准：

1. GitHub Actions 通过。
2. `target` 中生成可执行 Jar。
3. README 中说明运行方式。

### Issue 12: 集成测试与主流程验收

标签：`integration`、`test`

负责人：两人协作，吴雨诚统筹

里程碑：`M4 Integration & QA`

任务内容：

1. 按 README walkthrough 走完整流程。
2. 记录问题并创建 bug issue。
3. 修复阻断通关或演示的问题。

验收标准：

1. 至少一条路线可完成通关。
2. 真结局和自定义章节可展示。
3. 所有核心测试通过。

### Issue 13: README、报告和演示视频

标签：`docs`

负责人：吴雨诚主写，董修宇补充个人工作说明

里程碑：`M5 Delivery`

任务内容：

1. 完善 README 项目介绍、安装、运行、功能和路线说明。
2. 编写 `REPORT.docx` 或 `REPORT.pdf`。
3. 准备 5-10 分钟视频脚本并发布到 bilibili。
4. 在报告中说明 AI 辅助使用情况。

验收标准：

1. README 能说明项目核心价值和运行方式。
2. 项目根目录存在 `REPORT.docx` 或 `REPORT.pdf`。
3. 视频标题以【武理26软工实践】开头。
4. 报告包含每位成员工作量说明。

## 7. Bug Issue 模板建议

缺陷 issue 应包含：

1. 问题现象。
2. 复现步骤。
3. 期望结果。
4. 实际结果。
5. 相关日志或截图。
6. 影响范围。
7. 修复验收标准。

## 8. 测试与发布命令

Java 后端：

```powershell
mvn test
mvn test package
java -jar target/world-of-zuul-uncertain-fate-1.0.0.jar
```

Web 前端：

```powershell
cd web
npm test
npm run build
```

交付前建议完整检查：

```powershell
mvn -B test package
cd web
npm test
npm run build
```

## 9. 报告中的 AI 使用说明建议

报告中应如实说明：

1. 使用的 AI 工具或模型名称。
2. AI 辅助的具体工作，例如需求分析、文档草拟、代码审查建议、测试用例建议、README 优化。
3. 哪些内容由成员人工确认、修改和最终提交。
4. AI 未替代小组成员完成理解、设计决策、测试验收和答辩说明。
