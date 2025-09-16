package ati.limited.cph.ui.lab_report

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ati.limited.cph.R
import ati.limited.cph.databinding.ItemLabReportBinding
import ati.limited.cph.model.DummyLabReport

class LabReportAdapterDependentReport(
    private val reports: MutableList<DummyLabReport>,
    private val listener: LabReportDependentDialogFragment,
) : RecyclerView.Adapter<LabReportAdapterDependentReport.ReportViewHolder>() {

    interface LabReportDependentListener{
        fun onGenerateLabReport(report: DummyLabReport, pos :Int)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_lab_report, parent, false)
        return ReportViewHolder(view)
    }

    @SuppressLint("SetTextI18n", "ResourceAsColor")
    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val report = reports[position]

        val testDate = report.testDate
        val referredID = report.referredID
        val patientType = report.patientType
        val patient = report.patientName
        val testName = report.testName
        val remarks = report.remarks
        val patientId = report.patientId
        val viewStatus = report.viewStatus

        holder.binding.apply {
            tvDate.text = testDate
            tvReferredId.text = referredID
            tvPatientName.text = patient
            tvTestName.text = testName
            tvRemarks.text = "Remarks: $remarks"

            if(viewStatus == 1){
                icNew.visibility = View.GONE
                layoutLab.setBackgroundColor(ContextCompat.getColor(holder.binding.root.context, R.color.baseBackgroundLight))
            } else {
                layoutLab.setBackgroundColor(ContextCompat.getColor(holder.binding.root.context, R.color.baseBackgroundLighter))
                icNew.visibility = View.VISIBLE
            }

            btnLabReportDownload.setOnClickListener {
                listener.onGenerateLabReport(report, position)
            }
        }
    }

    override fun getItemCount(): Int {
        return reports.size
    }

    inner class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding = ItemLabReportBinding.bind(itemView)
    }

}