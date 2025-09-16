package ati.limited.cph.model

import com.google.gson.annotations.SerializedName

data class AppointmentParam(
    @SerializedName("P_PATIENTNO" ) var PPATIENTNO : String? = null
)
