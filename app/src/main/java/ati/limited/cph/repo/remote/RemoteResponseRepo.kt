package ati.limited.cph.repo.remote

import android.util.Log
import androidx.lifecycle.MutableLiveData
import ati.limited.cph.model.*
import ati.limited.cph.network.ApiConfig
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

private const val TAG = "RemoteResponseRepo"
class RemoteResponseRepo{

    fun userLogin(param : UserParam) : MutableLiveData<LoginResponse?> {
        val loginLiveData = MutableLiveData<LoginResponse?>()
        val apiInterface = ApiConfig.getClient
        val call = apiInterface.userLogin(param)

        call.enqueue(object : retrofit2.Callback<LoginResponse?> {
            override fun onResponse(
                call: Call<LoginResponse?>,
                response: retrofit2.Response<LoginResponse?>
            ) {
                loginLiveData.postValue(response.body())
            }

            override fun onFailure(call: Call<LoginResponse?>, t: Throwable) {
                call.cancel()
                val err = LoginResponse()
                err.prtrncode = "500"
                err.prtrntext = "Something went wrong"
                loginLiveData.postValue(err)
                Log.e(TAG, "onFailure: userLogin: ", t)
            }
        })

        return loginLiveData
    }

    fun userRegister(user : UserRegister) : MutableLiveData<UserRegister?> {
        val loginLiveData = MutableLiveData<UserRegister?>()
        val apiInterface = ApiConfig.getClient
        val call = apiInterface.userLRegistration(user)

        call.enqueue(object : retrofit2.Callback<UserRegister?> {
            override fun onResponse(
                call: Call<UserRegister?>,
                response: retrofit2.Response<UserRegister?>
            ) {
                loginLiveData.postValue(response.body())
            }

            override fun onFailure(call: Call<UserRegister?>, t: Throwable) {
                call.cancel()
                val err = UserRegister()
                err.returnCode = "500"
                err.returnText = "Something went wrong"
                loginLiveData.postValue(err)
                Log.e(TAG, "onFailure: userLogin: ", t)
            }
        })

        return loginLiveData
    }

    fun getDepartmentList() : MutableLiveData<DepartmentResponse?>{
        val liveData = MutableLiveData<DepartmentResponse?>()
        val api = ApiConfig.getClient
        api.appointmentDepartment()?.enqueue(object : Callback<DepartmentResponse?> {
            override fun onResponse(call: Call<DepartmentResponse?>, response: Response<DepartmentResponse?>) {
                val body = response.body()
                if(body != null){
                    body.statusCode = response.code()
                }
                liveData.postValue(body)
            }

            override fun onFailure(call: Call<DepartmentResponse?>, t: Throwable) {
                call.cancel()
                Log.e(TAG, "onFailure: $t")
                val err = DepartmentResponse()
                err.statusCode = 500
                liveData.postValue(err)
            }
        })
        return liveData
    }

    fun createAppointment(appointment : Appointment) : MutableLiveData<Appointment?> {
        val loginLiveData = MutableLiveData<Appointment?>()
        val apiInterface = ApiConfig.getClient
        val call = apiInterface.appointmentCreate(appointment)

        call.enqueue(object : Callback<Appointment?> {
            override fun onResponse(
                call: Call<Appointment?>,
                response: Response<Appointment?>
            ) {
                loginLiveData.postValue(response.body())
            }

            override fun onFailure(call: Call<Appointment?>, t: Throwable) {
                call.cancel()
                val err = Appointment()
                err.returnCode = "500"
                err.returnText = "Something went wrong"
                loginLiveData.postValue(err)
                Log.e(TAG, "onFailure: createAppointment: ", t)
            }
        })

        return loginLiveData
    }

    fun getUpComingAppointments(appointment : AppointmentParam) : MutableLiveData<AppointmentUpComingResponse?> {
        val liveData  = MutableLiveData<AppointmentUpComingResponse?>()
        val apiInterface = ApiConfig.getClient
        val call = apiInterface.appointmentUpComing(appointment)

        call.enqueue(object : Callback<AppointmentUpComingResponse?> {

            override fun onResponse(call: Call<AppointmentUpComingResponse?>, response: Response<AppointmentUpComingResponse?>) {
                //liveData.postValue(response.body())
                val body = response.body()
                if(body != null){
                    body.P_RETRNMSGN = response.code().toString()
                }
                liveData.postValue(body)
            }

            override fun onFailure(call: Call<AppointmentUpComingResponse?>, t: Throwable) {
                call.cancel()
                Log.e(TAG, "onFailure: getUpComingAppointments $t")
                val err = AppointmentUpComingResponse()
                err.P_RETRNMSGN = "500"
                liveData.postValue(err)
            }
        })

        return liveData
    }

    fun getAppointmentHistory(appointment : AppointmentParam) : MutableLiveData<AppointmentHistoryResponse?> {
        val liveData  = MutableLiveData<AppointmentHistoryResponse?>()
        val apiInterface = ApiConfig.getClient
        val call = apiInterface.appointmentHistory(appointment)

        call.enqueue(object : Callback<AppointmentHistoryResponse?> {

            override fun onResponse(call: Call<AppointmentHistoryResponse?>, response: Response<AppointmentHistoryResponse?>) {
                val body = response.body()
                if(body != null){
                    body.P_RETRNMSGN = response.code().toString()
                }
                liveData.postValue(body)
            }

            override fun onFailure(call: Call<AppointmentHistoryResponse?>, t: Throwable) {
                call.cancel()
                Log.e(TAG, "onFailure: getUpComingAppointments $t")
                val err = AppointmentHistoryResponse()
                err.P_RETRNMSGN = "500"
                liveData.postValue(err)
            }
        })

        return liveData
    }


    fun changePassword(pass : Password) : MutableLiveData<Password?> {
        val loginLiveData = MutableLiveData<Password?>()
        val apiInterface = ApiConfig.getClient
        val call = apiInterface.changePassword(pass)

        call.enqueue(object : Callback<Password?> {

            override fun onResponse(call: Call<Password?>, response: Response<Password?>) {
                loginLiveData.postValue(response.body())
            }

            override fun onFailure(call: Call<Password?>, t: Throwable) {
                call.cancel()
                val err = Password()
                err.returnCode = "500"
                err.returnText = "Something went wrong"
                loginLiveData.postValue(err)
                Log.e(TAG, "onFailure: userLogin: ", t)
            }
        })

        return loginLiveData
    }

}