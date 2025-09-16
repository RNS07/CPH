package ati.limited.cph.model

import com.google.gson.annotations.SerializedName

data class Password(
    @SerializedName("P_LOGIN_ID" ) var employeeID  : String? = null,
    @SerializedName("P_OLDPSWRD" ) var oldPassword : String? = null,
    @SerializedName("P_NEWPSWRD" ) var newPassword : String? = null,
    @SerializedName("P_RTRNCODE" ) var returnCode  : String? = null,
    @SerializedName("P_RTRNTEXT" ) var returnText  : String? = null
)