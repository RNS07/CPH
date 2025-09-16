package ati.limited.cph.ui.settings

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ati.limited.cph.model.LoginResponse
import ati.limited.cph.model.Password
import ati.limited.cph.model.UserParam
import ati.limited.cph.model.UserRegister
import ati.limited.cph.repo.remote.RemoteResponseRepo

class SettingsViewModel : ViewModel() {

    fun passChange(password: Password) : MutableLiveData<Password?> {
        return RemoteResponseRepo().changePassword(password)
    }
}