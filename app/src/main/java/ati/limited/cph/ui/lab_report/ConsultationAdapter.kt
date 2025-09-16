package ati.limited.cph.ui.lab_report

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ati.limited.cph.R
import ati.limited.cph.databinding.ItemConsultationBinding
import ati.limited.cph.model.AppointmentHistory

class ConsultationAdapter(
    private val appointmentHistory: MutableList<AppointmentHistory>,
    private val context : Context,
    private val listener: ReportTypeListener
) : RecyclerView.Adapter<ConsultationAdapter.ConsultationViewHolder>() {

    interface ReportTypeListener{
        fun onSelectConsultation(appointmentHistory: AppointmentHistory, pos :Int)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConsultationViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_consultation, parent, false)
        return ConsultationViewHolder(view)
    }

    @SuppressLint("SetTextI18n", "ResourceAsColor")
    override fun onBindViewHolder(holder: ConsultationViewHolder, position: Int) {

        val appointmentHistory = appointmentHistory[position]

        val appointmentDate = appointmentHistory.consultationDate
        val consultationNo = appointmentHistory.consultNo
        val appointmentDepartment = "-"//""//appointmentHistory.appointDep
        val appointmentDoctor = appointmentHistory.doctorName

        Log.d("TAG", "onBindViewHolder: AppointmentAdapterHistory doctorName = $appointmentDoctor & Others $appointmentHistory")

        var hide = true

        holder.binding.apply {
            tvAppointmentDate.text = appointmentDate
            tvConsultationNo.text = consultationNo
            tvDepartment.text = appointmentDepartment
            tvDoctorName.text = appointmentDoctor

            itemBtnConsultationReports.setOnClickListener {
                listener.onSelectConsultation(appointmentHistory, position)
            }
            //
            /*if (!hide) {
                itemBtnConsultationReports.setOnClickListener {
                    //listener.onSelectConsultation(appointmentHistory, position)
                    layoutReportTypes.visibility = View.GONE
                    hide = true
                }
            } else {
                itemBtnConsultationReports.setOnClickListener {
                    //listener.onSelectConsultation(appointmentHistory, position)
                    layoutReportTypes.visibility = View.VISIBLE
                    hide = false
                }
            }*/

            btnPrescriptionDownload.setOnClickListener {
                downloadPrescription()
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

    private fun downloadPrescription() {
        //Generate Prescription
    }

    override fun getItemCount(): Int {
        return appointmentHistory.size
    }

    inner class ConsultationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding = ItemConsultationBinding.bind(itemView)
    }

    /*override fun onViewClick(committee: Committee, pos: Int) {
        val dialog = CommitteeUpdateDialogFragment()
        dialog.init(committee)
        dialog.show(parentFragmentManager, "")
    }*/

}