package ati.limited.cph.ui.dashboard

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import ati.limited.cph.R
import ati.limited.cph.databinding.ItemAppointmentFollowupBinding
import ati.limited.cph.model.DummyAppointment
import ati.limited.cph.utils.PrefUtils

class AppointmentFollowupAdapter(
    private val dummyAppointments: MutableList<DummyAppointment>,
    private val context : Context,
    /*private val listener: DashboardFragment,
    private val filterID: Int,*/
) : RecyclerView.Adapter<AppointmentFollowupAdapter.ReportViewHolder>() {

    private val userID = PrefUtils.init(context).getIntData(PrefUtils.PREF_USER_ID)

    //private val flag = PrefUtils.init(context).getStringData(PrefUtils.PREF_FILTER_RB)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_appointment_followup, parent, false)
        return ReportViewHolder(view)
    }

    @SuppressLint("SetTextI18n", "ResourceAsColor")
    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {

        val appointment = dummyAppointments[position]

        val appointmentDate = appointment.appointDate
        val appointmentTime = appointment.appointTime
        val appointmentPatient = appointment.patientName
        val patientId = appointment.patientId
        //val appointmentDoctorSrNo = appointment.appointDocSr
        //val appointmentDoctorRoomNo = appointment.appointDocRoom
        val appointmentDepartment = appointment.appointDep
        val appointmentStatus = appointment.appointStatus
        val appointmentFollowup = appointment.appointHasFollowUp
        val nextFollowUpDate = appointment.appointFollowUpDate

        holder.binding.apply {

            tvPatientName.text = appointmentPatient

            tvFollowUpDate.text = "Next Appointment: $appointmentDate"

            tvLastAppointment.text = "Last Visit: $appointmentDate"

            tvDepartment.text = "Department: $appointmentDepartment"



            //Log.d(TAG, "onBindViewHolder filterID: $filterID")

            if(appointmentStatus == 1 && appointmentFollowup == 1){
                itemFollowUp.visibility = View.VISIBLE
            } else {
                itemFollowUp.visibility = View.GONE
            }

            /*if(position % 2 == 0){
                itemFollowUp.setBackgroundColor(
                    ContextCompat.getColor(holder.binding.root.context, R.color.baseBackgroundLighter))
            }else {
                itemFollowUp.setBackgroundColor(
                    ContextCompat.getColor(holder.binding.root.context, R.color.white)
                )
            }*/

            /*btnPrescriptionDownload.setOnClickListener {
                downloadPdf()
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
        return dummyAppointments.size
    }

    inner class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding = ItemAppointmentFollowupBinding.bind(itemView)
    }

    /*override fun onViewClick(committee: Committee, pos: Int) {
        val dialog = CommitteeUpdateDialogFragment()
        dialog.init(committee)
        dialog.show(parentFragmentManager, "")
    }*/

}