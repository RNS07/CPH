package ati.limited.cph.ui.home

import android.annotation.SuppressLint
import android.content.ContentValues.TAG
import android.os.Bundle
import android.util.Log
import android.view.*
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import ati.limited.cph.R
import ati.limited.cph.databinding.FragmentHomeBinding
import ati.limited.cph.ui.notification.fragment.NotificationDialogFragment
import ati.limited.cph.ui.settings.DialogFragmentSettings
import ati.limited.cph.utils.PrefUtils

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding

    @SuppressLint("ResourceType", "SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        //ViewModel

        setHasOptionsMenu(true)

        binding = FragmentHomeBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val accName = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_NAME)
        val accType = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_ACCOUNT_TYPE)
        //val accAccess = PrefUtils.init(requireContext()).getIntData(PrefUtils.PREF_ACC_ACCESS)
        val accID = PrefUtils.init(requireContext()).getIntData(PrefUtils.PREF_USER_ID)
        val switchStatus = PrefUtils.init(requireContext()).getBoolData(PrefUtils.PREF_SWITCH_STATUS)

        Log.d(TAG, "onCreateView: switchStatus $switchStatus")

        //Log.d(TAG, "onCreateView HomeFragment: accType $accType, accAccess $accAccess, loggedInAcc $loggedInAcc")

        binding.apply {
            tvWelcome.text = "${getString(R.string.welcome)}, $accName!"

            /*if (accAccess == 0) {
                btnAccounts.visibility = View.GONE
            } else {
                btnAccounts.visibility = View.VISIBLE
            }*/

            if(!switchStatus) {
                btnBackToMainAccount.visibility = View.GONE
            } else {
                btnBackToMainAccount.visibility = View.VISIBLE
            }

            btnProfile.setOnClickListener {
                findNavController().navigate(R.id.nav_profile)
            }
            btnAccounts.setOnClickListener {
                findNavController().navigate(R.id.nav_accounts)
            }
            btnDashboard.setOnClickListener {
                findNavController().navigate(R.id.nav_dashboard)
            }
            btnReq.setOnClickListener {
                //findNavController().navigate(R.id.nav_request_appointment)
                findNavController().navigate(R.id.nav_appointment)
            }
            btnStatus.setOnClickListener {
                findNavController().navigate(R.id.nav_appointment_status)
            }
            btnLab.setOnClickListener {
                findNavController().navigate(R.id.nav_lab_report)
            }

            btnBackToMainAccount.setOnClickListener {
                val a = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_LOGGED_IN_ACC)
                Log.d(TAG, "onCreateView btnBackToMainAccount: $a")
                switchToMainAccount()
            }
        }

        return root
    }

    /*private fun dependentAccount() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(R.string.dependent_acc_title)
        builder.setMessage(R.string.dependent_acc_msg)
        builder.setPositiveButton(R.string.close) { dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }*/

    private fun switchToMainAccount() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(R.string.switch_warning)
        builder.setMessage(R.string.switch_msg)
        builder.setPositiveButton(R.string.switch_) { _, _ ->
            val a = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_LOGGED_IN_ACC)
            when (PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_LOGGED_IN_ACC)) {
                "1000" -> {//Tanvir
                    PrefUtils.init(requireContext()).saveStringData(PrefUtils.PREF_ACCOUNT_TYPE, "S")
                    PrefUtils.init(requireContext()).saveStringData(PrefUtils.PREF_USER_NAME, "Saleh Mohammed Tanvir")
                    PrefUtils.init(requireContext()).saveStringData(PrefUtils.PREF_USER_ROLE, "PPM")
                    PrefUtils.init(requireContext()).saveIntData(PrefUtils.PREF_USER_ID, 123000)
                    Log.d(TAG, "switchToMainAccount: Tanvir $a")
                }
                "1002" -> {//Asif
                    PrefUtils.init(requireContext()).saveStringData(PrefUtils.PREF_ACCOUNT_TYPE, "D")
                    PrefUtils.init(requireContext()).saveStringData(PrefUtils.PREF_USER_NAME, "Mohammed Asif Bin Saleh")
                    PrefUtils.init(requireContext()).saveStringData(PrefUtils.PREF_USER_ROLE, "Dependent Account")
                    PrefUtils.init(requireContext()).saveIntData(PrefUtils.PREF_USER_ID, 123002)
                    Log.d(TAG, "switchToMainAccount: Asif $a")
                }
                else -> {//Rehana
                    Log.d(TAG, "switchToMainAccount: Actually Not Possible")
                }
            }
            PrefUtils.init(requireContext()).saveBoolData(PrefUtils.PREF_SWITCH_STATUS, false)
            PrefUtils.init(requireContext()).saveIntData(PrefUtils.PREF_ACC_ACCESS, 1)

            //val loggedInAcc = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_LOGGED_IN_ACC)
            //PrefUtils.init(requireContext()).saveStringData(PrefUtils.PREF_USER_ACC_NO, loggedInAcc)
            //PrefUtils.init(requireContext()).saveStringData(PrefUtils.PREF_ACCOUNT_TYPE, "S")
            //PrefUtils.init(requireContext()).saveStringData(PrefUtils.PREF_USER_ACC_NO, "000")
            //PrefUtils.init(requireContext()).saveStringData(PrefUtils.PREF_USER_NAME, accName)

            reFresh()
        }
        builder.setNegativeButton(R.string.close) { dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }

    override fun onCreateOptionsMenu(menu: Menu, inflater: MenuInflater) {
        inflater.inflate(R.menu.notification, menu)
        inflater.inflate(R.menu.settings, menu)

        val item = menu.findItem(R.id.menu_notification)
        val notificationView = item.actionView as RelativeLayout
        notificationView.setOnClickListener {
            val dialog = NotificationDialogFragment()
            dialog.show(parentFragmentManager, "")
        }
        val tvBadge = notificationView.findViewById<TextView>(R.id.tv_badge)
        val bt = 3//PrefUtils.init(requireContext()).getIntData(PrefUtils.PREF_NOTIFICATION_UNREAD)
        tvBadge.text = bt.toString()
        if (bt == 0){
            tvBadge.visibility = View.GONE
        }

        super.onCreateOptionsMenu(menu, inflater)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when(item.itemId){
            R.id.action_settings ->{
                val dialog = DialogFragmentSettings()
                dialog.show(parentFragmentManager, "")
            }
            /*R.id.menu_notification ->{
                val dialog = NotificationDialogFragment()
                dialog.show(parentFragmentManager, "")
            }*/
        }
        return false
    }

    private fun reFresh() {
        val requireActivity = requireActivity()
        requireActivity.finish()
        requireActivity.overridePendingTransition(0, 0)
        startActivity(requireActivity.intent)
        requireActivity.overridePendingTransition(0, 0)
    }
}