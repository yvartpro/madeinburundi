package bi.mib.madeinburundi.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import bi.mib.madeinburundi.data.AuthUser
import bi.mib.madeinburundi.data.CustomerProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.authDataStore by preferencesDataStore(name = "auth_prefs")

class AppPreferenceManager(private val context: Context) {
	private val json = Json { ignoreUnknownKeys = true }

	companion object {
		private val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
		private val KEY_REFRESH_TOKEN = stringPreferencesKey("refresh_token")
		private val KEY_PROFILE_DATA = stringPreferencesKey("profile_data")
		// Older installs may still have the legacy user payload under this key.
		private val KEY_USER_DATA = stringPreferencesKey("user_data")
	}

	val accessTokenFlow: Flow<String?> = context.authDataStore.data.map { it[KEY_ACCESS_TOKEN] }
	val refreshTokenFlow: Flow<String?> = context.authDataStore.data.map { it[KEY_REFRESH_TOKEN] }
	val isLoggedInFlow: Flow<Boolean> = accessTokenFlow.map { !it.isNullOrBlank() }
	val userFlow: Flow<CustomerProfile?> = context.authDataStore.data.map { prefs ->
		val raw = prefs[KEY_PROFILE_DATA] ?: prefs[KEY_USER_DATA]
		raw?.let { runCatching { json.decodeFromString<CustomerProfile>(it) }.getOrNull() }
	}
	val profileFlow: Flow<CustomerProfile?> = userFlow

	suspend fun saveTokens(access: String, refresh: String) {
		context.authDataStore.edit { prefs ->
			if (access.isNotBlank()) prefs[KEY_ACCESS_TOKEN] = access else prefs.remove(KEY_ACCESS_TOKEN)
			if (refresh.isNotBlank()) prefs[KEY_REFRESH_TOKEN] = refresh else prefs.remove(KEY_REFRESH_TOKEN)
		}
	}

	suspend fun saveProfile(profile: CustomerProfile) {
		context.authDataStore.edit { prefs ->
			prefs[KEY_PROFILE_DATA] = json.encodeToString(profile)
		}
	}

	/** Cache the Google user right away; /profile/ will fill in the full profile later. */
	suspend fun saveGoogleUser(user: AuthUser) {
		saveProfile(CustomerProfile(user = user))
	}

	suspend fun clear() {
		context.authDataStore.edit { it.clear() }
	}

	// Synchronous reads for the Ktor defaultRequest bearer header (best-effort cache).
	@Volatile private var cachedAccess: String? = null
	@Volatile private var cachedRefresh: String? = null

	fun updateCache(access: String?, refresh: String?) {
		cachedAccess = access
		cachedRefresh = refresh
	}

	fun cachedAccessToken(): String? = cachedAccess
	fun cachedRefreshToken(): String? = cachedRefresh
}
