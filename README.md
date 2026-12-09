<div align="center">

<img src="docs/app-icon.png" width="96" height="96" alt="聚合视频 (JuStream) 应用图标">

# 聚合视频 · JuStream

![Upstream Baseline](https://img.shields.io/badge/Upstream%20Baseline-MyDouyin%20v0.3.1-6366f1?style=flat-square) ![Windows x64](https://img.shields.io/badge/Windows-x64%20Single--File-0078d4?style=flat-square) ![macOS arm64](https://img.shields.io/badge/macOS-arm64-111827?style=flat-square) ![Android TV arm64-v8a](https://img.shields.io/badge/Android%20TV-arm64--v8a%20APK-3ddc84?style=flat-square) [![Apache-2.0](https://img.shields.io/badge/License-Apache%202.0-2563eb?style=flat-square)](LICENSE)

</div>

## 上游基线

- **上游仓库**：[margbug01/MyDouyin](https://github.com/margbug01/MyDouyin)
- **对齐基线版本**：`v0.3.1`（commit [`cc903b2`](https://github.com/margbug01/MyDouyin/commit/cc903b28f22c0a527af5afac1fe629aa8c6524da)，2026-12-09，选择性合入）

- **最近同步**：合入上游 [v0.3.1](https://github.com/margbug01/MyDouyin/tree/v0.3.1) 的纯 Go `moejs` 插件运行时、「插件市场」与内置「懂片帝」插件、无头 Linux / Docker 客厅伴侣服务端（`mydouyin-companion`）与内嵌管理 WebUI、同进程双屏独立副窗口与 CLI 唤醒、B 站 App 个性化推荐流/卡片不感兴趣与拉黑/纯 Go DASH 批量下载、番茄小说段评/章评/书评同步与双端排版及大书架云同步加固、后台/最小化/托盘自动连播修复、浅色全屏去白角、清屏底部细进度条、短视频长简介展开、MyTV `okhttp` UA 兼容、纯音频防误报及弱网 CDN 规避与 macOS VOD 代理修复。保留 JuStream 品牌与发布版本号、已下线频道取舍、Windows 窄栏/无左边缘浮窗及 Android TV 窄栏与独立卡片模式切换布局，上游 `PROGRESS.md`、`CHANGELOG.md` 与 `mygo.json` 版本变更不合入。

## 本仓库改动记录

- **品牌与图标**：中文名改为 **聚合视频（JuStream）**，Windows 可执行文件命名为 `JuStream.exe`。重设计桌面端、托盘与 Android TV 应用图标及电视横幅，各内容模式保留独立图标。
- **打包目标精简**：仅打包发布 **Windows x64 单文件版**（`go tool mygo build -skip-installer`）、**macOS `arm64`**（`go tool mygo build -platform darwin/arm64 -skip-dmg`）与 **Android TV `arm64-v8a` 单包**，均通过 GitHub Actions 手动触发工作流（`.github/workflows/release.yml`）打包并发布到 GitHub Releases；Android TV 开启 `jniLibs.useLegacyPackaging = true` 压缩存储原生库以减小 APK 体积。
- **更新检测源切换**：Windows 与 Android TV 从本仓库 GitHub Releases（`milesmou/JuStream`）检查并下载更新，依次尝试 `gh-proxy.com`、`ghproxy.net` 和 GitHub 直连。每条线路最多等待响应头 3 秒。
- **内容模式**：Windows 与 Android TV 已下线 YouTube 和 TikTok，默认打开第一个频道（红果），旧的或已下线的启动模式设置会回退到首个可见频道。
- **Windows 导航栏**：左侧导航嵌入页面，使用固定宽度的窄栏，图标下方显示菜单名称。「下载列表」统一简写为「下载」，移除红果与抖音的「引力场」入口（红果默认进入「发现」，抖音默认进入「精选」）。
- **Windows 频道切换**：移除播放时由鼠标停在窗口左边缘触发的频道浮窗。主页模式菜单和频道设置统一使用短名，默认顺序为红果、B站、人人、TV、抖音、番茄、聚合直播、喜马拉雅。
- **Windows 红果选季与选集**：选季每组最多 10 季，季按钮与集按钮样式一致。播放页的选季、选集列表居中排列，中间的横线与列表等宽。
- **Android TV 导航与焦点**：侧栏固定为窄栏，通用菜单使用图标加文字，各频道栏目直接显示大字。修复触屏设备使用遥控器或方向键时的焦点显示，模式切换面板使用独立频道卡片（不合并分组）、按本仓库频道顺序展示、移除顶部标题文字并将卡片居中排布。
- **Android 版本**：包名为 `com.tv.justream`，版本名从 `0.1.0` 开始。GitHub Actions 正式打包使用 `100000 + github.run_number` 自动递增 `versionCode`（本地构建可通过 `-PversionCode=<数字>` 指定）。
