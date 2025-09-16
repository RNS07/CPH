package ati.limited.cph.ui.request_appointment

import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.annotation.RequiresApi
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import ati.limited.cph.R
import ati.limited.cph.databinding.FragmentRequestAppointmentBinding
import ati.limited.cph.utils.ExtraUtils
import com.dil.sr.utils.DateTimeUtils
import com.dil.sr.utils.DateTimeUtils.datePicker

class RequestAppointmentFragment : Fragment() {

    private var _binding: FragmentRequestAppointmentBinding? = null

    private var patientType : String ?= null
    private var vType : String ?= null
    private var gender : String ?= null

    // This property is only valid between onCreateView and
    // onDestroyView.
    private val binding get() = _binding!!

    var selectedDepartment : String ?= null

    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val galleryViewModel =
            ViewModelProvider(this)[RequestAppointmentViewModel::class.java]

        _binding = FragmentRequestAppointmentBinding.inflate(inflater, container, false)
        val root: View = binding.root

        var selectedType : String ?= null
        var selectedVisiting : String ?= null
        var selectedGender : String ?= null

        binding.apply {
            btnCalender.setOnClickListener{
                datePicker(
                    requireActivity(),
                    DateTimeUtils.RestrictionType.DAY,
                    0,
                    -1,
                    object : DateTimeUtils.DateTimeListener {
                        override fun onDateTimeSet(time: String?, date: String?) {
                            val selectedDt = DateTimeUtils.changeDateFormatAsStr(
                                date,
                                "dd-MM-yyyy",
                                "dd MMM, yyyy"
                            )
                            tvAppointmentDate.text = selectedDt
                        }
                    })
            }

            /*tvAppointmentDate.setOnClickListener{
                datePicker(requireActivity(), DateTimeUtils.RestrictionType.DAY, 0, -1, object : DateTimeUtils.DateTimeListener{
                    override fun onDateTimeSet(time: String?, date: String?) {
                        val selectedDt = DateTimeUtils.changeDateFormatAsStr(date, "dd-MM-yyyy", "dd MMM, yyyy")
                        binding.tvAppointmentDate.text = selectedDt
                    }
                } )
            }*/

            spSelfDependent.apply {
                val audits = resources.getStringArray(R.array.self_dependent_array)
                val arrayAdapter = ArrayAdapter(context, android.R.layout.select_dialog_item, audits)
                setAdapter(arrayAdapter)
                onItemClickListener = AdapterView.OnItemClickListener { parent, view, position, id ->
                    if (position > 0){
                        selectedType = parent?.adapter?.getItem(position) as? String
                    }
                }
                Log.d("TAG", "onItemSelected selectedType selectedType: $selectedType ")
            }

            spVisitingType.apply {
                val audits = resources.getStringArray(R.array.visiting_type_array)
                val arrayAdapter = ArrayAdapter(context, android.R.layout.select_dialog_item, audits)
                setAdapter(arrayAdapter)
                onItemClickListener = AdapterView.OnItemClickListener { parent, view, position, id ->
                    if (position > 0){
                        selectedVisiting = parent?.adapter?.getItem(position) as? String
                    }
                }
                Log.d("TAG", "onItemSelected selectedType selectedVisiting: $selectedVisiting ")
            }

            spGender.apply {
                val audits = resources.getStringArray(R.array.male_female)
                val arrayAdapter = ArrayAdapter(context, android.R.layout.select_dialog_item, audits)
                setAdapter(arrayAdapter)
                onItemClickListener = AdapterView.OnItemClickListener { parent, view, position, id ->
                    if (position > 0){
                        selectedGender = parent?.adapter?.getItem(position) as? String
                    }
                }
                Log.d("TAG", "onItemSelected selectedType selectedGender: $selectedGender ")
            }

            btnSendAppointmentRequest.setOnClickListener {
                sendAppointmentRequest()
            }
        }





        return root
    }

    private fun sendAppointmentRequest() {
        validation()
    }

    private fun validation() {
        binding.apply {
            if(TextUtils.isEmpty(tvAppointmentDate.text)){
                layoutAppointmentDate.apply {
                    error = "Please Select Date"
                }
            }else{
                layoutAppointmentDate.apply {
                    error = null
                }
            }


            //Error for selecting patientType:
            val selectedRelation = if (TextUtils.isEmpty(patientType)) null else patientType
            if (selectedRelation == null) {
                layoutPatientType.error = "Please Select Patient Type"
            } else {
                layoutPatientType.error = ""
            }

            //Error for selecting vType:
            val vType = if (TextUtils.isEmpty(vType)) null else vType
            if (vType == null) {
                layoutVisitingType.error = "Please Select Visiting Type"
            } else {
                layoutVisitingType.error = ""
            }

            //Error for selecting gender:
            val gender = if (TextUtils.isEmpty(gender)) null else gender
            if (gender == null) {
                layoutGender.error = "Please Select Gender"
            } else {
                layoutGender.error = ""
            }

            //Error for phn:
            //val phnNo: String = etPhnNo.text.toString()
            val phnNo = if(etPhnNo.text == null)  "" else etPhnNo.text.toString()
            if(TextUtils.isEmpty(phnNo)){
                layoutPhnNo.apply {
                    error = "Please Enter New Account User Mobile No"
                }
            }else if(!ExtraUtils.isMobIsBDNo(phnNo)){
                layoutPhnNo.apply {
                    error = "Mobile number is not valid!"
                }
            }  else{
                layoutPhnNo.apply {
                    error = null
                }
            }
        }

    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}