package ati.limited.cph.model

import com.google.gson.annotations.SerializedName

data class UserRegister(
    @SerializedName("P_EMP_CODE"        ) var empCode               : String?           = null,
    @SerializedName("P_PASSWORD"        ) var password              : String?           = null,
    @SerializedName("P_EMP_NAME"        ) var empName               : String?           = null,
    @SerializedName("P_MOBILENO"        ) var empMobile             : String?           = null,
    @SerializedName("P_MAILADRS"        ) var empMail               : String?           = null,
    @SerializedName("P_BLOODGRP"        ) var bGroup                : String?           = null,
    @SerializedName("P_BIRTHDAT"        ) var bDay                  : String?           = null,
    @SerializedName("P_RTRNCODE"        ) var returnCode            : String?           = null,
    @SerializedName("P_RTRNTEXT"        ) var returnText            : String?           = null
)
