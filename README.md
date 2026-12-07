<div align="center">

<img src="docs/app-icon.png" width="96" height="96" alt="聚合视频 (JuStream) 应用图标">

# 聚合视频 · JuStream

![Upstream Baseline](https://img.shields.io/badge/Upstream%20Baseline-MyDouyin%20v0.2.92%20%40%20b86f8b9-6366f1?style=flat-square) ![Windows x64](https://img.shields.io/badge/Windows-x64%20Single--File-0078d4?style=flat-square) ![Android TV arm64-v8a](https://img.shields.io/badge/Android%20TV-arm64--v8a%20APK-3ddc84?style=flat-square) [![Apache-2.0](https://img.shields.io/badge/License-Apache%202.0-2563eb?style=flat-square)](LICENSE)

</div>

## 上游基线

- **上游仓库**：[margbug01/MyDouyin](https://github.com/margbug01/MyDouyin)
- **对齐基线版本**：`v0.2.92`（commit [`b86f8b9`](https://github.com/margbug01/MyDouyin/commit/b86f8b9)，2026-12-07）

## 本仓库改动记录

- **品牌与图标**：中文名改为 **聚合视频（JuStream）**，重设计桌面端、托盘与 Android TV 应用图标及电视横幅（保留各内容模式独立图标）。
- **打包目标精简**：仅打包发布 **Windows x64 单文件版**（`go tool mygo build -skip-installer`）与 **Android TV `arm64-v8a` 单包**。
- **更新检测源切换**：桌面端与 Android TV 更新源切换至本仓库 GitHub Releases（`milesmou/JuStream`），Android TV 端默认经 GitHub 代理地址（`gh-proxy.com`）拉取更新并在失败时回退直连 GitHub。
- **Android TV 焦点体验优化**：强化焦点选中态（`3dp` 白色高亮边框、主题色外发光、更高对比度聚焦底色），并修复触屏设备使用遥控器/方向键时无焦点框的问题。
- **Android 签名证书**：内置平台测试签名证书（`tv/android/platform-test.jks` 与 `tv/android/keystore.properties`）并随仓库跟踪，保证后续在线覆盖升级签名一致。
