package ati.limited.cph.ui.request_appointment

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class RequestAppointmentViewModel : ViewModel() {

    private val _text = MutableLiveData<String>().apply {
        value = "This is Request Appointment Fragment"
    }
    val text: LiveData<String> = _text
}