package com.dil.sr.utils

import android.app.Activity
import android.app.DatePickerDialog
import android.text.TextUtils
import android.util.Log
import android.widget.DatePicker
import java.text.SimpleDateFormat
import java.util.*
import java.util.concurrent.TimeUnit

object DateTimeUtils {

    @JvmStatic
    fun changeDateFormatAsStr(strDate :String?, currFormat : String, desireFormat : String ) : String {
        var strFormatDt = "";
        try {
            if(TextUtils.isEmpty(strDate)) return strFormatDt
            val parseDt = SimpleDateFormat(currFormat, Locale.US).parse(strDate)
            if(parseDt != null){
                strFormatDt = SimpleDateFormat(desireFormat, Locale.US).format(parseDt)
            }
        }catch ( e : Exception){
            Log.e("TAG", "changeDateFormatAsStr: ", e)
        }
        return strFormatDt
    }

    fun differenceTwoDate(){
        val sdf = SimpleDateFormat("MM/dd/yyyy", Locale.ENGLISH)
        val firstDate = sdf.parse("01/26/2021")
        val secondDate = sdf.parse("01/26/2022")
        if(firstDate != null && secondDate != null ){
            val diffInMillies = Math.abs(secondDate.time - firstDate.time)
            val diff: Long = TimeUnit.DAYS.convert(diffInMillies, TimeUnit.MILLISECONDS)
            1*1000*60*60*24
        }

    }

    @JvmStatic
    fun datePicker(activity: Activity?, res : RestrictionType, prvNegative : Int, next : Int, listener: DateTimeListener) {
        val c = Calendar.getInstance()
        val mYear = c[Calendar.YEAR]
        val mMonth = c[Calendar.MONTH]
        val mDay = c[Calendar.DAY_OF_MONTH]
        if(RestrictionType.DAY == res && prvNegative != -1){
            c.add(Calendar.DAY_OF_MONTH, prvNegative)
        }
        val datePickerDialog = DatePickerDialog(
            activity!!,
            { _: DatePicker?, year: Int, monthOfYear: Int, dayOfMonth: Int ->
                var dayConverted = "" + dayOfMonth
                if (dayOfMonth < 10) {
                    dayConverted = "0$dayConverted"
                }
                val monthInt = monthOfYear + 1
                var monthConverted = "" + monthInt
                if (monthInt < 10) {
                    monthConverted = "0$monthConverted"
                }
                val date = String.format(Locale.US,"%s-%s-%s", dayConverted, monthConverted, year)
                Log.d("TAG", "datePicker: $date")
                listener.onDateTimeSet(null, date)
            }, mYear, mMonth, mDay
        )
        if(RestrictionType.DAY == res){
            if(next == 0){
                datePickerDialog.datePicker.maxDate = System.currentTimeMillis()
            }

            if(prvNegative != -1){
                datePickerDialog.datePicker.minDate = c.timeInMillis
            }
        }

        datePickerDialog.show()
    }

    enum class RestrictionType(i: Int) {
        MONTH(1), DAY(2), NONE(3)
    }

    interface DateTimeListener {
        fun onDateTimeSet(time: String?, date: String?)
    }

}