package ati.limited.cph.ui.notification.model

data class Notifications(
    var notificationTime: String,
    var notificationDate: String,
    var notificationTitle: String,
    var notificationSender: String? = null,
    var notificationText: String,
    var notificationReadStatus: Int = 0

)
