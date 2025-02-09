package com.football.score.app

import android.util.Log
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class FirebaseMessage: FirebaseMessagingService() {

    private val TAG = "FootballMessage"
    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title = message.data["title"]
        val description = message.data["description"]
        Log.d(TAG, "onMessageReceived: Title: $title, Description: $description")

    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        sendRegistrationToServer(token)

    }

    private fun sendRegistrationToServer(string: String) {

    }
}