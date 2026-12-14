# FaceBiometricFix (PGIM10 / ColorOS 14)

**Languages:** English | [简体中文](README.zh-CN.md)

Based on [WAYYYAW/FaceBiometricFix](https://github.com/WAYYYAW/FaceBiometricFix) (GPL-3.0), this is a device-adapted LSPosed module for the OPPO PGIM10 running ColorOS 14 / Android 14 (SDK 34). It uses the libxposed API 102.

> **Project status:** the APK builds successfully, has been installed on the target PGIM10, and was enabled with the System Framework scope. After a reboot, the LSPosed log confirmed that both hooks loaded and that the bypass path triggered. Full end-to-end biometric authentication was not independently measured. Enable it at your own risk and verify the logs first.

## Download

Prebuilt APK: [Releases](https://github.com/PensiveCar5231/FaceBiometricFix-PGIM10/releases)

## Why this adaptation is needed

The upstream module targets a newer Android signature for
`com.android.server.biometrics.PreAuthInfo#getStatusForBiometricAuthenticator` where the last parameter is `BiometricCameraManager`.

On the PGIM10 (ColorOS 14 / Android 14), the method signature is instead:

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

The last parameter is a `Context`. This module matches the Android 14 signature first and keeps the upstream `BiometricCameraManager` signature as a fallback.

## What it does

1. Hooks `com.android.server.biometrics.PreAuthInfo#getStatusForBiometricAuthenticator` and records a normal app's `opPackageName` (the 5th argument) in a `ThreadLocal`.
2. Hooks `com.android.server.biometrics.Utils#isAtLeastStrength`. Only while that app pre-check is on the call stack, when the sensor reports ColorOS's private `4095` strength and the requested strength is `15` (`BIOMETRIC_STRONG`) or `255` (`BIOMETRIC_WEAK`), the check is treated as satisfied.
3. All other calls keep the native bit-mask logic.

### Exclusions

- `com.android.systemui`: its call is not tagged, so the lock screen and system UI stay on the native path.
- `com.coloros.codebook`: ColorOS's password book is blocked directly inside its `PreAuthInfo`; that path is intentionally left alone.

### Known limits

`Utils#isAtLeastStrength` is also called directly from other places in `BiometricService` (for example `getAuthenticatorIds` and `resetLockoutTimeBound`), where no app `ThreadLocal` context exists. Those calls are untouched. The module therefore covers the app `BiometricPrompt` eligibility pre-check, not a global hardware-strength override.

## Build

Requirements:

- JDK 17
- Android SDK platform 34 (`$ANDROID_HOME/platforms/android-34/android.jar`)
- Android SDK build-tools 34.0.0 (`d8`, `apksigner`)
- `aapt`, `zipalign` and `zip` on `PATH`
- `ANDROID_HOME` (or `ANDROID_SDK_ROOT`) pointing to the SDK

The build script uses `aapt` (v1) and system `zipalign` because the Google build-tools binaries are not available for every host architecture. On arm64 Linux, install the distro packages `aapt` and `zipalign` if the SDK copies cannot execute.

```bash
cd FaceBiometricFix-PGIM10
export ANDROID_HOME=/path/to/android-sdk
export JAVA_HOME=/path/to/jdk-17
bash build.sh
```

Output: `dist/FaceBiometricFix-PGIM10.apk`

For an update, bump `android:versionCode` in `AndroidManifest.xml` first. `debug.keystore` is generated locally on the first build and is excluded from git; use your own release key for distribution.

`libs/libxposed-api-102.jar` is supplied for compilation only. See `libs/README.md` and `libs/LICENSE.libxposed` (Apache-2.0).

## Install and enable

Starting with v1.1, the application ID is `io.github.pensivecar5231.facebiometricfix` for the LSPosed Modules Repository. v1.1 is a separate app from v1.0 (`com.dsh.facebiometricfix`); if v1.0 is installed, disable or uninstall it before enabling v1.1 so that two copies of the module do not run at the same time.

1. Install `dist/FaceBiometricFix-PGIM10.apk`.
2. Open the LSPosed manager → Modules → enable **FaceBiometricFix (PGIM10)**.
3. Make sure the scope includes **System Framework** (`system`).
4. Reboot.

## Verification

After rebooting, look for these lines in the LSPosed log:

- `OK: PreAuthInfo app context hook`
- `OK: app-only 4095 strength check`
- `Bypassing 4095 strength for <package> (requested=15)`

On the target PGIM10, after enabling the module and rebooting, the LSPosed log contained:

```text
OK: PreAuthInfo app context hook
OK: app-only 4095 strength check
Bypassing 4095 strength for com.azure.authenticator (requested=15)
```

You can also run `logcat -s FaceBiometricFix`. If you see lines starting with `FAIL`, keep the stack trace.

## Risk and rollback

- This module relaxes the biometric strength requirement for normal apps. Any installed app could then use face authentication for operations that normally require Class 3; use it only on your own device.
- It changes the biometric eligibility decision, not the security of face recognition itself.
- To roll back: turn the module off in the LSPosed manager and reboot, or uninstall the module app. If the system fails to boot, use Magisk safe mode or LSPosed's module-disable prompt.

## License and copyright

- Copyright (C) 2026 PensiveCar5231 (GitHub account) for the PGIM10 adaptation.
- Upstream FaceBiometricFix is Copyright (C) 2026 WAYYYAW and FaceBiometricFix contributors.
- This repository is licensed under **GPL-3.0-only**; see [LICENSE](LICENSE) for the full license text. GPL-3.0-only is used because the upstream project declares GPL v3.0 without an "or any later version" clause.
- `libs/libxposed-api-102.jar` is provided under Apache-2.0; see [libs/LICENSE.libxposed](libs/LICENSE.libxposed).
- Detailed attribution, modification, third-party, and redistribution notices: [COPYRIGHT.md](COPYRIGHT.md) (English) / [COPYRIGHT.zh-CN.md](COPYRIGHT.zh-CN.md) (Chinese).
- This is an unofficial derivative. It is not affiliated with or endorsed by the upstream author, OPPO, Google, LSPosed, or libxposed. Names and trademarks belong to their respective owners.
- This summary does not replace the license texts; if it conflicts with a license text, the license text controls.
