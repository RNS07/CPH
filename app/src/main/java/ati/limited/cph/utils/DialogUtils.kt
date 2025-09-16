package ati.limited.cph.utils

import android.content.Context
import android.view.LayoutInflater
import androidx.appcompat.app.AlertDialog
import ati.limited.cph.R
import ati.limited.cph.databinding.DialogUserDecisionBinding

class DialogUtils {

    companion object {
        fun Context.takeUserDecision(title : String, des : String, positiveBtnText : String?, negativeBtnText : String?, listener : DecisionListener){
            val builder = AlertDialog.Builder(this)
            val view = LayoutInflater.from(this).inflate(R.layout.dialog_user_decision, null, false)
            builder.setView(view)
            val alertDialog = builder.create()
            val binding = DialogUserDecisionBinding.bind(view)
            binding.tvTitle.text = title
            binding.tvDescription.text = des
            if(positiveBtnText != null){
                binding.btnPositive.text = positiveBtnText
            }
            if(negativeBtnText != null){
                binding.btnNegative.text = negativeBtnText
            }
            binding.btnPositive.setOnClickListener {
                listener.onTakeDecision(true)
                alertDialog.dismiss()}
            binding.btnNegative.setOnClickListener {
                listener.onTakeDecision(false)
                alertDialog.dismiss() }
            /*binding.ivClose.setOnClickListener { alertDialog.dismiss()}*/

            alertDialog.show()
        }
    }

    interface DecisionListener{
        fun onTakeDecision(isPositiveClick : Boolean)
    }

}