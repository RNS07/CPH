package ati.limited.cph.ui.settings

import android.content.ContentValues
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.lifecycle.ViewModelProvider
import ati.limited.cph.R
import ati.limited.cph.activity.login.LoginViewModel
import ati.limited.cph.databinding.DialogFragmentSettingsChangePassBinding
import ati.limited.cph.model.Password
import ati.limited.cph.utils.PrefUtils
import com.google.android.material.snackbar.BaseTransientBottomBar
import com.google.android.material.snackbar.Snackbar

class DialogFragmentChangePass: DialogFragment() {

    private lateinit var binding: DialogFragmentSettingsChangePassBinding

    private lateinit var settingsViewModel : SettingsViewModel

    private var newPass : String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialog)
        settingsViewModel = ViewModelProvider(this)[SettingsViewModel::class.java]
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = DialogFragmentSettingsChangePassBinding.inflate(inflater, container, false)

        binding.btnBack.setOnClickListener {
            dialog?.dismiss()
        }

        val oldPass = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_PASS)
        Log.d("TAG", "onCreateView: DialogFragmentChangePass Old Pass $oldPass")

        binding.apply {
            etOldPass.addTextChangedListener(object : TextWatcher{
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

                }
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    Log.d("TAG", "onTextChanged: $s")
                    if (oldPass == s.toString()){
                        Log.d("TAG", "onTextChanged: yes!==!")
                        binding.etNewPass.isEnabled = true
                        binding.etConfirmNewPass.isEnabled = true
                        //layoutNewPass.visibility = View.VISIBLE
                        //layoutOldPass.visibility = View.GONE
                    } else {
                        //layoutNewPass.visibility = View.GONE
                        //layoutOldPass.visibility = View.VISIBLE
                    }
                }
                override fun afterTextChanged(s: Editable?) {

                }
            })

            etNewPass.addTextChangedListener(object : TextWatcher{
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

                }
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    val newPass: String = etNewPass.text.toString()
                    if(newPass.contains(" ")){
                        newPassLayout.apply {
                            error = "Password can not contain space!"
                            isErrorEnabled = true
                        }
//                    return@setOnClickListener
                    }else{
                        newPassLayout.apply {
                            error = ""
                            isErrorEnabled = false
                        }
                    }
                }
                override fun afterTextChanged(s: Editable?) {

                }
            })

            etConfirmNewPass.addTextChangedListener(object : TextWatcher{
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

                }
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    val confirmPass: String = etConfirmNewPass.text.toString()
                    if(confirmPass.contains(" ")){
                        newPassLayout.apply {
                            error = "Password can not contain space!"
                            isErrorEnabled = true
                        }
                        //return@setOnClickListener
                    }else{
                        newPassLayout.apply {
                            error = ""
                            isErrorEnabled = false
                        }
                    }

                    //
                    if(confirmPass == etNewPass.text.toString() && confirmPass.length > 3){
                        layoutButton.visibility = View.VISIBLE
                    } else {
                        layoutButton.visibility = View.GONE
                    }
                }
                override fun afterTextChanged(s: Editable?) {

                }
            })

            btnConfirm.setOnClickListener {
                var oldCheck = 0
                val newPass: String = etNewPass.text.toString()
                val confirmPass: String = etConfirmNewPass.text.toString()
                //NewPass - Check
                if(newPass.length < 4){
                    newPassLayout.apply {
                        error = "Password must be minimum 4 character."
                        isErrorEnabled = true
                    }
                    return@setOnClickListener
                }

                if(newPass.contains(" ")) {
                    newPassLayout.apply {
                        error = "Password can not contain space!"
                        isErrorEnabled = true
                    }
                    return@setOnClickListener
                } else{
                    newPassLayout.apply {
                        error = ""
                        isErrorEnabled = false
                    }
                }
                //Confirm NewPass - Check
                if(confirmPass.contains(" ")) {
                    confirmNewPassLayout.apply {
                        error = "Password can not contain space!"
                        isErrorEnabled = true
                    }
                    return@setOnClickListener
                } else{
                    confirmNewPassLayout.apply {
                        error = ""
                        isErrorEnabled = false
                    }
                }

                if(confirmPass != newPass){
                    confirmNewPassLayout.apply {
                        error = "Password does not match!"
                        isErrorEnabled = true
                    }
                    return@setOnClickListener
                } else {
                    confirmNewPassLayout.apply {
                        oldCheck = 1
                        error = ""
                        isErrorEnabled = false
                    }
                }


                if (oldCheck == 1) {
                    changePassword()
                }

            }

            btnCancel.setOnClickListener {
                dialog?.dismiss()
            }
        }

        return binding.root
    }

    private fun changePassword() {
        //After All validation checking
        val empID   = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_BP_NO)

        val password = Password()
        password.employeeID  = empID
        password.oldPassword = (binding.etOldPass as TextView).text.toString()
        password.newPassword = binding.etConfirmNewPass.text.toString()
        password.returnCode  = ""
        password.returnText  = ""

        newPass = password.newPassword

        Log.d(ContentValues.TAG, "changePassword Password: $password")

        sendPasswordChangeRequest(password)
    }

    private fun sendPasswordChangeRequest(password : Password){

        settingsViewModel.passChange(password).observe(viewLifecycleOwner){
            val statusCode = it?.returnCode ?: ""
            val message = it?.returnText ?: "No response"
            if (statusCode == "200") {
                PrefUtils.init(requireContext()).saveStringData(PrefUtils.PREF_USER_PASS, newPass)

                Toast.makeText(requireContext(),message,Toast.LENGTH_LONG).show()
                Log.d(ContentValues.TAG,"sendPasswordChangeRequest: Password Changed Successfully (New Password : $newPass & msg: $message)")
                //Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()//Snackbar
                dismiss()
            } else {
                Log.d(ContentValues.TAG,"sendPasswordChangeRequest: Password Change Failed (msg: $message)")
                //Snackbar.make(binding.root, message, BaseTransientBottomBar.LENGTH_SHORT).show()
                Toast.makeText(requireContext(),message,Toast.LENGTH_LONG).show()
            }
        }
    }

}