package ati.limited.cph.ui.dependents

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import ati.limited.cph.R
import ati.limited.cph.databinding.DialogFragmentDependentDetailsBinding
import ati.limited.cph.model.Dependents
import ati.limited.cph.utils.PrefUtils
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions

class DependentsDetailsDialogFragment: DialogFragment() {

    private lateinit var  binding: DialogFragmentDependentDetailsBinding

    private var dependents : Dependents? = null

    fun init(account: Dependents){
        this.dependents = account
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.FullScreenDialog)
    }

    @SuppressLint("SetTextI18n")
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        //viewModel
        binding = DialogFragmentDependentDetailsBinding.inflate(inflater, container, false)
        val root: View = binding.root

        val bpNo = PrefUtils.init(requireContext()).getStringData(PrefUtils.PREF_USER_BP_NO)

        val photo = dependents?.photo
        val pid = dependents?.pid
        val dependentName = dependents?.dpntName
        val dependentNameBn = dependents?.dpntNameBn
        val relation = dependents?.relationType
        val fName = dependents?.fatherName
        val mName = dependents?.motherName
        val accDoB = dependents?.dpntDob
        val age = dependents?.dpntAge
        val gender = dependents?.gender
        val bGroup = dependents?.bloodGroup
        val maritalStatus = dependents?.maritalStatus
        val physicalCondition = dependents?.phyCondition
        val phone = dependents?.dpntPhone
        val mail = dependents?.email
        val regNo = dependents?.regNo

        val errImg = if (gender == "নারী") {
            R.mipmap.ic_woman
        } else {
            R.mipmap.ic_man
        }

        binding.apply {
            btnClose.setOnClickListener {
                dismiss()
            }

            ivDependentPhoto.let {
                Glide.with(requireContext())
                    .load(photo)
                    .apply(RequestOptions.circleCropTransform())
                    .error(errImg)
                    .into(it)
            }

            tvPatientId.text = "${getString(R.string.p_id)}: $pid"
            if (regNo != null) {
                tvRegNo.text = "${getString(R.string.reg_no)}: $regNo"
            } else {
                tvRegNo.text = getString(R.string.reg_error_msg)
                tvRegNo.setTextColor(ContextCompat.getColor(binding.root.context, R.color.red))
            }

            tvDependentName.text = dependentName
            tvDependentNameBn.text = dependentNameBn

            tvUserParentBp.text = "${getString(R.string.bp_no)}: $bpNo"
            tvUserRelation.text = relation

            tvFatherName.text = fName
            tvMotherName.text = mName
            tvDob.text = accDoB
            if (!age.isNullOrEmpty()) {
                tvAge.text = age.toString()
            } else {
                tvAge.text = "-"
            }

            tvGender.text = gender
            tvBloodGroup.text = bGroup
            tvMaritalStatus.text = maritalStatus
            tvPhysicalStatus.text = physicalCondition
            tvContactNo.text = phone
            tvMail.text = mail

            btnAccountSwitch.setOnClickListener {
                featureError()
                /*val dialog = SwitchAccountDialogFragment()
                dialog.init(dependents!!)
                dialog.show(parentFragmentManager, "")*/
            }
        }


        return root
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