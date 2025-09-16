package ati.limited.cph.model

import com.google.gson.annotations.SerializedName

data class Appointment(
    @SerializedName("P_PATIENTID"   ) var patientId             : String?   = null,
    @SerializedName("P_APPONT_DT"   ) var appointDate           : String?   = null,
    @SerializedName("P_APPONT_TP"   ) var visitingType          : String?   = null,
    @SerializedName("P_SSTR_TIME"   ) var appointStartTime      : String?   = null,
    @SerializedName("P_SEND_TIME"   ) var appointEndTime        : String?   = null,
    @SerializedName("P_DOCTOR_NO"   ) var appointDocNo          : String?   = null,
    @SerializedName("P_ENTERD_BY"   ) var enteredBy             : String?   = null,
    @SerializedName("P_COMPANYNO"   ) var companyNo             : String?   = null,

    //Should Be Added - Start:
    /*
    @SerializedName("P_ABCDEFGHI"   ) var appointDep            : String?   = null,
    @SerializedName("P_ABCDEFGHI"   ) var patientType           : String?   = null,
    @SerializedName("P_ABCDEFGHI"   ) var patientName           : String?   = null,
    @SerializedName("P_ABCDEFGHI"   ) var patientGender         : String?   = null,
    @SerializedName("P_ABCDEFGHI"   ) var patientBloodGroup     : String?   = null,
    @SerializedName("P_ABCDEFGHI"   ) var patientAge            : String?   = null,
    @SerializedName("P_ABCDEFGHI"   ) var patientPhone          : String?   = null,
    @SerializedName("P_ABCDEFGHI"   ) var appointUID            : String?   = null,
    @SerializedName("P_ABCDEFGHI"   ) var appointStatus         : String?   = null,
    @SerializedName("P_ABCDEFGHI"   ) var appointFollowUpOf     : String?   = null,
    @SerializedName("P_ABCDEFGHI"   ) var appointHasFollowUp    : String?   = null,
    @SerializedName("P_ABCDEFGHI"   ) var appointFollowUpDate   : String?   = null,*/
    //Should Be Added - End.

    @SerializedName("P_RETRNMSGN"   ) var returnCode            : String?   = null,
    @SerializedName("P_RETRNMSG0"   ) var returnText            : String?   = null

)