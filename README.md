<div align="center">

<img src="docs/app-icon.png" width="96" height="96" alt="聚合视频 (JuStream) 应用图标">

# 聚合视频 · JuStream

![Upstream Baseline](https://img.shields.io/badge/Upstream%20Baseline-MyDouyin%20v0.3.2-6366f1?style=flat-square) ![Windows x64](https://img.shields.io/badge/Windows-x64%20Single--File-0078d4?style=flat-square) ![macOS arm64](https://img.shields.io/badge/macOS-arm64-111827?style=flat-square) ![Android TV arm64-v8a](https://img.shields.io/badge/Android%20TV-arm64--v8a%20APK-3ddc84?style=flat-square) [![Apache-2.0](https://img.shields.io/badge/License-Apache%202.0-2563eb?style=flat-square)](LICENSE)

</div>

## 上游基线

- **上游仓库**：[margbug01/MyDouyin](https://github.com/margbug01/MyDouyin)
- **对齐基线版本**：`v0.3.2`（commit [`f3d6b43`](https://github.com/margbug01/MyDouyin/commit/f3d6b43ede1db15d14290fffa227424e0e6d1886)，2026-12-10，选择性合入）

- **最近同步**：合入上游 [v0.3.2](https://github.com/margbug01/MyDouyin/tree/v0.3.2) 的 B 站多 CDN 并行 DASH 加速与收藏夹批量管理、抖音点击章节列表/视频缩放与铺满/可定制侧栏（含我的喜欢与我的收藏，保留本地移除引力场与下载简写）/TV 端搜索分页与作者主页、红果播完尾集自动连播下一季、Android TV 睡眠定时器/缓存与前景内存回收及内联 `TvIcons` 瘦身、Android 6/8 更新安装器兜底加固、番茄书架失效章节恢复与云进度提取加固、隐身模式隐藏窗口自动暂停、网盘登录 WebView 销毁与空闲内存回收、副窗口布局与品牌菜单精简、Windows 兼容软件渲染与 HDR/叠加层诊断、Windows ARM64 `MFTEnumEx` ABI 修复及懂片帝插件极速起播/全量弹幕时间线/插件更新提示。保留 JuStream 品牌/图标/发布版本号、本仓库更新检测源、已下线频道取舍、Windows 窄栏与无左边缘浮窗及 Android TV 窄栏与独立卡片模式切换布局，上游 `CHANGELOG.md`、`mygo.json` 版本变更与品牌图标变更不合入。

## 本仓库改动记录

- **品牌与图标**：中文名改为 **聚合视频（JuStream）**，Windows 可执行文件命名为 `JuStream.exe`。重设计桌面端、托盘与 Android TV 应用图标及电视横幅，各内容模式保留独立图标。
- **打包目标精简**：仅打包发布 **Windows x64 单文件版**（`go tool mygo build -skip-installer`）、**macOS `arm64`**（`go tool mygo build -platform darwin/arm64 -skip-dmg`）与 **Android TV `arm64-v8a` 单包**，均通过 GitHub Actions 手动触发工作流（`.github/workflows/release.yml`）打包并发布到 GitHub Releases。
- **更新检测源切换**：Windows 与 Android TV 从本仓库 GitHub Releases（`milesmou/JuStream`）检查并下载更新，依次尝试 `gh-proxy.com`、`ghproxy.net` 和 GitHub 直连。每条线路最多等待响应头 3 秒。
- **内容模式**：Windows 与 Android TV 已下线 YouTube 和 TikTok，默认打开第一个频道（红果），旧的或已下线的启动模式设置会回退到首个可见频道。
- **Windows 导航栏**：左侧导航嵌入页面，使用固定宽度的窄栏，图标下方显示菜单名称。「下载列表」统一简写为「下载」，移除红果与抖音的「引力场」入口（红果默认进入「发现」，抖音默认进入「精选」）。
- **Windows 频道切换**：移除播放时由鼠标停在窗口左边缘触发的频道浮窗。主页模式菜单和频道设置统一使用短名，默认顺序为红果、B站、人人、TV、抖音、番茄、聚合直播、喜马拉雅。
- **Windows 红果选季与选集**：选季每组最多 10 季，季按钮与集按钮样式一致。播放页的选季、选集列表居中排列，中间的横线与列表等宽。
- **Android TV 导航与焦点**：侧栏固定为窄栏，通用菜单使用图标加文字，各频道栏目直接显示大字。修复触屏设备使用遥控器或方向键时的焦点显示，模式切换面板使用独立频道卡片（不合并分组）、按本仓库频道顺序展示、移除顶部标题文字并将卡片居中排布。
- **Android 版本**：包名为 `com.tv.justream`，版本名从 `0.1.0` 开始。GitHub Actions 正式打包使用 `100000 + github.run_number` 自动递增 `versionCode`（本地构建可通过 `-PversionCode=<数字>` 指定）。
