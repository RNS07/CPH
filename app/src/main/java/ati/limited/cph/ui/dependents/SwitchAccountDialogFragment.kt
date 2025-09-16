package ati.limited.cph.ui.dependents

import android.content.ContentValues.TAG
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import ati.limited.cph.databinding.DialogFragmentSwitchAccountBinding
import ati.limited.cph.model.Dependents
import ati.limited.cph.utils.PrefUtils

class SwitchAccountDialogFragment: DialogFragment() {

    private lateinit var binding: DialogFragmentSwitchAccountBinding

    private var account : Dependents? = null

    fun init(account: Dependents){
        this.account = account
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = DialogFragmentSwitchAccountBinding.inflate(inflater, container, false)

        val accName = account?.dpntName
        val accID = ""//account?
        val accAccess = ""//account?.accAccess
        val accType = ""//account?.accountType
        //val billStatus = account?.billStatus
        //val costAmount = account?.costAmount
        //val costList = account?.cost

        Log.d(TAG, "onCreateView SwitchAccountDialogFragment: accName $accName, accID $accID, accAccess $accAccess & accType $accType")

        binding.apply {
            tvDepAccName.text = accName

            btnClose.setOnClickListener {
                dialog?.dismiss()
            }

            btnConfirm.setOnClickListener {
                //PrefUtils.init(requireContext()).saveBoolData(PrefUtils.PREF_SWITCH_STATUS, true)
                PrefUtils.init(requireContext()).saveStringData(PrefUtils.PREF_ACCOUNT_TYPE, accType)
                PrefUtils.init(requireContext()).saveStringData(PrefUtils.PREF_USER_NAME, accName)
                //PrefUtils.init(requireContext()).saveIntData(PrefUtils.PREF_USER_ID, accID!!)
                //PrefUtils.init(requireContext()).saveBoolData(PrefUtils.PREF_SWITCH_STATUS, true)
                /*if (accAccess == 1) {
                    PrefUtils.init(requireContext()).saveIntData(PrefUtils.PREF_ACC_ACCESS, 1)
                } else {
                    PrefUtils.init(requireContext()).saveIntData(PrefUtils.PREF_ACC_ACCESS, 0)
                }*/

                reFresh()
            }
        }
        return binding.root
    }

    private fun reFresh() {
        val requireActivity = requireActivity()
        requireActivity.finish()
        requireActivity.overridePendingTransition(0, 0)
        startActivity(requireActivity.intent)
        requireActivity.overridePendingTransition(0, 0)
    }


}