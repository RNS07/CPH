package ati.limited.cph.model

data class AppointmentHistoryResponse(
    var P_RETRNMSG1 : MutableList<AppointmentHistory>? = null,
    var P_RETRNMSGN : String? = null,
    var P_RETRNMSG0 : String? = null
)
