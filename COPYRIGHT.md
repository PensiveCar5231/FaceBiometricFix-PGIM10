# Copyright, Attribution, and Licensing Notice

This document records the copyright attribution, licensing terms, and third-party notices for **FaceBiometricFix (PGIM10 / ColorOS 14)**. It does not replace the license texts. If this notice conflicts with the text of GPL-3.0 or Apache-2.0, the license text controls.

## 1. Repository information

- Project: FaceBiometricFix (PGIM10 / ColorOS 14)
- Repository: https://github.com/PensiveCar5231/FaceBiometricFix-PGIM10
- Adaptation author: PensiveCar5231 (GitHub account)
- Notice date: 2026-12-14
- Primary language: Java (Android, libxposed API 102)
- Releases: v1.0 and v1.1 (APK)

## 2. Upstream work

- Upstream project: FaceBiometricFix
- Upstream repository: https://github.com/WAYYYAW/FaceBiometricFix
- Upstream author/repository owner: WAYYYAW (GitHub account; commits are authored as `way`)
- Upstream license: GNU General Public License v3.0 (GPL-3.0)
- Upstream copyright: Copyright (C) 2026 WAYYYAW and FaceBiometricFix contributors. This attribution is based on the upstream repository owner information and public commit history; the upstream authors retain all rights in their work.
- This repository is an unofficial derivative adaptation of the upstream project for the OPPO PGIM10 / ColorOS 14 / Android 14. It is not an official upstream release and does not imply endorsement by the upstream author.

## 3. Modifications and original contributions in this repository

Copyright (C) 2026 PensiveCar5231 (GitHub account). The modifications, Java adaptation, build scripts, documentation, and verification notes in this repository are provided under GPL-3.0-only.

Principal changes:

1. Adapted the `com.android.server.biometrics.PreAuthInfo#getStatusForBiometricAuthenticator` hook to the Android 14 / ColorOS 14 signature (the final parameter is `Context`), while retaining the upstream `BiometricCameraManager` signature as a fallback.
2. Reorganized the module's core hooks as Java source (`src/com/dsh/facebiometricfix/MainHook.java` in v1.0; moved to `src/io/github/pensivecar5231/facebiometricfix/MainHook.java` in v1.1) using libxposed API 102.
3. Used package name `com.dsh.facebiometricfix` for v1.0; for v1.1 (the LSPosed Modules Repository package) the application ID is `io.github.pensivecar5231.facebiometricfix`, with versionCode 2 / versionName 1.1, Xposed metadata, and resources.
4. Added a standalone build script, `build.sh`. On arm64 hosts the Android SDK's `aapt2` binaries are not executable, so the build uses `aapt` (v1) and system `zipalign` instead.
5. Added the README, Chinese documentation, LSPosed log verification record, and this copyright notice.

Date of modification: 2026-12-14. Modifications in this repository do not change ownership of the upstream copyright. Upstream portions remain subject to GPL-3.0.

## 4. License

- Unless otherwise stated, the source code and original documentation in this repository are provided under the **GNU General Public License v3.0 only**, SPDX identifier `GPL-3.0-only`. The full license text is in `LICENSE`.
- `GPL-3.0-only` is used because the upstream project declares GPL v3.0 without an "or any later version" clause. The upstream license conditions are retained, and the GPL text has not been modified.
- The copyright holders retain all rights not expressly granted by GPL-3.0.
- Anyone redistributing this repository's code, a modified version, or an APK built from this code must comply with GPL-3.0-only, including retaining copyright and license notices, providing the corresponding source, and including a copy of the license.
- If a statement in the documentation conflicts with a license text, `LICENSE` controls.

## 5. Third-party components

### libxposed API 102.0.0

- Project: https://github.com/libxposed/api
- Maven coordinate: `io.github.libxposed:api:102.0.0`
- File in this repository: `libs/libxposed-api-102.jar` (classes jar extracted from the Maven artifact; used for compilation only)
- Copyright: Copyright (C) the libxposed project and contributors
- License: Apache License 2.0
- License copy: `libs/LICENSE.libxposed`
- Usage: `compileOnly`. The jar is not bundled in the module APK; the module uses the API provided by the LSPosed framework at runtime. It is kept in the source repository for reproducible builds.
- As of 2026-12-14, the upstream `libxposed/api` repository did not provide a separate NOTICE file. This notice retains the attribution and license information required by Apache-2.0. Apache-2.0 is compatible with GPL-3.0.
- If a redistributor modifies a copy of the libxposed API or bundles it into another work, they must comply with the obligations of Apache-2.0 section 4.

### Android SDK, JDK, and build tools

- This repository does not redistribute the Android SDK, JDK, or Google/Android build tools. They are used only for building and are subject to their own licenses.
- This repository does not contain `android.jar`, a JDK, `debug.keystore`, or build-tool binaries.

### Names and trademarks

- FaceBiometricFix is the name of the upstream project.
- ColorOS, OPPO, OnePlus, Android, Google, LSPosed, and libxposed may be trademarks or names of their respective owners.
- This is an independent project and is not sponsored, endorsed, or authorized by any of the above parties (apart from the permissions granted by GPL-3.0).

## 6. Release binaries and corresponding source

- v1.0 APK: https://github.com/PensiveCar5231/FaceBiometricFix-PGIM10/releases/tag/v1.0
- The release tag `v1.0` points to commit `25000ff7c6a6f6dda549c89438d7028036928c8d`. The v1.0 APK was built from the source at that commit.
- Later documentation and copyright updates on `main` do not change the v1.0 APK binary. The corresponding source is available at the `v1.0` tag in this repository.
- The v1.0 APK is signed with a locally generated debug key, not a production release key. Anyone redistributing the APK must still comply with GPL-3.0-only.
- v1.1 APK: https://github.com/PensiveCar5231/FaceBiometricFix-PGIM10/releases/tag/v1.1
- The release tag `v1.1` points to the commit from which the v1.1 APK was built. v1.1 uses the application ID `io.github.pensivecar5231.facebiometricfix` and is not an in-place upgrade of v1.0 (`com.dsh.facebiometricfix`). The corresponding source is available at the `v1.1` tag.
- The v1.1 APK is also signed with the locally generated debug key, not a production release key.
- The project provides no express or implied warranty. The disclaimer of warranty and limitation of liability in GPL-3.0 sections 15 and 16 apply.

## 7. Use, safety, and compliance

- This module hooks `system_server` and changes biometric strength decisions. It can affect device security and application policies that depend on biometric authentication.
- Use it only on devices you own or are explicitly authorized to manage, and evaluate the security, warranty, account, and compliance risks yourself.
- To the extent permitted by law, the maintainer is not liable for device damage, data loss, account lockout, application risk controls, violations of third-party terms, or other consequences.
- You are responsible for complying with applicable law, device-vendor policies, and application terms of service.

## 8. Contact and corrections

If you find missing or incorrect copyright, attribution, or license information, please open an issue:

https://github.com/PensiveCar5231/FaceBiometricFix-PGIM10/issues

## 9. No legal advice

This notice is a project record and attribution statement, not legal advice. If you have questions about your obligations under GPL-3.0 or Apache-2.0, consult a qualified legal professional.
