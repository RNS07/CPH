package ati.limited.cph.utils

import android.content.Context
import android.text.TextUtils
import android.view.View
import android.view.inputmethod.InputMethodManager
import java.util.regex.Pattern

class ExtraUtils {

    companion object{

        fun View.hideKeyboard() {
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(windowToken, 0)
        }

        fun isMobIsBDNo(mob : String?) : Boolean{
            if(TextUtils.isEmpty(mob)){
                return false
            }
            val pattern = Pattern.compile("(^(\\+88|0088|88)?(01)[3456789](\\d){8})\$")
            return pattern.matcher(mob!!).matches()
        }

        fun isValidMail(mail : String?) : Boolean{
            if(TextUtils.isEmpty(mail)){
                return false
            }
            val regex = "^(([\\w-]+\\.)+[\\w-]+|([a-zA-Z]{1}|[\\w-]{2,}))@((([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\.([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\.([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])\\.([0-1]?[0-9]{1,2}|25[0-5]|2[0-4][0-9])){1}|([a-zA-Z]+[\\w-]+\\.)+[a-zA-Z]{2,4})$"

            val pattern = Pattern.compile(regex)
            return pattern.matcher(mail!!).matches()
        }





    }
}

