<div align="center">

<img src="docs/app-icon.png" width="96" height="96" alt="聚合视频 (JuStream) 应用图标">

# 聚合视频 · JuStream

![Upstream Baseline](https://img.shields.io/badge/Upstream%20Baseline-MyDouyin%20v0.3.6-6366f1?style=flat-square) ![Windows x64](https://img.shields.io/badge/Windows-x64%20Single--File-0078d4?style=flat-square) ![macOS arm64](https://img.shields.io/badge/macOS-arm64-111827?style=flat-square) ![Android TV arm64-v8a](https://img.shields.io/badge/Android%20TV-arm64--v8a%20APK-3ddc84?style=flat-square) [![Apache-2.0](https://img.shields.io/badge/License-Apache%202.0-2563eb?style=flat-square)](LICENSE)

</div>

## 上游基线

- **上游仓库**：[margbug01/MyDouyin](https://github.com/margbug01/MyDouyin)
- **对齐基线版本**：`v0.3.6`（commit [`d409438`](https://github.com/margbug01/MyDouyin/commit/d409438ed5f3a08f07577e63c792dbc634b28d0c)，2026-12-11，选择性合入）
- **最近同步**：合入 [MyDouyin v0.3.6](https://github.com/margbug01/MyDouyin/releases/tag/v0.3.6) 及中间版本的慢网起播、连播控件隐藏、迷你进度条与画面预览、弹幕与章节改进、B 站 App 推荐授权与列表布局、红果无缝切集和双端云同步、Android 触屏视频缩放、聚合直播全屏、TVBox 网盘授权、番茄双页阅读、便携数据迁移及桌面设置改进。
- **同步范围**：采用 v0.3.6 对 MyInstagram 内置模式的移除。沿用 JuStream 的直连网络、固定窄栏、频道布局和三平台发布流程。MyTV 独立代理开关及其代理回退依赖未合入。红果桌面端将 60% 预缓冲与上游的切集衔接结合，Android TV 保留 60% 队列预缓冲。客厅伴侣继续从源码构建。

## 本仓库改动记录

- **品牌与图标**：中文名改为 **聚合视频（JuStream）**，Windows 可执行文件命名为 `JuStream.exe`。重设计桌面端、托盘与 Android TV 应用图标及电视横幅，各内容模式保留独立图标。
- **打包目标精简**：仅打包发布 **Windows x64 单文件版**（`go tool mygo build -skip-installer`）、**macOS `arm64`**（`go tool mygo build -platform darwin/arm64 -skip-dmg`）与 **Android TV `arm64-v8a` 单包**，均通过 GitHub Actions 手动触发工作流（`.github/workflows/release.yml`）打包并发布到 GitHub Releases。
- **更新检测源切换**：Windows 与 Android TV 从本仓库 GitHub Releases（`milesmou/JuStream`）检查并下载更新，依次尝试 `gh-proxy.com`、`ghproxy.net` 和 GitHub 直连。每条线路最多等待响应头 3 秒。
- **内容模式**：Windows 与 Android TV 已下线 YouTube 和 TikTok，默认打开第一个频道（红果），旧的或已下线的启动模式设置会回退到首个可见频道。
- **移除代理功能**：移除桌面端、Android TV、手机扫码助手、伴侣服务端及底层 `netproxy` 的所有网络代理配置、系统代理读取与代理回退逻辑，全部网络请求改为直连（保留 GitHub Releases 更新镜像与本地媒体流转发）。
- **Windows 导航栏**：左侧导航嵌入页面，使用固定宽度的窄栏，图标下方显示菜单名称。「下载列表」统一简写为「下载」，移除红果与抖音的「引力场」入口（红果默认进入「发现」，抖音默认进入「精选」）。
- **Windows 频道切换**：移除播放时由鼠标停在窗口左边缘触发的频道浮窗。左上角模式菜单改为每频道一张独立卡片，按每行 3 张九宫格排布（不合并分组），主页模式菜单和频道设置统一使用短名，默认顺序为红果、B站、人人、TV、抖音、番茄、聚合直播、喜马拉雅、懂片帝。
- **Windows 红果选季与选集**：选季每组最多 10 季，季按钮与集按钮样式一致。播放页的选季、选集列表居中排列，中间的横线与列表等宽。
- **红果预缓冲**：桌面端播放至 60% 时提前打开下一集解码器并暂停在首帧，Android TV 在 60% 时通过 ExoPlayer 队列预缓冲下一集，并保留详情页首集预解析与在途请求复用。
- **桌面播放布局**：红果、B 站、人人、TVBox 及插件等视频播放页隐藏左侧栏目并保持画面居中，返回列表页恢复侧栏。
- **红果 API 多节点并发竞速与优选**：在 `internal/hg` 传输层为红果栏目列表、筛选、搜索、详情等只读 GET 请求启用每轮最多 3 个节点并行竞速，首个健康响应返回后立即取消其余在途请求，并结合失败 90 秒冷却与 EWMA 耗时记忆动态优选节点（POST 注册请求保持顺序故障切换）；桌面端与 Android TV 共享生效。
- **Android TV 导航与焦点**：侧栏固定为窄栏，通用菜单使用图标加文字，各频道栏目直接显示大字。修复触屏设备使用遥控器或方向键时的焦点显示，模式切换面板使用独立频道卡片（不合并分组）、按本仓库频道顺序展示、移除顶部标题文字并将卡片居中排布。TVBox 支持一键添加内置 CineFlow 源。
- **Android TV 输入**：搜索和文本字段使用系统文本键盘，订阅与电脑地址使用 URI 键盘，配对码使用数字键盘。保留手机扫码输入。
- **Android 版本**：包名为 `com.tv.justream`，版本名从 `0.1.0` 开始。GitHub Actions 正式打包使用 `100000 + github.run_number` 自动递增 `versionCode`（本地构建可通过 `-PversionCode=<数字>` 指定）。
