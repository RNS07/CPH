package ati.limited.cph.ui.lab_report

import android.annotation.SuppressLint
import android.app.Dialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import ati.limited.cph.databinding.DialogFragmentReportsBinding
import ati.limited.cph.model.AppointmentHistory


class PatientReportsDialogFragment : DialogFragment() {

    private var appointmentHistory : AppointmentHistory? = null

    var consultationNo : String? = null
    var patient : String? = null


    private val binding get() = _binding!!
    private var _binding: DialogFragmentReportsBinding? = null


    fun init(consultation: AppointmentHistory){
        this.appointmentHistory = consultation

        consultationNo = consultation.consultNo
        /*bill.prod.let {
            product.addAll(it!!)
        }*/
    }

    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = DialogFragmentReportsBinding.inflate(inflater, container, false)

        /*val cusName = order?.cusName
        val orderNo = order?.invoiceNo
        val orderDate = order?.invoiceDate
        val billStatus = order?.paymentStatus
        val billAmount = order?.totalBill*/

        binding.apply {
            tvConsultationNo.text = "Consultation No: $consultationNo"
            //
            btnMedicineReports.setOnClickListener {
                //
            }
            btnLabReports.setOnClickListener {
                //
            }
            btnAdviceReports.setOnClickListener {
                //
            }
        }

        _binding?.btnClose?.setOnClickListener {
            dialog?.dismiss()
        }


        return binding.root
    }

  /*  private fun dummyDataCost() {
        cost.add(Costing("Transportation", 2,720.00))
        cost.add(Costing("Cost of Meal", 4,120.00))
        cost.add(Costing("Utilities", 1,100.00))
        cost.add(Costing("Office Supplies", 5,100.00))
        cost.add(Costing("Others", 1,200.00))
    }*/


    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        return dialog
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )
    }
}