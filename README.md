# TBDark

通过 Xposed 解锁淘宝内置深色模式。<br>
Unlock Taobao's built-in dark mode with Xposed.

[简体中文](#简体中文) · [English](#english)

---

## 简体中文

TBDark 是一个面向淘宝 Android 客户端的现代 Xposed 模块。它不会重新着色界面或修改淘宝 APK，而是启用淘宝自身已有的深色模式实现，因此能尽可能保持原生界面的视觉效果与交互行为。

### 功能

- 三种工作模式：默认、跟随系统、始终深色
- 在应用首页显示模块激活状态
- 使用 DexKit 按代码语义动态定位 Hook 目标，不依赖当前混淆类名或方法名
- 按淘宝版本和解析器版本缓存定位结果，减少后续启动开销
- 仅在淘宝主进程执行 Hook，跳过无关子进程
- 应用界面支持简体中文和英文，并自动跟随系统语言
- 不修改淘宝 APK，也不清除或写入淘宝用户数据

### 模式说明

| 模式 | 行为 |
| --- | --- |
| 默认 | 不执行深色模式 Hook，保持淘宝原有行为 |
| 跟随系统 | 解锁淘宝内置深色模式，并跟随 Android 系统的深浅色主题 |
| 始终深色 | 解锁内置深色模式，并在系统使用浅色主题时仍强制淘宝保持深色 |

首次安装后的默认选项是“跟随系统”。切换模式后请彻底结束并重新启动淘宝。

### 环境要求

- Android 11 或更高版本（API 30+）
- 支持现代 Xposed API 102 的框架
- 淘宝 Android 客户端，包名为 `com.taobao.taobao`
- 在 Xposed 管理器中将 TBDark 的作用域启用于淘宝

> TBDark 采用现代 libxposed API，不提供旧版 Xposed API 的兼容保证。

### 安装与使用

1. 安装 TBDark APK。
2. 在 Xposed 管理器中启用 TBDark，并确认作用域包含淘宝。
3. 如框架要求，重启设备或相关作用域。
4. 打开 TBDark，确认顶部显示“模块已激活”。
5. 选择需要的深色模式。
6. 强制停止淘宝后重新打开。

### 兼容性

淘宝会频繁更新并混淆内部代码。TBDark 使用 DexKit 根据代码特征动态解析目标，并按淘宝版本缓存结果，以降低类名变化带来的影响，但不能保证兼容每一个过去或未来的淘宝版本。

当前实现已在淘宝 `10.64.10.3`（版本代码 `851`）上完成实机验证。其他版本如有问题，请提交 Issue，并附上淘宝版本、TBDark 版本、Xposed 框架名称及相关模块日志。

### 常见问题

#### TBDark 显示“模块未激活”

请在 Xposed 管理器中启用模块，并确认作用域包含 `com.taobao.taobao`。然后按框架要求重启作用域或设备。

#### 切换模式后没有变化

请强制停止淘宝后重新打开。仅返回桌面通常不会终止淘宝进程。

#### “始终深色”只有部分页面生效

TBDark 启用的是淘宝自身的深色模式。个别页面、网页或动态组件是否支持深色外观，仍取决于淘宝自身的实现。

#### 更新淘宝后失效

先彻底重启淘宝，让 TBDark 针对新版本重新解析。如果问题仍然存在，请携带版本和日志提交 Issue。

### 从源码构建

构建环境使用 JDK 21、Android SDK 37 和项目自带的 Gradle Wrapper。

Windows：

```powershell
.\gradlew.bat test assembleDebug lint
```

Linux / macOS：

```bash
./gradlew test assembleDebug lint
```

调试 APK 输出到：

```text
app/build/outputs/apk/debug/app-debug.apk
```

### 隐私

TBDark 不声明网络权限，不收集或上传用户数据。模块仅在配置的淘宝作用域内工作；设置与解析缓存保存在本机。

### 项目与声明

- 项目主页：[github.com/byemaxx/TBDark](https://github.com/byemaxx/TBDark)
- 作者：[byemaxx](https://github.com/byemaxx)

TBDark 是独立开源项目，与淘宝或阿里巴巴没有从属、认可或授权关系。“淘宝”及相关标识归其各自权利人所有。

---

## English

TBDark is a modern Xposed module for the Taobao Android app. It does not recolor the interface or modify the Taobao APK. Instead, it enables Taobao's existing dark-mode implementation to preserve the app's native appearance and behavior as closely as possible.

### Features

- Three modes: Default, Follow system, and Always dark
- Module activation status on the app's home screen
- Semantic DexKit resolution without relying on current obfuscated class or method names
- Resolution cache keyed by the Taobao version and resolver schema to reduce later startup overhead
- Hooks only the Taobao main process and skips unrelated subprocesses
- Simplified Chinese and English UI that automatically follows the system language
- No modification of the Taobao APK or Taobao user data

### Modes

| Mode | Behavior |
| --- | --- |
| Default | Applies no dark-mode hooks and leaves Taobao's original behavior unchanged |
| Follow system | Unlocks Taobao's built-in dark mode and follows the Android system theme |
| Always dark | Unlocks the built-in dark mode and keeps Taobao dark even when the system uses a light theme |

The default selection after installation is **Follow system**. Fully stop and relaunch Taobao after changing the mode.

### Requirements

- Android 11 or later (API 30+)
- An Xposed framework that supports modern Xposed API 102
- The Taobao Android app with package name `com.taobao.taobao`
- TBDark enabled for Taobao in the Xposed manager's module scope

> TBDark uses the modern libxposed API and does not guarantee compatibility with the legacy Xposed API.

### Installation and usage

1. Install the TBDark APK.
2. Enable TBDark in your Xposed manager and include Taobao in its scope.
3. Restart the device or affected scope if required by your framework.
4. Open TBDark and confirm that the status card says **Module active**.
5. Select the desired dark-mode behavior.
6. Force-stop Taobao, then launch it again.

### Compatibility

Taobao updates frequently and obfuscates its internal code. TBDark uses DexKit to resolve targets from code characteristics and caches the result per Taobao version. This reduces dependence on changing class names, but compatibility with every past or future Taobao release cannot be guaranteed.

The current implementation has been tested on Taobao `10.64.10.3` (version code `851`). When reporting a problem on another version, include the Taobao version, TBDark version, Xposed framework name, and relevant module logs.

### Troubleshooting

#### TBDark says “Module inactive”

Enable the module in your Xposed manager and make sure its scope contains `com.taobao.taobao`. Restart the scope or device as required by the framework.

#### Changing the mode has no effect

Force-stop Taobao and launch it again. Returning to the launcher usually does not terminate the Taobao process.

#### Always dark affects only some pages

TBDark enables Taobao's own dark-mode implementation. Support for individual pages, web content, or dynamically delivered components still depends on Taobao itself.

#### The module stopped working after a Taobao update

Fully restart Taobao first so TBDark can resolve the new version. If the issue remains, open an Issue with version information and logs.

### Building from source

The project uses JDK 21, Android SDK 37, and the included Gradle Wrapper.

Windows:

```powershell
.\gradlew.bat test assembleDebug lint
```

Linux / macOS:

```bash
./gradlew test assembleDebug lint
```

The debug APK is generated at:

```text
app/build/outputs/apk/debug/app-debug.apk
```

### Privacy

TBDark declares no network permission and does not collect or upload user data. It operates only inside the configured Taobao scope; preferences and resolver caches remain on the device.

### Project and disclaimer

- Project: [github.com/byemaxx/TBDark](https://github.com/byemaxx/TBDark)
- Author: [byemaxx](https://github.com/byemaxx)

TBDark is an independent open-source project and is not affiliated with, endorsed by, or authorized by Taobao or Alibaba. Taobao and related marks belong to their respective owners.
