/*
 * FaceBiometricFix — PGIM10 / ColorOS 14 adaptation
 * Copyright (C) 2026 PensiveCar5231
 *
 * Based on FaceBiometricFix by WAYYYAW:
 * https://github.com/WAYYYAW/FaceBiometricFix
 * Upstream project licensed under GPL-3.0.
 *
 * Modified 2026-12-14: adapted the PreAuthInfo hook to the Android 14
 * (ColorOS 14) signature whose final parameter is Context, ported the hook
 * implementation to Java for libxposed API 102, and changed the package name.
 *
 * This program is free software: you can redistribute it and/or modify it
 * under the terms of the GNU General Public License as published by the
 * Free Software Foundation, version 3.
 *
 * This program is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License along
 * with this program. If not, see <https://www.gnu.org/licenses/>.
 *
 * SPDX-License-Identifier: GPL-3.0-only
 */

package io.github.pensivecar5231.facebiometricfix;

import android.content.Context;
import android.util.Log;

import io.github.libxposed.api.XposedInterface;
import io.github.libxposed.api.XposedModule;
import io.github.libxposed.api.XposedModuleInterface;

import java.lang.reflect.Method;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * ColorOS 14 (Android 14) 人脸强度修复。
 *
 * 在 system_server 中：
 * 1. hook PreAuthInfo#getStatusForBiometricAuthenticator，在普通 App 的资格预检期间
 *    把 opPackageName 记入 ThreadLocal；
 * 2. hook Utils#isAtLeastStrength，仅在该调用链内把 4095 视为满足 Class 3 / Class 2 请求。
 *
 * 基于 WAYYYAW/FaceBiometricFix（GPL-3.0），针对 PGIM10 / ColorOS 14（Android 14）的
 * PreAuthInfo 方法签名（最后一个参数为 Context，而非 BiometricCameraManager）做了适配。
 */
public class MainHook extends XposedModule {

    private static final String TAG = "FaceBiometricFix";

    private static final String HOOK_ID_PRE_AUTH_CONTEXT = "hook_pre_auth_context";
    private static final String HOOK_ID_FACE_STRENGTH_CHECK = "hook_face_strength_check";

    /** ColorOS 人脸传感器上报的厂商私有强度值。 */
    private static final int OEM_STRENGTH_MASK = 4095;
    /** BIOMETRIC_STRONG。 */
    private static final int STRONG_AUTHENTICATORS = 15;
    /** BIOMETRIC_WEAK。 */
    private static final int WEAK_AUTHENTICATORS = 255;

    private static final String SYSTEM_UI_PACKAGE = "com.android.systemui";
    private static final String CODEBOOK_PACKAGE = "com.coloros.codebook";

    private static final ThreadLocal<String> APP_PRE_AUTH_PACKAGE = new ThreadLocal<>();

    private final AtomicBoolean firstBypassLogged = new AtomicBoolean(false);

    private void logInfo(String msg) {
        log(Log.INFO, TAG, msg);
    }

    private void logError(String msg, Throwable tr) {
        log(Log.ERROR, TAG, msg, tr);
    }

    /**
     * 记录 PreAuthInfo 预检期间普通 App 的 opPackageName。
     * isAtLeastStrength() 在 system_server 内部无法可靠取得原始调用者 UID，
     * 因此借助 ThreadLocal 传递调用上下文。
     */
    private final XposedInterface.Hooker preAuthContextHooker = chain -> {
        String packageName = null;
        try {
            Object arg = chain.getArg(4);
            if (arg instanceof String) {
                packageName = (String) arg;
            }
        } catch (Throwable ignored) {
            // 参数访问失败时按原生逻辑运行
        }
        if (packageName != null && !SYSTEM_UI_PACKAGE.equals(packageName)) {
            APP_PRE_AUTH_PACKAGE.set(packageName);
        }
        try {
            return chain.proceed();
        } finally {
            APP_PRE_AUTH_PACKAGE.remove();
        }
    };

    /** 仅在普通 App 的预检查调用链中放行 4095 人脸强度。 */
    private final XposedInterface.Hooker faceStrengthCheckHooker = chain -> {
        final String packageName = APP_PRE_AUTH_PACKAGE.get();
        int sensorStrength;
        int requestedStrength;
        try {
            sensorStrength = (Integer) chain.getArg(0);
            requestedStrength = (Integer) chain.getArg(1);
        } catch (Throwable ignored) {
            return false;
        }

        if (packageName != null
                && !CODEBOOK_PACKAGE.equals(packageName)
                && sensorStrength == OEM_STRENGTH_MASK
                && (requestedStrength == STRONG_AUTHENTICATORS
                || requestedStrength == WEAK_AUTHENTICATORS)) {
            if (firstBypassLogged.compareAndSet(false, true)) {
                logInfo("Bypassing 4095 strength for " + packageName
                        + " (requested=" + requestedStrength + ")");
            }
            return true;
        }

        // 其他路径保持与 ColorOS 原生实现完全一致。
        int maskedStrength = sensorStrength & 32767;
        if (((~requestedStrength) & maskedStrength) != 0) {
            return false;
        }
        int candidate = 1;
        while (candidate <= requestedStrength) {
            if (candidate == maskedStrength) {
                return true;
            }
            candidate = (candidate << 1) | 1;
        }
        return false;
    };

    @Override
    public void onSystemServerStarting(XposedModuleInterface.SystemServerStartingParam param) {
        logInfo("hooking biometrics in system_server ...");
        installHooks(param.getClassLoader());
    }

    @Override
    public boolean onHotReloading(XposedModuleInterface.HotReloadingParam param) {
        APP_PRE_AUTH_PACKAGE.remove();
        logInfo("Hot reloading biometrics hooks in system_server ...");
        return true;
    }

    @Override
    public void onHotReloaded(XposedModuleInterface.HotReloadedParam param) {
        boolean replacedPreAuth = false;
        boolean replacedStrength = false;
        ClassLoader targetClassLoader = null;

        for (XposedInterface.HookHandle oldHandle : param.getOldHookHandles()) {
            if (targetClassLoader == null) {
                targetClassLoader = oldHandle.getExecutable().getDeclaringClass().getClassLoader();
            }
            switch (oldHandle.getId()) {
                case HOOK_ID_PRE_AUTH_CONTEXT:
                    try {
                        oldHandle.replaceHook(preAuthContextHooker);
                        replacedPreAuth = true;
                        logInfo("OK: hot-replaced PreAuthInfo app context hook");
                    } catch (Throwable t) {
                        logError("FAIL hot-replace PreAuthInfo hook", t);
                        try {
                            oldHandle.unhook();
                        } catch (Throwable ignored) {
                        }
                    }
                    break;
                case HOOK_ID_FACE_STRENGTH_CHECK:
                    try {
                        oldHandle.replaceHook(faceStrengthCheckHooker);
                        replacedStrength = true;
                        logInfo("OK: hot-replaced app-only 4095 strength check");
                    } catch (Throwable t) {
                        logError("FAIL hot-replace strength hook", t);
                        try {
                            oldHandle.unhook();
                        } catch (Throwable ignored) {
                        }
                    }
                    break;
                default:
                    try {
                        oldHandle.unhook();
                    } catch (Throwable t) {
                        logError("FAIL unhook old handle " + oldHandle.getId(), t);
                    }
                    break;
            }
        }

        if (!replacedPreAuth || !replacedStrength) {
            ClassLoader classLoader = targetClassLoader != null
                    ? targetClassLoader
                    : Thread.currentThread().getContextClassLoader();
            if (classLoader != null) {
                if (!replacedPreAuth) {
                    hookAppPreAuthContext(classLoader);
                }
                if (!replacedStrength) {
                    hookAppFaceStrengthCheck(classLoader);
                }
            } else {
                log(Log.WARN, TAG, "Hot reload fallback skipped: system_server ClassLoader unavailable");
            }
        }
    }

    private void installHooks(ClassLoader classLoader) {
        hookAppPreAuthContext(classLoader);
        hookAppFaceStrengthCheck(classLoader);
    }

    private Method findPreAuthInfoMethod(ClassLoader classLoader) throws Exception {
        Class<?> preAuthInfoClass = Class.forName(
                "com.android.server.biometrics.PreAuthInfo", false, classLoader);
        Class<?> dpmClass = Class.forName(
                "android.app.admin.DevicePolicyManager", false, classLoader);
        Class<?> settingObserverClass = Class.forName(
                "com.android.server.biometrics.BiometricService$SettingObserver", false, classLoader);
        Class<?> sensorClass = Class.forName(
                "com.android.server.biometrics.BiometricSensor", false, classLoader);
        Class<?> listClass = List.class;
        String name = "getStatusForBiometricAuthenticator";

        // Android 14（含 ColorOS 14 / PGIM10）：最后一个参数是 Context。
        try {
            Method method = preAuthInfoClass.getDeclaredMethod(
                    name,
                    dpmClass,
                    settingObserverClass,
                    sensorClass,
                    int.class,
                    String.class,
                    boolean.class,
                    int.class,
                    listClass,
                    boolean.class,
                    Context.class);
            method.setAccessible(true);
            return method;
        } catch (NoSuchMethodException ignored) {
            // Android 15 / 16 的 ColorOS：最后一个参数改为 BiometricCameraManager。
        }

        Class<?> cameraManagerClass = Class.forName(
                "com.android.server.biometrics.BiometricCameraManager", false, classLoader);
        Method method = preAuthInfoClass.getDeclaredMethod(
                name,
                dpmClass,
                settingObserverClass,
                sensorClass,
                int.class,
                String.class,
                boolean.class,
                int.class,
                listClass,
                boolean.class,
                cameraManagerClass);
        method.setAccessible(true);
        return method;
    }

    private void hookAppPreAuthContext(ClassLoader classLoader) {
        try {
            Method method = findPreAuthInfoMethod(classLoader);
            hook(method)
                    .setId(HOOK_ID_PRE_AUTH_CONTEXT)
                    .intercept(preAuthContextHooker);
            logInfo("OK: PreAuthInfo app context hook");
        } catch (Throwable t) {
            logError("FAIL PreAuthInfo context hook", t);
        }
    }

    private void hookAppFaceStrengthCheck(ClassLoader classLoader) {
        try {
            Class<?> utilsClass = Class.forName(
                    "com.android.server.biometrics.Utils", false, classLoader);
            Method method = utilsClass.getDeclaredMethod(
                    "isAtLeastStrength",
                    int.class,
                    int.class);
            method.setAccessible(true);
            hook(method)
                    .setId(HOOK_ID_FACE_STRENGTH_CHECK)
                    .intercept(faceStrengthCheckHooker);
            logInfo("OK: app-only 4095 strength check");
        } catch (Throwable t) {
            logError("FAIL app strength hook", t);
        }
    }
}
