package ati.limited.cph.ui.appointment_status

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ati.limited.cph.R
import ati.limited.cph.databinding.ItemAppointmentStatusHistoryBinding
import ati.limited.cph.model.AppointmentHistory

class AppointmentAdapterHistory(
    private val appointmentHistory: MutableList<AppointmentHistory>,
    private val context : Context,
) : RecyclerView.Adapter<AppointmentAdapterHistory.ReportViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_appointment_status_history, parent, false)
        return ReportViewHolder(view)
    }

    @SuppressLint("SetTextI18n", "ResourceAsColor")
    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {

        val appointmentHistory = appointmentHistory[position]

        val doctorName = appointmentHistory.doctorName
        val appointmentDate = appointmentHistory.consultationDate
        val appointmentTime = appointmentHistory.consultationTime
        val appointmentPatient = appointmentHistory.patientName
        val patientType = ""//appointmentHistory.patientType
        val appointmentDepartment = "-"//""//appointmentHistory.appointDep
        val appointmentSerialNo = appointmentHistory.serialNo

        Log.d("TAG", "onBindViewHolder: AppointmentAdapterHistory doctorName = $doctorName & Others $appointmentHistory")

        holder.binding.apply {
            tvAppointmentDate.text = appointmentDate
            tvPatientName.text = appointmentPatient
            //tvAppointmentTime.text = appointmentTime
            tvDoctorName.text = doctorName
            tvDepartment.text = appointmentDepartment
            //if (appointmentDepartment != null) tvDepartment.text = "Department: $appointmentDepartment" else tvDepartment.text = "Department: -"

            //if (appointmentShift != null) tvAppointmentShift.text = appointmentShift else tvAppointmentShift.text = "Morning"

            /*if (filterID == "S") {
                if (patientType == 0) {
                    itemAppointmentHistory.visibility = View.VISIBLE
                } else {
                    itemAppointmentHistory.visibility = View.GONE
                }
            } else if ((filterID == "D")) {
                if (patientType == 0) {
                    itemAppointmentHistory.visibility = View.GONE
                } else {
                    itemAppointmentHistory.visibility = View.VISIBLE
                }
            }  else {
                itemAppointmentHistory.visibility = View.VISIBLE
            }*/

            /*if (filterID == 1) {
                if (patientId != userID) {
                    itemAppointment.visibility = View.GONE
                } else {
                    itemAppointment.visibility = View.VISIBLE
                }
            } else {
                if (filterID == 0) {
                    if (patientId != userID) {
                        itemAppointment.visibility = View.GONE
                    } else {
                        itemAppointment.visibility = View.VISIBLE
                    }
                } else if (filterID == 0) {
                    itemAppointment.visibility = View.VISIBLE
                }
            }*/

            //
            /*if (patientId != userID) {
                itemAppointment.visibility = View.GONE
            } else {
                itemAppointment.visibility = View.VISIBLE
            }*/
            //

            /*btnAppointmentCancel.setOnClickListener {
                listener.onCancelAppointment(upComingAppointment, position)
            }*/

            btnPrescriptionDownload.setOnClickListener {
                downloadPdf()
            }

            layoutAppointment.setBackgroundColor(ContextCompat.getColor(holder.binding.root.context, R.color.baseBackgroundLighter))

            /*if(appointmentStatus == 1){
                btnAppointmentCancel.visibility = View.GONE
                btnPrescriptionDownload.visibility = View.VISIBLE
            } else {
                btnAppointmentCancel.visibility = View.VISIBLE
                btnPrescriptionDownload.visibility = View.GONE
            }*/
        }

    }

    private fun downloadPdf() {
        val builder = AlertDialog.Builder(context)
        builder.setTitle(R.string.download_pdf)
        builder.setMessage(R.string.download_pdf_msg)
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
        return appointmentHistory.size
    }

    inner class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding = ItemAppointmentStatusHistoryBinding.bind(itemView)
    }

    /*override fun onViewClick(committee: Committee, pos: Int) {
        val dialog = CommitteeUpdateDialogFragment()
        dialog.init(committee)
        dialog.show(parentFragmentManager, "")
    }*/

}