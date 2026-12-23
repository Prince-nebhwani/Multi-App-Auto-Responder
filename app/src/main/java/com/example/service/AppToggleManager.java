package com.example.service;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Notification;
import android.app.RemoteInput;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.os.Bundle;
import android.service.notification.StatusBarNotification;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import androidx.compose.runtime.MutableIntState;
import androidx.core.app.NotificationCompat;
import androidx.lifecycle.Lifecycle;
import androidx.lifecycle.LifecycleEventObserver;
import androidx.lifecycle.LifecycleOwner;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import androidx.compose.runtime.DisposableEffectResult;
import androidx.compose.runtime.DisposableEffectScope;

/* compiled from: Multi-App Auto-Responder */
public final class AppToggleManager {
    public static final String PREFS_NAME = "whatsapp_responder_prefs";
    public static final String KEY_ENABLED_APPS = "enabled_app_packages";
    public static final String KEY_CUSTOM_APPS = "custom_app_packages";

    public static final String[] PRESET_PACKAGES = new String[] {
        "com.whatsapp",
        "com.whatsapp.w4b",
        "org.telegram.messenger",
        "org.telegram.messenger.web",
        "org.thoughtcrime.securesms",
        "com.facebook.orca",
        "com.instagram.android",
        "com.discord",
        "com.Slack",
        "com.google.android.apps.messaging",
        "com.microsoft.teams",
        "com.viber.voip",
        "jp.naver.line.android",
        "com.kakao.talk",
        "com.snapchat.android",
        "com.twitter.android"
    };

    public static final String[] PRESET_LABELS = new String[] {
        "WhatsApp",
        "WhatsApp Business",
        "Telegram",
        "Telegram (Web)",
        "Signal",
        "Facebook Messenger",
        "Instagram",
        "Discord",
        "Slack",
        "Google Messages",
        "Microsoft Teams",
        "Viber",
        "LINE",
        "KakaoTalk",
        "Snapchat",
        "X / Twitter"
    };

    private AppToggleManager() {
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static Set<String> getEnabledPackages(Context context) {
        if (context == null) {
            return new HashSet<>();
        }
        Set<String> stored = prefs(context).getStringSet(KEY_ENABLED_APPS, null);
        return stored == null ? new HashSet<String>() : new HashSet<>(stored);
    }

    public static Set<String> getCustomPackages(Context context) {
        if (context == null) {
            return new HashSet<>();
        }
        Set<String> stored = prefs(context).getStringSet(KEY_CUSTOM_APPS, null);
        return stored == null ? new HashSet<String>() : new HashSet<>(stored);
    }

    public static boolean isPackageEnabled(Context context, String packageName) {
        if (context == null || packageName == null || packageName.isEmpty()) {
            return false;
        }
        return getEnabledPackages(context).contains(packageName);
    }

    public static void setPackageEnabled(Context context, String packageName, boolean enabled) {
        if (context == null || packageName == null) {
            return;
        }
        String trimmed = packageName.trim();
        if (trimmed.isEmpty() || trimmed.equals(context.getPackageName())) {
            return;
        }
        Set<String> updated = new HashSet<>(getEnabledPackages(context));
        if (enabled) {
            updated.add(trimmed);
        } else {
            updated.remove(trimmed);
        }
        prefs(context).edit().putStringSet(KEY_ENABLED_APPS, updated).apply();
    }

    public static void disableAllPackages(Context context) {
        if (context == null) {
            return;
        }
        prefs(context).edit().putStringSet(KEY_ENABLED_APPS, new HashSet<String>()).apply();
    }

    public static void addCustomPackage(Context context, String packageName) {
        if (context == null || packageName == null) {
            return;
        }
        String trimmed = packageName.trim();
        if (trimmed.isEmpty() || trimmed.equals(context.getPackageName())) {
            return;
        }
        Set<String> updated = new HashSet<>(getCustomPackages(context));
        updated.add(trimmed);
        prefs(context).edit().putStringSet(KEY_CUSTOM_APPS, updated).apply();
        setPackageEnabled(context, trimmed, true);
    }

    public static String getAppDisplayName(Context context, String packageName) {
        if (packageName == null || packageName.isEmpty()) {
            return "Unknown";
        }
        for (int i = 0; i < PRESET_PACKAGES.length; i++) {
            if (PRESET_PACKAGES[i].equals(packageName)) {
                return PRESET_LABELS[i];
            }
        }
        if (context != null) {
            try {
                PackageManager pm = context.getPackageManager();
                ApplicationInfo info = pm.getApplicationInfo(packageName, 0);
                CharSequence label = pm.getApplicationLabel(info);
                if (label != null) {
                    String s = label.toString().trim();
                    if (!s.isEmpty()) {
                        return s;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return packageName;
    }

    public static int getEnabledCount(Context context) {
        return getEnabledPackages(context).size();
    }

    public static String getEnabledSummary(Context context) {
        Set<String> enabled = getEnabledPackages(context);
        if (enabled.isEmpty()) {
            return "None enabled (All apps OFF)";
        }
        List<String> names = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < PRESET_PACKAGES.length; i++) {
            String pkg = PRESET_PACKAGES[i];
            if (enabled.contains(pkg)) {
                names.add(PRESET_LABELS[i]);
                seen.add(pkg);
            }
        }
        List<String> remaining = new ArrayList<>();
        for (String pkg : enabled) {
            if (!seen.contains(pkg)) {
                remaining.add(getAppDisplayName(context, pkg));
            }
        }
        Collections.sort(remaining, String.CASE_INSENSITIVE_ORDER);
        names.addAll(remaining);

        StringBuilder sb = new StringBuilder();
        int limit = Math.min(3, names.size());
        for (int i = 0; i < limit; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(names.get(i));
        }
        if (names.size() > 3) {
            sb.append(" +").append(names.size() - 3).append(" more");
        }
        return sb.toString();
    }

    public static Notification.Action findReplyAction(Notification notification) {
        if (notification == null) {
            return null;
        }
        if (notification.actions != null) {
            for (Notification.Action action : notification.actions) {
                if (action != null && action.actionIntent != null) {
                    RemoteInput[] inputs = action.getRemoteInputs();
                    if (inputs != null && inputs.length > 0) {
                        return action;
                    }
                }
            }
        }
        Bundle extras = NotificationCompat.getExtras(notification);
        if (extras != null) {
            Bundle wearable = extras.getBundle("android.wearable.EXTENSIONS");
            if (wearable != null) {
                ArrayList<?> wearableActions = wearable.getParcelableArrayList("actions");
                if (wearableActions != null) {
                    for (Object obj : wearableActions) {
                        if (obj instanceof Notification.Action) {
                            Notification.Action wa = (Notification.Action) obj;
                            if (wa.actionIntent != null) {
                                RemoteInput[] inputs = wa.getRemoteInputs();
                                if (inputs != null && inputs.length > 0) {
                                    return wa;
                                }
                            }
                        }
                    }
                }
            }
        }
        try {
            NotificationCompat.WearableExtender extender = new NotificationCompat.WearableExtender(notification);
            List<NotificationCompat.Action> compatActions = extender.getActions();
            if (compatActions != null) {
                for (NotificationCompat.Action compat : compatActions) {
                    if (compat != null && compat.getActionIntent() != null) {
                        androidx.core.app.RemoteInput[] compatInputs = compat.getRemoteInputs();
                        if (compatInputs != null && compatInputs.length > 0) {
                            Notification.Action.Builder builder = new Notification.Action.Builder(
                                compat.getIcon(),
                                compat.getTitle(),
                                compat.getActionIntent()
                            );
                            for (androidx.core.app.RemoteInput ri : compatInputs) {
                                if (ri != null && ri.getResultKey() != null) {
                                    RemoteInput.Builder rib = new RemoteInput.Builder(ri.getResultKey())
                                        .setLabel(ri.getLabel())
                                        .setChoices(ri.getChoices())
                                        .setAllowFreeFormInput(ri.getAllowFreeFormInput());
                                    builder.addRemoteInput(rib.build());
                                }
                            }
                            return builder.build();
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return null;
    }

    public static boolean hasInlineReplyAction(Notification notification) {
        return findReplyAction(notification) != null;
    }

    public static boolean shouldProcessNotification(Context context, StatusBarNotification sbn) {
        if (context == null || sbn == null) {
            return false;
        }
        String pkg = sbn.getPackageName();
        if (pkg == null || pkg.isEmpty() || pkg.equals(context.getPackageName())) {
            return false;
        }
        if (!isPackageEnabled(context, pkg)) {
            return false;
        }
        Notification notification = sbn.getNotification();
        if (notification == null) {
            return false;
        }
        if ((notification.flags & Notification.FLAG_ONGOING_EVENT) != 0) {
            return false;
        }
        if ((notification.flags & Notification.FLAG_GROUP_SUMMARY) != 0) {
            return false;
        }
        String category = notification.category;
        if (Notification.CATEGORY_CALL.equals(category)
            || Notification.CATEGORY_PROGRESS.equals(category)
            || Notification.CATEGORY_SERVICE.equals(category)) {
            return false;
        }
        return hasInlineReplyAction(notification);
    }

    public static String formatScopedSender(Context context, String packageName, String sender) {
        String cleanSender = sender == null ? "" : sender.trim();
        if (cleanSender.isEmpty()) {
            cleanSender = "Unknown";
        }
        if (packageName == null || packageName.isEmpty()) {
            return cleanSender;
        }
        String appName = getAppDisplayName(context, packageName);
        String prefix = "[" + appName + "] ";
        if (cleanSender.startsWith(prefix)) {
            return cleanSender;
        }
        return prefix + cleanSender;
    }

    public static boolean isSelfOrSystemSender(
        Context context,
        String packageName,
        CharSequence sender,
        CharSequence selfUserName
    ) {
        if (sender == null) {
            return true;
        }
        String clean = sender.toString().trim();
        if (clean.isEmpty()) {
            return true;
        }
        if (selfUserName != null) {
            String selfTrimmed = selfUserName.toString().trim();
            if (!selfTrimmed.isEmpty() && clean.equalsIgnoreCase(selfTrimmed)) {
                return true;
            }
        }
        if (clean.equalsIgnoreCase("You")
            || clean.equalsIgnoreCase("You:")
            || clean.equalsIgnoreCase("Me")) {
            return true;
        }
        String appDisplay = getAppDisplayName(context, packageName);
        if (clean.equalsIgnoreCase(appDisplay)) {
            return true;
        }
        String lower = clean.toLowerCase(Locale.ROOT);
        if (lower.equals("checking for new messages")
            || lower.equals("finished backup")
            || lower.equals("backup in progress")) {
            return true;
        }
        return false;
    }

    public static Activity unwrapActivity(Context context) {
        Context current = context;
        for (int i = 0; i < 16 && current != null; i++) {
            if (current instanceof Activity) {
                return (Activity) current;
            }
            if (current instanceof ContextWrapper) {
                current = ((ContextWrapper) current).getBaseContext();
            } else {
                break;
            }
        }
        return null;
    }

    public static void showManageAppsDialog(Context context, Function0<Unit> onDismissCallback) {
        showManageAppsDialog(context, onDismissCallback == null ? null : new Function0Runnable(onDismissCallback));
    }

    public static void showManageAppsDialog(Context context, Runnable onDismissCallback) {
        Activity activity = unwrapActivity(context);
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        List<String> packages = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (String pkg : PRESET_PACKAGES) {
            if (!seen.contains(pkg)) {
                packages.add(pkg);
                seen.add(pkg);
            }
        }
        List<String> custom = new ArrayList<>(getCustomPackages(activity));
        Collections.sort(custom, String.CASE_INSENSITIVE_ORDER);
        for (String pkg : custom) {
            if (!seen.contains(pkg) && !pkg.equals(activity.getPackageName())) {
                packages.add(pkg);
                seen.add(pkg);
            }
        }

        String[] pkgArray = packages.toArray(new String[0]);
        String[] labels = new String[pkgArray.length];
        boolean[] checked = new boolean[pkgArray.length];
        for (int i = 0; i < pkgArray.length; i++) {
            String pkg = pkgArray[i];
            labels[i] = getAppDisplayName(activity, pkg) + " (" + pkg + ")";
            checked[i] = isPackageEnabled(activity, pkg);
        }

        AlertDialog dialog = new AlertDialog.Builder(activity)
            .setTitle("Target Apps (All OFF by default)")
            .setMultiChoiceItems(labels, checked, new MultiChoiceListener(activity, pkgArray))
            .setPositiveButton("Done", new DoneClickListener(onDismissCallback))
            .setNegativeButton("Disable All", new DisableAllClickListener(activity, onDismissCallback))
            .setNeutralButton("Add App...", new OpenAddChooserListener(activity, onDismissCallback))
            .create();
        dialog.setOnDismissListener(new DismissCallbackListener(onDismissCallback));
        dialog.show();
    }

    static void showAddAppChooserDialog(Activity activity, Runnable onDismissCallback) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        String[] options = new String[] {
            "Pick Installed App...",
            "Enter Package ID..."
        };
        new AlertDialog.Builder(activity)
            .setTitle("Add Target App")
            .setItems(options, new AddMethodClickListener(activity, onDismissCallback))
            .setNegativeButton("Cancel", new DoneClickListener(onDismissCallback))
            .show();
    }

    static void showInstalledAppPickerDialog(Activity activity, Runnable onDismissCallback) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        PackageManager pm = activity.getPackageManager();
        Intent queryIntent = new Intent(Intent.ACTION_MAIN);
        queryIntent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> resolved = pm.queryIntentActivities(queryIntent, 0);
        Map<String, InstalledAppEntry> dedup = new LinkedHashMap<>();
        String ownPkg = activity.getPackageName();
        if (resolved != null) {
            for (ResolveInfo ri : resolved) {
                if (ri == null || ri.activityInfo == null) {
                    continue;
                }
                String pkg = ri.activityInfo.packageName;
                if (pkg == null || pkg.isEmpty() || pkg.equals(ownPkg) || dedup.containsKey(pkg)) {
                    continue;
                }
                CharSequence cs = ri.loadLabel(pm);
                String label = cs == null ? pkg : cs.toString().trim();
                if (label.isEmpty()) {
                    label = pkg;
                }
                dedup.put(pkg, new InstalledAppEntry(label, pkg));
            }
        }
        List<InstalledAppEntry> allEntries = new ArrayList<>(dedup.values());
        Collections.sort(allEntries);
        List<InstalledAppEntry> filteredEntries = new ArrayList<>(allEntries);

        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * activity.getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, 0);

        EditText searchInput = new EditText(activity);
        searchInput.setHint("Search installed apps or package ID...");
        searchInput.setSingleLine(true);
        container.addView(searchInput);

        ListView listView = new ListView(activity);
        ArrayAdapter<InstalledAppEntry> adapter = new ArrayAdapter<>(
            activity,
            android.R.layout.simple_list_item_1,
            filteredEntries
        );
        listView.setAdapter(adapter);
        container.addView(listView);

        AlertDialog pickerDialog = new AlertDialog.Builder(activity)
            .setTitle("Pick Installed App")
            .setView(container)
            .setNegativeButton("Back", new DoneClickListener(onDismissCallback))
            .create();

        searchInput.addTextChangedListener(new InstalledSearchWatcher(allEntries, filteredEntries, adapter));
        listView.setOnItemClickListener(new InstalledItemClickListener(activity, filteredEntries, pickerDialog, onDismissCallback));
        pickerDialog.show();
    }

    static void showManualPackageDialog(Activity activity, Runnable onDismissCallback) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        LinearLayout container = new LinearLayout(activity);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * activity.getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, 0);

        EditText input = new EditText(activity);
        input.setHint("e.g. com.whatsapp.w4b");
        input.setSingleLine(true);
        container.addView(input);

        new AlertDialog.Builder(activity)
            .setTitle("Enter Package ID")
            .setView(container)
            .setPositiveButton("Add", new ManualAddClickListener(activity, input, onDismissCallback))
            .setNegativeButton("Cancel", new DoneClickListener(onDismissCallback))
            .show();
    }

    static void notifyCallback(Runnable callback) {
        if (callback != null) {
            callback.run();
        }
    }

    static final class Function0Runnable implements Runnable {
        private final Function0<Unit> callback;

        Function0Runnable(Function0<Unit> callback) {
            this.callback = callback;
        }

        @Override
        public void run() {
            callback.invoke();
        }
    }

    public static final class RefreshTickCallback implements Runnable {
        private final MutableIntState tickState;

        public RefreshTickCallback(MutableIntState tickState) {
            this.tickState = tickState;
        }

        @Override
        public void run() {
            tickState.setIntValue(tickState.getIntValue() + 1);
        }
    }

    public static final class ManageClick implements Function0<Unit> {
        private final Context context;
        private final MutableIntState tickState;

        public ManageClick(Context context, MutableIntState tickState) {
            this.context = context;
            this.tickState = tickState;
        }

        @Override
        public Unit invoke() {
            AppToggleManager.showManageAppsDialog(context, new RefreshTickCallback(tickState));
            return Unit.INSTANCE;
        }
    }

    public static final class ResumeObserver implements LifecycleEventObserver {
        private final MutableIntState tickState;

        public ResumeObserver(MutableIntState tickState) {
            this.tickState = tickState;
        }

        @Override
        public void onStateChanged(LifecycleOwner source, Lifecycle.Event event) {
            if (event == Lifecycle.Event.ON_RESUME) {
                tickState.setIntValue(tickState.getIntValue() + 1);
            }
        }
    }

    public static final class LifecycleDispose implements DisposableEffectResult {
        private final LifecycleOwner owner;
        private final LifecycleEventObserver observer;

        public LifecycleDispose(LifecycleOwner owner, LifecycleEventObserver observer) {
            this.owner = owner;
            this.observer = observer;
        }

        @Override
        public void dispose() {
            owner.getLifecycle().removeObserver(observer);
        }
    }

    public static final class LifecycleEffect implements Function1<DisposableEffectScope, DisposableEffectResult> {
        private final LifecycleOwner owner;
        private final MutableIntState tickState;

        public LifecycleEffect(LifecycleOwner owner, MutableIntState tickState) {
            this.owner = owner;
            this.tickState = tickState;
        }

        @Override
        public DisposableEffectResult invoke(DisposableEffectScope scope) {
            LifecycleEventObserver observer = new ResumeObserver(tickState);
            owner.getLifecycle().addObserver(observer);
            return new LifecycleDispose(owner, observer);
        }
    }

    static final class MultiChoiceListener implements DialogInterface.OnMultiChoiceClickListener {
        private final Activity activity;
        private final String[] packages;

        MultiChoiceListener(Activity activity, String[] packages) {
            this.activity = activity;
            this.packages = packages;
        }

        @Override
        public void onClick(DialogInterface dialog, int which, boolean isChecked) {
            if (which >= 0 && which < packages.length) {
                AppToggleManager.setPackageEnabled(activity, packages[which], isChecked);
            }
        }
    }

    static final class DoneClickListener implements DialogInterface.OnClickListener {
        private final Runnable callback;

        DoneClickListener(Runnable callback) {
            this.callback = callback;
        }

        @Override
        public void onClick(DialogInterface dialog, int which) {
            AppToggleManager.notifyCallback(callback);
        }
    }

    static final class DisableAllClickListener implements DialogInterface.OnClickListener {
        private final Activity activity;
        private final Runnable callback;

        DisableAllClickListener(Activity activity, Runnable callback) {
            this.activity = activity;
            this.callback = callback;
        }

        @Override
        public void onClick(DialogInterface dialog, int which) {
            AppToggleManager.disableAllPackages(activity);
            AppToggleManager.notifyCallback(callback);
        }
    }

    static final class OpenAddChooserListener implements DialogInterface.OnClickListener {
        private final Activity activity;
        private final Runnable callback;

        OpenAddChooserListener(Activity activity, Runnable callback) {
            this.activity = activity;
            this.callback = callback;
        }

        @Override
        public void onClick(DialogInterface dialog, int which) {
            AppToggleManager.showAddAppChooserDialog(activity, callback);
        }
    }

    static final class DismissCallbackListener implements DialogInterface.OnDismissListener {
        private final Runnable callback;

        DismissCallbackListener(Runnable callback) {
            this.callback = callback;
        }

        @Override
        public void onDismiss(DialogInterface dialog) {
            AppToggleManager.notifyCallback(callback);
        }
    }

    static final class AddMethodClickListener implements DialogInterface.OnClickListener {
        private final Activity activity;
        private final Runnable callback;

        AddMethodClickListener(Activity activity, Runnable callback) {
            this.activity = activity;
            this.callback = callback;
        }

        @Override
        public void onClick(DialogInterface dialog, int which) {
            if (which == 0) {
                AppToggleManager.showInstalledAppPickerDialog(activity, callback);
            } else {
                AppToggleManager.showManualPackageDialog(activity, callback);
            }
        }
    }

    static final class ManualAddClickListener implements DialogInterface.OnClickListener {
        private final Activity activity;
        private final EditText input;
        private final Runnable callback;

        ManualAddClickListener(Activity activity, EditText input, Runnable callback) {
            this.activity = activity;
            this.input = input;
            this.callback = callback;
        }

        @Override
        public void onClick(DialogInterface dialog, int which) {
            String pkg = input.getText() == null ? "" : input.getText().toString().trim();
            if (!pkg.isEmpty()) {
                AppToggleManager.addCustomPackage(activity, pkg);
            }
            AppToggleManager.notifyCallback(callback);
            AppToggleManager.showManageAppsDialog(activity, callback);
        }
    }

    static final class InstalledAppEntry implements Comparable<InstalledAppEntry> {
        final String label;
        final String packageName;
        final String displayText;

        InstalledAppEntry(String label, String packageName) {
            this.label = label;
            this.packageName = packageName;
            this.displayText = label + "\n(" + packageName + ")";
        }

        @Override
        public int compareTo(InstalledAppEntry other) {
            int c = this.label.compareToIgnoreCase(other.label);
            return c != 0 ? c : this.packageName.compareToIgnoreCase(other.packageName);
        }

        @Override
        public String toString() {
            return displayText;
        }
    }

    static final class InstalledSearchWatcher implements TextWatcher {
        private final List<InstalledAppEntry> allEntries;
        private final List<InstalledAppEntry> filteredEntries;
        private final ArrayAdapter<InstalledAppEntry> adapter;

        InstalledSearchWatcher(
            List<InstalledAppEntry> allEntries,
            List<InstalledAppEntry> filteredEntries,
            ArrayAdapter<InstalledAppEntry> adapter
        ) {
            this.allEntries = allEntries;
            this.filteredEntries = filteredEntries;
            this.adapter = adapter;
        }

        @Override
        public void beforeTextChanged(CharSequence s, int start, int count, int after) {
        }

        @Override
        public void onTextChanged(CharSequence s, int start, int before, int count) {
            String q = s == null ? "" : s.toString().trim().toLowerCase(Locale.ROOT);
            filteredEntries.clear();
            for (InstalledAppEntry entry : allEntries) {
                if (q.isEmpty()
                    || entry.label.toLowerCase(Locale.ROOT).contains(q)
                    || entry.packageName.toLowerCase(Locale.ROOT).contains(q)) {
                    filteredEntries.add(entry);
                }
            }
            adapter.notifyDataSetChanged();
        }

        @Override
        public void afterTextChanged(Editable s) {
        }
    }

    static final class InstalledItemClickListener implements AdapterView.OnItemClickListener {
        private final Activity activity;
        private final List<InstalledAppEntry> filteredEntries;
        private final AlertDialog dialog;
        private final Runnable callback;

        InstalledItemClickListener(
            Activity activity,
            List<InstalledAppEntry> filteredEntries,
            AlertDialog dialog,
            Runnable callback
        ) {
            this.activity = activity;
            this.filteredEntries = filteredEntries;
            this.dialog = dialog;
            this.callback = callback;
        }

        @Override
        public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
            if (position >= 0 && position < filteredEntries.size()) {
                InstalledAppEntry entry = filteredEntries.get(position);
                AppToggleManager.addCustomPackage(activity, entry.packageName);
            }
            dialog.dismiss();
            AppToggleManager.notifyCallback(callback);
            AppToggleManager.showManageAppsDialog(activity, callback);
        }
    }
}
