package ati.limited.cph.model

data class DepartmentResponse(
    var items : MutableList<Department>? = null,
    var statusCode : Int = 0
)
