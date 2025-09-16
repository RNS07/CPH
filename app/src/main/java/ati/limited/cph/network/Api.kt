package ati.limited.cph.network

import ati.limited.cph.model.*
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface Api {

    @POST("cph/login")
    fun userLogin(@Body user: UserParam): Call<LoginResponse?>

    @POST("cph/usercreate")
    fun userLRegistration(@Body user: UserRegister): Call<UserRegister?>

    @GET("cph/department")
    fun appointmentDepartment(): Call<DepartmentResponse?>?
    //fun appointmentDepartment(@Body department: Department?): Call<Department?>?
    //fun appointmentDepartment(@Body department: Department?): Call<Department?>

    //Crete Appointment
    @POST("cph/appointment")
    fun appointmentCreate(@Body Appointment: Appointment): Call<Appointment?>

    //Upcoming Appointments
    @POST("cph/upcoming")
    fun appointmentUpComing(@Body appointment: AppointmentParam): Call<AppointmentUpComingResponse?>

    //Upcoming History
    @POST("cph/history")
    fun appointmentHistory(@Body appointment: AppointmentParam): Call<AppointmentHistoryResponse?>


    @POST("cph/changepassword")
    fun changePassword(@Body password: Password): Call<Password?>


}