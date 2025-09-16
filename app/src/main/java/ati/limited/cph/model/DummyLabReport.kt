package ati.limited.cph.model

import com.google.gson.annotations.SerializedName

data class DummyLabReport(
    var testName: String,
    var remarks: String,
    var referredID: String,
    var testDate: String,
    var patientType: Int? = null,//0 --> Self Appointment && 1 --> Dependent Appointment
    var patientId: String,
    var patientName: String,
    var viewStatus : Int,
    var pdfLink: String
)



