package ati.limited.cph.ui.appointment

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ati.limited.cph.model.Appointment
import ati.limited.cph.model.Department
import ati.limited.cph.model.DepartmentResponse
import ati.limited.cph.network.ApiResponse
import ati.limited.cph.repo.remote.RemoteResponseRepo

class AppointmentViewModel : ViewModel() {

    fun getDepartmentList(): MutableLiveData<DepartmentResponse?> = RemoteResponseRepo().getDepartmentList()

    fun createAppointmentRequest(appointment: Appointment) : MutableLiveData<Appointment?> {
        return RemoteResponseRepo().createAppointment(appointment)
    }
}