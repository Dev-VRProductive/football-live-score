package com.football.data.repository.firestore

import android.content.Context
import com.football.common.extensions.getAndroidId
import com.football.common.extensions.toStringOrEmpty
import com.football.data.firestore.FireStoreCollection.FAVORITES
import com.football.data.firestore.FireStoreCollection.ITEMS
import com.football.data.firestore.FireStoreDocument.USERS
import com.football.data.firestore.FireStoreFields
import com.football.data.firestore.FireStoreParam
import com.football.data.repository.datastore.DataStoreRepository
import com.football.model.League
import com.football.model.Player
import com.football.model.Team
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.collectLatest
import timber.log.Timber
import javax.inject.Inject

class FireStoreRepositoryImp @Inject constructor(
    private val context: Context,
    private val dataStoreRepository: DataStoreRepository
) : FireStoreRepository {
    private val db = FirebaseFirestore.getInstance()

    private val TAG = "FireStoreRepository"
    override suspend fun addFCMToken(fcmToken: String) {
        val user = hashMapOf(
            FireStoreParam.FCM_TOKEN to fcmToken,
            FireStoreParam.DEVICE_ID to getAndroidId(context),
        )
        dataStoreRepository.isDataSyncWithFireStore().collectLatest {
            if (it) {
                db.collection(USERS)
                    .document(getAndroidId(context).toStringOrEmpty())
                    .set(user)
                    .addOnSuccessListener { Timber.d("$TAG DocumentSnapshot added with ID: ${it}") }
                    .addOnFailureListener { e -> Timber.d("$TAG Error adding document $e") }
            }
        }
    }

    override suspend fun addFavTeam(
        team: Team,
        onSuccess: (Boolean) -> Unit
    ) {
        val itemMap = mapOf(
            "id" to team.id,
            "name" to team.name,
            "logo" to team.logo,
            "country" to team.country,
            "founded" to team.founded,
            "national" to team.national,
            "code" to team.code
        )
        dataStoreRepository.isDataSyncWithFireStore().collectLatest {
            if (it != null && it) {
                db.collection(USERS).document(getAndroidId(context).toStringOrEmpty())
                    .collection(FAVORITES).document(FireStoreFields.TEAMS)
                    .collection(ITEMS).document(team.id.toStringOrEmpty())
                    .set(itemMap)
                    .addOnSuccessListener { onSuccess(true) }
                    .addOnFailureListener { e -> onSuccess(false) }
            }
        }

    }

    override suspend fun addFavPlayer(
        player: Player,
        onSuccess: (Boolean) -> Unit
    ) {
        val itemMap = mapOf(
            "id" to player.id,
            "name" to player.name,
            "logo" to player.photo,
            "number" to player.number,
            "position" to player.position,
        )
        dataStoreRepository.isDataSyncWithFireStore().collectLatest {
            if (it) {
                db.collection(USERS).document(getAndroidId(context).toStringOrEmpty())
                    .collection(FAVORITES).document(FireStoreFields.PLAYERS)
                    .collection(ITEMS).document(player.id.toStringOrEmpty())
                    .set(itemMap)
                    .addOnSuccessListener { onSuccess(true) }
                    .addOnFailureListener { e -> onSuccess(false) }
            }
        }
    }

    override suspend fun addFavLeague(
        league: League,
        onSuccess: (Boolean) -> Unit
    ) {
        val itemMap = mapOf(
            "id" to league.id,
            "name" to league.name,
            "logo" to league.logo,
            "type" to league.type
        )
        Timber.d("TAG addFavLeague:")

        dataStoreRepository.isDataSyncWithFireStore().collectLatest {
            Timber.d(" $TAG addFavLeague: $it")
            if (it) {
                db.collection(USERS).document(getAndroidId(context).toStringOrEmpty())
                    .collection(FAVORITES).document(FireStoreFields.LEAGUES)
                    .collection(ITEMS).document(league.id.toStringOrEmpty())
                    .set(itemMap)
                    .addOnSuccessListener {
                        onSuccess(true)
                        Timber.d("$TAG addFavLeague: onSuccess:")
                    }
                    .addOnFailureListener { e ->
                        onSuccess(false)
                        Timber.d("$TAG addFavLeague: onFailure: ${e.localizedMessage}")

                    }
            }
        }
    }


    override suspend fun removeFavorite(
        leagueId: String,
        type: String,
        onSuccess: (Boolean) -> Unit
    ) {
        Timber.d("Firestore Attempting to remove: $leagueId")

        dataStoreRepository.isDataSyncWithFireStore().collectLatest {
            if (it) {
                db.collection(USERS).document(getAndroidId(context).toStringOrEmpty())
                    .collection(FAVORITES).document(type) // "teams", "players", "leagues"
                    .collection(ITEMS).document(leagueId) // Locate the favorite item
                    .delete()
                    .addOnSuccessListener {
                        Timber.d("Firestore Successfully removed: $leagueId")
                        onSuccess(true)
                    }
                    .addOnFailureListener { e ->
                        Timber.d("Firestore Failed to remove: ${e.message}")

                        onSuccess(false)
                    }
            }
        }
    }


}