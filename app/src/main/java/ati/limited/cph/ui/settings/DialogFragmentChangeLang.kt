package ati.limited.cph.ui.settings

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.DialogFragment
import ati.limited.cph.R
import ati.limited.cph.databinding.DialogFragmentSettingsChangeLangBinding
import ati.limited.cph.utils.PrefUtils
import ati.limited.cph.utils.PrefUtils.Companion.BN
import ati.limited.cph.utils.PrefUtils.Companion.EN
import ati.limited.cph.utils.PrefUtils.Companion.PREF_LANGUAGE

class DialogFragmentChangeLang: DialogFragment() {

    private lateinit var binding: DialogFragmentSettingsChangeLangBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialog)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        binding = DialogFragmentSettingsChangeLangBinding.inflate(inflater, container, false)

        binding.btnBack.setOnClickListener {
            dialog?.dismiss()
        }

        setLanguage()

        return binding.root
    }

    private fun setLanguage() {
        val locale = PrefUtils.init(requireContext()).getStringData(key = PREF_LANGUAGE)

        binding.apply {
            rbEng.setOnClickListener {
                PrefUtils.init(requireContext()).saveStringData(PREF_LANGUAGE, EN)
                reFresh()
            }
            rbBan.setOnClickListener {
                PrefUtils.init(requireContext()).saveStringData(PREF_LANGUAGE, BN)
                reFresh()
            }
            rgLanguage.setOnCheckedChangeListener { _, _ ->
                if (BN == locale) {
                    rbBan.isChecked = true
                } else {
                    rbEng.isChecked = true
                }
                requireActivity().invalidateOptionsMenu()
            }
            rbEng.isChecked = true
        }
    }

    private fun reFresh() {
        val requireActivity = requireActivity()
        requireActivity.finish()
        requireActivity.overridePendingTransition(0, 0)
        startActivity(requireActivity.intent)
        requireActivity.overridePendingTransition(0, 0)
    }

}