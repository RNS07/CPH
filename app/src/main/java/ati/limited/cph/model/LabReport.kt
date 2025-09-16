package ati.limited.cph.model

import com.google.gson.annotations.SerializedName

data class LabReport(
    @SerializedName("abc"        ) var labDepartment   : String?               = null,
    @SerializedName("abc"        ) var voucherNo       : String?               = null,
    @SerializedName("abc"        ) var patientRegNo    : String?               = null,
    @SerializedName("abc"        ) var patientName     : String?               = null,
    @SerializedName("abc"        ) var patientAge      : String?               = null,
    @SerializedName("abc"        ) var patientGender   : String?               = null,
    @SerializedName("abc"        ) var labSpecimen     : String?               = null,
    @SerializedName("abc"        ) var voucherDate     : String?               = null,
    @SerializedName("abc"        ) var finalizedDate   : String?               = null,
    @SerializedName("abc"        ) var investigation   : String?               = null,
    @SerializedName("abc"        ) var labProfile      : String?               = null,
    @SerializedName("abc"        ) var testText        : String?               = null,
    @SerializedName("results"    ) var result          : ArrayList<TestResult> = arrayListOf()
)