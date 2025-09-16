package ati.limited.cph.ui.appointment_status

import android.annotation.SuppressLint
import android.app.Dialog
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import ati.limited.cph.R
import ati.limited.cph.databinding.DialogFragmentAppointmentStatusBinding
import ati.limited.cph.model.AppointmentHistory
import ati.limited.cph.model.AppointmentParam
import ati.limited.cph.model.AppointmentUpComing
import ati.limited.cph.model.Dependents
import com.google.android.material.snackbar.Snackbar

class AppointmentStatusDialogFragment : DialogFragment(){

    private lateinit var binding: DialogFragmentAppointmentStatusBinding

    private lateinit var appointmentStatusViewModel: AppointmentStatusViewModel

    private var dependents : Dependents? = null

    private var registrationNo: String? = null

    private var patientName : String ?= null


    fun init(dependent: Dependents){
        this.dependents = dependent

        registrationNo = dependents?.regNo
        patientName = dependents?.dpntName
    }



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialog)
    }

    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        appointmentStatusViewModel = ViewModelProvider(this)[AppointmentStatusViewModel::class.java]

        binding = DialogFragmentAppointmentStatusBinding.inflate(inflater, container, false)
        val root: View = binding.root


        /*registrationNo = dependents?.regNo
        patientName = dependents?.dpntName*/

        binding.apply {
            btnCloseAppointmentStatus.setOnClickListener {
                dialog?.dismiss()
            }
            tvPatientName.text = "Patient: $patientName"
        }


        setRadioListener()

        return root

    }


    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        return dialog
    }

    @SuppressLint("SetTextI18n")
    private fun setRadioListener() {
        getAppointmentUpcoming()

        binding.rvAppointmentUpcoming.visibility = View.VISIBLE
        binding.rvAppointmentHistory.visibility = View.GONE

        binding.rbAppointmentUpcoming.isChecked = true

        binding.rgAppointmentStatus.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rb_appointment_upcoming -> {
                    getAppointmentUpcoming()
                    binding.rvAppointmentUpcoming.visibility = View.VISIBLE
                    binding.rvAppointmentHistory.visibility = View.GONE
                    binding.tvEmptyList.text = getString(R.string.upcoming_empty)
                }
                R.id.rb_appointment_history -> {
                    getAppointmentHistory()
                    binding.rvAppointmentHistory.visibility = View.VISIBLE
                    binding.rvAppointmentUpcoming.visibility = View.GONE
                    binding.tvEmptyList.text = "${getString(R.string.history_empty)} ${dependents?.dpntName}."
                }
            }
            requireActivity().invalidateOptionsMenu()
        }
    }

    private fun getAppointmentUpcoming(){
        val param = AppointmentParam()
        param.PPATIENTNO = dependents?.regNo
        //registrationNo
        //param.PPATIENTNO = registrationNo

        appointmentStatusViewModel.getUpcomingAppointmentList(param).observe(viewLifecycleOwner) {

            if (it != null) {
                val listResponse = it.P_RETRNMSG1
                val message = it.P_RETRNMSG0
                message?.let { it1 ->
                    //Snackbar.make(binding.root, it1, Snackbar.LENGTH_SHORT).show()
                    Log.d("TAG", "getUpcomingAppointments msg: $it1")
                }
                listResponse?.let { it2 ->
                    setRecyclerViewUpcoming(it2)//, "S")
                    //setRadioListenerUpcoming(it2)
                }
            } else {
                Snackbar.make(binding.root, "No Data Found", Snackbar.LENGTH_SHORT).show()
            }
        }

    }

    private fun getAppointmentHistory(){
        val param = AppointmentParam()
        //param.PPATIENTNO = "R14010000009575"
        //param.PPATIENTNO = dependents?.regNo//registrationNo
        param.PPATIENTNO = "R2110000146043"

        appointmentStatusViewModel.getAppointmentHistoryList(param).observe(viewLifecycleOwner) {

            if (it != null) {
                val listResponse = it.P_RETRNMSG1
                val message = it.P_RETRNMSG0
                message?.let { it1 ->
                    //Snackbar.make(binding.root, it1, Snackbar.LENGTH_SHORT).show()
                    Log.d("TAG", "getAppointmentHistory msg: $it1")
                }
                listResponse?.let { it2 ->
                    setRecyclerViewHistory(it2)
                }
            } else {
                Snackbar.make(binding.root, "No Data Found", Snackbar.LENGTH_SHORT).show()
            }
        }

    }

    private fun setRecyclerViewUpcoming(appointments: MutableList<AppointmentUpComing>) {
        if(appointments.isEmpty()){
            binding.layoutListEmpty.visibility = View.VISIBLE
            binding.tvEmptyList.text = getString(R.string.upcoming_empty)
        } else{
            val activity = activity
            if(activity != null){
                binding.layoutListEmpty.visibility = View.GONE
                val adapter = AppointmentAdapterUpComing(appointments, activity)//,this)
                binding.rvAppointmentUpcoming.layoutManager = LinearLayoutManager(requireActivity())
                binding.rvAppointmentUpcoming.isNestedScrollingEnabled = false
                binding.rvAppointmentUpcoming.adapter = adapter
            }
        }
    }

    private fun setRecyclerViewHistory(appointments: MutableList<AppointmentHistory>) {//, filterID: String) {
        if(appointments.isEmpty()){
            Log.d("TAG", "setRecyclerViewHistory === Calling, But Empty")
            binding.layoutListEmpty.visibility = View.VISIBLE
            binding.rvAppointmentHistory.visibility = View.GONE
        } else{
            val activity = activity
            if(activity != null){
                Log.d("TAG", "setRecyclerViewHistory === Calling === YESSS")
                binding.layoutListEmpty.visibility = View.GONE
                val adapter = AppointmentAdapterHistory(appointments, activity)//, filterID)
                binding.rvAppointmentHistory.layoutManager = LinearLayoutManager(requireActivity())
                binding.rvAppointmentHistory.isNestedScrollingEnabled = false
                binding.rvAppointmentHistory.adapter = adapter
            }
        }
    }





}