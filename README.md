# TBDark

通过 Xposed 解锁淘宝内置深色模式。<br>
Unlock Taobao's built-in dark mode with Xposed.

[简体中文](#简体中文) · [English](#english)

## 简体中文

TBDark 是一个现代 Xposed 模块，通过启用淘宝自身的深色模式实现原生深色界面，不修改淘宝 APK。

### 功能

- 默认：保持淘宝原有行为
- 跟随系统：跟随 Android 系统主题
- 始终深色：无论系统主题如何，始终使用深色模式
- 使用 DexKit 动态适配混淆后的淘宝版本
- 中英文界面自动跟随系统语言

### 要求

- Android 11 或更高版本
- 支持现代 Xposed API 102 的框架
- 淘宝（`com.taobao.taobao`）

### 使用

1. 安装 TBDark。
2. 在 Xposed 管理器中启用模块，并将作用域设置为淘宝。
3. 打开 TBDark 选择模式。
4. 强制停止并重新打开淘宝。

### 构建

```powershell
.\gradlew.bat test assembleDebug
```

APK 输出位置：`app/build/outputs/apk/debug/app-debug.apk`

## English

TBDark is a modern Xposed module that enables Taobao's own dark-mode implementation without modifying the Taobao APK.

### Features

- Default: keep Taobao's original behavior
- Follow system: follow the Android system theme
- Always dark: keep Taobao dark regardless of the system theme
- Dynamic compatibility with obfuscated Taobao versions using DexKit
- English and Simplified Chinese UI that follows the system language

### Requirements

- Android 11 or later
- An Xposed framework supporting modern Xposed API 102
- Taobao (`com.taobao.taobao`)

### Usage

1. Install TBDark.
2. Enable the module for Taobao in your Xposed manager.
3. Open TBDark and select a mode.
4. Force-stop and relaunch Taobao.

### Build

```powershell
.\gradlew.bat test assembleDebug
```

APK output: `app/build/outputs/apk/debug/app-debug.apk`

## Disclaimer

TBDark is an independent open-source project and is not affiliated with or endorsed by Taobao or Alibaba.
