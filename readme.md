# Magisk-Tailscaled-GUI
简体中文 | [English](readme_en.md)

![Version](https://img.shields.io/github/v/release/ArchChen1/Magisk-Tailscaled-GUI)
![License](https://img.shields.io/github/license/ArchChen1/Magisk-Tailscaled-GUI)
![Stars](https://img.shields.io/github/stars/ArchChen1/Magisk-Tailscaled-GUI?style=social)
![Downloads](https://img.shields.io/github/downloads/ArchChen1/Magisk-Tailscaled-GUI/total.svg
)
## 项目简介

Magisk-Tailscaled-GUI 是一个基于 Kotlin 开发的 Android 应用程序，为 Magisk-Tailscaled 提供图形化控制界面和 TailDrop 功能。由于本人没有安卓开发基础，该软件是在ChatGPT帮助下生成，可能存在不稳定性。
## 本分支更新
本次 UI 重构与安装包更新还包含以下变化：

- 全局接入 Miuix 主题，使用 MIUI 风格的蓝色主色、中性背景和白色信息容器。
- 主导航收敛为概览、传送、网络检查和设置四个高频入口，账户、日志、流量和高级设置移动到二级页面。
- 首页重排为服务状态总览、启停与刷新快捷操作、设备分组和设备列表，减少原版连续堆叠卡片造成的层级混乱。
- 发布版本升级为 `2.3.0`，`versionCode` 提升为 `13`，可覆盖升级同一项目签名的 `2.2.1`。
- Release APK 使用项目专用签名密钥构建。该密钥不包含在仓库内，后续更新必须继续使用同一把密钥。


本分支基于原版 `ArchChen1/Magisk-Tailscaled-GUI`，针对 Android 在 Wi-Fi、移动网络或其他默认网络之间切换时 Tailscale 连接恢复较慢的问题进行了修复。

与原版相比，本分支包含以下变化：

- 新增 `NetworkRebindService` 前台服务，监听 Android 默认网络变化。
- 网络切换后延迟约 300 毫秒执行 `tailscale debug rebind`，让 Tailscale 重新绑定当前网络接口。
- 对连续网络回调进行去抖，并串行执行重绑定，避免切换过程中重复并发调用。
- 应用打开和系统启动时启动网络监听服务，覆盖前台使用和设备重启后的场景。
- 使用 `ACCESS_NETWORK_STATE` 权限读取网络变化，并增加对应的中英文通知文本。
- 网络切换恢复路径不再依赖重启 `tailscaled.service`，减少服务重启带来的额外等待。
- 首页顶部栏改为 Miuix 紧凑顶部栏，移除大标题区域造成的额外顶部空白。
- 详情页顶部栏改为 Miuix 紧凑顶部栏，首页和详情页横向内容边距统一为 `24dp`。
- 四个主页面统一使用紧凑页面头部，单行标题区域控制在约 `48dp` 内容高度。
- 统一主要操作按钮为 `42dp` 高度和更小的水平内边距，避免默认 Material 按钮过重。
- Settings 复选项文字支持两行显示，避免长参数文案超出卡片。
- Drop 的路径、Ping、冲突处理和输出区域改为分层布局，减少横向挤压和空白。
- 首页列表顶部间距调整为 `4dp`，详情页顶部留白调整为 `8dp`。

本分支保留原版的 Tailscale 控制、状态查看、账户管理和 TailDrop 功能，同时重构页面布局、控件尺寸和导航层级。

## 致谢

- [@1orz](https://github.com/1orz) - v2.0 完整重构

## 特点与功能

- **一键控制** - 快速启动/停止 Tailscale 服务和 Drop 服务
- **状态监控** - 实时显示本机和节点状态
- **文件传输** - 为Magisk-Tailscaled集成了方便的Drop功能
- **快捷设置** - 一键登录/登出，并提供了常见参数的开关以及自定义参数功能

### 已知问题
- anasfanani/Magisk-Tailscaled 2.0版本后不再支持tailscale file命令

## 安装指南

### 前提条件

- 已 root 的 Android 设备
- 已安装 [anasfanani/Magisk-Tailscaled](https://github.com/anasfanani/Magisk-Tailscaled) 模块

### 安装步骤

1. 在 [Releases](https://github.com/ArchChen1/Magisk-Tailscaled-GUI/releases) 页面下载最新 APK
2. 安装 APK 文件
3. 授予 root 权限

## 预览截图

<div align="center">
  <img src="screenshots/home_screen.jpg" width="18%" alt="主页">
  <img src="screenshots/drop_screen.jpg" width="18%" alt="传送">
  <img src="screenshots/drop_screen2.jpg" width="18%" alt="传送2">
  <img src="screenshots/settings_screen.jpg" width="18%" alt="设置">
  <img src="screenshots/accounts_screen.jpg" width="18%" alt="账户">
</div>


<div align="center">
  <b>⭐ 如果这个项目对你有帮助，请给它一个 Star！</b>
</div>


