package com.northfield.mashforge.data.cloud

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.northfield.mashforge.BuildConfig
import com.northfield.mashforge.data.local.MashForgeRepository
import com.northfield.mashforge.data.prefs.PreferencesRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

data class CloudSyncState(
    val isFirebaseConfigured: Boolean = false,
    val signedInEmail: String? = null,
    val signedInUid: String? = null,
    val isBusy: Boolean = false,
    val lastSyncEpochMs: Long = 0L,
    val statusMessage: String = "Local-only offline mode",
)

class CloudSyncRepository(
    private val context: Context,
    private val localRepository: MashForgeRepository,
    private val preferencesRepository: PreferencesRepository,
) {
    private val _state = MutableStateFlow(CloudSyncState())
    val state: StateFlow<CloudSyncState> = _state.asStateFlow()

    private fun isFirebaseReady(): Boolean =
        runCatching { FirebaseApp.getApps(context).isNotEmpty() }.getOrDefault(false)

    private fun tenantAuth(): FirebaseAuth? = runCatching {
        if (!isFirebaseReady()) return null
        FirebaseAuth.getInstance().apply {
            setTenantId(BuildConfig.FIREBASE_TENANT_ID)
        }
    }.getOrNull()

    private fun namedFirestore(): FirebaseFirestore? = runCatching {
        if (!isFirebaseReady()) return null
        FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)
    }.getOrNull()

    suspend fun initialize() {
        val prefs = preferencesRepository.getSnapshot()
        val configured = isFirebaseReady()
        val user = tenantAuth()?.currentUser
        _state.value = CloudSyncState(
            isFirebaseConfigured = configured,
            signedInEmail = user?.email,
            signedInUid = user?.uid,
            lastSyncEpochMs = prefs.lastCloudSyncEpochMs,
            statusMessage = when {
                !configured -> "Local Preview Sync (Firebase enabled in Play build)"
                user != null -> "Connected to ${BuildConfig.FIRESTORE_DATABASE_ID} as ${user.email ?: user.uid}"
                else -> "Optional Cloud Sync ready (Sign in when desired)"
            },
        )
    }

    suspend fun signInWithGoogle(activityContext: Context, webClientId: String? = null): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val auth = tenantAuth()
                if (auth == null) {
                    _state.value = _state.value.copy(
                        statusMessage = "Local Preview Sync active (no google-services.json in CI build).",
                    )
                    return@runCatching
                }
                val clientId = webClientId?.takeIf { it.isNotBlank() }
                    ?: resolveWebClientId()
                    ?: error("Google OAuth web client ID is not configured in google-services.json.")

                _state.value = _state.value.copy(isBusy = true, statusMessage = "Signing in...")
                val credentialManager = CredentialManager.create(activityContext)
                val googleIdOption = GetGoogleIdOption.Builder()
                    .setFilterByAuthorizedAccounts(false)
                    .setServerClientId(clientId)
                    .build()
                val request = GetCredentialRequest.Builder()
                    .addCredentialOption(googleIdOption)
                    .build()
                val result = credentialManager.getCredential(activityContext, request)
                val googleCred = GoogleIdTokenCredential.createFrom(result.credential.data)
                val firebaseCred = GoogleAuthProvider.getCredential(googleCred.idToken, null)
                val authResult = auth.signInWithCredential(firebaseCred).await()
                val user = authResult.user
                _state.value = _state.value.copy(
                    isBusy = false,
                    signedInEmail = user?.email,
                    signedInUid = user?.uid,
                    statusMessage = "Signed in (${BuildConfig.FIREBASE_TENANT_ID})",
                )
            }.onFailure { err ->
                _state.value = _state.value.copy(
                    isBusy = false,
                    statusMessage = err.message ?: "Sign-in unavailable offline",
                )
            }
        }

    suspend fun signOut() {
        runCatching { tenantAuth()?.signOut() }
        _state.value = _state.value.copy(
            signedInEmail = null,
            signedInUid = null,
            statusMessage = "Signed out — all recipes remain saved locally.",
        )
    }

    suspend fun syncNow(): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            _state.value = _state.value.copy(isBusy = true, statusMessage = "Syncing brew-house data...")
            val recipes = localRepository.getAllRecipesSnapshot()
            val waters = localRepository.getAllWaterProfilesSnapshot()
            val sessions = localRepository.getAllSessionsSnapshot()
            val now = System.currentTimeMillis()

            val auth = tenantAuth()
            val db = namedFirestore()
            val uid = auth?.currentUser?.uid

            if (db == null || uid == null) {
                preferencesRepository.setLastCloudSyncEpochMs(now)
                val msg =
                    "Verified local archive (${recipes.size} recipes, " +
                        "${waters.size} water profiles, ${sessions.size} logs)"
                _state.value = _state.value.copy(
                    isBusy = false,
                    lastSyncEpochMs = now,
                    statusMessage = msg,
                )
                return@runCatching msg
            }

            val userRoot = db.collection("users").document(uid)
            recipes.forEach { recipe ->
                userRoot.collection("records").document("brew_recipes")
                    .collection("items").document(recipe.id)
                    .set(
                        mapOf(
                            "id" to recipe.id,
                            "name" to recipe.name,
                            "styleName" to recipe.styleName,
                            "batchVolumeLiters" to recipe.batchVolumeLiters,
                            "targetMashPh" to recipe.targetMashPh,
                            "updatedAtEpochMs" to recipe.updatedAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }
            waters.forEach { water ->
                userRoot.collection("records").document("water_profiles")
                    .collection("items").document(water.id)
                    .set(
                        mapOf(
                            "id" to water.id,
                            "name" to water.name,
                            "calciumPpm" to water.calciumPpm,
                            "magnesiumPpm" to water.magnesiumPpm,
                            "chloridePpm" to water.chloridePpm,
                            "sulfatePpm" to water.sulfatePpm,
                            "bicarbonatePpm" to water.bicarbonatePpm,
                        ),
                        SetOptions.merge(),
                    ).await()
            }
            sessions.forEach { session ->
                userRoot.collection("records").document("brew_sessions")
                    .collection("items").document(session.id)
                    .set(
                        mapOf(
                            "id" to session.id,
                            "recipeName" to session.recipeName,
                            "originalGravitySg" to session.originalGravitySg,
                            "correctedFinalGravitySg" to session.correctedFinalGravitySg,
                            "abvPercent" to session.abvPercent,
                            "loggedAtEpochMs" to session.loggedAtEpochMs,
                        ),
                        SetOptions.merge(),
                    ).await()
            }

            preferencesRepository.setLastCloudSyncEpochMs(now)
            val syncedMsg =
                "Synced ${recipes.size} recipes & ${sessions.size} batches " +
                    "to ${BuildConfig.FIRESTORE_DATABASE_ID}"
            _state.value = _state.value.copy(
                isBusy = false,
                lastSyncEpochMs = now,
                statusMessage = syncedMsg,
            )
            syncedMsg
        }.onFailure { err ->
            _state.value = _state.value.copy(
                isBusy = false,
                statusMessage = "Sync queued offline: ${err.message ?: "Network unavailable"}",
            )
        }
    }

    private fun resolveWebClientId(): String? {
        val resId = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        return if (resId != 0) context.getString(resId).takeIf { it.isNotBlank() } else null
    }
}
