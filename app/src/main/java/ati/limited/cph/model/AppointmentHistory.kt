package ati.limited.cph.model

import com.google.gson.annotations.SerializedName

data class AppointmentHistory(
    @SerializedName("consult_no"    ) var consultNo        : String? = null,
    @SerializedName("consult_by"    ) var doctorName       : String? = null,
    @SerializedName("patient_name"  ) var patientName      : String? = null,
    @SerializedName("service_name"  ) var serviceName      : String? = null,
    @SerializedName("speciality"    ) var speciality       : String? = null,
    @SerializedName("consult_dt"    ) var consultationDate : String? = null,
    @SerializedName("consult_time"  ) var consultationTime : String? = null,
    @SerializedName("sl_no"         ) var serialNo         : Int?    = null,
    @SerializedName("doc_signature" ) var docSignature     : String? = null
)
