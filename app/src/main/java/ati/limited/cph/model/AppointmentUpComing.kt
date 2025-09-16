package ati.limited.cph.model

import com.google.gson.annotations.SerializedName

data class AppointmentUpComing(
    /*
    @SerializedName("consult_no"        ) var consultNo        : String? = null,
    @SerializedName("consult_by"        ) var consultBy        : String? = null,
    @SerializedName("service_name"      ) var serviceName      : String? = null,
    @SerializedName("speciality"        ) var speciality       : String? = null,
    @SerializedName("consult_dt"        ) var consultationDate : String? = null,
    @SerializedName("consult_time"      ) var consultationTime : String? = null,
    @SerializedName("sl_no"             ) var slNo             : String? = null,
    @SerializedName("consult_type_no"   ) var consultTypeNo    : String? = null,
    @SerializedName("specialization_no" ) var specializationNo : String? = null,
    */

    @SerializedName("consult_no"        ) var consultNo        : String? = null,
    @SerializedName("patient_name"      ) var patientName      : String? = null,
    @SerializedName("service_name"      ) var serviceName      : String? = null,
    @SerializedName("speciality"        ) var speciality       : String? = null,
    @SerializedName("consult_dt"        ) var consultationDate : String? = null,
    @SerializedName("consult_time"      ) var consultationTime : String? = null,
    @SerializedName("sl_no"             ) var serialNo         : String? = null,
    @SerializedName("consult_type_no"   ) var consultTypeNo    : String? = null,
    @SerializedName("specialization_no" ) var specializationNo : String? = null
)
