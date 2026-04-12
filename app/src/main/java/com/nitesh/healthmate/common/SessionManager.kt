package com.nitesh.healthmate.common

import android.content.Context
import android.content.SharedPreferences

/**
 * Lightweight session manager backed by [SharedPreferences].
 *
 * Provides a simple API to persist and query the current user session:
 * - [saveSession]  — called after successful login
 * - [isLoggedIn]   — check whether the user has an active session
 * - [getUserId]    — retrieve the stored userId
 * - [getUserType]  — retrieve the stored user type (e.g. "hospital", "patient")
 * - [clearSession] — wipe all session data (used during logout)
 *
 * Usage:
 * ```
 * val session = SessionManager.getInstance(context)
 * session.saveSession("user123", "patient")
 * ```
 *
 * The singleton is thread-safe via the `@Synchronized` companion factory.
 */
class SessionManager private constructor(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    // -------------------------------------------------------------------------
    // Public API
    // -------------------------------------------------------------------------

    /**
     * Persists a login session.
     *
     * @param userId  The authenticated user's identifier.
     * @param userType The user role returned by Firestore (e.g. "hospital", "patient").
     */
    fun saveSession(userId: String, userType: String) {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putString(KEY_USER_ID, userId)
            .putString(KEY_USER_TYPE, userType)
            .apply()
    }

    /**
     * @return `true` if the user has an active login session.
     */
    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    /**
     * @return The stored userId, or `null` if no session exists.
     */
    fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)

    /**
     * @return The stored user type, or `null` if no session exists.
     */
    fun getUserType(): String? = prefs.getString(KEY_USER_TYPE, null)

    /**
     * Clears all session data. Call this during logout.
     */
    fun clearSession(context: Context) {
        prefs.edit().clear().apply()
        DataStore.clearPatient(context)
        DataStore.clearHospitalFcmList(context)
    }

    // -------------------------------------------------------------------------
    // Singleton
    // -------------------------------------------------------------------------

    companion object {
        private const val PREF_NAME = "healthmate_session"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_TYPE = "user_type"

        @Volatile
        private var instance: SessionManager? = null

        /**
         * Returns the singleton [SessionManager] instance, creating it if needed.
         *
         * @param context Any context — `applicationContext` is used internally to avoid leaks.
         */
        fun getInstance(context: Context): SessionManager {
            return instance ?: synchronized(this) {
                instance ?: SessionManager(context).also { instance = it }
            }
        }
    }
}

