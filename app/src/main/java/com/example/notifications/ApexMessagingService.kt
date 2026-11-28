package com.example.notifications

import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class ApexMessagingService : FirebaseMessagingService() {

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        NotificationHelper.saveTokenLocally(applicationContext, token)
        val uid = Firebase.auth.currentUser?.uid ?: return
        runCatching {
            val dbId = getString(R.string.firestore_database_id)
            val db = FirebaseFirestore.getInstance(dbId)
            db.collection("users").document(uid).update(
                mapOf(
                    "fcmToken" to token.take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }.onFailure {
            Log.w(TAG, "Unable to sync FCM token", it)
        }
    }

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val type = message.data["type"] ?: ""
        val title = message.notification?.title ?: message.data["title"] ?: getString(R.string.app_name)
        val body = message.notification?.body ?: message.data["body"] ?: ""
        if (body.isBlank()) return

        when (type) {
            "duel_ready" -> NotificationHelper.notifyDuelReady(applicationContext, title, body)
            else -> NotificationHelper.notifyGamePassReward(applicationContext, title, body)
        }
    }

    private companion object {
        const val TAG = "ApexMessagingService"
    }
}
