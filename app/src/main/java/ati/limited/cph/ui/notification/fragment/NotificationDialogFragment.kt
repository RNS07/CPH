package ati.limited.cph.ui.notification.fragment

import android.app.Dialog
import android.content.ContentValues.TAG
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.recyclerview.widget.LinearLayoutManager
import ati.limited.cph.databinding.DialogFragmentNotificationBinding
import ati.limited.cph.ui.notification.adapter.NotificationAdapter
import ati.limited.cph.ui.notification.model.Notifications

class NotificationDialogFragment: DialogFragment(), NotificationAdapter.NotificationListener {

    private var notifications: MutableList<Notifications> = mutableListOf()

    private var _binding: DialogFragmentNotificationBinding? = null

    private val binding get() = _binding!!

    override fun onStart() {
        super.onStart()
        dialog?.window?.setLayout(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.WRAP_CONTENT
        )
    }

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        val dialog = super.onCreateDialog(savedInstanceState)
        return dialog
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        _binding = DialogFragmentNotificationBinding.inflate(inflater, container, false)

        _binding?.btnClose?.setOnClickListener {
            dialog?.dismiss()
        }

        _binding?.cbMarkAll?.setOnClickListener {
            for (n in notifications){
                n.notificationReadStatus = 1
            }
            setRecyclerViewNotification(notifications)

            /*with(PrefUtils) {
                init(requireActivity()).saveIntData(PREF_NOTIFICATION_UNREAD, 0)
            }*/
        }

        setRadioListener()
        dummyData()

for (n in notifications){
            if (n.notificationReadStatus == 0)
                setRecyclerViewNotification(notifications)
        }


        return binding.root
    }

    private fun setRadioListener() {
        /*_binding?.rgNotification?.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                R.id.rb_all_notification -> {
                    setRecyclerViewNotification(notifications)

                    _binding?.rvNotification?.visibility = View.VISIBLE
                    _binding?.tvUnreadNotificationEmpty?.visibility = View.GONE

                    _binding?.cbMarkAll?.setOnClickListener {
                        for (n in notifications) {
                            n.notificationReadStatus = 1
                        }
                        setRecyclerViewNotification(notifications)
                    }
                }
                R.id.rb_unread_notification -> {
                    for (n in notifications) {
                        if (n.notificationReadStatus == 0) {
                            setRecyclerViewUnreadNotification(notifications)
                        }
                    }
                    _binding?.cbMarkAll?.setOnClickListener {
                        _binding?.rvNotification?.visibility = View.GONE
                        _binding?.tvUnreadNotificationEmpty?.visibility = View.VISIBLE
                        for (n in notifications) {
                            n.notificationReadStatus = 1
                        }
                        setRecyclerViewUnreadNotification(notifications)
                    }
                }
            }
            requireActivity().invalidateOptionsMenu()
        }
        _binding?.rbAllNotification?.isChecked = true*/
    }

    private fun dummyData() {
        notifications.add(Notifications("04.50pm", "22/08/2022", "Department: Cardiology, Room 302","Next Appointment",
            "",  0))
        notifications.add(Notifications("04.40pm", "22/07/2022", "Download it from Lab Reports","Lab Report is ready",
            "",  0))
        notifications.add(Notifications("03.50pm", "22/07/2022", "Department: Cardiology, Room 302","Next Appointment",
            "",  0))
        notifications.add(Notifications("04.40pm", "22/05/2022", "Download it from Lab Reports","Lab Report is ready",
            "",  1))
        notifications.add(Notifications("04.40pm", "24/05/2022", "Download it from Lab Reports","Lab Report is ready",
            "",  1))
        notifications.add(Notifications("02.50pm", "22/05/2022", "Department: Gynecology, Room 412","Next Appointment",
            "",  1))
    }

    private fun setRecyclerViewNotification(notifications: MutableList<Notifications>) {
        val adapter = NotificationAdapter(notifications, this)
        _binding?.rvNotification?.layoutManager = LinearLayoutManager(requireActivity())
        _binding?.rvNotification?.isNestedScrollingEnabled = false
        _binding?.rvNotification?.adapter = adapter
    }

    private fun setRecyclerViewUnreadNotification(notifications: MutableList<Notifications>) {
        val adapter = NotificationAdapter(filterData(), this)
        _binding?.rvNotification?.layoutManager = LinearLayoutManager(requireActivity())
        _binding?.rvNotification?.isNestedScrollingEnabled = false
        _binding?.rvNotification?.adapter = adapter
        val unread = filterData().size
        Log.d(TAG, "NotificationDialogFragment unread : $unread")
        //PrefUtils.init(requireActivity()).saveIntData(PREF_NOTIFICATION_UNREAD, unread)
    }

    private fun filterData() : MutableList<Notifications>{
        val filteredData = mutableListOf<Notifications>()
        if(!notifications.isNullOrEmpty()){
            for(n in notifications){
                val notificationReadStatus = n.notificationReadStatus
                if(notificationReadStatus == 0){
                    filteredData.add(n)
                }
            }
        }
        return filteredData
    }

    override fun onViewClick(notifications: Notifications, pos: Int) {
        //dialog?.dismiss() //If you want to close previous dialog fragment...
        //val dialog = NotificationDetailsDialogFragment()
        //dialog.init(notifications)
        //dialog.show(parentFragmentManager, "")
    }
}
