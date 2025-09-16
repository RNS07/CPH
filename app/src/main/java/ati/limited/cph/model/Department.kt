package ati.limited.cph.model

import com.google.gson.annotations.SerializedName

data class Department (
    @SerializedName("specialization_no"   ) var departmentID   : String? = null,
    @SerializedName("specialization_name" ) var departmentName : String? = null
) {
    override fun toString(): String {
        return "$departmentName"
    }
}