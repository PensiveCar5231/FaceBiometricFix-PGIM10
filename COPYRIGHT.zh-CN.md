# 版权、署名与许可声明

本声明记录 **FaceBiometricFix（PGIM10 / ColorOS 14）** 的版权归属、许可和第三方组件信息。它不替代许可证原文；如本声明与 GPL-3.0 或 Apache-2.0 许可证原文有冲突，以许可证原文为准。

## 1. 仓库信息

- 项目名称：FaceBiometricFix（PGIM10 / ColorOS 14）
- 仓库地址：https://github.com/PensiveCar5231/FaceBiometricFix-PGIM10
- 本适配版本作者：PensiveCar5231（GitHub 账号）
- 声明日期：2026-12-14
- 主要语言：Java（Android，libxposed API 102）
- 发布版本：v1.0、v1.1（APK）

## 2. 上游作品

- 上游项目：FaceBiometricFix
- 上游仓库：https://github.com/WAYYYAW/FaceBiometricFix
- 上游作者/仓库所有者：WAYYYAW（GitHub 账号；提交作者显示为 `way`）
- 上游许可证：GNU General Public License v3.0（GPL-3.0）
- 上游版权：Copyright (C) 2026 WAYYYAW 及 FaceBiometricFix 贡献者。该标注依据上游仓库的所有者信息与公开提交记录；上游作者保留其作品的全部版权。
- 本仓库是上游项目在 OPPO PGIM10 / ColorOS 14 / Android 14 上的非官方衍生适配，不是上游官方发布，也不代表上游作者认可本适配。

## 3. 本仓库的修改与原创部分

Copyright (C) 2026 PensiveCar5231（GitHub 账号）。本仓库相对于上游的修改、Java 适配、构建脚本、文档和验证说明，均按 GPL-3.0-only 提供。

主要修改：

1. 适配 Android 14 / ColorOS 14 的 `com.android.server.biometrics.PreAuthInfo#getStatusForBiometricAuthenticator` 方法签名（最后一个参数为 `Context`），并保留上游 `BiometricCameraManager` 签名作为回退。
2. 将模块核心 Hook 实现整理为 Java 源码（v1.0 为 `src/com/dsh/facebiometricfix/MainHook.java`，v1.1 已移动至 `src/io/github/pensivecar5231/facebiometricfix/MainHook.java`），使用 libxposed API 102。
3. v1.0 使用包名 `com.dsh.facebiometricfix`；v1.1（LSPosed 模块仓库包名）使用应用包名 `io.github.pensivecar5231.facebiometricfix`，配置 versionCode 2 / versionName 1.1、Xposed 元数据和资源。
4. 新增独立构建脚本 `build.sh`。在 arm64 主机上因 Android SDK 自带 `aapt2` 等二进制不可执行，构建改用 `aapt`（v1）与系统 `zipalign`。
5. 增加 README、中文说明、LSPosed 日志验证记录和本版权声明。

修改日期：2026-12-14。本仓库对上游代码的修改不改变上游版权归属；上游部分仍受 GPL-3.0 约束。

## 4. 许可证

- 除非另有说明，本仓库的源代码和原创文档按 **GNU General Public License v3.0（仅限第 3 版）** 提供，SPDX 标识符：`GPL-3.0-only`。完整许可证文本见 `LICENSE`。
- 采用 `GPL-3.0-only` 标识的原因是：上游项目声明使用 GPL v3.0，未声明“任何更晚版本”。本仓库保留上游许可条件，不对 GPL 原文作修改。
- 版权人保留 GPL-3.0 未明确授予的所有权利。
- 任何再分发本仓库代码、修改版本或由本仓库代码构建的 APK 的人，都必须遵守 GPL-3.0-only，包括保留版权与许可声明、提供对应源代码，并附上许可证副本。
- 如文档描述与许可证原文冲突，以 `LICENSE` 为准。

## 5. 第三方组件

### libxposed API 102.0.0

- 项目：https://github.com/libxposed/api
- Maven 坐标：`io.github.libxposed:api:102.0.0`
- 本仓库文件：`libs/libxposed-api-102.jar`（从 Maven 制品提取的 classes jar，仅用于编译）
- 版权：Copyright (C) libxposed 项目及贡献者
- 许可证：Apache License 2.0
- 许可证副本：`libs/LICENSE.libxposed`
- 使用方式：`compileOnly`。该 jar 不随模块 APK 打包；模块运行时使用 LSPosed 框架提供的 API。将其保留在源码仓库中是为了可复现构建。
- 上游 `libxposed/api` 仓库（截至 2026-12-14）未提供单独的 NOTICE 文件；本声明保留 Apache-2.0 要求的署名和许可证信息。Apache-2.0 与 GPL-3.0 兼容。
- 如后续分发者修改 libxposed API 的副本或将其打包进其他作品，须按 Apache-2.0 第 4 条履行相应义务。

### Android SDK、JDK 与构建工具

- 本仓库不分发 Android SDK、JDK 或 Google/Android build-tools。它们只在构建时使用，受各自许可证约束。
- 本仓库不包含 `android.jar`、JDK、`debug.keystore` 或构建工具二进制文件。

### 名称与商标

- FaceBiometricFix 是上游项目名称。
- ColorOS、OPPO、OnePlus、Android、Google、LSPosed 和 libxposed 可能是其各自权利人的商标或名称。
- 本仓库为独立项目，未获得上述任何一方的赞助、认可或授权（GPL 许可本身除外）。

## 6. 发布二进制与对应源代码

- v1.0 APK：https://github.com/PensiveCar5231/FaceBiometricFix-PGIM10/releases/tag/v1.0
- 发布标签 `v1.0` 指向提交 `25000ff7c6a6f6dda549c89438d7028036928c8d`。v1.0 APK 由该提交的源代码构建。
- 该提交之后在 `main` 分支上的文档和版权声明更新不改变 v1.0 APK 的二进制内容。对应源代码可在本仓库的 `v1.0` 标签处获取。
- v1.0 APK 使用本机生成的调试密钥签名，不是生产发布密钥。任何人再分发该 APK 时，仍须遵守 GPL-3.0-only。
- v1.1 APK：https://github.com/PensiveCar5231/FaceBiometricFix-PGIM10/releases/tag/v1.1
- 发布标签 `v1.1` 指向用于构建 v1.1 APK 的提交。v1.1 使用应用包名 `io.github.pensivecar5231.facebiometricfix`，不是 v1.0（`com.dsh.facebiometricfix`）的原地升级；对应源代码可在 `v1.1` 标签处获取。
- v1.1 APK 同样使用本机生成的 debug 密钥签名，不是生产发布密钥。
- 本项目不提供任何明示或默示担保。GPL-3.0 第 15、16 条的不担保与责任限制条款适用于本软件。

## 7. 使用、安全与合规

- 本模块通过 Hook `system_server` 改变生物识别强度判定，可能影响设备安全与依赖生物识别的应用策略。
- 请仅在您拥有或获得明确授权管理的设备上使用，并自行评估设备安全、保修、账户与合规风险。
- 本模块作者不对设备损坏、数据丢失、账户锁定、应用风控、违反第三方条款或其他后果承担责任，法律强制规定的责任除外。
- 请遵守所在地法律、设备厂商政策和应用服务条款。因使用或分发本软件产生的责任由使用者自行承担。

## 8. 联系与更正

如发现版权归属、署名或许可信息有遗漏或错误，请在本仓库提交 Issue：

https://github.com/PensiveCar5231/FaceBiometricFix-PGIM10/issues

## 9. 法律意见

本声明是项目维护记录与版权归属说明，不构成法律意见。如对 GPL-3.0 或 Apache-2.0 的义务有疑问，请咨询专业法律人士。
