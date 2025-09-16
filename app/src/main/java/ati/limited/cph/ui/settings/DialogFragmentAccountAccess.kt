package ati.limited.cph.ui.settings

import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import ati.limited.cph.R
import ati.limited.cph.databinding.DialogFragmentSettingsAccountAccessBinding
import ati.limited.cph.model.Dependents
import ati.limited.cph.utils.PrefUtils

class DialogFragmentAccountAccess: DialogFragment(), AccountsAccessAdapter.AccountsAccessListener {

    private lateinit var binding: DialogFragmentSettingsAccountAccessBinding

    private var relative: MutableList<Dependents> = mutableListOf()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = DialogFragmentSettingsAccountAccessBinding.inflate(inflater, container, false)

        val accType = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_ACCOUNT_TYPE)

        val accAccess = PrefUtils.init(requireContext()).getIntData(PrefUtils.PREF_ACC_ACCESS)

        Log.d("TAG", "onCreateView DialogFragmentAccountAccess: $accType & $accAccess.")

        binding.apply {
            btnReqAccess.setBackgroundColor(ContextCompat.getColor(root.context, R.color.red))

            /*if (accType == "D" && accAccess == 0) {
                layoutParentAccount.visibility = View.GONE
                layoutDependentAccessGiven.visibility = View.GONE
                layoutDependentWithoutAccess.visibility = View.VISIBLE
            } else if (accType == "D" && accAccess == 1) {
                layoutParentAccount.visibility = View.GONE
                layoutDependentAccessGiven.visibility = View.VISIBLE
                layoutDependentWithoutAccess.visibility = View.GONE
            } else {
                layoutParentAccount.visibility = View.VISIBLE
                layoutDependentAccessGiven.visibility = View.GONE
                layoutDependentWithoutAccess.visibility = View.GONE
            }*/

            btnBack.setOnClickListener {
                dialog?.dismiss()
            }
        }

        setRecyclerView(relative)

        return binding.root
    }


    private fun setRecyclerView(relative: MutableList<Dependents>) {
        val activity = activity
        if(activity != null){
            val adapter = AccountsAccessAdapter(relative, activity,this)
            binding.rvDependents.layoutManager = LinearLayoutManager(requireActivity())
            binding.rvDependents.isNestedScrollingEnabled = false
            binding.rvDependents.adapter = adapter
        }
    }

    override fun onViewClick(accounts: Dependents, pos: Int) {
        TODO("Not yet implemented")
    }

}