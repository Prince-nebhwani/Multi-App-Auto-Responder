package com.example.service;

import android.content.Context;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.ui.platform.AndroidCompositionLocals_androidKt;

/**
 * Reference Java mirror of build_workspace/smali_classes6/com/example/service/TargetAppsCardHelper.smali.
 * Renders the always-visible "Target Apps" management row inside ChatsTab's Automation Engine card
 * and provides reactive engine status copy synced with AppToggleManager.
 */
public final class TargetAppsCardHelper {
    private static MutableIntState sTick;

    private TargetAppsCardHelper() {
    }

    private static MutableIntState getOrInitTick() {
        if (sTick == null) {
            sTick = SnapshotIntStateKt.mutableIntStateOf(0);
        }
        return sTick;
    }

    public static String getEngineStatusText(boolean isAutoReplyEnabled, Composer composer, int changed) {
        if (!isAutoReplyEnabled) {
            return "Idle. Notifications will not be replied.";
        }
        Context context = (Context) composer.consume(AndroidCompositionLocals_androidKt.getLocalContext());
        getOrInitTick().getIntValue();
        int count = AppToggleManager.getEnabledCount(context);
        if (count == 0) {
            return "Auto-Reply Ready \u2014 0 apps enabled (tap Target Apps to enable)";
        }
        return "Listening for incoming messages (" + count + (count == 1 ? " app enabled)..." : " apps enabled)...");
    }

    public static void TargetAppsRow(Composer composer, int changed) {
        // Implemented in smali_classes6/com/example/service/TargetAppsCardHelper.smali:
        // Consumes LocalContext & LocalLifecycleOwner, binds AppToggleManager.LifecycleEffect,
        // displays "Target Apps" + AppToggleManager.getEnabledSummary(context) + "Manage \u2192",
        // and opens AppToggleManager.showManageAppsDialog on tap via ManageClick.
    }
}
