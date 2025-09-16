package ati.limited.cph.model

import com.google.gson.annotations.SerializedName

data class DummyAppointment(
    //Send
    var appointDate: String?           = null,
    var appointDep: String?            = null,
    var visitingType: String?          = null,
    var patientType: Int?              = null,//0 --> Self Appointment && 1 --> Dependent Appointment
    var patientId: Int?                = null,
    var patientName: String?           = null,
    var patientGender: String?         = null,
    var patientBloodGroup: String?     = null,
    var patientAge: String?            = null,
    var patientPhone: String?          = null,
    //Receive/Return
    var appointUID: String?            = null,//
    var appointTime: String?           = null,//
    var appointStatus: Int?            = null,//0 --> Pending Appointment, 1 --> Appointment Complete
    var appointFollowUpOf : String?    = null,
    var appointHasFollowUp : Int?      = null,
    var appointFollowUpDate : String?  = null,
    @SerializedName("rtrncode"         ) var returnCode    : String?   = null,
    @SerializedName("rtrntext"         ) var returnText    : String?   = null,
    //var appointFollowup: Int?        = null,// appointFollowup == 0 (No Followup), 1 (YESSS)
    //var nxtAppointDate: String?        = null

)