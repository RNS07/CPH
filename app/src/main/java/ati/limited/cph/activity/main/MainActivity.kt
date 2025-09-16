package ati.limited.cph.activity.main

import android.content.ContentValues.TAG
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import com.google.android.material.navigation.NavigationView
import androidx.navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import androidx.drawerlayout.widget.DrawerLayout
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.NavController
import ati.limited.cph.R
import ati.limited.cph.activity.login.LoginActivity
import ati.limited.cph.databinding.ActivityMainBinding
import ati.limited.cph.utils.DialogUtils
import ati.limited.cph.utils.DialogUtils.Companion.takeUserDecision
import ati.limited.cph.utils.LocaleUtils.Companion.updateBaseContextLocale
import ati.limited.cph.utils.PrefUtils
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions

class MainActivity : AppCompatActivity() {

    private lateinit var appBarConfiguration: AppBarConfiguration
    private lateinit var binding: ActivityMainBinding
    private var containerNavHost : Fragment? = null
    private lateinit var navController : NavController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setSupportActionBar(binding.appBarMain.toolbar)

        /*binding.appBarMain.fab.setOnClickListener { view ->
            Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                .setAction("Action", null).show()
        }*/

        val drawerLayout: DrawerLayout = binding.drawerLayout
        val navView: NavigationView = binding.navView
        navController = findNavController(R.id.nav_host_fragment_content_main)

        containerNavHost = supportFragmentManager.findFragmentById(R.id.nav_host_fragment_content_main)

        appBarConfiguration = AppBarConfiguration(
            setOf(
                R.id.nav_home,
                R.id.nav_dashboard,
                R.id.nav_profile,
                R.id.nav_accounts,
                R.id.nav_appointment,
                R.id.nav_request_appointment,
                R.id.nav_appointment_status,
                R.id.nav_lab_report,
                R.id.nav_logout
            ), drawerLayout
        )

        val view = navView.menu
        val logout = view.findItem(R.id.nav_logout)
        logout.setOnMenuItemClickListener {
            logoutAlert()
            false
        }

        val headView = navView.getHeaderView(0)

        val tvUserName = headView.findViewById<TextView>(R.id.nh_tv_user_name)
        val tvUserRole = headView.findViewById<TextView>(R.id.nh_tv_user_role)
        //val tvUserDesig = headView.findViewById<TextView>(R.id.tv_user_designation)
        val tvUserDep = headView.findViewById<TextView>(R.id.tv_user_department)

        //val navProfile = view.findItem(R.id.nav_profile)
        val navAccounts = view.findItem(R.id.nav_accounts)

        val photo = PrefUtils.init(applicationContext).getStringData(PrefUtils.PREF_USER_PHOTO)
        val userName = PrefUtils.init(applicationContext).getStringData(PrefUtils.PREF_USER_NAME)
        val rank = PrefUtils.init(applicationContext).getStringData(PrefUtils.PREF_USER_RANK)
        val unit = PrefUtils.init(applicationContext).getStringData(PrefUtils.PREF_USER_UNIT)

        val accType = PrefUtils.init(applicationContext).getStringData(PrefUtils.PREF_ACCOUNT_TYPE)
        val accAccess = PrefUtils.init(applicationContext).getIntData(PrefUtils.PREF_ACC_ACCESS)
        val role = PrefUtils.init(applicationContext).getStringData(PrefUtils.PREF_USER_ROLE)

        tvUserName.text = userName
        tvUserRole.text = rank
        tvUserDep.text = unit


        Log.d(TAG,  "Main Activity onCreate: accType $accType, userName $userName, role $role")

        val ivUserPhoto = headView.findViewById<ImageView>(R.id.iv_user_photo)
        Glide.with(applicationContext)
            .load(photo)
            .apply(RequestOptions.circleCropTransform())
            .error(R.mipmap.policeman)
            .into(ivUserPhoto)

        if (accType == "D") {
            ivUserPhoto.visibility = View.INVISIBLE
            //tvUserDesig.visibility = View.GONE
            tvUserDep.visibility = View.GONE
            //navProfile.isVisible = false
            tvUserRole.text = getString(R.string.dep_acc)
            //navAccounts.isVisible = accAccess != 0
        } else {
            //navAccounts.isVisible = true
        }


        //





        setupActionBarWithNavController(navController, appBarConfiguration)
        navView.setupWithNavController(navController)
    }

    private fun logoutAlert(){
        val title = "Logout Alert!"
        val description = "Do you want to logout from this session?"
        val logout = "Logout"
        DialogUtils.let{
            this.takeUserDecision(title, description, logout, null, object  : DialogUtils.DecisionListener{
                override fun onTakeDecision(isPositiveClick: Boolean) {
                    if(isPositiveClick){
                        PrefUtils.init(applicationContext).saveStringData(PrefUtils.PREF_REMEMBER_ME, PrefUtils.REMEMBER_ME_NO)
                        val intent = Intent(this@MainActivity, LoginActivity::class.java)
                        startActivity(intent)
                        finish()
                    }
                }
            })
        }
    }

    override fun attachBaseContext(newBase: Context?) {
        super.attachBaseContext(updateBaseContextLocale(newBase ?: applicationContext))
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        // Inflate the menu; this adds items to the action bar if it is present.
        menuInflater.inflate(R.menu.main, menu)
        return true
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(R.id.nav_host_fragment_content_main)
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }
}