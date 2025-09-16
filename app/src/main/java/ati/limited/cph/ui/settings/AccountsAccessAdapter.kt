package ati.limited.cph.ui.settings

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ati.limited.cph.R
import ati.limited.cph.databinding.ItemAccountAccessBinding
import ati.limited.cph.model.Dependents

class AccountsAccessAdapter(
    private val relatives: MutableList<Dependents>,
    private val context : Context,
    private val listener: AccountsAccessListener,
) : RecyclerView.Adapter<AccountsAccessAdapter.AccountsViewHolder>() {

    interface AccountsAccessListener{
        fun onViewClick(accounts: Dependents, pos :Int)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AccountsViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_account_access, parent, false)
        return AccountsViewHolder(view)
    }

    @SuppressLint("SetTextI18n", "ResourceAsColor")
    override fun onBindViewHolder(holder: AccountsViewHolder, position: Int) {

        val user = relatives[position]

        val userName = user.dpntName
        //val accountType = user.accountType
        //val bpNo = user.bpNo
        //val parentBP = user.parentBP
        //val parentRelation = user.relationtype
        //val designation = user.designation
        val userDOB = user.dpntDob
        val mobileNo = user.dpntPhone
        //val accountAccess = user.accAccess

        /*holder.binding.apply {
            tvUserName.text = userName
            tvParentRelation.text = "Relation: $parentRelation"

            root.setOnClickListener {
                listener.onViewClick(user, position)
            }

            if (accountAccess == 1) {
                tvAccess.text = "Remove"
                tvAccess.setTextColor(ContextCompat.getColor(holder.binding.root.context, R.color.red))
                tvAccess.setOnClickListener {
                    removeAccess()
                }
            } else {
                tvAccess.text = "Add"
                tvAccess.setOnClickListener {
                    accessWarning()
                }
            }
        }*/

        /*if(accountType == "Self"){
            holder.binding.btnAccountRemove.visibility = View.INVISIBLE
            //holder.binding.layoutAppointment.setBackgroundColor(ContextCompat.getColor(holder.binding.root.context, R.color.baseBackground))
        }*/

    }

    private fun accessWarning() {
        val builder = AlertDialog.Builder(context)
        builder.setTitle(R.string.access_warning)
        builder.setMessage(R.string.access_msg)
        builder.setPositiveButton(R.string.approve) { _, _ ->
            databaseError()
            //accountAccess == "1"
        }
        builder.setNegativeButton(R.string.close) { dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }

    private fun removeAccess() {
        val builder = AlertDialog.Builder(context)
        builder.setTitle(R.string.remove_warning)
        builder.setMessage(R.string.remove_msg)
        builder.setPositiveButton(R.string.remove) { _, _ ->
            databaseError()
            //accountAccess == "0"
        }
        builder.setNegativeButton(R.string.close) { dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }

    private fun databaseError() {
        val builder = AlertDialog.Builder(context)
        builder.setTitle(R.string.database_error)
        builder.setMessage(R.string.database_error_msg)
        builder.setPositiveButton(R.string.okay) { _, _ ->
            //accountAccess == "2"
        }
        builder.setNegativeButton(R.string.close) { dialog, _ ->
            dialog.dismiss()
        }
        val dialog = builder.create()
        dialog.show()
    }

    override fun getItemCount(): Int {
        return relatives.size
    }

    inner class AccountsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding = ItemAccountAccessBinding.bind(itemView)
    }

    /*override fun onViewClick(committee: Committee, pos: Int) {
        val dialog = CommitteeUpdateDialogFragment()
        dialog.init(committee)
        dialog.show(parentFragmentManager, "")
    }*/

}