# FaceBiometricFix（PGIM10 / ColorOS 14）

**语言：** [English](README.md) | 简体中文

基于 [WAYYYAW/FaceBiometricFix](https://github.com/WAYYYAW/FaceBiometricFix)（GPL-3.0），这是一个面向 OPPO PGIM10、ColorOS 14 / Android 14（SDK 34）的设备适配 LSPosed 模块，使用 libxposed API 102。

> **项目状态：** APK 已成功构建，已在目标 PGIM10 上安装，并以系统框架作用域启用。重启后，LSPosed 日志确认两个 Hook 均已加载且绕过路径已触发。未独立测量完整的人脸认证端到端流程。请在自行承担风险的前提下启用，并先核对日志。

## 下载

预编译 APK：[Releases](https://github.com/PensiveCar5231/FaceBiometricFix-PGIM10/releases)

## 为什么需要这个适配

上游模块针对较新的 Android 签名：

`com.android.server.biometrics.PreAuthInfo#getStatusForBiometricAuthenticator`

其最后一个参数是 `BiometricCameraManager`。

在 PGIM10（ColorOS 14 / Android 14）上，方法签名是：

```text
(DevicePolicyManager,
 BiometricService.SettingObserver,
 BiometricSensor,
 int,
 String opPackageName,
 boolean,
 int,
 List<Integer>,
 boolean,
 Context)
```

最后一个参数是 `Context`。本模块优先匹配 Android 14 签名，并保留上游的 `BiometricCameraManager` 签名作为回退。

## 工作原理

1. Hook `com.android.server.biometrics.PreAuthInfo#getStatusForBiometricAuthenticator`，在普通应用的资格预检期间，将应用的 `opPackageName`（第 5 个参数）记录到 `ThreadLocal`。
2. Hook `com.android.server.biometrics.Utils#isAtLeastStrength`。仅当应用预检处于该调用链中时，如果传感器上报 ColorOS 私有的 `4095` 强度，并且请求强度为 `15`（`BIOMETRIC_STRONG`）或 `255`（`BIOMETRIC_WEAK`），则将该检查视为满足。
3. 其他调用均保持原生位掩码逻辑。

### 排除项

- `com.android.systemui`：其调用不会被标记，因此锁屏和系统 UI 保持原生路径。
- `com.coloros.codebook`：ColorOS 密码本在 `PreAuthInfo` 内部被直接拦截；该路径有意保持不变。

### 已知限制

`Utils#isAtLeastStrength` 还会被 `BiometricService` 中的其他位置直接调用（例如 `getAuthenticatorIds` 和 `resetLockoutTimeBound`），这些调用没有应用的 `ThreadLocal` 上下文。模块不会修改这些调用。因此，本模块覆盖的是应用 `BiometricPrompt` 的资格预检，而不是全局的硬件强度覆写。

## 构建

环境要求：

- JDK 17
- Android SDK platform 34（`$ANDROID_HOME/platforms/android-34/android.jar`）
- Android SDK build-tools 34.0.0（`d8`、`apksigner`）
- `PATH` 中可使用 `aapt`、`zipalign` 和 `zip`
- `ANDROID_HOME`（或 `ANDROID_SDK_ROOT`）指向 SDK

构建脚本使用 `aapt`（v1）和系统 `zipalign`，因为 Google build-tools 的二进制文件并非在所有主机架构上都可用。在 arm64 Linux 上，如果 SDK 中的副本无法执行，请安装发行版提供的 `aapt` 和 `zipalign` 包。

```bash
cd FaceBiometricFix-PGIM10
export ANDROID_HOME=/path/to/android-sdk
export JAVA_HOME=/path/to/jdk-17
bash build.sh
```

输出：`dist/FaceBiometricFix-PGIM10.apk`

更新模块前，请先提升 `AndroidManifest.xml` 中的 `android:versionCode`。`debug.keystore` 在首次构建时于本地生成，已被 git 忽略；如需分发，请使用自己的 release 密钥。

`libs/libxposed-api-102.jar` 仅用于编译。参见 `libs/README.md` 和 `libs/LICENSE.libxposed`（Apache-2.0）。

## 安装与启用

从 v1.1 起，应用包名为 `io.github.pensivecar5231.facebiometricfix`，以满足 LSPosed 模块仓库的包名要求。v1.1 与 v1.0（`com.dsh.facebiometricfix`）是两个不同的应用；如果已安装 v1.0，请先停用或卸载 v1.0，再启用 v1.1，避免同时运行两份模块。

1. 安装 `dist/FaceBiometricFix-PGIM10.apk`。
2. 打开 LSPosed 管理器 → 模块 → 启用 **FaceBiometricFix (PGIM10)**。
3. 确认作用域包含 **系统框架**（`system`）。
4. 重启设备。

## 验证

重启后，在 LSPosed 日志中查找以下内容：

- `OK: PreAuthInfo app context hook`
- `OK: app-only 4095 strength check`
- `Bypassing 4095 strength for <package> (requested=15)`

在目标 PGIM10 上启用模块并重启后，LSPosed 日志包含：

```text
OK: PreAuthInfo app context hook
OK: app-only 4095 strength check
Bypassing 4095 strength for com.azure.authenticator (requested=15)
```

也可以运行 `logcat -s FaceBiometricFix`。如果看到以 `FAIL` 开头的行，请保留完整堆栈。

## 风险与回滚

- 本模块会放宽普通应用的人脸强度要求。安装的任何应用都可能使用人脸认证完成通常要求 Class 3 的操作；请仅在自己的设备上使用。
- 它改变的是生物识别的资格判定，而不是人脸识别本身的安全性。
- 回滚方法：在 LSPosed 管理器中关闭模块并重启，或卸载模块应用。如果系统无法启动，请使用 Magisk 安全模式或 LSPosed 的模块禁用提示。

## 许可证与版权

- 本 PGIM10 适配部分的版权：Copyright (C) 2026 PensiveCar5231（GitHub 账号）。
- 上游项目 FaceBiometricFix 的版权：Copyright (C) 2026 WAYYYAW 及 FaceBiometricFix 贡献者。
- 除非另有说明，本仓库源代码与原创文档按 **GPL-3.0-only** 提供；完整许可证文本见 [LICENSE](LICENSE)。采用 GPL-3.0-only 是因为上游声明使用 GPL v3.0，且未声明“任何更晚版本”。
- `libs/libxposed-api-102.jar` 以 Apache License 2.0 提供，参见 [libs/LICENSE.libxposed](libs/LICENSE.libxposed)。
- 详细的版权归属、修改说明、第三方组件与再分发义务见：[COPYRIGHT.zh-CN.md](COPYRIGHT.zh-CN.md)（中文）；[COPYRIGHT.md](COPYRIGHT.md)（英文）。
- 本仓库是非官方衍生版本，与上游作者、OPPO、Google、LSPosed 或 libxposed 无隶属关系，也未获得其认可或支持。相关名称和商标归各自权利人所有。
- 本说明不替代许可证原文；如本说明与许可证文本冲突，以许可证原文为准。
