package ati.limited.cph.utils

import android.content.Context
import android.content.SharedPreferences

class PrefUtils private constructor(){

    companion object{

        const val PREF_LANGUAGE = "Language"
        const val BN = "bn"
        const val EN = "en"

        const val PREF_REMEMBER_ME = "RememberMe"
        const val REMEMBER_ME_YES = "YES"
        const val REMEMBER_ME_NO = "NO"

        const val PREF_USER_PASS = "pass"
        const val PREF_USER_BP_NO = "bpNo"
        const val PREF_USER_NAME = "Name"
        const val PREF_USER_DOB = "dob"
        const val PREF_USER_DOJ = "doj"
        const val PREF_USER_B_GROUP = "bg"
        const val PREF_USER_AGE = "age"
        const val PREF_USER_NID = "nid"

        const val PREF_USER_GENDER = "gender"
        const val PREF_USER_MOBILE = "mobile"
        const val PREF_USER_RANK = "rank"
        const val PREF_USER_UNIT = "unit"
        const val PREF_USER_FATHER = "fName"
        const val PREF_USER_MOTHER = "mName"
        const val PREF_USER_REG_NO = "status"
        const val PREF_USER_PHOTO = "photo"

        /*Address*/
        /*const val PREF_USER_PRES_ADD = "prea"
        const val PREF_USER_PRES_VIL = "prev"
        const val PREF_USER_PRES_UNI = "preu"
        const val PREF_USER_PRES_THA = "pret"
        const val PREF_USER_PRES_DIS = "pred"
        const val PREF_USER_PERM_ADD = "pera"
        const val PREF_USER_PERM_VIL = "perv"
        const val PREF_USER_PERM_UNI = "peru"
        const val PREF_USER_PERM_THA = "pert"
        const val PREF_USER_PERM_DIS = "perd"*/

        const val PREF_USER_ID = "UserID"

        const val PREF_USER_ROLE = "Role"
        const val PREF_PARENT_BP = "0"

        const val PREF_ACC_ACCESS = "0" // 1 = Parent Account User, 2 = Dependent(No Access), 3 = Dependent, But Access to All
        const val PREF_SWITCH_STATUS = "TF" // Switched = 1 & !Switched = 0

        const val PREF_ACCOUNT_TYPE = "AccType"
        const val PREF_LOGGED_IN_ACC = "MainAcc"

        const val PREF_SELECTED_DEP = "Department"

        const val PREF_ADDRESS_INFO= "Address"
        const val PREF_DEPENDENT_INFO= "Dependents"

        private lateinit var sharedpreferences: SharedPreferences
        private const val PREFERENCE_NAME = "CPHPref"
        private lateinit var instance : PrefUtils

        fun init(context: Context) : PrefUtils{
            sharedpreferences = context.getSharedPreferences(PREFERENCE_NAME, Context.MODE_PRIVATE)
            if(!this::instance.isInitialized){
                instance = PrefUtils()
            }
            return instance
        }
    }

    fun saveStringData(key: String?, value: String?) {
        val editor = sharedpreferences.edit()
        editor.putString(key, value)
        editor.apply()
    }

    fun getStringData( key: String?): String? {
        return if (sharedpreferences.contains(key)) {
            sharedpreferences.getString(key, "")
        } else ""
    }

    /*fun saveIntData( key: String?, value: Int) {
        val editor = sharedpreferences.edit()
        editor.putInt(key, value)
        editor.apply()
    }

    fun getIntData(key: String?): Int {
        return if (sharedpreferences.contains(key)) {
            sharedpreferences.getInt(key, 0)
        } else 0
    }*/

    fun saveIntData( key: String?, value: Int) {
        val editor = sharedpreferences.edit()
        editor.putInt(key, value)
        editor.apply()
    }

    fun getIntData(key: String?): Int {
        return if (sharedpreferences.contains(key)) {
            sharedpreferences.getInt(key, 0)
        } else 0
    }

    fun saveBoolData( key: String?, value: Boolean) {
        val editor = sharedpreferences.edit()
        editor.putBoolean(key, value)
        editor.apply()
    }

    fun getBoolData(key: String?): Boolean {
        return if (sharedpreferences.contains(key)) {
            sharedpreferences.getBoolean(key, false)
        } else false
    }


}