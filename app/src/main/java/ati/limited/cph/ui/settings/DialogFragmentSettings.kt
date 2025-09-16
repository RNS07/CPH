package ati.limited.cph.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.DialogFragment
import androidx.navigation.fragment.findNavController
import ati.limited.cph.R
import ati.limited.cph.databinding.DialogFragmentSettingsBinding
import ati.limited.cph.utils.PrefUtils

class DialogFragmentSettings: DialogFragment() {

    private lateinit var binding: DialogFragmentSettingsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = DialogFragmentSettingsBinding.inflate(inflater, container, false)

        val accType = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_ACCOUNT_TYPE)

        binding.apply {
            /*if (accType == "D") {
                btnAccountAccess.visibility = View.GONE
            } else {
                btnAccountAccess.visibility = View.VISIBLE
            }*/

            btnBack.setOnClickListener {
                dismiss()
            }
            btnProfile.setOnClickListener {
                findNavController().navigate(R.id.nav_profile)
            }
            btnChangePass.setOnClickListener {
                val dialog = DialogFragmentChangePass()
                dialog.show(parentFragmentManager, "")
            }
            btnAccountAccess.setOnClickListener {
                /*val dialog = DialogFragmentAccountAccess()
                dialog.show(parentFragmentManager, "")*/
                featureError()
            }
            btnChangeLang.setOnClickListener {
                val dialog = DialogFragmentChangeLang()
                dialog.show(parentFragmentManager, "")
            }
        }

        return binding.root
    }

    private fun featureError() {
        val builder = AlertDialog.Builder(requireContext())
        builder.setTitle(R.string.feature_error)
        builder.setMessage(R.string.feature_error_msg)
        builder.setNegativeButton(R.string.close) { dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }

}