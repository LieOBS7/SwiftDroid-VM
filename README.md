<div align="center">

# SwiftDroid VM

**在现代手机上运行的 Android 虚拟机 —— Material You 风格、冰川主题、开箱即用。**

[![License](https://img.shields.io/badge/license-GPL--3.0-3D5AFE?style=for-the-badge)](LICENSE)
[![Android](https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=for-the-badge&logo=android&logoColor=white)](https://github.com/LieOBS7/SwiftDroid-VM)
[![Version](https://img.shields.io/badge/version-1.5.2-4FB8D8?style=for-the-badge)](https://github.com/LieOBS7/SwiftDroid-VM/releases)

**🇨🇳 简体中文** · [🇬🇧 English](#english)

</div>

---

## 关于本项目

SwiftDroid VM 是一个 **fork（分支）项目**，由 **神人忧天** 基于 [Aemulator](https://github.com/uxazu/aemulator) 修改而来。Aemulator 由 **uxazu** 开发，其本身基于 [SENSES emulator](https://github.com/Istratii-tech/SENSES)。本项目并非原作者作品，感谢上游原作者 **uxazu** 与 **Istratii-tech** 的开源工作。

在此基础上的主要改动：

- **Material You / MD3 冰川主题**：冰川青蓝主色、细体 Space Grotesk 字体、毛玻璃与灵动圆角。
- **多套 UI 风格**：默认 MD3，可在「设置 → 外观 → 界面风格」切换为 **HyperOS（miuix）** 风格（HyperOS 蓝 `#3482FF`、大圆角、胶囊控件、内置 HyperOS 原生图标）。
- **首次启动引导页**：冰川渐变的 Material You 引导界面。
- **仅中文界面**：系统语言非中文时显示「不受支持」提示。
- **稳定性修复**：针对高版本 Android 的 zygote `exit -1 / 134 / 0 / 137` 竞态与内存问题做了专门处理，支持 arm64 与 arm32 镜像。
- **精简设置页**：移除捐献、检查更新、网站、Telegram 频道等入口。
- **固件库**：主页加号进入，支持「在线下载」（内置 miuier 官方 MIUI ROM 机型列表，选择机型即可下载卡刷包并自动导入）与「自己导入」两种添加方式。
- **v1.5.2 启动修复**：修复部分 MIUI 2.x/4.x 固件（如 MI-ONE 2.3.5）因 bootclasspath 的 `classes.dex` 被 DEFLATE 压缩导致 dexopt 失败、`zygote exit 0/1` 无法进入系统的问题；启动时自动将压缩的 dex 重建为未压缩且 4 字节对齐。

## 支持的镜像

| 系统版本 | 架构 | 引擎 |
|---|---|---|
| Android 2.3 – 4.4 | 32 位 (arm32) | 补丁版 QEMU |
| Android 5.0 – 17 | arm64 | 原生（N64 引擎） |

## 下载 / 安装

前往 [Releases](https://github.com/LieOBS7/SwiftDroid-VM/releases) 下载最新的 `SwiftDroid-VM.apk`，直接安装到 Android 8.0+ 设备即可（无需 root）。

## 从源码构建

需要 JDK 20、Android SDK（Build Tools 35.0.0）与网络（首次构建会拉取依赖）。

```bash
git clone https://github.com/LieOBS7/SwiftDroid-VM.git
cd SwiftDroid-VM
./gradlew clean :app:assembleStandardRelease --no-daemon
```

产物位于 `app/build/outputs/apk/standard/release/`。未配置签名时使用 debug 签名；如需正式签名，在项目根目录放置 `keystore.properties` 与对应 keystore（二者已被 `.gitignore` 排除，不会进入仓库）。

## 许可证

本项目遵循 **GPL-3.0**，详见 [LICENSE](LICENSE)。由于继承自 Aemulator / SENSES，请遵守其开源协议。

---

<a name="english"></a>

## English

SwiftDroid VM is a **fork** created by **神人忧天**, based on [Aemulator](https://github.com/uxazu/aemulator), which is developed by **uxazu** and itself based on the [SENSES emulator](https://github.com/Istratii-tech/SENSES). This project is not a work of the original authors; credit goes to the upstream original authors **uxazu** and **Istratii-tech**.

### What's changed

- **Material You / MD3 glacier theme**: glacier-blue accents, thin Space Grotesk type, frosted glass and expressive rounded corners.
- **Multiple UI styles**: MD3 by default, switchable to a **HyperOS (miuix)** style in *Settings → Appearance → UI style* (HyperOS blue `#3482FF`, large corners, capsule controls and built-in HyperOS icons).
- **First-run onboarding**: a Material You intro with glacier gradients.
- **Chinese-only UI**: shows an "unsupported" screen when the system language is not Chinese.
- **Stability fixes**: targeted fixes for zygote `exit -1 / 134 / 0 / 137` races and memory issues on higher Android versions; supports both arm64 and arm32 images.
- **Streamlined settings**: removed donate, update-check, website and Telegram entries.
- **Firmware library**: accessible from the home "+" button; supports "online download" (built-in miuier MIUI ROM device list, download a recovery ROM and auto-import it) and "local import".
- **v1.5.2 boot fix**: fixes `zygote exit 0/1` on some MIUI 2.x/4.x firmware (e.g. MI-ONE 2.3.5) where dexopt failed because bootclasspath `classes.dex` was DEFLATE-compressed; compressed dex is automatically rebuilt uncompressed and 4-byte aligned at boot.

### Supported images

| Android version | Architecture | Engine |
|---|---|---|
| Android 2.3 – 4.4 | 32-bit (arm32) | Patched QEMU |
| Android 5.0 – 17 | arm64 | Native (N64 engine) |

### Download / Install

Grab the latest `SwiftDroid-VM.apk` from [Releases](https://github.com/LieOBS7/SwiftDroid-VM/releases) and install it on any Android 8.0+ device — no root required.

### Build from source

Requires JDK 20, Android SDK (Build Tools 35.0.0) and internet access for dependencies.

```bash
git clone https://github.com/LieOBS7/SwiftDroid-VM.git
cd SwiftDroid-VM
./gradlew clean :app:assembleStandardRelease --no-daemon
```

The APK lands in `app/build/outputs/apk/standard/release/`. Without signing config it uses the debug key; for a signed build place `keystore.properties` and the keystore in the project root (both excluded by `.gitignore`).

### License

Licensed under **GPL-3.0**, see [LICENSE](LICENSE). As a descendant of Aemulator / SENSES, please respect their open-source terms.
