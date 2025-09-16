package ati.limited.cph.ui.appointment_status

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ati.limited.cph.R
import ati.limited.cph.databinding.ItemAppointmentStatusUpcomingBinding
import ati.limited.cph.model.AppointmentUpComing
import ati.limited.cph.model.Dependents
import ati.limited.cph.utils.PrefUtils

class AppointmentAdapterUpComing(
    private val upComingAppointments: MutableList<AppointmentUpComing>,
    private val context : Context,
) : RecyclerView.Adapter<AppointmentAdapterUpComing.ReportViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_appointment_status_upcoming, parent, false)
        return ReportViewHolder(view)
    }

    @SuppressLint("SetTextI18n", "ResourceAsColor")
    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {

        val upComingAppointment = upComingAppointments[position]

        val appointmentDate = upComingAppointment.consultationDate
        val appointmentTime = upComingAppointment.consultationTime
        val appointmentPatient = upComingAppointment.patientName
        val patientType = "Self or D"//appointment.patientType
        val appointmentDepartment = upComingAppointment.specializationNo
        val appointmentSrNo = upComingAppointment.serialNo

        holder.binding.apply {
            tvAppointmentDate.text = appointmentDate
            tvPatientName.text = appointmentPatient
            tvAppointmentShift.text = "Morning"

            if (appointmentDepartment != null) tvDepartment.text = "Department: $appointmentDepartment" else tvDepartment.text = "Department: -"

            if (appointmentTime != null) tvAppointmentTime.text = appointmentTime else tvAppointmentTime.text = "09.30-12.30"

            if (appointmentSrNo != null) tvSrNo.text = "Serial No: $appointmentSrNo" else tvSrNo.text = "Serial No: -"


            /*Log.d(TAG, "onBindViewHolder filterID: $filterID")

            if (filterID == "S") {
                if (patientType == 0) {
                    itemAppointment.visibility = View.VISIBLE
                } else {
                    itemAppointment.visibility = View.GONE
                }
            } else if ((filterID == "D")) {
                if (patientType == 0) {
                    itemAppointment.visibility = View.GONE
                } else {
                    itemAppointment.visibility = View.VISIBLE
                }
            }  else {
                itemAppointment.visibility = View.VISIBLE
            }*/


            //
            /*if (patientId != userID) {
                itemAppointment.visibility = View.GONE
            } else {
                itemAppointment.visibility = View.VISIBLE
            }*/
            //

            btnAppointmentCancel.setOnClickListener {
                cancelAppointment()
                //listener.onCancelAppointment(upComingAppointment, position)
            }

            layoutAppointment.setBackgroundColor(ContextCompat.getColor(holder.binding.root.context, R.color.baseBackgroundLighter))

        }

    }

    private fun cancelAppointment() {
        val builder = AlertDialog.Builder(context)
        builder.setTitle(R.string.cancel_appointment)
        builder.setMessage(R.string.cancel_appointment_msg)
        builder.setPositiveButton(R.string.yes) { _, _ ->
            databaseError()
            //accountAccess == "1"
        }
        builder.setNegativeButton(R.string.no) { dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }

    private fun databaseError() {
        val builder = AlertDialog.Builder(context)
        builder.setTitle(R.string.database_error)
        builder.setMessage(R.string.database_error_msg)
        builder.setNegativeButton(R.string.close) { dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }

    override fun getItemCount(): Int {
        return upComingAppointments.size

    }

    inner class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding = ItemAppointmentStatusUpcomingBinding.bind(itemView)
    }

}