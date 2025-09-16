package ati.limited.cph.ui.profile

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import ati.limited.cph.R
import ati.limited.cph.databinding.ItemAddressBinding
import ati.limited.cph.model.Address

class AddressAdapter(
    private val address: MutableList<Address>,
    private val context : Context,
) : RecyclerView.Adapter<AddressAdapter.AccountsViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AccountsViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_address, parent, false)
        return AccountsViewHolder(view)
    }

    @SuppressLint("SetTextI18n", "ResourceAsColor")
    override fun onBindViewHolder(holder: AccountsViewHolder, position: Int) {

        val add = address[position]
        val type = add.idAddressType
        val details = add.addressDetails
        val postOffice = add.postOffice
        val thanaName = add.thanaName
        val districtName = add.districtName

        val typeTitle = if (type == 2) {
            context.getString(R.string.permanent_address)
        } else {
            context.getString(R.string.present_address)
        }

        holder.binding.apply {
            tvAddressType.text = typeTitle
            tvAddress.text = "$details, $postOffice;"
            tvThana.text = "$thanaName;"
            tvDistrict.text = districtName
        }
    }

    override fun getItemCount(): Int {
        return address.size
    }

    inner class AccountsViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding = ItemAddressBinding.bind(itemView)
    }

}