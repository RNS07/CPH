package ati.limited.cph.model

import com.google.gson.annotations.SerializedName

data class UserDetails(

    @SerializedName("employeecode"          ) var employeeCode          : String?               = null,
    @SerializedName("employeenameinenglish" ) var employeeNameEn        : String?               = null,
    @SerializedName("dob"                   ) var dob                   : String?               = null,
    @SerializedName("doj"                   ) var doj                   : String?               = null,
    @SerializedName("idbloodgroup"          ) var bGroup                : String?               = null,
    @SerializedName("age"                   ) var age                   : String?               = null,
    @SerializedName("nationalid"            ) var nationalid            : String?               = null,
    @SerializedName("fathername"            ) var fathername            : String?               = null,
    @SerializedName("mothername"            ) var mothername            : String?               = null,
    @SerializedName("rank_name"             ) var rankName              : String?               = null,
    @SerializedName("current_unit_name"     ) var currentUnitName       : String?               = null,
    @SerializedName("reg_no"                ) var regNo                 : String?               = null,
    @SerializedName("picture"               ) var photo                 : String?               = null,
    @SerializedName("gender"                ) var gender                : String?               = null,
    @SerializedName("mobilephone"           ) var phone                 : String?               = null,
    @SerializedName("empaddress"            ) var empaddress            : ArrayList<Address> = arrayListOf(),
    @SerializedName("dependents"            ) var dependents            : ArrayList<Dependents> = arrayListOf()
)
//
//


