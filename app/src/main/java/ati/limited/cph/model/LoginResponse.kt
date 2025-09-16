package ati.limited.cph.model

import com.google.gson.annotations.SerializedName

data class LoginResponse(
/*    var success : Boolean = false,
    var user_details : UserDetails? = null,
    //var address : Address? = null,
    //var relative : Relative? = null*/

    @SerializedName("P_RTRNINFO" ) var prtrninfo : ArrayList<UserDetails> = arrayListOf(),
    @SerializedName("P_RTRNCODE" ) var prtrncode : String?              = null,
    @SerializedName("P_RTRNTEXT" ) var prtrntext : String?              = null
)
