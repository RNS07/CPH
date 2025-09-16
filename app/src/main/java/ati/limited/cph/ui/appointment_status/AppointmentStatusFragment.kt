package ati.limited.cph.ui.appointment_status

import android.annotation.SuppressLint
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import ati.limited.cph.R
import ati.limited.cph.databinding.FragmentAppointmentStatusBinding
import ati.limited.cph.model.*
import ati.limited.cph.utils.PrefUtils
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class AppointmentStatusFragment : Fragment(), AppointmentStatusPatientSelectAdapter.AppointmentPatientSelectListener {

    private lateinit var binding: FragmentAppointmentStatusBinding

    private lateinit var appointmentStatusViewModel: AppointmentStatusViewModel

    private var dependents: MutableList<Dependents> = mutableListOf()

    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        appointmentStatusViewModel = ViewModelProvider(this)[AppointmentStatusViewModel::class.java]

        binding = FragmentAppointmentStatusBinding.inflate(inflater, container, false)
        val root: View = binding.root

        binding.apply {
            val name = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_NAME)
            tvPatientName.text = "Patient: $name"
        }

        val context = context
        if(context != null){
            val dependentTxt = PrefUtils.init(context).getStringData(PrefUtils.PREF_DEPENDENT_INFO)
            if(!TextUtils.isEmpty(dependentTxt)){
                val turnsType = object : TypeToken<List<Dependents>>() {}.type
                val dependentList = Gson().fromJson<List<Dependents>>(dependentTxt, turnsType)
                if(!dependentList.isNullOrEmpty()){
                    dependents.addAll(dependentList)
                }
            }
        }

        setRecyclerView(dependents)

        setRadioListenerPatientType()

        setRadioListenerAppointmentType()

        return root
    }

    private fun setRecyclerView(dependents: MutableList<Dependents>) {
        val activity = activity
        if(activity != null){
            val adapter = AppointmentStatusPatientSelectAdapter(dependents,  activity,this)
            binding.rvDependentsList.layoutManager = LinearLayoutManager(requireActivity())
            binding.rvDependentsList.isNestedScrollingEnabled = false
            binding.rvDependentsList.adapter = adapter
        }
    }

    private fun setRadioListenerPatientType() {

        binding.layoutPatientSelf.visibility = View.VISIBLE
        binding.layoutPatientSelect.visibility = View.GONE

        binding.rbAppointmentSelf.isChecked = true

        binding.rgPatientType.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rb_appointment_self -> {
                    binding.layoutPatientSelf.visibility = View.VISIBLE
                    binding.layoutPatientSelect.visibility = View.GONE
                }
                R.id.rb_appointment_dependents -> {
                    binding.layoutPatientSelect.visibility = View.VISIBLE
                    binding.layoutPatientSelf.visibility = View.GONE
                }
            }
            requireActivity().invalidateOptionsMenu()
        }
    }

    private fun setRadioListenerAppointmentType() {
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
                    binding.tvEmptyList.text = getString(R.string.history_empty)
                }
            }
            requireActivity().invalidateOptionsMenu()
        }
    }

    private fun getAppointmentUpcoming(){
        val reg = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_REG_NO)
        val param = AppointmentParam()
        param.PPATIENTNO = "R14010000009575"//reg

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
        param.PPATIENTNO = "R14010000009575"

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
                val adapter = AppointmentAdapterUpComing(appointments, activity)
                binding.rvAppointmentUpcoming.layoutManager = LinearLayoutManager(requireActivity())
                binding.rvAppointmentUpcoming.isNestedScrollingEnabled = false
                binding.rvAppointmentUpcoming.adapter = adapter
            }
        }
    }

    private fun setRecyclerViewHistory(appointments: MutableList<AppointmentHistory>) {//, filterID: String) {
        if(appointments.isEmpty()){
            binding.layoutListEmpty.visibility = View.VISIBLE
        } else{
            val activity = activity
            if(activity != null){
                binding.layoutListEmpty.visibility = View.GONE
                val adapter = AppointmentAdapterHistory(appointments, activity)//, filterID)
                binding.rvAppointmentHistory.layoutManager = LinearLayoutManager(requireActivity())
                binding.rvAppointmentHistory.isNestedScrollingEnabled = false
                binding.rvAppointmentHistory.adapter = adapter
            }
        }
    }

    @SuppressLint("SetTextI18n")
    override fun onSelectDependent(dependents: Dependents, pos: Int) {
        if (dependents.regNo != null) {
            binding.apply {
                val dialog = AppointmentStatusDialogFragment()
                dialog.init(dependents)
                dialog.show(parentFragmentManager, "")
            }
        } else {
            notRegisteredDependent()
        }

    }

    private fun notRegisteredDependent() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(R.string.reg_error)
        builder.setMessage(R.string.reg_error_msg)
        builder.setNegativeButton(R.string.close) { dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }

}