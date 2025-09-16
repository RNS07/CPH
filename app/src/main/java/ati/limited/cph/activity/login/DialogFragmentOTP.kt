package ati.limited.cph.activity.login

import android.content.ContentValues
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import ati.limited.cph.R
import ati.limited.cph.activity.main.MainActivity
import ati.limited.cph.databinding.DialogFragmentOtpBinding

class DialogFragmentOTP: DialogFragment() {
    private lateinit var binding: DialogFragmentOtpBinding

    private var otpT1 : Int = 0
    private var otpT2 : Int = 0
    private var otpT3 : Int = 0
    private var otpT4 : Int = 0
    private var otpT5 : Int = 0
    private var otpT6 : Int = 0

    private var activationCode : Int = 123456

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = DialogFragmentOtpBinding.inflate(inflater, container, false)

        binding.apply {
            otpBox1.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (otpBox1.text.length == 1) otpBox2.requestFocus()
                }
                override fun afterTextChanged(s: Editable?) {}
            })
            otpBox2.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (otpBox2.text.length == 1) otpBox3.requestFocus()
                    if (otpBox2.text.isEmpty()) otpBox1.requestFocus()
                }
                override fun afterTextChanged(s: Editable?) {}
            })
            otpBox3.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (otpBox3.text.length == 1) otpBox4.requestFocus()
                    if (otpBox3.text.isEmpty()) otpBox2.requestFocus()
                }
                override fun afterTextChanged(s: Editable?) {}
            })
            otpBox4.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (otpBox4.text.length == 1) otpBox5.requestFocus()
                    if (otpBox4.text.isEmpty()) otpBox3.requestFocus()
                }
                override fun afterTextChanged(s: Editable?) {}
            })
            otpBox5.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (otpBox5.text.length == 1) otpBox6.requestFocus()
                    if (otpBox5.text.isEmpty()) otpBox4.requestFocus()
                }
                override fun afterTextChanged(s: Editable?) {}
            })
            otpBox6.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    if (otpBox6.text.isEmpty()) otpBox5.requestFocus()
                }
                override fun afterTextChanged(s: Editable?) {}
            })

            btnVerify.setOnClickListener {
                otpT1 = otpBox1.text.toString().toInt()
                otpT2 = otpBox2.text.toString().toInt()
                otpT3 = otpBox3.text.toString().toInt()
                otpT4 = otpBox4.text.toString().toInt()
                otpT5 = otpBox5.text.toString().toInt()
                otpT6 = otpBox6.text.toString().toInt()
                otpVerification()
            }
        }

        return binding.root
    }

    private fun otpVerification() {
        val input = (otpT1 * 100000) + (otpT2 * 10000) + (otpT3 * 1000) + (otpT4 * 100) + (otpT5 * 10) + otpT6
        Log.d(ContentValues.TAG, "otpVerification input: $input & activationCode: $activationCode")

        if (input == activationCode) {
            accountVerified()
            Toast.makeText(requireContext(),"Account Created Successfully", Toast.LENGTH_SHORT).show()
        } else {
            clearOTPField()
            //Snackbar.make(binding.root, "Wrong Verification Code!!", Snackbar.LENGTH_LONG).setBackgroundTint(Color.BLUE).show()
            Toast.makeText(requireContext(),"Wrong Verification Code!!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun clearOTPField() {
        binding.apply {
            otpBox1.text.clear()
            otpBox2.text.clear()
            otpBox3.text.clear()
            otpBox4.text.clear()
            otpBox5.text.clear()
            otpBox6.text.clear()
        }
    }

    private fun accountVerified() {
        val intent = Intent(requireActivity(), MainActivity::class.java)
        startActivity(intent)
    }

}