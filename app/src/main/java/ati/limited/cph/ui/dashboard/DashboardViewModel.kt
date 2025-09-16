package ati.limited.cph.ui.dashboard

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ati.limited.cph.model.AppointmentParam
import ati.limited.cph.model.AppointmentUpComingResponse
import ati.limited.cph.repo.remote.RemoteResponseRepo

class DashboardViewModel : ViewModel() {

    fun getUpcomingAppointmentList(param : AppointmentParam): MutableLiveData<AppointmentUpComingResponse?> = RemoteResponseRepo().getUpComingAppointments(param)

}