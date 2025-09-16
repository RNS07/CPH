package ati.limited.cph.ui.dependents

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ati.limited.cph.R
import ati.limited.cph.databinding.ItemDependentBinding
import ati.limited.cph.model.Dependents
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions

class DependentsAdapter(
    private val dependents: MutableList<Dependents>,
    private val context : Context,
    private val listener: AccountsListener,
) : RecyclerView.Adapter<DependentsAdapter.AccountsViewHolder>() {

    interface AccountsListener{
        fun onViewClick(dependents: Dependents, pos :Int)
        fun onSwitchClick(accounts: Dependents, pos :Int)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AccountsViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_dependent, parent, false)
        return AccountsViewHolder(view)
    }

    @SuppressLint("SetTextI18n", "ResourceAsColor")
    override fun onBindViewHolder(holder: AccountsViewHolder, position: Int) {

        val dependent = dependents[position]

        val id = dependent.pid
        val userName = dependent.dpntName
        val relation = dependent.relationType
        val gender = dependent.gender
        val photo = dependent.photo

        val errImg = if (gender == "নারী") {
            R.mipmap.ic_woman
        } else {
            R.mipmap.ic_man
        }

        holder.binding.apply {
            tvDependentPid.text = "Patient ID: $id"
            tvDependentName.text = userName
            tvDependentRelation.text = "Relation: $relation"
            //tvMobile.text = "Mobile No: $mobileNo"
            ivDependentPhoto.let {
                Glide.with(context)
                    .load(photo)
                    .apply(RequestOptions.circleCropTransform())
                    .error(errImg)
                    .into(it)
            }

            btnAccountDetails.setOnClickListener {
                listener.onViewClick(dependent, position)
            }

            /*btnAccountSwitch.setOnClickListener {
                listener.onSwitchClick(dependent, position)
            }*/
        }

    }

    override fun getItemCount(): Int {
        return dependents.size
    }

    inner class AccountsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding = ItemDependentBinding.bind(itemView)
    }

}