package ati.limited.cph.ui.appointment

import android.annotation.SuppressLint
import android.content.ContentValues
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import androidx.annotation.RequiresApi
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import ati.limited.cph.R
import ati.limited.cph.databinding.FragmentAppointmentBinding
import ati.limited.cph.model.Appointment
import ati.limited.cph.model.Department
import ati.limited.cph.model.Dependents
import ati.limited.cph.utils.PrefUtils
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions
import com.dil.sr.utils.DateTimeUtils
import com.dil.sr.utils.DateTimeUtils.datePicker
import com.google.android.material.snackbar.BaseTransientBottomBar
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class AppointmentFragment : Fragment(), AppointmentPatientSelectAdapter.AppointmentPatientSelectListener {

    private lateinit var binding: FragmentAppointmentBinding

    private lateinit var appointmentViewModel : AppointmentViewModel

    private var selectedDepartment : String ?= null
    private var visitingType = "New"
    private var appointStartTime = "StartTime"
    private var appointEndTime = "EndTime"
    private var patientType : Int ?= null
    private var patientID : String ?= null
    private var patientName : String ?= null
    private var patientGender : String ?= null
    private var bloodGroup : String ?= null
    private var patientAge : String ?= null
    private var patientPhone : String ?= null





    private var dependents: MutableList<Dependents> = mutableListOf()
    private var department: MutableList<Department?> = mutableListOf()

    @SuppressLint("SetTextI18n")
    @RequiresApi(Build.VERSION_CODES.O)
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        appointmentViewModel = ViewModelProvider(this)[AppointmentViewModel::class.java]

        binding = FragmentAppointmentBinding.inflate(inflater, container, false)
        val root: View = binding.root

        var selectedDepartment : String ?= null

        setShiftRadioListener()
        getDepartmentList()

        binding.apply {
            //Set Parent Info
            val photo = R.mipmap.policeman
            val name = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_NAME)
            tvSelfName.text = name
            ivSelfPhoto.let {
                Glide.with(requireContext())
                    .load(photo)
                    .apply(RequestOptions.circleCropTransform())
                    .error(R.drawable.ic_menu_camera)
                    .into(it)
            }

            btnSelfAppointment.setOnClickListener {
                getSelfPatientInfo()
            }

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

            actvDepartment.apply {

                /*val audits = resources.getStringArray(R.array.department_array)
                val arrayAdapter = ArrayAdapter(context, android.R.layout.select_dialog_item, audits)
                setAdapter(arrayAdapter)
                onItemClickListener = AdapterView.OnItemClickListener { parent, _, position, _ ->
                    if (position > 0){
                        selectedDepartment = parent?.adapter?.getItem(position) as? String
                    }
                }
                Log.d("TAG", "onItemSelected selectedType selectedType: $selectedDepartment ")*/

            }

            btnSendAppointmentRequest.setOnClickListener {
                Log.d("TAG", "onCreateView btnSendAppointmentRequest: appointShift $appointStartTime - $appointEndTime.")
                checkValidation()
            }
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


        setRadioListener()

        Log.d("TAG", "onCreateView: AppointmentFragment ${dependents.size}")
        if (dependents.size == 0) {
            getSelfPatientInfo()
        } else {
            setRecyclerView(dependents)
            binding.layoutDetails.visibility = View.GONE
            binding.layoutPatientSelect.visibility = View.VISIBLE
        }

        return root
    }

    @SuppressLint("SetTextI18n")
    private fun getSelfPatientInfo() {
        val name = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_NAME)
        val bp = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_BP_NO)
        val age = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_AGE)
        val bGroup = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_B_GROUP)
        val gender = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_GENDER)
        val phone = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_MOBILE)
        //Set Info
        patientID = bp
        patientType = 0
        patientName = name
        patientGender = gender
        bloodGroup = bGroup
        patientAge = age
        patientPhone = phone

        binding.apply {
            layoutDetails.visibility = View.VISIBLE
            layoutPatientSelect.visibility = View.GONE
            //Set Info
            tvPatientId.text = "User ID: $bp"
            tvPatientName.text = patientName
            tvPatientGender.text = patientGender
            tvPatientBloodGroup.text = bloodGroup
            tvPatientAge.text = patientAge
            tvPatientPhone.text = patientPhone
        }
    }

    private fun setRecyclerView(dependents: MutableList<Dependents>) {
        val activity = activity
        if(activity != null){
            val adapter = AppointmentPatientSelectAdapter(dependents,  activity,this)
            binding.rvDependentsList.layoutManager = LinearLayoutManager(requireActivity())
            binding.rvDependentsList.isNestedScrollingEnabled = false
            binding.rvDependentsList.adapter = adapter
        }
    }

    private fun setShiftRadioListener() {
        binding.rbMorning.isChecked = true
        binding.rgVisitingType.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rb_morning -> {
                    Log.d(ContentValues.TAG, "setRadioListener: rb_new")
                    appointStartTime = "9am"
                    appointEndTime = "12pm"
                }

                R.id.rb_afternoon -> {
                    Log.d(ContentValues.TAG, "setRadioListener: rb_follow_up")
                    appointStartTime = "2pm"
                    appointEndTime = "5pm"
                }
            }
            requireActivity().invalidateOptionsMenu()
        }

    }

    private fun setRadioListener() {
        binding.rbNew.isChecked = true
        binding.rgVisitingType.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rb_new -> {
                    Log.d(ContentValues.TAG, "setRadioListener: rb_new")
                    visitingType = "New"
                }

                R.id.rb_follow_up -> {
                    Log.d(ContentValues.TAG, "setRadioListener: rb_follow_up")
                    visitingType = "Follow-Up"
                }

                R.id.rb_report_show -> {
                    Log.d(ContentValues.TAG, "setRadioListener: rb_report_show")
                    visitingType = "Report Show"
                }
            }
            requireActivity().invalidateOptionsMenu()
        }


    }

    @SuppressLint("SetTextI18n")
    override fun onSelectDependent(dependents: Dependents, pos: Int) {
        if (dependents.regNo != null) {
            binding.apply {
                layoutDetails.visibility = View.VISIBLE
                layoutPatientSelect.visibility = View.GONE
                //Set Info
                tvPatientId.text = "Patient ID: ${dependents.regNo}"
                patientType = 1
                patientID     = dependents.regNo
                patientName   = dependents.dpntName
                patientGender = dependents.gender
                bloodGroup    = dependents.bloodGroup
                patientAge    = dependents.dpntAge
                patientPhone  = dependents.dpntPhone


                tvPatientName.text       = patientName
                tvPatientGender.text     = patientGender
                tvPatientBloodGroup.text = bloodGroup
                tvPatientAge.text        = patientAge
                tvPatientPhone.text      = patientPhone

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

    private fun getDepartmentList() {
        Log.e("TAG", "getDepartmentList: Calling..........................")
        appointmentViewModel.getDepartmentList().observe(viewLifecycleOwner) {
            val list = it?.items
            val statusCode = it?.statusCode

            if (!list.isNullOrEmpty()) {
                department.addAll(list)
                Log.d("TAG", "getDepartmentList: $list")
            } else {
                var msg = "No Department Found"
                if(statusCode == 500){
                    msg = "Internal Server Error"
                }
                Snackbar.make(binding.root, msg, Snackbar.LENGTH_SHORT).show()
            }
            generateDepartmentList(department)
        }
    }

    private fun generateDepartmentList(departmentList: MutableList<Department?>) {
        try {
            val title = "Select Department"
            val c = Department()
            c.departmentID=(title)
            departmentList.add(0, c)
            val chalanAdapter = ArrayAdapter<Department>(
                requireActivity(),
                android.R.layout.simple_spinner_item,
                departmentList
            )
            chalanAdapter.setDropDownViewResource(android.R.layout.simple_spinner_item)
            binding.actvDepartment.apply {
                threshold = 1
                setAdapter(chalanAdapter)
            }
        } catch (e: Exception) {
            Log.e("TAG", "generateCustomerSpinner: " + e.message)
        }
    }


    private fun checkValidation() {
        var date = 0
        var timing = 0
        binding.apply {
            //Date
            if(TextUtils.isEmpty(tvAppointmentDate.text)){
                layoutAppointmentDateDepartment.apply {
                    error = "Please Pick Appointment Date"
                }
            }else{
                layoutAppointmentDateDepartment.apply {
                    error = null
                    date = 1
                }

            }
            //Time
            /*if(appointShift == "0"){
                layoutAppointmentTiming.apply {
                    error = "Please Select Shift(Timing)"
                }
            }else{
                layoutAppointmentTiming.apply {
                    error = null
                    timing = 1
                }

            }*/
            //Department
            /*if(TextUtils.isEmpty(selectedDepartment)){
                layoutDepartment.apply {
                    error = "Please Select Department"
                }
            }else{
                layoutDepartment.apply {
                    error = null
                }
            }*/
            if (date == 1) {// && timing == 1) {
                prepareAppointmentData()
            }
        }

    }

    private fun prepareAppointmentData() {
        selectedDepartment = binding.actvDepartment.text.toString()

        Log.d("TAG", "prepareAppointmentData: $appointStartTime - $appointEndTime.")

        val appointment = Appointment()

        appointment.patientId = patientID
        appointment.appointDate = binding.tvAppointmentDate.text.toString()
        appointment.visitingType = visitingType
        appointment.appointStartTime = ""//appointStartTime
        appointment.appointEndTime = ""//appointEndTime
        appointment.appointDocNo = ""
        appointment.enteredBy = "User"
        appointment.companyNo = "1"
        appointment.returnCode = ""
        appointment.returnText = ""

        /*appointment.appointDep = selectedDepartment
        appointment.patientType = patientType
        appointment.patientName = patientName
        appointment.patientGender = patientGender
        appointment.patientBloodGroup = bloodGroup
        appointment.patientAge = patientAge
        appointment.patientPhone = patientPhone*/

        Log.d("TAG", "prepareAppointmentData Appointment: $appointment")

        sendAppointmentRequest(appointment)

    }

    private fun sendAppointmentRequest(appointment : Appointment){
        appointmentViewModel.createAppointmentRequest(appointment).observe(viewLifecycleOwner){
            val statusCode = it?.returnCode ?: ""
            val message = it?.returnText ?: "No response"
            if (statusCode == "200") {
                Log.d(ContentValues.TAG,"sendAppointmentRequest: Appointment Created Successfully!! (msg: $message)")
                Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()//Snackbar
            } else {
                Log.d(ContentValues.TAG,"sendAppointmentRequest: Appointment Failed!! (msg: $message)")
                Snackbar.make(binding.root, message, BaseTransientBottomBar.LENGTH_SHORT).show()
            }
        }
    }


}