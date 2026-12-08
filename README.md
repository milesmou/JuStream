<div align="center">

<img src="docs/app-icon.png" width="96" height="96" alt="聚合视频 (JuStream) 应用图标">

# 聚合视频 · JuStream

![Upstream Baseline](https://img.shields.io/badge/Upstream%20Baseline-MyDouyin%20v0.2.97-6366f1?style=flat-square) ![Windows x64](https://img.shields.io/badge/Windows-x64%20Single--File-0078d4?style=flat-square) ![Android TV arm64-v8a](https://img.shields.io/badge/Android%20TV-arm64--v8a%20APK-3ddc84?style=flat-square) [![Apache-2.0](https://img.shields.io/badge/License-Apache%202.0-2563eb?style=flat-square)](LICENSE)

</div>

## 上游基线

- **上游仓库**：[margbug01/MyDouyin](https://github.com/margbug01/MyDouyin)
- **对齐基线版本**：`v0.2.97`（commit [`c23d10f`](https://github.com/margbug01/MyDouyin/commit/c23d10f2b93b2b903166f7eb094170943be9f3ef)，2026-12-08，选择性合入）

- **最近同步**：合入上游 [v0.2.97](https://github.com/margbug01/MyDouyin/tree/v0.2.97) 的四平台聚合直播、直播流与弹幕兼容改进、Android TV 手机遥控粘贴、下载目录、小窗切换与方向锁定、播放器隐身模式、设置保存修复及 Windows 播放依赖升级。按 JuStream 的频道顺序追加聚合直播，上游发布版本号、已下线频道入口和平台发布目标不合入。

## 本仓库改动记录

- **品牌与图标**：中文名改为 **聚合视频（JuStream）**，Windows 可执行文件命名为 `JuStream.exe`。重设计桌面端、托盘与 Android TV 应用图标及电视横幅，各内容模式保留独立图标。
- **打包目标精简**：仅打包发布 **Windows x64 单文件版**（`go tool mygo build -skip-installer`）与 **Android TV `arm64-v8a` 单包**。
- **更新检测源切换**：Windows 与 Android TV 从本仓库 GitHub Releases（`milesmou/JuStream`）检查并下载更新，依次尝试 `gh-proxy.com`、`ghproxy.net` 和 GitHub 直连。每条线路最多等待响应头 3 秒。
- **内容模式**：Windows 与 Android TV 已下线 YouTube 和 TikTok，旧的启动模式设置会回退到支持的平台。
- **Windows 导航栏**：左侧导航嵌入页面，使用固定宽度的窄栏，图标下方显示菜单名称。「下载列表」统一简写为「下载」，红果的「引力场」入口改为「搜剧」，抖音的「引力场」入口改为「发现」。
- **Windows 频道切换**：移除播放时由鼠标停在窗口左边缘触发的频道浮窗。主页模式菜单和频道设置统一使用短名，默认顺序为红果、B站、人人、TV、抖音、番茄、聚合直播。
- **Windows 红果选季与选集**：选季每组最多 10 季，季按钮与集按钮样式一致。播放页的选季、选集列表居中排列，中间的横线与列表等宽。
- **Android TV 导航与焦点**：侧栏固定为窄栏，通用菜单使用图标加文字，各频道栏目直接显示大字。修复触屏设备使用遥控器或方向键时的焦点显示，以及方向键在模式卡片之间的移动。
- **Android 签名证书**：内置平台测试签名证书（`tv/android/platform-test.jks` 与 `tv/android/keystore.properties`）并随仓库跟踪，保证后续在线覆盖升级签名一致。
- **Android 版本**：包名为 `com.tv.justream`，版本名从 `0.1.0` 开始。Gradle 打包 APK 时从 `versionCode 1` 起逐包分配版本码，计数保存在本地 `tv/android/.apk-version-code`。发布打包应沿用同一个计数文件。
