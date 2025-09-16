package ati.limited.cph.ui.dependents

import android.content.ContentValues
import android.os.Bundle
import android.text.TextUtils
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import ati.limited.cph.R
import ati.limited.cph.databinding.DialogFragmentAccountAddBinding
import ati.limited.cph.model.Dependents
import ati.limited.cph.utils.ExtraUtils.Companion.isMobIsBDNo
import ati.limited.cph.utils.PrefUtils
import com.dil.sr.utils.DateTimeUtils

class AddAccountDialogFragment : DialogFragment() {

    private lateinit var binding: DialogFragmentAccountAddBinding

    private var relationship : String ?= null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = DialogFragmentAccountAddBinding.inflate(inflater, container, false)

        binding.apply {

            btnCancel.setBackgroundColor(ContextCompat.getColor(root.context, R.color.baseColor))
            btnAddAccount.setBackgroundColor(ContextCompat.getColor(root.context, R.color.green))

            spDependentRelation.apply {
                val audits = resources.getStringArray(R.array.relationships_array)
                val arrayAdapter = ArrayAdapter(context, android.R.layout.select_dialog_item, audits)
                setAdapter(arrayAdapter)
                onItemClickListener = AdapterView.OnItemClickListener { parent, _, position, _ ->
                    if (position > 0){
                        relationship = parent?.adapter?.getItem(position) as? String
                    }
                }
                Log.d("TAG", "onItemSelected selectedType selectedType: $relationship ")
            }

            btnCalender.setOnClickListener{
                DateTimeUtils.datePicker(
                    requireActivity(),
                    DateTimeUtils.RestrictionType.DAY,
                    -1,
                    0,
                    object : DateTimeUtils.DateTimeListener {
                        override fun onDateTimeSet(time: String?, date: String?) {
                            val selectedDt = DateTimeUtils.changeDateFormatAsStr(
                                date,
                                "dd-MM-yyyy",
                                "dd MMM, yyyy"
                            )
                            tvDateOfBirth.text = selectedDt
                        }
                    })
            }

            btnCancel.setOnClickListener {
                dismiss()
            }

            btnClose.setOnClickListener {
                dismiss()
            }

            btnAddAccount.setOnClickListener {
                /*val dialog = DialogFragmentOTP()
                dialog.show(parentFragmentManager, "")*/
                sendUserAccountInfo()
            }
        }

        return binding.root
    }

    //SendUserInfo
    private fun sendUserAccountInfo() {

        validation()

        //val parentBP = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_PARENT_BP)

        val relative = Dependents()
        /*relative.relativenameen = (binding.etUserName as TextView).text.toString()
        relative.password = (binding.etConfirmPassword as TextView).text.toString()
        relative.accountType = "Dependent"
        //user.bpNo = "0 [Dependent]"
        //user.parentBP = parentBP
        relative.relationtype = relationship
        //user.designation = "None [Dependent Account]"
        relative.dob = binding.tvDateOfBirth.text.toString()
        relative.contactno = (binding.etPhnNo as TextView).text.toString()
        relative.bloodgroup = (binding.etBloodGroup as TextView).text.toString()*/
        //user.NIDNo = "-"
        //user.NIDText = "-"

        Log.d(ContentValues.TAG, "sendUserAccountInfo Dependent Account: $relative")
    }

    private fun validation() {
        binding.apply {
            //Error for userName:
            if(TextUtils.isEmpty(etUserName.text)){
                layoutUserName.apply {
                    error = "Please Enter User Name"
                }
            }else{
                layoutUserName.apply {
                    error = null
                }
            }

            //Error for selecting relation:
            val selectedRelation = if (TextUtils.isEmpty(relationship)) null else relationship
            if (selectedRelation == null) {
                layoutRelation.error = "Please Select Relationship"
            } else {
                layoutRelation.error = ""
            }

            //Error for DoB:
            if(TextUtils.isEmpty(tvDateOfBirth.text)){
                layoutDob.apply {
                    error = "Please Enter User's Date of Birth"
                }
            }else{
                layoutDob.apply {
                    error = null
                }
            }

            //Error for phn:
            //val phnNo: String = etPhnNo.text.toString()
            val phnNo = if(etPhnNo.text == null)  "" else etPhnNo.text.toString()
            if(TextUtils.isEmpty(phnNo)){
                layoutPhnNo.apply {
                    error = "Please Enter New Account User Mobile No"
                }
            }else if(!isMobIsBDNo(phnNo)){
                layoutPhnNo.apply {
                    error = "Mobile number is not valid!"
            }
            }  else{
                layoutPhnNo.apply {
                    error = null
                }
            }

            //Error for Blood Group:
            if(TextUtils.isEmpty(etBloodGroup.text)){
                layoutBloodGroup.apply {
                    error = "Please Enter User Blood Group"
                }
            }else{
                layoutBloodGroup.apply {
                    error = null
                }
            }

            //Error for Password & Confirm Password:
            val pass = if(etSetPassword.text == null)  "" else etSetPassword.text.toString()
            val conPass = if(etConfirmPassword.text == null)  "" else etConfirmPassword.text.toString()
            //Password
            if(TextUtils.isEmpty(pass)){
                layoutPass.apply {
                    error = "Please Set Password of New Account"
                }
            }else{
                layoutPass.apply {
                    error = null
                }
            }
            //Confirm Password
            if(TextUtils.isEmpty(conPass) || conPass != pass){
                layoutConPass.apply {
                    error = "Password Do Not Match"
                }
            }else{
                layoutConPass.apply {
                    error = null
                }
            }

            //CheckUserPassword
            val userPass = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_PASS)
            val chkPass = if(etUserPassword.text == null)  "" else etUserPassword.text.toString()
            if(TextUtils.isEmpty(chkPass)){
                layoutCheckPass.apply {
                    error = "Please Enter Parent Account Password"
                }
            }else if(chkPass != userPass){
                layoutCheckPass.apply {
                    error = "Parent Account Password Do Not Match"
                }
            }  else{
                layoutCheckPass.apply {
                    error = null
                }
            }
        }

    }


}