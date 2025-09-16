package ati.limited.cph.model

import com.google.gson.annotations.SerializedName

data class Dependents (
    @SerializedName("relationname"        ) var dpntNameBn          : String? = null,
    @SerializedName("name_english"        ) var dpntName            : String? = null,
    @SerializedName("relationdateofbirth" ) var dpntDob             : String? = null,
    @SerializedName("pid"                 ) var pid                 : Int?    = null,
    @SerializedName("age"                 ) var dpntAge             : String? = null,
    @SerializedName("blood_group"         ) var bloodGroup          : String? = null,
    @SerializedName("maritalstatus"       ) var maritalStatus       : String? = null,
    @SerializedName("relation_type"       ) var relationType        : String? = null,
    @SerializedName("physical_condition"  ) var phyCondition        : String? = null,
    @SerializedName("father_name"         ) var fatherName          : String? = null,
    @SerializedName("mother_name"         ) var motherName          : String? = null,
    @SerializedName("gender"              ) var gender              : String? = null,
    @SerializedName("picture"             ) var photo               : String? = null,
    @SerializedName("mobile"              ) var dpntPhone           : String? = null,
    @SerializedName("email"               ) var email               : String? = null,
    @SerializedName("reg_no"              ) var regNo               : String? = null
)







