package ati.limited.cph.ui.dashboard

import android.annotation.SuppressLint
import android.content.ContentValues.TAG
import android.content.Context
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.recyclerview.widget.RecyclerView
import ati.limited.cph.R
import ati.limited.cph.databinding.ItemDashboardNewReportBinding
import ati.limited.cph.model.DummyLabReport

class DashboardNewReportAdapter(
    private val reports: MutableList<DummyLabReport>,
    private val context : Context,
    private val listener: DashboardFragment,
    private val filterID: Int,
) : RecyclerView.Adapter<DashboardNewReportAdapter.ReportViewHolder>() {


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_dashboard_new_report, parent, false)
        return ReportViewHolder(view)
    }

    @SuppressLint("SetTextI18n", "ResourceAsColor")
    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {

        val report = reports[position]

        val testDate = report.testDate
        val referredID = report.referredID
        val patient = report.patientName
        val testName = report.testName
        val remarks = report.remarks
        val patientId = report.patientId
        val viewStatus = report.viewStatus

        holder.binding.apply {
            tvPatientName.text = patient
            tvTestName.text = testName
            tvRefId.text = "Ref. Id: $referredID"
            tvDate.text = "Date: $testDate"

            Log.d(TAG, "onBindViewHolder filterID: $filterID")

            //if(viewStatus == 0 && filterID == patientId){
            if(viewStatus == 0){
                itemLabReport.visibility = View.VISIBLE
            } else {
                itemLabReport.visibility = View.GONE
            }

            btnLabReportDownload.setOnClickListener{
                downloadPdf()
            }

        }
    }

    private fun downloadPdf() {
        val builder = AlertDialog.Builder(context)
        builder.setTitle(R.string.download_pdf)
        builder.setMessage(R.string.download_lab_report_pdf_msg)
        builder.setPositiveButton(R.string.yes) { _, _ ->
            databaseError()
            //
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
        return reports.size
    }

    inner class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding = ItemDashboardNewReportBinding.bind(itemView)
    }

}