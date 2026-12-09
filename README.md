<div align="center">

<img src="docs/app-icon.png" width="96" height="96" alt="聚合视频 (JuStream) 应用图标">

# 聚合视频 · JuStream

![Upstream Baseline](https://img.shields.io/badge/Upstream%20Baseline-MyDouyin%20v0.3.0-6366f1?style=flat-square) ![Windows x64](https://img.shields.io/badge/Windows-x64%20Single--File-0078d4?style=flat-square) ![macOS arm64](https://img.shields.io/badge/macOS-arm64-111827?style=flat-square) ![Android TV arm64-v8a](https://img.shields.io/badge/Android%20TV-arm64--v8a%20APK-3ddc84?style=flat-square) [![Apache-2.0](https://img.shields.io/badge/License-Apache%202.0-2563eb?style=flat-square)](LICENSE)

</div>

## 上游基线

- **上游仓库**：[margbug01/MyDouyin](https://github.com/margbug01/MyDouyin)
- **对齐基线版本**：`v0.3.0`（commit [`65ae474`](https://github.com/margbug01/MyDouyin/commit/65ae474a94aaa23c75429c8c3797e6142a470c96)，2026-12-09，选择性合入）

- **最近同步**：合入上游 [v0.3.0](https://github.com/margbug01/MyDouyin/tree/v0.3.0) 的桌面端与 Android TV 分组模式切换、桌面端 7 分类设置与 Android TV 分类设置及平台显隐管理、B 站 Cookie 导入与内置 WebView 登录、红果相关作品与原著/漫剧联动及播放页简介内联、番茄跨设备云端进度同步与自动阅读提速、喜马拉雅云端历史同步与我的/历史入口、Android TV `PackageInstaller.Session` 更新安装与移动端全屏状态栏适配、抖音防验证重试风暴、低带宽与 B 站 DASH 超时降级、客厅伴侣固定默认端口 `43220`、Windows 窗口三键热区修复及红果清屏弹幕开关修复。保留 JuStream 品牌与发布版本号、已下线频道取舍、Windows 窄栏与无左边缘浮窗及 Android TV 窄栏与模式切换布局，上游 `PROGRESS.md` 与 `mygo.json` 版本变更不合入。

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
