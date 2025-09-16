package ati.limited.cph.model

import com.google.gson.annotations.SerializedName

data class Address(
    @SerializedName("idaddresstype"   ) var idAddressType  : Int?    = null,
    @SerializedName("district_name"   ) var districtName   : String? = null,
    @SerializedName("thana_name"      ) var thanaName      : String? = null,
    @SerializedName("postoffice_name" ) var postOffice     : String? = null,
    @SerializedName("address_details" ) var addressDetails : String? = null
)