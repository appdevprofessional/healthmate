package com.nitesh.healthmate.app

import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner

/**
 * Singleton that tracks whether the app is currently in the foreground
 * **and** holds a weak reference to the current foreground [Activity].
 *
 * Process-level foreground/background detection comes from [ProcessLifecycleOwner]
 * (registered in [HealthMateApplication]).
 *
 * The current Activity reference is maintained via [Application.ActivityLifecycleCallbacks]
 * (also registered in [HealthMateApplication]) and is used by
 * [MyFirebaseMessagingService] to show an in-app dialog using a real Activity
 * context — avoiding the need for `SYSTEM_ALERT_WINDOW` permission.
 */
object AppLifecycleObserver : DefaultLifecycleObserver,
    Application.ActivityLifecycleCallbacks {

    /** `true` while at least one Activity is in the started state. */
    @Volatile
    var isAppInForeground: Boolean = false
        private set

    /**
     * The Activity that is currently in the resumed (foreground) state.
     * `null` when no Activity is resumed or the app is in the background.
     */
    @Volatile
    var currentActivity: Activity? = null
        private set

    // ---- ProcessLifecycleOwner callbacks (app-level foreground/background) ---

    override fun onStart(owner: LifecycleOwner) {
        isAppInForeground = true
    }

    override fun onStop(owner: LifecycleOwner) {
        isAppInForeground = false
        currentActivity = null
    }

    // ---- ActivityLifecycleCallbacks (per-Activity tracking) -----------------

    override fun onActivityResumed(activity: Activity) {
        currentActivity = activity
    }

    override fun onActivityPaused(activity: Activity) {
        if (currentActivity === activity) {
            currentActivity = null
        }
    }

    // Unused but required by the interface
    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
    override fun onActivityStarted(activity: Activity) {}
    override fun onActivityStopped(activity: Activity) {}
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
    override fun onActivityDestroyed(activity: Activity) {
        if (currentActivity === activity) {
            currentActivity = null
        }
    }
}


