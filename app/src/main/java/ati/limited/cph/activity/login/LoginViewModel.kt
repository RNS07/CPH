package ati.limited.cph.activity.login

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import ati.limited.cph.model.LoginResponse
import ati.limited.cph.model.UserParam
import ati.limited.cph.model.UserRegister
import ati.limited.cph.repo.remote.RemoteResponseRepo

class LoginViewModel : ViewModel() {
    fun userLogin(param: UserParam): MutableLiveData<LoginResponse?> {
        val repo = RemoteResponseRepo()
        return repo.userLogin(param)
    }

    fun userRegistration(registration: UserRegister) : MutableLiveData<UserRegister?> {
        return RemoteResponseRepo().userRegister(registration)
    }
}