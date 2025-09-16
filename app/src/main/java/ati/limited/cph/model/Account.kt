package ati.limited.cph.model

data class Account(
    var bpNo: String? = null,
    var userName: String? = null,
    var designation: String? = null,
    var NIDNo: String? = null,//BP ID
    var NIDText: String? = null,// BP Text
    var accID: String? = null,
    var relatives: List<Dependents>? = null
)