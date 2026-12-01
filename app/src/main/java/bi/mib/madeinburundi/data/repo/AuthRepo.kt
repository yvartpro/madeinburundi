package bi.mib.madeinburundi.data.repo

import bi.mib.madeinburundi.data.CustomerProfile
import bi.mib.madeinburundi.data.GoogleAuthResponse
import bi.mib.madeinburundi.data.ProfileUpdateRequest
import bi.mib.madeinburundi.data.local.AppPreferenceManager
import bi.mib.madeinburundi.data.remote.ApiResponse
import bi.mib.madeinburundi.data.remote.KtorClient
import bi.mib.madeinburundi.utils.safeApiCall
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

interface AuthRepo {
	val tokenFlow: StateFlow<String?>
	val userFlow: StateFlow<CustomerProfile?>
	suspend fun googleLogin(idToken: String): Result<ApiResponse<GoogleAuthResponse>>
	suspend fun getProfile(): Result<ApiResponse<CustomerProfile>>
	suspend fun updateProfile(request: ProfileUpdateRequest): Result<ApiResponse<CustomerProfile>>
	fun getToken(): String?
	fun saveToken(token: String)
	fun saveTokens(access: String, refresh: String)
	fun clearSession()
}

class AuthRepoImpl(
	private val client: KtorClient,
	private val prefs: AppPreferenceManager
) : AuthRepo {
	private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
	private val _tokenFlow = MutableStateFlow<String?>(null)
	override val tokenFlow: StateFlow<String?> = _tokenFlow.asStateFlow()
	private val _userFlow = MutableStateFlow<CustomerProfile?>(null)
	override val userFlow: StateFlow<CustomerProfile?> = _userFlow.asStateFlow()

	init {
		scope.launch {
			prefs.accessTokenFlow.collect { token ->
				_tokenFlow.value = token
				prefs.updateCache(token, prefs.cachedRefreshToken())
			}
		}
		scope.launch {
			prefs.refreshTokenFlow.collect { refresh ->
				prefs.updateCache(prefs.cachedAccessToken(), refresh)
			}
		}
		scope.launch { prefs.userFlow.collect { _userFlow.value = it } }
	}

	override suspend fun googleLogin(idToken: String): Result<ApiResponse<GoogleAuthResponse>> {
		val result = safeApiCall { client.googleLogin(idToken) }
		result.onSuccess { resp ->
			resp.data?.let { auth ->
				// Google endpoint returns a single bearer token (no refresh token).
				if (auth.token.isNotBlank()) saveToken(auth.token)
				scope.launch { prefs.saveGoogleUser(auth.user) }
			}
		}
		return result
	}

	override suspend fun getProfile(): Result<ApiResponse<CustomerProfile>> {
		val result = safeApiCall { client.getProfile() }
		result.onSuccess { resp -> resp.data?.let { scope.launch { prefs.saveProfile(it) } } }
		return result
	}

	override suspend fun updateProfile(request: ProfileUpdateRequest): Result<ApiResponse<CustomerProfile>> {
		val result = safeApiCall { client.updateProfile(request) }
		result.onSuccess { resp -> resp.data?.let { scope.launch { prefs.saveProfile(it) } } }
		return result
	}

	override fun getToken(): String? = _tokenFlow.value
	override fun saveToken(token: String) = saveTokens(token, "")

	override fun saveTokens(access: String, refresh: String) {
		_tokenFlow.value = access
		prefs.updateCache(access, refresh)
		scope.launch { prefs.saveTokens(access, refresh) }
	}

	override fun clearSession() {
		_tokenFlow.value = null
		_userFlow.value = null
		prefs.updateCache(null, null)
		scope.launch { prefs.clear() }
	}
}
