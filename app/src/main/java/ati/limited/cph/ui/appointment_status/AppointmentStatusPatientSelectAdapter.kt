package ati.limited.cph.ui.appointment_status

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ati.limited.cph.R
import ati.limited.cph.databinding.ItemDependentListBinding
import ati.limited.cph.model.Dependents
import com.bumptech.glide.Glide
import com.bumptech.glide.request.RequestOptions

class AppointmentStatusPatientSelectAdapter(
    private val dependents: MutableList<Dependents>,
    private val context : Context,
    private val listener: AppointmentPatientSelectListener,
) : RecyclerView.Adapter<AppointmentStatusPatientSelectAdapter.AppointmentPatientSelectViewHolder>() {

    interface AppointmentPatientSelectListener{
        fun onSelectDependent(dependents: Dependents, pos :Int)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AppointmentPatientSelectViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_dependent_list, parent, false)
        return AppointmentPatientSelectViewHolder(view)
    }

    @SuppressLint("SetTextI18n", "ResourceAsColor")
    override fun onBindViewHolder(holder: AppointmentPatientSelectViewHolder, position: Int) {

        val dependent = dependents[position]

        val id = dependent.pid
        val userName = dependent.dpntName
        val relation = dependent.relationType
        val gender = dependent.gender
        val photo = dependent.photo
        val regNo = dependent.regNo

        val errImg = if (gender == "নারী") {
            R.mipmap.ic_woman
        } else {
            R.mipmap.ic_man
        }





        holder.binding.apply {
            tvDependentName.text = userName
            tvDependentRelation.text = "Relation: $relation"
            if (regNo == null) {
                tvDependentRegNo.text = "User Not Registered"
                tvDependentName.setTextColor(ContextCompat.getColor(holder.binding.root.context, R.color.text_color_light))
                tvDependentRelation.setTextColor(ContextCompat.getColor(holder.binding.root.context, R.color.text_color_light))
                tvDependentRegNo.setTextColor(ContextCompat.getColor(holder.binding.root.context, R.color.red))
                itemDependentListInfo.setBackgroundColor(ContextCompat.getColor(holder.binding.root.context, R.color.red_surface))
            } else {
                tvDependentRegNo.text = "Reg No: $regNo"
            }

            //tvMobile.text = "Mobile No: $mobileNo"
            ivDependentPhoto.let {
                Glide.with(context)
                    .load(photo)
                    .apply(RequestOptions.circleCropTransform())
                    .error(errImg)
                    .into(it)
            }

            btnDependentAppointment.setOnClickListener {
                listener.onSelectDependent(dependent, position)
            }

            /*btnAccountSwitch.setOnClickListener {
                listener.onSwitchClick(dependent, position)
            }*/
        }

    }

    override fun getItemCount(): Int {
        return dependents.size
    }

    inner class AppointmentPatientSelectViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding = ItemDependentListBinding.bind(itemView)
    }

}