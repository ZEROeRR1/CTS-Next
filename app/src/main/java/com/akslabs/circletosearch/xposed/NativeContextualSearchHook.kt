package com.akslabs.circletosearch.xposed

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Binder
import android.os.UserHandle
import androidx.annotation.Keep
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.XposedHelpers
import de.robv.android.xposed.callbacks.XC_LoadPackage

@Keep
class NativeContextualSearchHook : IXposedHookLoadPackage {

    companion object {
        private const val TAG = "CTS-Extended-NativeHook"
        private const val TARGET_PACKAGE = "com.codingsenpi.ctsextended"
        private const val TARGET_ACTIVITY = "com.akslabs.circletosearch.NativeContextualSearchActivity"
        private const val ACTION_LAUNCH_CONTEXTUAL_SEARCH =
            "android.app.contextualsearch.action.LAUNCH_CONTEXTUAL_SEARCH"
    }

    @Keep
    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (lpparam.packageName != "android") return

        val serviceClass = XposedHelpers.findClassIfExists(
            "com.android.server.contextualsearch.ContextualSearchManagerService",
            lpparam.classLoader
        )
        if (serviceClass == null) {
            XposedBridge.log("$TAG: ContextualSearchManagerService not found.")
            return
        }

        val candidates = buildList<Class<*>> {
            add(serviceClass)
            addAll(serviceClass.declaredClasses)
        }

        val pkgHook = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                val ctx = resolveSystemContext(param.thisObject) ?: return
                val userId = extractUserId(param.args)
                if (isNativeTriggerEnabled(ctx, userId)) {
                    param.result = TARGET_PACKAGE
                }
            }
        }

        val intentHook = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                val ctx = resolveSystemContext(param.thisObject) ?: return
                val userId = extractUserId(param.args)
                if (isNativeTriggerEnabled(ctx, userId)) {
                    param.result = Intent(ACTION_LAUNCH_CONTEXTUAL_SEARCH).apply {
                        setPackage(TARGET_PACKAGE)
                        component = ComponentName(TARGET_PACKAGE, TARGET_ACTIVITY)
                    }
                }
            }
        }

        val permHook = object : XC_MethodHook() {
            override fun beforeHookedMethod(param: MethodHookParam) {
                val fn = param.args.firstOrNull() as? String ?: return
                if (fn != "getContextualSearchState") return
                val callingUid = Binder.getCallingUid()
                val ctx = resolveSystemContext(param.thisObject) ?: return
                val userId = UserHandle.getUserHandleForUid(callingUid).hashCode()
                if (isCallingUidTargetApp(ctx, callingUid) && isNativeTriggerEnabled(ctx, userId)) {
                    param.result = null
                }
            }
        }

        var count = 0
        count += hookMethods(candidates, "getContextualSearchPackageName", pkgHook)
        count += hookMethods(candidates, "getResolvedLaunchIntent", intentHook)
        count += hookMethods(candidates, "enforcePermission", permHook)

        XposedBridge.log("$TAG: initialized, hooked $count method(s).")
    }

    private fun hookMethods(
        classes: List<Class<*>>,
        methodName: String,
        hook: XC_MethodHook
    ): Int {
        var hooked = 0
        for (cls in classes) {
            for (method in cls.declaredMethods) {
                if (method.name == methodName) {
                    try {
                        XposedBridge.hookMethod(method, hook)
                        XposedBridge.log("$TAG: hooked ${cls.name}.${method.name}")
                        hooked++
                    } catch (t: Throwable) {
                        XposedBridge.log("$TAG: failed hooking ${cls.name}.${method.name}: ${t.message}")
                    }
                }
            }
        }
        return hooked
    }

    private fun extractUserId(args: Array<Any?>?): Int {
        if (args != null) {
            for (arg in args) {
                if (arg is Int && arg >= 0) return arg
            }
        }
        return try {
            val amClass = XposedHelpers.findClass("android.app.ActivityManager", null)
            XposedHelpers.callStaticMethod(amClass, "getCurrentUser") as? Int ?: 0
        } catch (_: Throwable) {
            0
        }
    }

    private fun isNativeTriggerEnabled(context: Context, userId: Int): Boolean {
        val token = Binder.clearCallingIdentity()
        return try {
            val userContext = try {
                val uh = XposedHelpers.callStaticMethod(UserHandle::class.java, "of", userId) as UserHandle
                XposedHelpers.callMethod(context, "createContextAsUser", uh, 0) as? Context ?: context
            } catch (_: Throwable) {
                context
            }
            val component = ComponentName(TARGET_PACKAGE, TARGET_ACTIVITY)
            userContext.packageManager.getComponentEnabledSetting(component) ==
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } catch (_: Throwable) {
            false
        } finally {
            Binder.restoreCallingIdentity(token)
        }
    }

    private fun isCallingUidTargetApp(context: Context, callingUid: Int): Boolean {
        val token = Binder.clearCallingIdentity()
        return try {
            val packages = context.packageManager.getPackagesForUid(callingUid)
            packages != null && TARGET_PACKAGE in packages
        } catch (_: Throwable) {
            false
        } finally {
            Binder.restoreCallingIdentity(token)
        }
    }

    private fun resolveSystemContext(target: Any?): Context? {
        if (target != null) {
            try {
                val direct = XposedHelpers.getObjectField(target, "mContext") as? Context
                if (direct != null) return direct
            } catch (_: Throwable) {}

            try {
                val outer = XposedHelpers.getObjectField(target, "this\$0")
                if (outer != null) {
                    val outerCtx = XposedHelpers.getObjectField(outer, "mContext") as? Context
                    if (outerCtx != null) return outerCtx
                }
            } catch (_: Throwable) {}
        }

        return try {
            val atClass = XposedHelpers.findClass("android.app.ActivityThread", null)
            val at = XposedHelpers.callStaticMethod(atClass, "currentActivityThread")
            XposedHelpers.callMethod(at, "getSystemContext") as? Context
        } catch (_: Throwable) {
            null
        }
    }
}
