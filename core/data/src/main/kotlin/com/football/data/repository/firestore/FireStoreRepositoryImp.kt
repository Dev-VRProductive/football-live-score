package com.football.data.repository.firestore

import android.content.Context
import android.util.Log
import com.football.common.extensions.getAndroidId
import com.football.common.extensions.toStringOrEmpty
import com.football.data.firestore.FireStoreDocument.USERS
import com.football.data.firestore.FireStoreParam
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject

class FireStoreRepositoryImp @Inject constructor(private val context: Context) : FireStoreRepository {
    private val db = FirebaseFirestore.getInstance()

    private val TAG = "FireStoreRepository"
    override suspend fun addFCMToken( fcmToken: String) {
        val user = hashMapOf(
            FireStoreParam.FCM_TOKEN to fcmToken,
            FireStoreParam.DEVICE_ID to getAndroidId(context),
        )
        db.collection(USERS)
            .document(getAndroidId(context).toStringOrEmpty())
            .set(user)
            .addOnSuccessListener { Log.d(TAG, "DocumentSnapshot added with ID: ${it}") }
            .addOnFailureListener { e -> Log.w(TAG, "Error adding document", e) }
    }

    override suspend fun addFavorite(
        leagueId: String,
        type: String,
        onSuccess: (Boolean) -> Unit
    ) {
        db.collection(USERS)
            .document(getAndroidId(context).toStringOrEmpty())
            .update(type,FieldValue.arrayUnion(*listOf(leagueId).toTypedArray()))
            .addOnSuccessListener { Log.d(TAG, "DocumentSnapshot added with ID: ${it}")
                onSuccess.invoke(true)}
            .addOnFailureListener { e -> Log.w(TAG, "Error adding document", e)
            onSuccess.invoke(false)}
    }

    override suspend fun removeFavorite(
        leagueId: String,
        type: String,
        onSuccess: (Boolean) -> Unit
    ) {
        db.collection(USERS)
            .document(getAndroidId(context).toStringOrEmpty())
            .update(type,FieldValue.arrayRemove(leagueId))
            .addOnSuccessListener { Log.d(TAG, "DocumentSnapshot added with ID: ${it}")
                onSuccess.invoke(true)}
            .addOnFailureListener { e -> Log.w(TAG, "Error adding document", e)
            onSuccess.invoke(false)}
    }




}