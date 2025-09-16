package ati.limited.cph.activity.login

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import ati.limited.cph.activity.main.MainActivity
import ati.limited.cph.databinding.ActivityLoginBinding
import ati.limited.cph.model.UserDetails
import ati.limited.cph.model.UserParam
import ati.limited.cph.utils.LocaleUtils
import ati.limited.cph.utils.PrefUtils
import com.google.android.material.snackbar.Snackbar
import com.google.gson.Gson

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: LoginViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        viewModel = ViewModelProvider(this)[LoginViewModel::class.java]
        setContentView(binding.root)

        initUI()
        setLanguage()

        // If already logged in with remember me
        val rememberMe = PrefUtils.init(applicationContext).getStringData(PrefUtils.PREF_REMEMBER_ME)
        if (rememberMe == PrefUtils.REMEMBER_ME_YES) {
            navigateToMain()
        } else {
            setupLoginButton()
        }

        supportActionBar?.hide()
    }

    private fun initUI() {
        binding.apply {
            etUserName.setText("BP7913050131")
            etPassword.setText("1234")

            textSignUp.setOnClickListener { DialogFragmentSignUp().show(supportFragmentManager, "") }
            btnSignUp.setOnClickListener { DialogFragmentSignUp().show(supportFragmentManager, "") }
        }
    }

    private fun setupLoginButton() {
        binding.btnLogin.setOnClickListener {
            //Temp
            saveDummyUserData()
            if (binding.rememberCBox.isChecked) {
                PrefUtils.init(applicationContext)
                    .saveStringData(PrefUtils.PREF_REMEMBER_ME, PrefUtils.REMEMBER_ME_YES)
            }

            navigateToMain()

            //Off Because Service is off...
            /*val userName = binding.etUserName.text.toString().trim()
            val password = binding.etPassword.text.toString().trim()

            if (userName.isEmpty() || password.isEmpty()) {
                Snackbar.make(binding.root, "Please enter username and password", Snackbar.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            binding.progressbar.visibility = View.VISIBLE
            PrefUtils.init(applicationContext).saveBoolData(PrefUtils.PREF_SWITCH_STATUS, false)
            PrefUtils.init(applicationContext).saveStringData(PrefUtils.PREF_USER_PASS, password)

            val param = UserParam().apply {
                P_LOGIN_ID = userName
                P_PASSWORD = password
            }

            handleLoginResponse(param)*/
        }
    }

    private fun handleLoginResponse(param: UserParam) {
        viewModel.userLogin(param).observe(this) { response ->
            binding.progressbar.visibility = View.GONE

            if (response?.prtrntext == "Success!") {
                saveUserData(response.prtrninfo)

                if (binding.rememberCBox.isChecked) {
                    PrefUtils.init(applicationContext)
                        .saveStringData(PrefUtils.PREF_REMEMBER_ME, PrefUtils.REMEMBER_ME_YES)
                }

                navigateToMain()
            } else {
                Log.d("LoginActivity", "Login failed")
                Snackbar.make(binding.root, "Login failed, please try again", Snackbar.LENGTH_SHORT).show()
            }
        }
    }

    private fun saveUserData(userDetails: List<UserDetails>?) {
        if (userDetails.isNullOrEmpty()) return
        val details = userDetails[0]
        val context = applicationContext
        val pref = PrefUtils.init(context)

        pref.saveStringData(PrefUtils.PREF_USER_BP_NO, details.employeeCode)
        pref.saveStringData(PrefUtils.PREF_USER_NAME, details.employeeNameEn)
        pref.saveStringData(PrefUtils.PREF_USER_DOB, details.dob)
        pref.saveStringData(PrefUtils.PREF_USER_DOJ, details.doj)
        pref.saveStringData(PrefUtils.PREF_USER_B_GROUP, details.bGroup)
        pref.saveStringData(PrefUtils.PREF_USER_AGE, details.age)
        pref.saveStringData(PrefUtils.PREF_USER_NID, details.nationalid)
        pref.saveStringData(PrefUtils.PREF_USER_GENDER, details.gender)
        pref.saveStringData(PrefUtils.PREF_USER_MOBILE, details.phone)
        pref.saveStringData(PrefUtils.PREF_USER_RANK, details.rankName)
        pref.saveStringData(PrefUtils.PREF_USER_UNIT, details.currentUnitName)
        pref.saveStringData(PrefUtils.PREF_USER_FATHER, details.fathername)
        pref.saveStringData(PrefUtils.PREF_USER_MOTHER, details.mothername)
        pref.saveStringData(PrefUtils.PREF_USER_REG_NO, details.regNo)
        pref.saveStringData(PrefUtils.PREF_USER_PHOTO, details.photo)

        // Save dependents
        val dependentTxt = if (details.dependents.isNotEmpty()) Gson().toJson(details.dependents) else ""
        pref.saveStringData(PrefUtils.PREF_DEPENDENT_INFO, dependentTxt)

        // Save addresses
        val addressTxt = if (details.empaddress.isNotEmpty()) Gson().toJson(details.empaddress) else ""
        pref.saveStringData(PrefUtils.PREF_ADDRESS_INFO, addressTxt)
    }

    private fun saveDummyUserData() {
        val context = applicationContext
        val pref = PrefUtils.init(context)

        // Dummy user details
        val dummyUser = UserDetails(
            employeeCode = "BP0000000001",
            employeeNameEn = "Rokib Rahman",
            dob = "1997-01-01",
            doj = "2020-01-01",
            bGroup = "O+",
            age = "28",
            nationalid = "1234567890",
            gender = "Male",
            phone = "01700000000",
            rankName = "Captain",
            currentUnitName = "Unit X",
            fathername = "Mr. Amin",
            mothername = "Mrs. Amin",
            regNo = "REG123456",
            photo = "https://example.com/photo.jpg",
            empaddress = arrayListOf(),
            dependents = arrayListOf()
        )

        pref.saveStringData(PrefUtils.PREF_USER_BP_NO, dummyUser.employeeCode)
        pref.saveStringData(PrefUtils.PREF_USER_NAME, dummyUser.employeeNameEn)
        pref.saveStringData(PrefUtils.PREF_USER_DOB, dummyUser.dob)
        pref.saveStringData(PrefUtils.PREF_USER_DOJ, dummyUser.doj)
        pref.saveStringData(PrefUtils.PREF_USER_B_GROUP, dummyUser.bGroup)
        pref.saveStringData(PrefUtils.PREF_USER_AGE, dummyUser.age)
        pref.saveStringData(PrefUtils.PREF_USER_NID, dummyUser.nationalid)
        pref.saveStringData(PrefUtils.PREF_USER_GENDER, dummyUser.gender)
        pref.saveStringData(PrefUtils.PREF_USER_MOBILE, dummyUser.phone)
        pref.saveStringData(PrefUtils.PREF_USER_RANK, dummyUser.rankName)
        pref.saveStringData(PrefUtils.PREF_USER_UNIT, dummyUser.currentUnitName)
        pref.saveStringData(PrefUtils.PREF_USER_FATHER, dummyUser.fathername)
        pref.saveStringData(PrefUtils.PREF_USER_MOTHER, dummyUser.mothername)
        pref.saveStringData(PrefUtils.PREF_USER_REG_NO, dummyUser.regNo)
        pref.saveStringData(PrefUtils.PREF_USER_PHOTO, dummyUser.photo)

        // Save dependents (empty for dummy)
        pref.saveStringData(PrefUtils.PREF_DEPENDENT_INFO, "")

        // Save addresses (empty for dummy)
        pref.saveStringData(PrefUtils.PREF_ADDRESS_INFO, "")
    }


    private fun navigateToMain() {
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        }
        startActivity(intent)
        finish()
    }

    override fun attachBaseContext(newBase: Context?) {
        super.attachBaseContext(LocaleUtils.updateBaseContextLocale(newBase ?: applicationContext))
    }

    private fun setLanguage() {
        val locale = PrefUtils.init(applicationContext).getStringData(PrefUtils.PREF_LANGUAGE)

        binding.apply {
            rbBan.isChecked = locale == PrefUtils.BN
            rbEng.isChecked = locale != PrefUtils.BN

            rbBan.visibility = if (locale == PrefUtils.BN) View.GONE else View.VISIBLE
            rbEng.visibility = if (locale == PrefUtils.BN) View.VISIBLE else View.GONE

            rbEng.setOnClickListener {
                PrefUtils.init(applicationContext).saveStringData(PrefUtils.PREF_LANGUAGE, PrefUtils.EN)
                refreshActivity()
            }
            rbBan.setOnClickListener {
                PrefUtils.init(applicationContext).saveStringData(PrefUtils.PREF_LANGUAGE, PrefUtils.BN)
                refreshActivity()
            }
        }
    }

    private fun refreshActivity() {
        finish()
        overridePendingTransition(0, 0)
        startActivity(intent)
        overridePendingTransition(0, 0)
    }

    override fun onBackPressed() {
        moveTaskToBack(true)
    }
}
