package com.nitesh.healthmate.common

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.nitesh.healthmate.sosalert.model.Patient

object DataStore {

    fun setStringData(context: Context, key: String, value: String){
        val sharedPreferences: SharedPreferences = context.getSharedPreferences(AppConstants.SHARE_PREF_FILE, Context.MODE_PRIVATE)
        val editor:SharedPreferences.Editor =  sharedPreferences.edit()
        editor.putString(key,value)
        editor.apply()
        editor.commit()
    }


    fun getStringData(context: Context, key: String): String{
        val sharedPreferences: SharedPreferences = context.getSharedPreferences(AppConstants.SHARE_PREF_FILE, Context.MODE_PRIVATE)
        return sharedPreferences.getString(key, AppConstants.EMPTY_VALUE)?: AppConstants.EMPTY_VALUE
    }

    fun setBooleanData(context: Context, key: String, value: Boolean){
        val sharedPreferences: SharedPreferences = context.getSharedPreferences(AppConstants.SHARE_PREF_FILE, Context.MODE_PRIVATE)
        val editor:SharedPreferences.Editor =  sharedPreferences.edit()
        editor.putBoolean(key,value)
        editor.apply()
        editor.commit()
    }

    fun getBooleanData(context: Context, key: String): Boolean{
        val sharedPreferences: SharedPreferences = context.getSharedPreferences(AppConstants.SHARE_PREF_FILE, Context.MODE_PRIVATE)
        return sharedPreferences.getBoolean(key, false)
    }




    // -------------------------------------------------------------------------
    // Patient utilities
    // -------------------------------------------------------------------------

    /**
     * Serialises [patient] to JSON and persists it in SharedPreferences.
     *
     * @param context Any valid Android context.
     * @param patient The [Patient] object to store.
     */
    fun savePatient(context: Context, patient: Patient) {
        val json = Gson().toJson(patient)
        val sharedPreferences: SharedPreferences =
            context.getSharedPreferences(AppConstants.SHARE_PREF_FILE, Context.MODE_PRIVATE)
        sharedPreferences.edit().putString(AppConstants.PATIENT_DATA, json).apply()
    }

    /**
     * Retrieves and deserialises the previously saved [Patient], or `null` if
     * no patient data has been stored yet.
     *
     * @param context Any valid Android context.
     * @return The stored [Patient], or `null`.
     */
    fun getPatient(context: Context): Patient? {
        val sharedPreferences: SharedPreferences =
            context.getSharedPreferences(AppConstants.SHARE_PREF_FILE, Context.MODE_PRIVATE)
        val json = sharedPreferences.getString(AppConstants.PATIENT_DATA, null)
            ?: return null
        return Gson().fromJson(json, Patient::class.java)
    }

    /**
     * Removes the stored patient data. Call this during logout to ensure no
     * stale patient information is left on the device.
     *
     * @param context Any valid Android context.
     */
    fun clearPatient(context: Context) {
        val sharedPreferences: SharedPreferences =
            context.getSharedPreferences(AppConstants.SHARE_PREF_FILE, Context.MODE_PRIVATE)
        sharedPreferences.edit().remove(AppConstants.PATIENT_DATA).apply()
    }
}