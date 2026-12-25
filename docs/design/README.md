# Muse 设计稿（Open Design 原型与 FigCraft 工程）

这个目录是 Muse 设计稿的**版本化快照**，和代码一起放在 GitHub 上：`index.html` 是可交互原型，`figcraft/` 下是 FigCraft 可编辑工程文件。

- `index.html`：单文件可交互原型（内联 CSS/JS/SVG 图标，浅色/深色跟随系统），直接用浏览器打开即可；
- `DESIGN.md`：设计规范（色彩、字阶、间距、组件、动效、文案、已知偏差）；
- `assets/fonts/Roboto-latin.woff2`：原型使用的字体，保证截图与 Android 上的 Roboto 一致；
- `figcraft/muse-design-system.figcraft`：FigCraft 可编辑工程文件（变量、文本样式、组件样式板与 31 个界面/状态；二进制 ZIP，说明见下）。

在线查看（GitHub Pages，`docs/**` 有改动推送到 `main` 就会自动发布）：

- https://kkoshin.github.io/Muse/design/

原型默认跟随系统浅/深色；在地址后加 `?theme=light` 或 `?theme=dark` 可强制主题（例如 https://kkoshin.github.io/Muse/design/?theme=light），不加参数时行为不变。

线上原型右上角有一个版本角标（当前是 `Muse 0.2.2 (9) · git tag 0.2.2 ↗`），点开就是该版本对应的 GitHub tag / Release 页面（`https://github.com/kkoshin/Muse/releases/tag/<tag>`）。角标由 `docs/design/version.json`（`versionName`、`versionCode`、`tag`）生成，由 `tools/design/stamp-prototype.mjs` 注入在手机框之外——不属于 App 界面，也不进原型截图。GitHub Pages 只发布 `main` 的最新原型，历史版本的交互稿请到对应 tag 的仓库里取（见下）。

> Open Design 自己的项目库（`~/Library/Application Support/Open Design/...`）是写设计时的工作台，**不是**长期存档；这个目录里的快照才是受版本控制的来源。

## 版本对应

设计稿和代码在同一条 `main` 上演进，发布 tag 固定当时的代码 + 设计稿：

- 某个 tag 对应的设计稿：`git show 0.2.2:docs/design/index.html > /tmp/design.html`，或在 GitHub 上打开 `https://github.com/kkoshin/Muse/blob/<tag>/docs/design/index.html`。
- 发布前先同步设计稿并和 release 改动一起提交，再打 tag——这样 tag 天然包含该版本的设计稿。

| App 版本 | Git tag | 设计变更 | Open Design run |
|---|---|---|---|
| 0.2.2 (9) | [`0.2.2`](https://github.com/kkoshin/Muse/releases/tag/0.2.2)（设计稿在该 tag 之后补入） | 初始基线：按 0.2.2 现状 1:1 复现 Projects、Editor、New project、Setting、Voices、Sound Effect、About API Key、Open Source、Processing 及 5 个弹层，浅/深色 | `b6f9acd9-6cd6-493d-b364-99d3c7cd5d80` |

> 说明：基线是在 tag `0.2.2` 打完之后才入库的，所以 tag `0.2.2` 里还没有 `docs/design`；从下一个版本开始 tag 会包含对应设计稿。

## FigCraft 工程文件

- `figcraft/muse-design-system.figcraft` 是 FigCraft 里维护的设计系统和界面稿快照，包含：
  - `01 · Foundations`：色彩、透明度、字阶、间距/圆角、组件样式板；
  - `02 · Guidelines`：提取说明与 Review 清单（Markdown 文档）；
  - `03 · Screens`：31 个界面/弹层/状态，按 7 个 Section 分组（Projects、Editor、Export、Sound Effect、Audio Isolation、Settings & Voices、Crash Logs）。
- **明暗主题**：`03 · Screens` 只维护一套画面，所有颜色绑定变量。查看 Dark 时选中该页面，把 `Muse · Color` 的模式切换为 `Dark`（单屏可单独覆盖 mode）；重置为 `Auto` / `Light` 即回到浅色。
- **文件性质**：`.figcraft` 是二进制 ZIP（内含 `document.json` + `thumbnail.png`），Git 无法进行有意义的行级 diff，也无法合并冲突。平时本地迭代不必每次提交，建议只在里程碑或发版时和 `index.html` / `DESIGN.md` / `version.json` 一起提交；避免多人同时修改同一个工程文件。`.gitattributes` 已把 `*.figcraft` 标记为二进制。
- **从本机 FigCraft 同步**：本机工作副本位于 FigCraft 的 Agent 文件夹（`~/Documents/ArtCraft/Agents/FigCraft/Muse Design System.figcraft`，这是写设计的工作台，不是长期存档）。保存后复制并重命名为本目录的 `figcraft/muse-design-system.figcraft` 即可；提交前确认 `02 · Guidelines` 的来源使用仓库地址（`https://github.com/kkoshin/Muse`），不要写入本机绝对路径。
- 当前文件已脱敏，仓库内不包含本机用户名或绝对路径。

## 迭代流程

1. **在 Open Design 里改设计**：继续用本机的 Muse 项目（项目 id `070874c2-546f-4c25-b71d-423cbc68da95`）。让 Open Design 只做增量修改（"改某个页面/某个偏差"），不要推倒重来，原型才能延续。
2. **同步回仓库**：

   ```bash
   tools/design/sync-from-open-design.sh
   ```

   脚本把项目的 `index.html`、`DESIGN.md`、`assets/` 复制到 `docs/design/`（默认读本机 Open Design 数据目录，可用 `OD_PROJECT_DIR` / `OD_DATA_DIR` / `OD_PROJECT_ID` 覆盖），并按 `docs/design/version.json` 重写线上原型的版本角标。在 Claude Code 里也可以直接让它用 `open-design` MCP 拉取最新稿子。
3. **生成 App 截图**（Robolectric，不用装 APK）：

   ```bash
   MUSE_SCREENSHOT_DIR=build/od-compare/app \
     ./gradlew :muse:testDebugUnitTest --tests '*ScreenshotTest*'
   ```

4. **渲染原型并拼对照图**：

   ```bash
   node tools/design/render-prototype.mjs   # 原型各屏 -> build/od-compare/open-design/od-<场景>-<light|dark>.png
   node tools/design/compare.mjs            # 左右对照 -> build/od-compare/side-by-side/compare-<场景>-<light|dark>.png
   ```

   两个脚本需要本机装有 Google Chrome；`puppeteer-core` 会依次从 `PUPPETEER_CORE_DIR`、仓库 `node_modules`、Open Design App 包里查找。`build/` 不进 git。
5. **处理对照结果**：
   - 原型画错/过时 → 回 Open Design 改原型，再走 1–4；
   - 实现偏离设计 → 改代码，并在 `muse/src/androidUnitTest/.../*ScreenshotTest.kt` 补/改用例；
   - 新增了界面或状态 → 在 `tools/design/pairs.json` 加一条对照，并在对应 `*ScreenshotTest` 里加一个用例。
6. **更新记录**：在 `docs/design/version.json` 更新 `versionName` / `versionCode` / `tag` 并重跑一次同步脚本刷新角标；在本文件"版本对应"表里加一行（版本、tag、改了什么、Open Design run id）；如果设计意图变了，同步更新 `DESIGN.md`（包括它的"已知偏差"清单）。
7. **提交**：设计稿和对应代码放在同一个 PR / 同一次发布提交里。

## 已知限制

- `render-prototype.mjs` 里的点击路径依赖原型当前的元素 id（`#fab-new`、`#sound-prompt`、`[data-tab="Dictation"]` 等）；原型大改后如果某一步被跳过（脚本会打印 `warn: skipped`），按新标记更新选择器即可。
- Robolectric 截图没有系统状态栏，也不绘制 elevation 阴影，和原型设备壳对比时这两点不算差异（详见 `DESIGN.md` 与对照结论）。
- 原型尚未覆盖的界面状态（弹层、Processing、Open Source 等）目前只有原型侧截图，App 侧用例待补。
