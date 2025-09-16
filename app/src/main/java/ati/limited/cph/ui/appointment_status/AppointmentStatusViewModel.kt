package ati.limited.cph.ui.appointment_status

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ati.limited.cph.model.*
import ati.limited.cph.network.ApiResponse
import ati.limited.cph.repo.remote.RemoteResponseRepo

class AppointmentStatusViewModel : ViewModel() {

    /*fun getUpcomingAppointmentList(appointment: Appointment): MutableLiveData<Appointment?> =
        RemoteResponseRepo().getUpComingAppointments(appointment)*/

    fun getUpcomingAppointmentList(param : AppointmentParam): MutableLiveData<AppointmentUpComingResponse?> = RemoteResponseRepo().getUpComingAppointments(param)

    fun getAppointmentHistoryList(param : AppointmentParam): MutableLiveData<AppointmentHistoryResponse?> = RemoteResponseRepo().getAppointmentHistory(param)

}