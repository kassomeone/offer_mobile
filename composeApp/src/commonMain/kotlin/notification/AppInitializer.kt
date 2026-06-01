package notification

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.mmk.kmpnotifier.notification.NotificationImage
import com.mmk.kmpnotifier.notification.Notifier
import com.mmk.kmpnotifier.notification.NotifierManager
import com.mmk.kmpnotifier.notification.PayloadData
import expect_actual.onApplicationStartPlatformSpecific
import kotlin.random.Random

object AppInitializer {

    var myPushNotificationToken by  mutableStateOf("")

    fun onApplicationStart() {

        onApplicationStartPlatformSpecific()

        NotifierManager.setLogger { message ->
            println("KMPNotifier: $message")
        }


        NotifierManager.addListener(object : NotifierManager.Listener {
            override fun onNewToken(token: String) {
                myPushNotificationToken = token
                println("Push Notification onNewToken: $token")
            }

            override fun onPushNotification(title: String?, body: String?) {
                super.onPushNotification(title, body)
                println("Push Notification notification type message is received: Title: $title and Body: $body")
            }

            override fun onPayloadData(data: PayloadData) {
                super.onPayloadData(data)
                println("Push Notification payloadData: $data")
            }

            override fun onPushNotificationWithPayloadData(
                title: String?,
                body: String?,
                data: PayloadData
            ) {
                super.onPushNotificationWithPayloadData(title, body, data)
                println("Push Notification is received: Title: $title and Body: $body and Notification payloadData: $data")
            }

            override fun onNotificationClicked(data: PayloadData) {
                println("Notification clicked, Notification payloadData: $data")
            }
        })
    }


    fun sendNotification(){



        val notifier = NotifierManager.getLocalNotifier()
        notifier.notify {
            id= Random.nextInt(0, Int.MAX_VALUE)
            title = "Title from KMPNotifier"
            body = "Body message from KMPNotifier"
            payloadData = mapOf(
                Notifier.KEY_URL to "https://github.com/mirzemehdi/KMPNotifier/",
                "extraKey" to "randomValue"
            )
            image = NotificationImage.Url("https://github.com/user-attachments/assets/a0f38159-b31d-4a47-97a7-cc230e15d30b")
        }

        NotifierManager.addListener(object : NotifierManager.Listener {
            override fun onNewToken(token: String) {
                println("onNewToken: $token") //Update user token in the server if needed
            }

            override fun onPushNotification(title: String?, body: String?) {
                super.onPushNotification(title, body)
            }
        })
    }
}