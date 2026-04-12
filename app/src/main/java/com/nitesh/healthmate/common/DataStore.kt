package com.nitesh.healthmate.common

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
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

    // -------------------------------------------------------------------------
    // Hospital FCM list utilities
    // -------------------------------------------------------------------------

    /**
     * Serialises [fcmIds] to a JSON array string and persists it in
     * SharedPreferences.
     *
     * @param context Any valid Android context.
     * @param fcmIds  List of hospital FCM device tokens.
     */
    fun saveHospitalFcmList(context: Context, fcmIds: List<String>) {
        val json = Gson().toJson(fcmIds)
        val sharedPreferences: SharedPreferences =
            context.getSharedPreferences(AppConstants.SHARE_PREF_FILE, Context.MODE_PRIVATE)
        sharedPreferences.edit()
            .putString(AppConstants.HOSPITAL_FCM_LIST, json)
            .apply()
    }

    /**
     * Retrieves the previously saved list of hospital FCM tokens.
     *
     * @param context Any valid Android context.
     * @return The stored list, or an empty list if nothing was saved or
     *         parsing fails.
     */
    fun getHospitalFcmList(context: Context): List<String> {
        val sharedPreferences: SharedPreferences =
            context.getSharedPreferences(AppConstants.SHARE_PREF_FILE, Context.MODE_PRIVATE)
        val json = sharedPreferences.getString(AppConstants.HOSPITAL_FCM_LIST, null)
            ?: return emptyList()
        return try {
            val type = object : TypeToken<List<String>>() {}.type
            Gson().fromJson(json, type) ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }
    }

    /**
     * Removes the stored hospital FCM list. Call during logout to avoid
     * stale data remaining on the device.
     *
     * @param context Any valid Android context.
     */
    fun clearHospitalFcmList(context: Context) {
        val sharedPreferences: SharedPreferences =
            context.getSharedPreferences(AppConstants.SHARE_PREF_FILE, Context.MODE_PRIVATE)
        sharedPreferences.edit().remove(AppConstants.HOSPITAL_FCM_LIST).apply()
    }
}