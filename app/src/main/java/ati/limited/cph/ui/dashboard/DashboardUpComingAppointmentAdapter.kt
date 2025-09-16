package ati.limited.cph.ui.dashboard

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ati.limited.cph.R
import ati.limited.cph.databinding.ItemDashboardUpcomingAppointmentBinding
import ati.limited.cph.model.AppointmentUpComing

class DashboardUpComingAppointmentAdapter(
    private val upComingAppointments: MutableList<AppointmentUpComing>,
    private val context : Context
) : RecyclerView.Adapter<DashboardUpComingAppointmentAdapter.ReportViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_dashboard_upcoming_appointment, parent, false)
        return ReportViewHolder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {

        val appointment = upComingAppointments[position]

        val appointmentDate = appointment.consultationDate
        val appointmentTime = appointment.consultationTime
        val appointmentPatient = appointment.patientName
        //val patientId = appointment.patientId
        //val appointmentDoctorSrNo = appointment.appointDocSr
        //val appointmentDoctorRoomNo = appointment.appointDocRoom
        val appointmentDepartment = appointment.specializationNo
        //val appointmentStatus = appointment.appointStatus
        //val appointmentFollowup = appointment.appointFollowup
        //val nextFollowUpDate = appointment.nxtAppointDate

        holder.binding.apply {
            tvAppointDate.text = appointmentDate
            tvDepartment.text = "Department: $appointmentDepartment"
            tvPatientName.text = "Patient Name: $appointmentPatient"
            tvAppointTime.text = "Morning"
        }
    }

    override fun getItemCount(): Int {
        return upComingAppointments.size
    }

    inner class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding = ItemDashboardUpcomingAppointmentBinding.bind(itemView)
    }

}