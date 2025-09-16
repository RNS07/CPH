package ati.limited.cph.ui.lab_report

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ati.limited.cph.model.AppointmentHistoryResponse
import ati.limited.cph.model.AppointmentParam
import ati.limited.cph.repo.remote.RemoteResponseRepo

class LabReportViewModel : ViewModel() {

    fun getConsultationList(param : AppointmentParam): MutableLiveData<AppointmentHistoryResponse?> = RemoteResponseRepo().getAppointmentHistory(param)

}