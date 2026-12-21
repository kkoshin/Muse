# Muse（μ's）设计体系

> 来源：`/Users/v/Projects/Muse` 当前实现（Compose Multiplatform + Material 2）。
> 本文件是 `index.html` 一比一还原原型的设计依据，也是后续在 Open Design 中做界面迭代的基线。
> 原则：**先忠实于现有实现，再在明确标记的偏差项上迭代**，不要把“现状问题”误当成“设计意图”。

---

## 1. 视觉主题与氛围

- **产品**：Muse（应用名 `μ's`）——文本转语音（TTS）与声音工具，Android 为主平台，iOS 共用同一套 Compose UI。
- **性格**：工具型、克制、低装饰、系统感强。界面几乎完全由 Material 2 组件、文字与图标构成，没有插画、照片、渐变或装饰图形。
- **底色**：纯白（浅色）/ 深灰黑 `#121212`（深色），品牌蓝 `#5D9CED` 只用于主操作、选中态与强调，不做大面积背景。
- **实现方式**：`AppTheme` 仅包装 Material 2 `MaterialTheme`，按系统深色模式切换；浅色覆盖 `primary = #5D9CED`，深色使用 Material 默认。没有独立的 Typography / Shapes / Spacing token 对象，均依赖 Material 默认与页面内 4dp 栅格字面量。
- **本轮原型方向**：严格 1:1 沿用以上现状；已知的对比度、深色主色漂移、卡片不可见等问题原样保留，只在第 9 节记录。

来源：`muse/src/commonMain/kotlin/io/github/kkoshin/muse/feature/theme/AppTheme.kt`、`fancy/` 字幕模块。

---

## 2. 色彩

### 2.1 语义色（生效值）

浅色为 `lightColors(primary = 0xFF5D9CED)`，深色为 Material 2 `darkColors()` 默认值。

| Token | 浅色 | 深色 | 用途 |
|---|---|---|---|
| `primary` | `#5D9CED` | `#BB86FC`（默认紫，未覆盖） | 主按钮、FAB、选中态、分组标题、强调图标 |
| `onPrimary` | `#FFFFFF` | `#000000` | 主色上的文字/图标 |
| `primaryVariant` | `#3700B3` | `#3700B3` | 基本未用 |
| `secondary` | `#03DAC6` | `#03DAC6` | Checkbox 默认选中色、语音预览条背景 |
| `secondaryVariant` | `#018786` | `#03DAC6` | 未用 |
| `background` | `#FFFFFF` | `#121212` | 页面与列表行背景 |
| `surface` | `#FFFFFF` | `#121212` | TopAppBar、底部弹层、卡片、输入卡片 |
| `error` | `#B00020` | `#CF6679` | 删除滑动背景、错误提示、崩溃日志顶栏 |
| `onError` | `#FFFFFF` | `#000000` | 错误色上的文字/图标 |
| `onBackground` | `#000000` | `#FFFFFF` | 页面默认内容色 |
| `onSurface` | `#000000` | `#FFFFFF` | 正文、图标、次级文字基底 |

### 2.2 透明度档位（实际使用，未 token 化）

Material 2 默认文字/图标色为 `LocalContentColor.copy(alpha = ContentAlpha.high)`，即 `onSurface` / `onBackground` 的 **87%**；显式指定 `onSurface` 的文本为 100%。

| 透明度 | 语义 | 典型位置 |
|---|---|---|
| 100% | 显式 `onSurface` 文本 | 新建文稿输入、声音 Prompt、帮助页链接标签 |
| 87% | 默认正文与图标 | 绝大多数文本、列表、图标 |
| 70% | 弹层说明正文、摘要（`DarkGray`/`LightGray` 70%）、未选中开关 | ApiKeyRequiredSheet、Settings 摘要 |
| 65% | 说明卡片正文 | About API Key 卡片 |
| 60% | 列表次级文字、Prompt Influence 说明、Tab 未选中 | VoicePicker 元信息、Editor tabs |
| 55% | 步骤说明、链接图标 | About API Key |
| 50% | 时间戳、占位文字、辅助说明 | Dashboard 时间、占位符、Points |
| 38% | 禁用态、取消按钮 | Save 图标禁用、取消 TextButton |
| 35% | 外链指示图标 | About API Key LinkRow |
| 12% | 禁用按钮底色、描边、声音页底色 | `onSurface.copy(0.12f)` |
| 10% | 主色高亮底 / 图标圆底 | `primary.copy(0.10f)` |
| 8% | 悬停底色（原型补充的 Web hover 近似） | 原型交互反馈 |

### 2.3 硬编码色（未进入主题）

| 值 | 位置 |
|---|---|
| `rgba(0,0,0,.4)` 遮罩 | 底部弹层 scrim（不随深色模式改变） |
| `#EDEDED` / `#444444` | VoicePicker 吸顶分组标题背景（浅/深） |
| `#404040` 70% / `#D3D3D3` 70% | Settings `SummaryText`（浅/深） |
| `#888888` | 底部面板拖动条 |
| `#FF0000` / `#FFFFFF` | YouTube 标志（自绘） |
| Fancy 字幕默认 | 文字 `#000000`；高亮文字 `#FF0000`、内描边 `#800080`、外描边 `#FFFFFF` |

---

## 3. 字体

- **字体族**：未指定 `FontFamily` → Android Roboto，iOS 系统字体。原型通过本地 `assets/fonts/Roboto-latin.woff2` 加载 Roboto（100–900 可变字重），保证与 Android 截图一致。
- **字阶**：Material 2 默认 13 级，实际使用 10 级（无自定义 `Typography`）：

| 角色 | 字号 | 字重 | 字距 | 用途 |
|---|---|---|---|---|
| `h4` | 34px | 400 | +0.25px | 处理失败页的 `_(:з」∠)_` |
| `h5` | 24px | 400 | 0 | 编辑器正文、空状态标题、新建文稿输入与占位、语音旗帜 |
| `h6` | 20px | 500 | +0.15px | TopAppBar 标题、页面/弹层/弹窗/结果标题、声音 Prompt 输入 |
| `subtitle1` | 16px | 400 | +0.15px | 列表主标题、设置项标题、歌曲/语音名、卡片小标题、吸顶分组 |
| `subtitle2` | 14px | 500 | +0.1px | Tab 标签（Editor） |
| `body1` | 16px | 400 | +0.5px | 默认正文（`MaterialTheme` 的 `LocalTextStyle`）、设置项标题、弹窗正文 |
| `body2` | 14px | 400 | +0.25px | 摘要、辅助说明、说明卡片正文、错误提示 |
| `button` | 14px | 500 | +1.25px | 按钮文字、"Voice" / "Duration per character:" 等字段标签 |
| `caption` | 12px | 400 | +0.4px | 时间戳、元信息、滑杆配置按钮标签、步骤序号 |
| `overline` | 10px | 400 | +1.5px | 滑杆两端说明（`0.5s`、`22s`、`More creative`、`Follow Prompt`） |

- **行高**：Material 2 默认样式未显式声明 `lineHeight`；原型按角色取 1.2–1.45（`h4` 1.2、`h5` 1.3、`h6` 1.3、`body1` 1.45、`body2` 1.4、`caption` 1.35），兼顾一致性与可读性。
- **字重覆盖**：About API Key 小标题 `SemiBold`；步骤序号 `Bold`。
- **文本截断**：列表标题最多 2 行省略；单行项 1 行省略；错误详情最多 6 行省略；按钮文字不换行。
- **Cursor**：`SolidColor(onBackground)`。

---

## 4. 间距与栅格

- **基准**：4dp 栅格；原型中 1dp = 1px（412×915 画布）。
- **高频档位**（按 Muse 代码统计）：8dp（42 次）、16dp（39 次）、12dp（23 次）、4dp（11 次）、24dp（11 次）、64dp（8 次）、32dp（5 次）。
- **页面约定**：
  - 页面左右外边距：16dp；弹层内容横向：16dp（ApiKeyRequiredSheet 24dp）。
  - TopAppBar 高 56dp；TabRow 高 48dp；IconButton 48dp；Button 最小高 36dp；FAB 56dp（Dashboard 次级 FAB 40dp）。
  - 设置行：`min-height 56dp`、`padding 16×12dp`、图标与文字间距 16dp、标题与摘要间距 2dp。
  - Dashboard 列表行：`padding 8×16dp`、图标 48dp、图标与文字间距 12dp、标题与时间间距 4dp；列表 `contentPadding` 顶部 8dp / 底部 56dp。
  - 分组标题：横向 16dp，上 12dp / 下 8dp。
  - 底部弹层拖动条：32×4dp，上下 16dp。
  - 处理/结果页：顶部留白 64dp，块间距 64dp；成功/失败按钮区左右 60dp（失败详情 32dp）。
- **例外值**：6dp、14dp、20dp、60dp、112dp / 148dp（状态图标）。

---

## 5. 布局与构图

- **导航结构**：单栈 `NavDisplay`（Navigation 3）+ 底部弹层 `OverlayScene`；页面切换为 300ms 淡入淡出；无底部导航栏、无侧边抽屉。
- **页面骨架**：`Scaffold(contentWindowInsets = systemBars)` + 固定 56dp `TopAppBar`（`statusBars` inset、`surface` 背景）+ 可滚动内容区 + 可选 FAB。
- **TopAppBar**：默认 elevation 4dp；部分二级页显式 `elevation = 0dp`（ScriptCreator、Export、WhiteNoise 两页、AudioIsolation）；Editor 用 `Surface(TopAppBarElevation)` 包裹 TopAppBar + 模式 TabRow。
- **返回**：`AppBackButton`（48dp 圆形 icon button，`ArrowBack`）；Dashboard 无返回。
- **底部弹层**：遮罩 `Black 40%` + 底部 `Surface`（顶部 16dp 圆角、8dp elevation、`navigationBarsPadding`）；支持遮罩点击、系统返回与下拉手势（阈值约 50%）。
- **安全区**：Android 壳状态栏 52px + 手势区 28px 由设备壳预留，应用内容不侵入。

---

## 6. 组件

| 组件 | 规则 |
|---|---|
| **Button** | M2 默认：高 36dp、圆角 4dp、padding 16dp、`primary` 底 + `onPrimary` 字、14/500/+1.25px；部分 CTA 使用 8dp、12dp 或胶囊（999px）圆角。禁用：`onSurface 12%` 底 + `onSurface 38%` 字。 |
| **OutlinedButton** | 透明底、`primary` 字、1dp `onSurface 12%` 描边，无阴影。 |
| **TextButton** | 透明底、`primary` 字、`min-width 64dp`、左右 padding 8dp；取消类可显式降为 `onSurface 38%`。 |
| **FAB** | 56dp 圆形 `primary`；Dashboard 次级 FAB 40dp、背景 `background`、内容 `onBackground`；Editor 扩展 FAB：高 56dp、圆角 16dp、padding 16dp、图标 24dp + 8dp 间距 + 文本。Dashboard 底部 FAB 堆叠：垂直 3 个，间距 16dp，右/下 16dp。 |
| **Chip** | 高 32dp、圆角 16dp、14px；未选中：透明底 + 1dp `onSurface 12%` 描边；选中：`primary 12%` 底、无描边、左侧 20dp `Check` 图标、左 padding 8dp。横向滚动，间距 8dp。 |
| **Slider** | 轨道 4dp、激活色 `primary`、未激活 `onSurface 24%`、滑块 20dp 圆形 `primary`；禁用整体 `onSurface 26%`。`SliderBar` = 滑杆（`weight 1`）+ 12dp 间距 + 当前值文本（如 `1s` / `0.2s`）。 |
| **Switch** | 轨道 34×14dp，滑块 20dp；关闭：轨道 `onSurface 25%` + 滑块 `#FAFAFA`；开启：轨道 `secondary 50%`、滑块 `primary`（代码只覆盖了 `checkedThumbColor = primary`）。 |
| **Checkbox** | 18×18dp、2dp 描边（`onSurface 70%`）；选中：`secondary` 底 + 白色 ✓；点击热区 48dp。 |
| **TextField** | 编辑页/声音页用无边框 `BasicTextField`；弹窗内用 `OutlinedTextField`（高 56dp、1dp 描边 `onSurface 38%`、聚焦 1dp `primary`、浮动标签 12px `primary`）。 |
| **AlertDialog** | 宽约 312dp（`min(312, 100%-48)`）、圆角 4dp、padding 24dp、`surface` 底、24dp 阴影；标题 `h6`；操作区右对齐 TextButton（间距 8dp）。 |
| **Preference 行** | 图标 24dp + 标题（body1）+ 摘要（body2，`DarkGray/LightGray 70%`）+ 可选尾部 `IconButton`；整行可点击；`scrollToApiKey` 进入时背景从 `primary 10%` → 透明（600ms 过渡，保持 1.2s）。 |
| **Sticky Header** | VoicePicker 按 accent 分组；标题 `subtitle1`、`#EDEDED`/`#444444` 背景、padding 12×16dp。 |
| **ListItem** | 双行高 72dp；主文案 `🇺🇸 Rachel`（body1）、次级文案 `female・young・calm`（body1，60%）；无前导图标；尾部 Checkbox。 |
| **PlaybackBar** | 底部 `secondary` 背景条，顶部 16dp 圆角、padding 8dp 0；内容：16dp 左距 + 旗帜（h5）+ 8dp + 名称/元信息 + 48dp 播放按钮（24dp 进度环 2dp + 16dp 播放/暂停图标）+ 关闭下箭头。 |
| **AudioProcessingView** | 处理中：112dp 进度环（6dp 圆头线宽，`primary`）+ `h6` 描述；成功：112dp `AudioFile`（`onBackground 50%`）+ `h6` 文案 + 两个通栏按钮（`Open with other app` / `Share to other app`）；失败：`h4` `_(:з」∠)_` + `h6` 错误标题 + 最多 6 行详情 + `Retry`。 |
| **Card** | 仅 About API Key 使用：12dp 圆角、`surface` 底、elevation 0、无描边；内边距 20dp（hero）/ 16dp（其他）。**注意：与页面背景同色，实际边界不可见。** |
| **Sound 输入区** | 顶部 Prompt 卡片：`surface` 底、底部 16dp 圆角，`h6` 输入文字（`onSurface` 100%）；外层底色 `onSurface 12%`；底部配置面板 + 两个配置 IconButton（48dp，图标 24 + caption 标签，70% 透明，选中变 `primary`）+ 胶囊 `Generate` 按钮。 |
| **图标** | Material Icons（`material-icons-extended`），Filled 与 Outlined 混用：Filled 用于操作/导航（Edit、Save、Delete、ArrowBack、AudioFile、Close、Play/Pause 等），Outlined 用于属性/次要入口（Campaign、MusicOff、Folder、Info、Numbers、Audiotrack、Lock、HelpOutline、AutoFixHigh、ErrorOutline、KeyboardArrowDown 等）。尺寸：16 / 20 / 24 / 40 / 112 / 148dp。 |

---

## 7. 动效与交互

| 场景 | 时长 / 曲线 | 备注 |
|---|---|---|
| 页面 push / pop / predictive pop | 淡入淡出 300ms | `NavDisplay` `ContentTransform` |
| 底部弹层进入 | 300ms，`cubic-bezier(.05,.7,.1,1)` | 从底部滑入；遮罩 300ms 淡入 |
| 底部弹层退出 | 200ms，`cubic-bezier(.3,0,.8,.15)` | 拖拽过半 / 点遮罩 / 返回 |
| 弹层拖拽跟手 | 无过渡 | 位移 0–400px，遮罩 `0.4 × (1 - offset/400)`，超过 200px 或快速下滑关闭 |
| Editor Tab 指示条 | 250ms `cubic-bezier(.4,0,.2,1)` | 2px `onBackground`（浅色黑 / 深色白，取 LocalContentColor）指示条平移 |
| 设置页 API Key 高亮 | 600ms 颜色过渡，保持 1.2s | `primary 10%` ↔ 透明 |
| 列表滑动删除 | 阈值 33% 行宽；删除延迟 300ms | 背景 `error 50%`，删除图标缩放 0.8→1.2 |
| 声音配置面板展开 | 200ms 淡入 + 下移至原位的展开 | `AnimatedVisibility` |
| 语音预览条 | 220ms 滑入 + 淡入 | 关闭直接移除 |
| 处理状态文字切换 | 默认淡入淡出 | `AnimatedContent` |
| 音频试听进度 | 100ms 轮询 | 24dp 进度环，2dp 线宽 |
| 原型 hover/focus | 150ms | Web 可交互近似；键盘焦点 2px 可见描边 |

`prefers-reduced-motion` 下关闭过渡与动画，仅保留进度环慢速旋转。

---

## 8. 文案与语气

- 界面语言：**英文**（代码内全部界面文案为英文；应用名 `μ's`）。
- 语气：简短、直接、指令式（`Projects`、`Editor`、`Setting`、`Voices`、`Sound Effect`、`Enter text`、`Enter prompt`、`Continue export`、`Remove noise`、`Generate`、`Setup needed to continue`）。
- 错误文案保持原样：`TTS Failed`、`Mixing audios failed`、`No projects :(`、`_(:з」∠)_`、`Failed loading phrases`。
- 设置页标题使用单数 `Setting`（资源字符串原文），不要改成 `Settings`。

---

## 9. 已知偏差与反模式（保留为 1:1，不得在还原中“顺手修复”）

1. 深色模式主色回落到 Material 默认紫 `#BB86FC`，与浅色品牌蓝不一致（`AppTheme.kt` 只覆盖浅色）。
2. `secondary` 为 Material 默认青绿 `#03DAC6`，却用于 Checkbox 选中与语音预览条背景；深色下预览条白字在青绿上对比度不足。
3. 主按钮白字在 `#5D9CED` 上对比度约 2.82:1，低于 WCAG AA。
4. 浅色模式下 `onSurface 50%` 的小字（时间戳、元信息）对比度约 3.9:1。
5. About API Key 卡片 `Surface` elevation 0、无边框，与页面背景同色，边界不可见。
6. 圆角不统一：按钮出现 4 / 8 / 12 / 胶囊四种；弹层固定 16dp 顶部圆角。
7. 图标 Filled / Outlined 在同一层级混用。
8. 间距偶有非 4 倍数（6、14、20dp 等）。
9. 设置页 `DarkGray/LightGray 70%`、VoicePicker 吸顶背景 `#EDEDED` 等为硬编码色。
10. 仓库历史中的 `designsystem` 模块（M3 token 草案）未被 `settings.gradle.kts` 引入，不属于当前实现。

后续迭代建议从第 1–4 项开始建立 token 并修正，而不是在原型层面零散改写。

---

## 10. 原型说明（`index.html`）

- **入口**：`index.html`，单文件 + `assets/fonts/Roboto-latin.woff2`；Android 412×915 设备壳（Open Design 提供，外壳未改动）。
- **主题**：默认浅色；系统深色偏好（`prefers-color-scheme: dark`）时自动切换为真实深色配色，不提供界面上的主题切换控件；URL 加 `?theme=light` 或 `?theme=dark` 可临时强制主题（仅在设置了该参数时覆盖系统偏好）。
- **还原页面**：Projects（列表 / 空状态 / 左滑删除）、新建文稿（含导入确认弹窗）、Editor（Reading / Dictation）、Export Config 底部面板、处理与结果（处理中 / 成功 / 失败 / 重试）、Settings（API Key 编辑弹窗 + 高亮）、Voice Picker（吸顶分组 / 多选 / 试听条）、Sound Effect 配置、About API Key、Open Source（子集）、API Key Required 底部面板、Audio Isolation 预览面板。
- **交互**：应用内导航与返回；底部弹层支持遮罩点击、Esc、下拉关闭；表单、开关、滑杆、Tab、多选、左滑删除均可操作。
- **模拟规则**：
  - 示例数据：3 条脚本、7 个语音、配额 `87655/100000`、导出目录 `/storage/emulated/0/Music/μ's`、版本 `0.2.2(9)`；声音效果默认 Duration 自动（`Auto`）、Prompt Influence `1.00`。
  - API Key 保存在内存中；确认后默认选中 Rachel / Adam / Charlotte 三个语音。
  - 处理流程：任意以 `sk_` 开头的 Key 视为有效 → 约 1.6–3.4s 后成功；其他 Key → 失败并进入失败态（可 Retry）；未设置 Key 时通过 API Key Required 面板引导到 Settings。
  - 试听为 6 秒进度模拟；「Open / Share with other app」与外部链接以 toast 反馈（沙盒内不离开页面）。
- **与原实现的细微差异**：TopAppBar 阴影、Ripple（以 hover/active 底色近似）、行高、音效试听与导出结果以原型内模拟替代；无真实网络请求与文件读写。
