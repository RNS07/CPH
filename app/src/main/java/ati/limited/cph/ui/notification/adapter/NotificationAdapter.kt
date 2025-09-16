package ati.limited.cph.ui.notification.adapter

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import ati.limited.cph.R
import ati.limited.cph.databinding.DialogItemNotificationBinding
import ati.limited.cph.ui.notification.model.Notifications

class NotificationAdapter(
    private val notifications: MutableList<Notifications>,
    private val listener: NotificationListener
) : RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>()
{

    interface NotificationListener{
        fun onViewClick(notification : Notifications, pos :Int)
        //Log.d(TAG, "setOnClickListenerPosition: $pos")
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.dialog_item_notification, parent, false)
        return NotificationViewHolder(view)
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {

        val notification = notifications[position]

        val notificationTime = notification.notificationTime
        val notificationDate = notification.notificationDate
        val notificationTitle = notification.notificationTitle
        val notificationSender = notification.notificationSender
        val notificationReadStatus = notification.notificationReadStatus ?: 0

        holder.binding.apply {
            tvNotificationTime.text = notificationTime
            tvNotificationDate.text = notificationDate
            tvNotificationTitle.text = notificationTitle
            tvNotificationSender.text = notificationSender

            root.setOnClickListener {
                listener.onViewClick(notification, position)
                /*if(position % 2 == 0){
                    holder.binding.itemNotification.setBackgroundColor(ContextCompat.getColor(holder.binding.root.context, R.color.baseBackgroundLight))
                }else {
                    holder.binding.itemNotification.setBackgroundColor(ContextCompat.getColor(holder.binding.root.context, R.color.baseBackgroundLight))
                }*/

                holder.binding.iconNotification.setImageDrawable(
                    ContextCompat.getDrawable(holder.binding.iconNotification.context!!, R.mipmap.ic_clr_notification_bell))
            }
        }

        when (notificationReadStatus) {
            0 -> {
                holder.binding.itemNotification.setBackgroundColor(
                    ContextCompat.getColor(holder.binding.root.context, R.color.baseBackgroundLight))

                holder.binding.iconNotification.setImageDrawable(
                    ContextCompat.getDrawable(holder.binding.iconNotification.context!!, R.mipmap.ic_notifications))
            }
            1 -> {
                holder.binding.itemNotification.setBackgroundColor(
                    ContextCompat.getColor(holder.binding.root.context, R.color.baseBackgroundLighter))

                holder.binding.iconNotification.setImageDrawable(
                    ContextCompat.getDrawable(holder.binding.iconNotification.context!!, R.mipmap.ic_clr_notification_bell))
            }
        }
    }

    override fun getItemCount(): Int {
        return notifications.size
    }

    inner class NotificationViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val binding = DialogItemNotificationBinding.bind(itemView)
    }
}